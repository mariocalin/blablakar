package com.github.mariocalin.blablakar.core.auth.infrastructure.v1;

import com.github.mariocalin.blablakar.core.auth.infrastructure.jwt.TokenProvider;
import com.github.mariocalin.blablakar.core.shared.web.SimpleError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@CrossOrigin
@RequestMapping(value = "/auth")
@Validated
public class AuthController {

    private final AuthenticationManager authenticationManager;

    private final TokenProvider tokenProvider;


    @Autowired
    public AuthController(final AuthenticationManager authenticationManager, final TokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping(value = "/", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody final JwtRequest authenticationRequest) {

        try {
            final var userPassAuth = new UsernamePasswordAuthenticationToken(authenticationRequest.username(),
                    authenticationRequest.password());
            final var authentication = authenticationManager.authenticate(userPassAuth);

            final String token = tokenProvider.generateToken(authentication);
            return ResponseEntity.ok().body(new JwtResponse(token));

        } catch (final DisabledException e) {
            return ResponseEntity.badRequest().body(new SimpleError(LocalDateTime.now(), "User is disabled"));
        } catch (final BadCredentialsException e) {
            return ResponseEntity.badRequest().body(new SimpleError(LocalDateTime.now(), "Wrong user credentials"));
        }
    }
}
