package hac.project.controllers;

import hac.project.model.UserInfo;
import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("user/api")
public class UserProfileRestController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- טוען את הפרופיל המחובר ---
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Principal principal) {
        UserInfo user = userInfoService.findByUserName(principal.getName());

        return ResponseEntity.ok(Map.of(
                "firstName", user.getFirstName(),
                "lastName", user.getLastName(),
                "email", user.getEmail(),
                "address", user.getAddress()
        ));
    }

    // --- עדכון שדה בודד בפרופיל ---
    @PutMapping("/profile")
    public ResponseEntity<?> updateUserField(@RequestBody Map<String, String> updates, Principal principal) {
        UserInfo existing = userInfoService.findByUserName(principal.getName());

        if (updates.size() != 1) {
            return ResponseEntity.badRequest().body("יש לעדכן שדה אחד בלבד בכל בקשה");
        }

        String field = updates.keySet().iterator().next();
        String value = updates.get(field).trim();

        if (value.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(field, "השדה אינו יכול להיות ריק"));
        }

        switch (field) {
            case "firstName":
                if (!isHebrewName(value)) {
                    return ResponseEntity.badRequest().body(Map.of(field, "יש להזין שם פרטי בעברית בלבד"));
                }
                existing.setFirstName(value);
                break;

            case "lastName":
                if (!isHebrewName(value)) {
                    return ResponseEntity.badRequest().body(Map.of(field, "יש להזין שם משפחה בעברית בלבד"));
                }
                existing.setLastName(value);
                break;

            case "address":
                existing.setAddress(value);
                break;

            case "email":
                if (!isValidEmail(value)) {
                    return ResponseEntity.badRequest().body(Map.of(field, "יש להזין כתובת מייל תקינה"));
                }
                if (!value.equalsIgnoreCase(existing.getEmail()) &&
                        userInfoService.existsByEmail(value)) {
                    return ResponseEntity.badRequest().body(Map.of(field, "כתובת המייל כבר בשימוש"));
                }
                existing.setEmail(value);
                break;

            default:
                return ResponseEntity.badRequest().body("שדה לא נתמך לעדכון: " + field);
        }

        userInfoService.saveUser(existing);
        return ResponseEntity.ok("השדה עודכן בהצלחה");
    }

    // --- שינוי סיסמה ---
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> passwords, Principal principal) {
        String currentPassword = passwords.get("currentPassword");
        String newPassword = passwords.get("newPassword");

        if (currentPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "יש למלא את כל השדות"));
        }

        UserInfo user = userInfoService.findByUserName(principal.getName());

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("currentPassword", "סיסמה נוכחית שגויה"));
        }

        if (newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("newPassword", "הסיסמה החדשה חייבת להכיל לפחות 6 תווים"));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userInfoService.saveUser(user);
        return ResponseEntity.ok("הסיסמה עודכנה בהצלחה");
    }

    // --- עזר: בדיקה לעברית בלבד + רווחים ---
    private boolean isHebrewName(String name) {
        return name.matches("^[א-ת\\s]+$");
    }

    // --- עזר: בדיקת תקינות אימייל ---
    private boolean isValidEmail(String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$");
    }
}
