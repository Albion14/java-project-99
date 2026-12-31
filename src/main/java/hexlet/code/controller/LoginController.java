package hexlet.code.controller;

import hexlet.code.dto.LoginRequest;
import hexlet.code.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LoginController {
  private final AuthService authService;

  public LoginController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/api/login")
  @SecurityRequirements
  public String login(@Valid @RequestBody LoginRequest request, BindingResult errors) {
    if (errors.hasErrors()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
    return authService.login(request);
  }
}
