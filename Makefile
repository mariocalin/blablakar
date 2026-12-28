SHELL := /bin/bash
.DEFAULT_GOAL := help
.NOTPARALLEL:

# Maven only prints warnings and errors. For the full output: make test MVN_FLAGS=
MVN_FLAGS ?= -q
MVN := mvn $(MVN_FLAGS)
JAVA := $(if $(JAVA_HOME),$(JAVA_HOME)/bin/java,java)

CORE := blablakar-core
WEB := blablakar-web
APP := blablakar-app
# The application and the modules it needs: all of them, except the acceptance tests
APP_MODULES := -pl $(APP) -am
# Prettier formats the SPA. Maven installs its packages, so install them first if they are missing or old
NPM_WEB := npm --prefix $(WEB) --silent
WEB_BUILD := $(WEB)/target/classes/META-INF/resources/index.html
# Skips npm in Maven: the packages and the build of the SPA, and its tests, which have their own property
SKIP_WEB := -Dexec.skip -Dweb.skipTests
ACCEPTANCE := blablakar-acceptance
JAR := $(APP)/target/$(APP).jar
COVERAGE_REPORT := $(APP)/target/site/jacoco-aggregate/index.html
OPENAPI_DOCUMENT := $(APP)/target/openapi.json
ACCEPTANCE_PORT := 9090
ACCEPTANCE_URL := http://localhost:$(ACCEPTANCE_PORT)
ACCEPTANCE_LOG := $(APP)/target/acceptance-application.log
ACCEPTANCE_START_TIMEOUT := 60
# Each environment has its own Compose file
COMPOSE := docker compose --progress quiet
LOCAL_DB := $(COMPOSE) --file $(APP)/compose.local.yaml
ACCEPTANCE_DB := $(COMPOSE) --file $(ACCEPTANCE)/compose.yaml
CLOUD := $(COMPOSE) --file compose.cloud.yaml
CLOUD_URL := http://localhost:8090
GRAFANA_URL := http://localhost:3000
CLOUD_MAILPIT_URL := http://localhost:8027
LOCAL_MAILPIT_URL := http://localhost:8025

