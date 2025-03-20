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
import pjto.SystemMI.model.User;
import pjto.SystemMI.model.UserImage;
import pjto.SystemMI.repository.UserImageRepository;
import pjto.SystemMI.service.EmailService;
import pjto.SystemMI.service.PasswordGeneratorRandom;
import pjto.SystemMI.service.UserService;

import java.io.IOException;
import java.security.Principal;
import java.util.Optional;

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
    public String test(Model model) {
        model.addAttribute("tittle", "");

        model.addAttribute("content", "");
        return "home-layout";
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


    @GetMapping("/edit/user/{id}")
    public String editUser(Model model) {
        model.addAttribute("tittle", "Edit User");

        model.addAttribute("content", "edit-user");
        return "home-layout";
    }


    @PostMapping("/api/edit-infor")
    @ResponseBody
    public ResponseEntity<String> updateUser(@RequestBody User user, @RequestParam(required = true) Long id) {
        Optional<User> existingUserOpt = userService.findByIdop(id);
        System.out.println(user.getRole());
        System.out.println("đây id " + id);
        System.out.println("đây " + user);

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if (user.getFullName() != null) existingUser.setFullName(user.getFullName());
            if (user.getDateOfBirth() != null) existingUser.setDateOfBirth(user.getDateOfBirth());
            existingUser.setPhone(user.getPhone());
            if (user.getRole() != null) existingUser.setRole(user.getRole());
            if (user.getEmail() != null) existingUser.setEmail(user.getEmail());
            existingUser.setAddress(user.getAddress());
            if (user.getGender() != null) existingUser.setGender(user.getGender());
            existingUser.setNote(user.getNote());

            //check exsited

            Long idemail = userService.getIdByEmailExsist(user.getEmail());
            if (idemail != null && idemail != existingUser.getId()) {
                System.out.println("bị trung email roi ");
                return ResponseEntity.badRequest().body("emailexsested");
            }
            Long idphone = userService.getIdByPhone(user.getPhone());
            if (idphone != null && idphone != existingUser.getId()) {
                return ResponseEntity.badRequest().body("phoneexsisted");
            }


            userService.save(existingUser);
            return ResponseEntity.ok("Cập nhật thành công!");
        }
        return ResponseEntity.badRequest().body("Không tìm thấy người dùng!");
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

        model.addAttribute("content" ,"create-user-account");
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
    public ResponseEntity<String> reigister(@RequestBody User user) {
        Optional<User> existingUserOpt = userService.findByEmail(user.getEmail());
        if (!existingUserOpt.isPresent()) {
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
            System.out.println("mat khau la"+user.getPassword());
            System.out.println("username  la"+username);

            System.out.println();
            System.out.println(user);
            try{
                emailService.sendNewUserCreatedEmail(user.getEmail(),user.getFullName(),user.getUsername(),user.getPassword());

            } catch (Exception e) {
                return ResponseEntity.badRequest().body("quá trình gửi mail gặp sự cố ");

            }
            try {
                userService.registerUser(user);

            }catch (Exception e) {
                return ResponseEntity.badRequest().body("quá trình lưu thông tin gặp sự cố ");

            }



            System.out.println("user saved"+user);
            return ResponseEntity.ok("đã gửi thông tin đến người dùng"+user.getFullName()+"với account :"+user.getUsername());
        }
        return ResponseEntity.badRequest().body("Email người dùng đã tồn tại!");
    }


}
