package hexlet.code.controller;

import hexlet.code.dto.LoginRequest;
import hexlet.code.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
  private final AuthService authService;

  public LoginController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/api/login")
  @SecurityRequirements
  public String login(@RequestBody LoginRequest request) {
    return authService.login(request);
  }
}
