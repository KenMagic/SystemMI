package pjto.SystemMI.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.EmailService;
import pjto.SystemMI.service.PasswordGeneratorRandom;
import pjto.SystemMI.service.UserService;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private EmailService emailService;
    private final UserService userService;
    private final PasswordGeneratorRandom passwordGeneratorRandom;

    public AdminController(EmailService emailService, UserService userService,
                           PasswordGeneratorRandom passwordGeneratorRandom) {
        this.emailService = emailService;
        this.userService = userService;
        this.passwordGeneratorRandom = passwordGeneratorRandom;
    }

    @GetMapping("/home")
    public String adminPage(Model model) {
        model.addAttribute("message", "Welcome Admin!");
        return "admin";
    }


    @GetMapping("/view/list-users/search")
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

    @GetMapping("/view/list-users")
    public String viewUsersPage(Model model) {
        Pageable pageable = PageRequest.of(0, 8);
        Page<User> users = userService.findUsers("%", null, pageable);
        System.out.println(users.getTotalPages());
        System.out.println("quay lại tran này rồi cu ");
        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("content", "user-view-list");

        return "home-layout";
    }


    @GetMapping("/view/user-detail/{id}")
    public String viewUserDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("user", userService.findById(id));

        return "user-detail";
    }

    @GetMapping("edit/user/{id}")
    public String editUser(@PathVariable("id") Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "user-edit";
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


    @GetMapping("create/user-account")
    public String createUserAccount(Model model) {

        return "create-user-account";
    }

//    @PostMapping("/user/save-account")
//    @ResponseBody
//    public ResponseEntity<String> reigister(@RequestBody User user) {
//        Optional<User> existingUserOpt = userService.findByEmail(user.getEmail());
//        if (!existingUserOpt.isPresent()) {
//            int num = 1;
//            PasswordGeneratorRandom passwordGeneratorRandom = new PasswordGeneratorRandom();
//            String baseUsername = passwordGeneratorRandom.generateUsername(user.getFullName());
//            String username = baseUsername;
//
//            while (userService.findByUsername(username).isPresent()) {
//                username = baseUsername + num;
//                num++;
//            }
//            user.setUsername(username);
//
//
//
//            user.setPassword(PasswordGeneratorRandom.generatePassword());
//            System.out.println("mat khau la"+user.getPassword());
//            System.out.println("username  la"+username);
//
//            System.out.println();
//            System.out.println(user);
//            try{
//                emailService.sendNewUserCreatedEmail(user.getEmail(),user.getUsername(),user.getPassword());
//                userService.registerUser(user);
//
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//
//
//            System.out.println("user saved"+user);
//            return ResponseEntity.ok("Cập nhật thành công!");
//        }
//        return ResponseEntity.badRequest().body("Email người dùng đã tồn tại!");
//    }
//

}