# Colors only in a terminal, and never with NO_COLOR (https://no-color.org)
ifneq ($(MAKE_TERMOUT),)
ifeq ($(NO_COLOR),)
RED := \033[31m
GREEN := \033[32m
YELLOW := \033[33m
CYAN := \033[36m
BOLD := \033[1m
RESET := \033[0m
endif
endif

# A comma inside an argument of $(call ...)
COMMA := ,

# Messages: $(call say_ok,text)
say_start = printf '$(CYAN)$(BOLD)▶ %s$(RESET)\n' "$(1)"
say_ok = printf '$(GREEN)✔ %s$(RESET)\n' "$(1)"
say_stop = printf '$(YELLOW)■ %s$(RESET)\n' "$(1)"
say_fail = printf '$(RED)✖ %s$(RESET)\n' "$(1)" >&2

# Runs a command and reports how it ended: $(call step,doing,done,failed,command)
define step
$(call say_start,$(1)...); \
start=$$SECONDS; \
if $(4); then \
	$(call say_ok,$(2) ($$((SECONDS - start))s)); \
else \
	code=$$?; \
	$(call say_fail,$(3) (exit code $$code)); \
	exit $$code; \
fi
endef

##@ General

.PHONY: help
help: ## 💡 Show this help
	@awk 'BEGIN {FS = ":.*## "} \
		/^##@ / {printf "\n$(BOLD)%s$(RESET)\n", substr($$0, 5)} \
		/^[a-z0-9-]+:.*## / {printf "  $(CYAN)%-14s$(RESET) %s\n", $$1, $$2}' $(MAKEFILE_LIST)
	@printf '\nFor the full output of Maven, add $(CYAN)MVN_FLAGS=$(RESET), as in: make test MVN_FLAGS=\n\n'

.PHONY: clean
clean: ## 🧹 Delete the build files
	@$(call step,🧹 Deleting the build files,Build files deleted,Clean failed,$(MVN) clean)

.PHONY: hooks
hooks: ## 🪝 Turn on the Git hooks of the repository: the secret scan of each commit. It needs gitleaks
	@$(call step,🪝 Turning on the Git hooks,Git hooks turned on,The Git hooks were not turned on,git config core.hooksPath .githooks)

##@ Application

.PHONY: run
run: db ## 🚀 Start the application on port 8080, with its database and its email server
	@$(call say_start,🚀 Starting the application on http://localhost:8080 (Ctrl+C to stop)...); \
	trap 'stopped=1' INT; \
	mvn spring-boot:run $(APP_MODULES); \
	code=$$?; \
	if [ -n "$$stopped" ]; then \
		$(call say_stop,Application stopped); \
	elif [ $$code -ne 0 ]; then \
		$(call say_fail,The application failed (exit code $$code)); \
		exit $$code; \
	fi

.PHONY: db
db: ## 🐬 Start the database on port 3306, and the email server with its page on port 8025
	@$(call step,🐬 Starting the database and the email server,Database started. See the emails at $(LOCAL_MAILPIT_URL),The database or the email server did not start,$(LOCAL_DB) up --detach --wait)

.PHONY: db-stop
db-stop: ## 🛑 Stop the database and the email server. It keeps the data, but not the emails
	@$(call step,🛑 Stopping the database and the email server,Database and email server stopped,The database or the email server did not stop,$(LOCAL_DB) stop)

.PHONY: build
build: ## 📦 Compile and package the application, without running tests
	@$(call step,📦 Building the application,Application built,Build failed,$(MVN) package $(APP_MODULES) -DskipTests)

# The Dockerfile compiles the application, so this does not need the jar of 'make build'. The CI of GitHub publishes the
# image for each release.
# It shows the progress of Docker, because without it the errors of the compiler are hidden
.PHONY: image
image: ## 🐳 Build the Docker image of the application, only for this machine
	@$(call step,🐳 Building the image,Image built: blablakar-app:local,The image was not built,docker compose --file compose.cloud.yaml build app)

# The first step does not build the SPA, so it works when the SPA does not compile with the old client
.PHONY: openapi
openapi: ## 📜 Generate the OpenAPI document, and the client of the SPA from it
	@$(call step,📜 Generating the OpenAPI document,Document written to $(OPENAPI_DOCUMENT),The document was not generated,$(MVN) test $(APP_MODULES) -Dtest=OpenApiConfigTest -Dsurefire.failIfNoSpecifiedTests=false $(SKIP_WEB))
	@$(call step,🧬 Generating the client of the SPA,Client written to $(WEB)/src/generated/api,The client was not generated,$(MVN) openapi-generator:generate -pl $(WEB))

##@ Quality

.PHONY: format
format: format-api format-web ## 🎨 Fix the code style of the API and of the SPA

.PHONY: lint
lint: lint-api lint-web ## 🔍 Check the code style of the API and of the SPA

.PHONY: test
test: test-api test-web ## 🧪 Run the unit tests of the API and of the SPA

.PHONY: acceptance
acceptance: build ## 🥒 Run the acceptance tests with their own application, database and email server. It needs Docker
	@if curl -s -o /dev/null $(ACCEPTANCE_URL); then \
		$(call say_fail,Port $(ACCEPTANCE_PORT) is in use. Stop that application first); \
		exit 1; \
	fi; \
	stop_all() { \
		if [ -n "$$app" ]; then \
			kill $$app 2>/dev/null; \
			wait $$app 2>/dev/null; \
			$(call say_stop,Application stopped); \
		fi; \
		$(ACCEPTANCE_DB) down --volumes >/dev/null 2>&1; \
		$(call say_stop,Database and email server deleted); \
	}; \
	trap stop_all EXIT; \
	$(call step,🐬 Starting an empty database and an email server,Database and email server started,The database or the email server did not start,$(ACCEPTANCE_DB) up --detach --wait --force-recreate); \
	$(call say_start,🚀 Starting the application on $(ACCEPTANCE_URL)...); \
	$(JAVA) -jar $(JAR) --spring.profiles.active=acceptance > $(ACCEPTANCE_LOG) 2>&1 & \
	app=$$!; \
	deadline=$$((SECONDS + $(ACCEPTANCE_START_TIMEOUT))); \
	until curl -s -o /dev/null $(ACCEPTANCE_URL); do \
		if ! kill -0 $$app 2>/dev/null || [ $$SECONDS -ge $$deadline ]; then \
			$(call say_fail,The application did not start. See $(ACCEPTANCE_LOG)); \
			exit 1; \
		fi; \
		sleep 0.5; \
	done; \
	$(call say_ok,Application started); \
	$(call step,🥒 Running the acceptance tests,Acceptance tests passed,Acceptance tests failed,$(MVN) test -pl $(ACCEPTANCE) -Dblablakar.url=$(ACCEPTANCE_URL))

# A dry run of Cucumber matches each step to a method, but does not run it
.PHONY: check-steps
check-steps: ## 🧩 Check that every step of the features has its method, without running them. It does not need Docker
	@$(call step,🧩 Checking the steps of the features,Every step has its method,There are steps without a method,$(MVN) test -pl $(ACCEPTANCE) -Dtest=AcceptanceTest -Dcucumber.execution.dry-run=true)

.PHONY: check-fast
check-fast: lint test ## ⚡ Run lint and test. It does not need Docker
	@$(call say_ok,Fast checks passed)

.PHONY: check
check: lint test integration acceptance ## ✅ Run lint, test, integration and acceptance. It needs Docker
	@$(call say_ok,All checks passed)

##@ Only the API

.PHONY: format-api
format-api: ## 🎨 Fix only the code style of the API
	@$(call step,🎨 Formatting the code of the API,Code of the API formatted,Formatting the API failed,$(MVN) spotless:apply)

.PHONY: lint-api
lint-api: ## 🔍 Check only the code style of the API
	@$(call step,🔍 Checking the code style of the API,Code style of the API is correct,Wrong code style in the API. Fix it with 'make format-api',$(MVN) spotless:check)

.PHONY: test-api
test-api: $(WEB_BUILD) ## ☕ Run only the unit tests of the API
	@$(call step,☕ Running the unit tests of the API,Unit tests of the API passed,Unit tests of the API failed,$(MVN) test $(APP_MODULES) $(SKIP_WEB))

.PHONY: check-fast-api
check-fast-api: lint-api test-api ## ⚡ Run lint-api and test-api. It does not need Docker
	@$(call say_ok,Fast checks of the API passed)

.PHONY: integration
integration: $(WEB_BUILD) ## 🔌 Run the tests that need a database, against a MariaDB in Docker
	@$(call step,🔌 Running the integration tests,Integration tests passed,Integration tests failed,$(MVN) test $(APP_MODULES) -Dtest='*IT' -Dsurefire.failIfNoSpecifiedTests=false $(SKIP_WEB))

.PHONY: coverage
coverage: ## 📊 Run the unit and integration tests, and write their coverage report. It needs Docker
	@$(call step,📊 Measuring the coverage,Report written to $(COVERAGE_REPORT),The coverage was not measured,$(MVN) jacoco:prepare-agent test jacoco:report-aggregate $(APP_MODULES) -Dtest='*Test$(COMMA)*IT' -Dsurefire.failIfNoSpecifiedTests=false -Dweb.skipTests)

.PHONY: bugs
bugs: ## 🐛 Write the SpotBugs report. Its findings do not fail the build
	@$(call step,🐛 Looking for bugs,Reports written to $(CORE)/target/reports and $(APP)/target/reports,SpotBugs failed,$(MVN) verify $(APP_MODULES) -DskipTests)

##@ Only the SPA

$(WEB)/node_modules: $(WEB)/package.json $(WEB)/package-lock.json
	@$(call step,📥 Installing the packages of the SPA,Packages installed,npm ci failed,$(NPM_WEB) ci --no-audit --no-fund)
	@touch $@

# The tests of the API only need a build of the SPA, not the last one, so this builds it only when it is missing
$(WEB_BUILD): | $(WEB)/node_modules
	@$(call step,📦 Building the SPA,SPA built,The SPA was not built,$(NPM_WEB) run build)

.PHONY: format-web
format-web: $(WEB)/node_modules ## 🎨 Fix only the code style of the SPA
	@$(call step,🎨 Formatting the code of the SPA,Code of the SPA formatted,Formatting the SPA failed,$(NPM_WEB) run format)

.PHONY: lint-web
lint-web: $(WEB)/node_modules ## 🔍 Check only the code style of the SPA
	@$(call step,🔍 Checking the code style of the SPA,Code style of the SPA is correct,Wrong code style in the SPA. Fix it with 'make format-web',$(NPM_WEB) run format:check)

.PHONY: test-web
test-web: $(WEB)/node_modules ## 🌐 Run only the unit tests of the SPA. It does not need Maven
	@$(call step,🌐 Running the unit tests of the SPA,Unit tests of the SPA passed,Unit tests of the SPA failed,$(NPM_WEB) test)

.PHONY: check-fast-web
check-fast-web: lint-web test-web ## ⚡ Run lint-web and test-web. It does not need Maven or Docker
	@$(call say_ok,Fast checks of the SPA passed)

##@ Cloud

.PHONY: cloud
cloud: image ## ☁️  Start a local copy of the cloud in Docker: the application on port 8090 and Grafana on port 3000
	@$(call step,☁️  Starting the cloud,Cloud started: $(CLOUD_URL) and its traces and log at $(GRAFANA_URL),The cloud did not start. See '$(CLOUD) logs',$(CLOUD) up --detach --wait)

.PHONY: cloud-stop
cloud-stop: ## 🛑 Stop the cloud. It deletes its data, its traces and its log
	@$(call step,🛑 Stopping the cloud,Cloud stopped,The cloud did not stop,$(CLOUD) down --volumes)

.PHONY: e2e
e2e: cloud ## 🔭 Run the acceptance tests and the tests of the traces against the cloud. It stays on
	@$(call step,🔭 Running the end-to-end tests,End-to-end tests passed. See the traces at $(GRAFANA_URL),End-to-end tests failed,$(MVN) test -pl $(ACCEPTANCE) -Dblablakar.url=$(CLOUD_URL) -Dgrafana.url=$(GRAFANA_URL) -Dmailpit.url=$(CLOUD_MAILPIT_URL))
