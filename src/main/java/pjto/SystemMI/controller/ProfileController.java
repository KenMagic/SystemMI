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
import java.util.Optional;

@RequestMapping("/profile")
@Controller
public class ProfileController {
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
    public ResponseEntity<String> updateUser(@RequestBody User user,Principal principal ) {
        Optional<User> existingUserOpt = userRepository.findByUsername(principal.getName());
        System.out.println();
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if (user.getFullName() != null) existingUser.setFullName(user.getFullName());
            if (user.getDateOfBirth() != null) existingUser.setDateOfBirth(user.getDateOfBirth());
            existingUser.setPhone(user.getPhone());
            if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
            existingUser.setAddress(user.getAddress());
            if (user.getGender() != null) existingUser.setGender(user.getGender());
            existingUser.setNote(user.getNote());
            userService.save(existingUser);
            return ResponseEntity.ok("Cập nhật thành công!");
        }
        return ResponseEntity.badRequest().body("Không tìm thấy người dùng!");
    }
}





