package pjto.SystemMI.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.Status;
import pjto.SystemMI.model.User;
import pjto.SystemMI.model.UserImage;
import pjto.SystemMI.repository.UserImageRepository;
import pjto.SystemMI.service.EmailService;
import pjto.SystemMI.service.PasswordGeneratorRandom;
import pjto.SystemMI.service.UserService;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;

@Controller

@RequestMapping("/admin")
public class AdminController {
    private EmailService emailService;
    private final UserService userService;
    private final PasswordGeneratorRandom passwordGeneratorRandom;
    @Autowired
    UserImageRepository userImageRepository;

    public AdminController(EmailService emailService, UserService userService,
                           PasswordGeneratorRandom passwordGeneratorRandom) {
        this.emailService = emailService;
        this.userService = userService;
        this.passwordGeneratorRandom = passwordGeneratorRandom;
    }

    @GetMapping("/test1")
    public String listUsersfix(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String role,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        Role roleEnum = null;
        if (role != null && !role.isEmpty()) {
            try {
                roleEnum = Role.valueOf(role); // Chuyển String thành Enum
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid role: " + role);
                roleEnum = null; // Hoặc xử lý khác tùy vào yêu cầu của bạn
            }
        }
        Pageable pageable = PageRequest.of(page, 8);
        Page<User> users = userService.findUsers(search, roleEnum, pageable);

        model.addAttribute("tittle", "User List");
        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("content", "user-view-list");
        model.addAttribute("search", search);
        model.addAttribute("role", roleEnum);
        return "fixbug";
    }

    @GetMapping("/home")
    public String adminPage(Model model) {
        model.addAttribute("tittle", "Dashboard");

        return "home-layout";
    }


    @GetMapping("/view/list-users")
    public String listUsers(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String role,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        Role roleEnum = null;
        if (role != null && !role.isEmpty()) {
            try {
                roleEnum = Role.valueOf(role); // Chuyển String thành Enum
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", "Invalid role: " + role);
                roleEnum = null; // Hoặc xử lý khác tùy vào yêu cầu của bạn
            }
        }
        Pageable pageable = PageRequest.of(page, 8);
        Page<User> users = userService.findUsers(search, roleEnum, pageable);

        model.addAttribute("tittle", "User List");
        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("content", "user-view-list");
        model.addAttribute("search", search);
        model.addAttribute("role", roleEnum);
        return "home-layout";
    }


    @GetMapping("/view/user/{id}")
    public String viewUserDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("tittle", "User Detail");

