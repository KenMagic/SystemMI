package pjto.SystemMI.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pjto.SystemMI.model.User;
import pjto.SystemMI.model.UserImage;
import pjto.SystemMI.repository.UserImageRepository;
import pjto.SystemMI.repository.UserRepository;
import pjto.SystemMI.service.UserService;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@RequestMapping("/profile")
@Controller
public class ProfileController {
    private static final String VALID_PASSWORD_REGEX_EXP = "^(?=.*[A-Za-z])(?=.*[0-9])(?=\\S+$).{7,}$";
    @Autowired
    UserImageRepository userImageRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    UserService userService;

    @GetMapping("/api/infor")
    public ResponseEntity<User> getUserProfile(Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        //String email, LocalDateTime created, Status status, LocalDate dateOfBirth, String phone, String address, String department, String gender, String note) {
        User userDTO = new User(user.getUsername(), user.getRole(), user.getFullName(), user.getEmail(), user.getCreated(), user.getStatus(), user.getDateOfBirth(), user.getPhone(), user.getAddress(), user.getDepartment(), user.getGender(), user.getNote());

        return ResponseEntity.ok(userDTO);
    }


    @GetMapping("/infor-page")
    public String test(Model model) {
        model.addAttribute("tittle", "Profile");

        model.addAttribute("content", "profile-page");
        return "home-layout";
    }


    @GetMapping("/api/image")
    public ResponseEntity<byte[]> getUserImage(Principal principal) {
        String userName = principal.getName();
        User user = userRepository.findByUsername(userName).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        ;
        return ResponseEntity.ok()
                .header("Content-Type", user.getUserImage().getContentType())
                .body(user.getUserImage().getImage());
    }


    @PostMapping("/api/upload/img_user")
    public ResponseEntity<String> handleFileUpload(@RequestParam("file") MultipartFile file, Principal principal) {
        try {
            String username = principal.getName();

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            byte[] imageBytes = file.getBytes();

            // Kiểm tra xem user đã có ảnh chưa
            Optional<UserImage> existingImage = userImageRepository.findByUser(user);

            if (existingImage.isPresent()) {
                // Nếu đã có ảnh, cập nhật ảnh mới
                UserImage userImage = existingImage.get();
                userImage.setImage(imageBytes);
                userImageRepository.save(userImage);
                return ResponseEntity.ok("Image updated successfully!");
            } else {
                // Nếu chưa có ảnh, tạo mới
                UserImage newUserImage = new UserImage();
                newUserImage.setUser(user);
                newUserImage.setImage(imageBytes);
                userImageRepository.save(newUserImage);
                return ResponseEntity.ok("Image uploaded successfully!");
            }
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("File upload failed: " + e.getMessage());
        }
    }


    @PostMapping("/api/edit-infor")
    @ResponseBody
    public ResponseEntity<?> updateUser(@RequestBody User user, Principal principal) {
        Optional<User> existingUserOpt = userRepository.findByUsername(principal.getName());
        System.out.println();
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();

            // check lỗi trả về nếu có thì thêm vào list s
            Map<String, String> errors = new HashMap<>();
            Long idemail = userService.getIdByEmailExsist(user.getEmail());
            if (idemail != null && !idemail.equals(existingUser.getId())) {
                errors.put("email", "Email đã tồn tại!");
            } else if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                errors.put("email", "Email không đúng định dạng!");
            }
            // Kiểm tra số điện thoại đã tồn tại
            Long idphone = userService.getIdByPhone(user.getPhone());
            if (idphone != null && !idphone.equals(existingUser.getId())) {
                errors.put("phone", "Số điện thoại đã tồn tại!");
            } else if (!user.getPhone().matches("\\d{10,15}")) {
                errors.put("phone", "Số điện thoại phải có từ 10 đến 15 chữ số!");
            }
            LocalDate today = LocalDate.now();
            LocalDate birthDate = user.getDateOfBirth();
            if (birthDate != null && Period.between(birthDate, today).getYears() < 18) {
                errors.put("age", "Bạn phải trên 18 tuổi!");
            }
            if (birthDate != null && Period.between(birthDate, today).getYears() > 100) {
                errors.put("age", "tuổi của bạn không hợp lệ");
            }


            // nếu có error khác null thì ngừng update
            if (!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(errors);
            }


            if (user.getFullName() != null) existingUser.setFullName(user.getFullName());
            if (user.getDateOfBirth() != null) existingUser.setDateOfBirth(user.getDateOfBirth());
            existingUser.setPhone(user.getPhone());
            if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
            existingUser.setAddress(user.getAddress());
            if (user.getGender() != null) existingUser.setGender(user.getGender());
            existingUser.setNote(user.getNote());
            try {
                userService.save(existingUser);
                return ResponseEntity.ok(Map.of("message", "Cập nhật thành công!"));
            } catch (Exception e) {
                            return ResponseEntity.badRequest().body(Map.of("messageE", e));

            }


        }                 return ResponseEntity.badRequest().body(Map.of("messageE", "có lỗi khi cập nhật "));

    }

    @PostMapping("/api/change-password")
    @ResponseBody
    public ResponseEntity<Map<String, String>> changePassword(@RequestParam("oldPassword") String oldPassword,
                                            @RequestParam("newPassword") String newPassword,
                                            @RequestParam("repeatPassword") String repeatPassword,
                                            Principal principal) {
        if (userService.existsByUsername(principal.getName())) {
            Map<String, String> errors = new HashMap<>();

            if(!Pattern.matches(VALID_PASSWORD_REGEX_EXP, newPassword)) {
                errors.put("errorNewPassword", "New password does not meet requirements: Use at least one letter, one number, and seven characters!");
            }

            if(!repeatPassword.equals(newPassword)) {
                errors.put("errorRepeatPassword", "Password confirmation does not match new password!");
            }

            if(!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(errors);
            }

            if(!userService.compareUserPassword(principal.getName(), oldPassword)) {
                return ResponseEntity.badRequest().body(Map.of("errorOldPassword", "Password is incorrect!"));
            }

            int result = userService.updatePasswordByUsername(newPassword, principal.getName());

            if(result == 1) {
                return ResponseEntity.ok().body(Map.of("message", "Password has been updated."));
            }
        }

        return ResponseEntity.internalServerError().body(Map.of("errorMessage", "Error when updating password!"));
    }
}