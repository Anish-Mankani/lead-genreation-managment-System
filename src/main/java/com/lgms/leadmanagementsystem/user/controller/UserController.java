    package com.lgms.leadmanagementsystem.user.controller;

    import com.lgms.leadmanagementsystem.auth.service.UserService;
    import com.lgms.leadmanagementsystem.user.model.User;
    import lombok.AllArgsConstructor;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;
    import java.util.Map;

    @RestController
    @RequestMapping("/api/users")
    @AllArgsConstructor
    public class UserController {

        private final UserService userService;

        @GetMapping
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<List<User>> getAll() {
            return ResponseEntity.ok(userService.getAllUsers());
        }

        @PatchMapping("/{id}/role")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<Void> updateRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
            User.Role role = User.Role.valueOf(body.get("role").toUpperCase());
            userService.updateUserRole(id, role);
            return ResponseEntity.noContent().build();
        }

        @GetMapping("/me")
        public ResponseEntity<User> getMe(org.springframework.security.core.Authentication authentication) {
            return ResponseEntity.ok(userService.getCurrentUser(authentication.getName()));
        }
    }