        model.addAttribute("content", "view-user");
        return "home-layout";
    }

    @GetMapping("/api/load-user")

    public ResponseEntity<User> getUserProfile(@RequestParam(required = true) Long id) {
        System.out.println("đây id " + id);
        User user = userService.findById(id);

        System.out.println("đây " + user);
        User userDTO = new User(user.getUsername(), user.getRole(), user.getFullName(), user.getEmail(), user.getCreated(), user.getStatus(), user.getDateOfBirth(), user.getPhone(), user.getAddress(), user.getDepartment(), user.getGender(), user.getNote());

        return ResponseEntity.ok(userDTO);
    }

    @PutMapping("/api/change/{userId}/status")
    public ResponseEntity<Map<String, Object>> changeStatus(@PathVariable Long userId, @RequestParam String status) {
        System.out.println("oke vô rồi ");
        Map<String, Object> response = new HashMap<>();

        boolean updated = userService.changeUserStatus(userId, Status.valueOf(status));

        if (updated) {
            response.put("status", "success");
            response.put("message", "Status updated successfully!");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "User not found!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }


    @GetMapping("/edit/user/{id}")
    public String editUser(Model model) {
        model.addAttribute("tittle", "Edit User");

        model.addAttribute("content", "edit-user");
        return "home-layout";
    }


    @PostMapping("/api/edit-infor")
    @ResponseBody
    public ResponseEntity<?> updateUser(@RequestBody User user, @RequestParam Long id) {
        Optional<User> existingUserOpt = userService.findByIdop(id);
        if (!existingUserOpt.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không tìm thấy người dùng!"));
        }
        User existingUser = existingUserOpt.get();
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
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        if (user.getFullName() != null) existingUser.setFullName(user.getFullName());
        if (user.getDateOfBirth() != null) existingUser.setDateOfBirth(user.getDateOfBirth());
        if (user.getPhone() != null) existingUser.setPhone(user.getPhone());
        if (user.getRole() != null) existingUser.setRole(user.getRole());
        if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
        if (user.getAddress() != null) existingUser.setAddress(user.getAddress());
        if (user.getGender() != null) existingUser.setGender(user.getGender());
        if (user.getNote() != null) existingUser.setNote(user.getNote());
        userService.save(existingUser);
        return ResponseEntity.ok(Map.of("message", "Cập nhật thành công!"));
    }

    @PostMapping("/api/upload/img_user")
    public ResponseEntity<String> handleFileUpload(@RequestParam("file") MultipartFile file, @RequestParam(required = true) Long id) {
        try {
            User user = userService.findById(id);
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


    @PostMapping("/user/edit-form")
    @ResponseBody
    public ResponseEntity<String> updateUser(@RequestBody User user) {
        Optional<User> existingUserOpt = userService.findByIdop(user.getId());
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            existingUser.setFullName(user.getFullName());
            existingUser.setDateOfBirth(user.getDateOfBirth());
            existingUser.setPhone(user.getPhone());
            existingUser.setRole(user.getRole());
            existingUser.setStatus(user.getStatus());
            existingUser.setEmail(user.getEmail());
            existingUser.setAddress(user.getAddress());
            existingUser.setGender(user.getGender());
            existingUser.setDepartment(user.getDepartment());
            existingUser.setNote(user.getNote());
            userService.save(existingUser);
            return ResponseEntity.ok("Cập nhật thành công!");
        }
        return ResponseEntity.badRequest().body("Không tìm thấy người dùng!");
    }


    @GetMapping("/create/user-account")
    public String createUserAccount(Model model) {
        model.addAttribute("tittle", "Create Account");

        model.addAttribute("content", "create-user-account");
        return "home-layout";
    }

    @GetMapping("/api/get-image")
    public ResponseEntity<byte[]> getUserImage(@RequestParam(required = true) Long id) {

        User user = userService.findById(id);

        return ResponseEntity.ok()
                .header("Content-Type", user.getUserImage().getContentType())
                .body(user.getUserImage().getImage());
    }


    @PostMapping("/user/save-account")
    @ResponseBody
    public ResponseEntity<Map<String, String>> register(@RequestBody User user) {
        Map<String, String> errors = new HashMap<>();

        // Kiểm tra email đã tồn tại
        if (userService.findByEmail(user.getEmail()).isPresent()) {
            errors.put("email", "Email đã tồn tại!");
        } else if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.put("email", "Email không đúng định dạng!");
        }

        // Kiểm tra số điện thoại đã tồn tại
        Long idphone = userService.getIdByPhone(user.getPhone());
        if (idphone != null) {
            errors.put("phone", "Số điện thoại đã tồn tại!");
        } else if (!user.getPhone().matches("\\d{10,15}")) {
            errors.put("phone", "Số điện thoại phải có từ 10 đến 15 chữ số!");
        }

        // Kiểm tra tuổi (>= 18)
        LocalDate today = LocalDate.now();
        LocalDate birthDate = user.getDateOfBirth();
        if (birthDate != null && Period.between(birthDate, today).getYears() < 18) {
            errors.put("age", "Tài khoản phải trên 18 tuổi!");
        }

        // Nếu có lỗi, trả về danh sách lỗi
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        // Tạo username
        int num = 1;
        PasswordGeneratorRandom passwordGeneratorRandom = new PasswordGeneratorRandom();
        String baseUsername = passwordGeneratorRandom.generateUsername(user.getFullName());
        String username = baseUsername;

        while (userService.findByUsername(username).isPresent()) {
            username = baseUsername + num;
            num++;
        }
        user.setUsername(username);
        user.setPassword(PasswordGeneratorRandom.generatePassword());

        // Gửi email
        try {
            emailService.sendNewUserCreatedEmail(user.getEmail(), user.getFullName(), user.getUsername(), user.getPassword());
        } catch (Exception e) {
            System.out.println("sự cố :");
            System.out.println(e.getMessage());

            return ResponseEntity.badRequest().body(Map.of("errors", "Quá trình gửi mail gặp sự cố!"));
        }

        // Lưu thông tin user
        try {
            user.setCreated(LocalDateTime.now());
            userService.registerUser(user);
        } catch (Exception e) {
            System.out.println("sự cố :");
            System.out.println(e.getMessage());

            return ResponseEntity.badRequest().body(Map.of("errors", "Quá trình lưu thông tin gặp sự cố!"));
        }

        System.out.println("User saved: " + user);
        return ResponseEntity.ok(Map.of("message", "Đã gửi thông tin đến người dùng " + user.getFullName() + " với account: " + user.getUsername()));
    }
}
