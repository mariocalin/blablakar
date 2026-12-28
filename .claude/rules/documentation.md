---
paths:
  - "docs/**"
  - "**/README.md"
---

# Documentation structure

The documentation is a tree of pages that link to each other, with one entry point. `CLAUDE.md` says how to write them.
This is where each thing goes.

## Where each page goes

| Page                       | Place                | First line after the title                 |
|----------------------------|----------------------|--------------------------------------------|
| What the product does      | `docs/functional/`   | `[Documentation](../README.md) / Functional` |
| How it is built            | `docs/technical/`    | `[Documentation](../README.md) / Technical`  |
| Patterns of one module     | `<module>/README.md` | `[Documentation](../docs/README.md) / Modules` |

[docs/README.md](../../docs/README.md) is the index. The [README](../../README.md) of the project has the setup and the
API, and leads to the index.

## Keep the links

- When you add a page, follow [Add a document](../../docs/README.md#add-a-document).
- When you move or rename a page or a heading, search the whole repository for links to it, also in `CLAUDE.md` and
  `.claude/`, and update them.
- When a subject already has a page, link to it instead of explaining it again:

| Subject                     | Its page                                                                          |
|-----------------------------|-----------------------------------------------------------------------------------|
| Properties and profiles     | [docs/technical/configuration.md](../../docs/technical/configuration.md)          |
| Docker image and Kubernetes | [docs/technical/deployment.md](../../docs/technical/deployment.md)                |
| What is implemented         | [docs/functional/project-status.md](../../docs/functional/project-status.md)      |
| Business rules              | [docs/functional/specification.md](../../docs/functional/specification.md)        |
| Design rules of the code    | [docs/technical/developer-guide.md](../../docs/technical/developer-guide.md)      |
