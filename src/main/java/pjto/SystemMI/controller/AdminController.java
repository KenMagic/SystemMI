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
import pjto.SystemMI.service.UserService;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    UserService userService;

    @GetMapping("/home")
    public String adminPage(Model model) {
        model.addAttribute("message", "Welcome Admin!");
        return "admin";
    }


    @GetMapping("/view-users/table")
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
        Pageable pageable = PageRequest.of(page, 6);
        Page<User> users = userService.findUsers(search, roleEnum, pageable);

        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());


        return "view-user :: user-table";
    }

    @GetMapping("/view-users")
    public String viewUsersPage(Model model) {
        Pageable pageable = PageRequest.of(0, 6);
        Page<User> users = userService.findUsers("%", null, pageable);

        model.addAttribute("users", users.getContent());
        model.addAttribute("currentPage", 0);
        model.addAttribute("totalPages", users.getTotalPages());

        return "view-user";
    }



    @GetMapping("/user/detail/{id}")
    public String viewUserDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("user", userService.findById(id));

        return "user-detail";
    }
   @GetMapping("/user/edit/{id}")
    public String editUser(@PathVariable("id") Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "user-edit";
   }
    @PostMapping("/user/edit-form")
    @ResponseBody
    public ResponseEntity<String> updateUser(@RequestBody User user) {
        System.out.println();


        System.out.println("user đã vào ");
        System.out.println("user: " + user);
        System.out.println();
        Optional<User> existingUserOpt = userService.findByIdop(user.getId());
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            System.out.println("user đã vào ");
            System.out.println("user: " + user);
            // Cập nhật dữ liệu từ request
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



}
