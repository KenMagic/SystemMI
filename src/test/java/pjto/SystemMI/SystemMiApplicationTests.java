package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.SkillServiceIplm;
import pjto.SystemMI.service.UserServiceIplm;

import java.time.LocalDate;

import static pjto.SystemMI.model.Role.INTERVIEWER;
import static pjto.SystemMI.model.Role.RECRUITER;

@SpringBootTest
class SystemMiApplicationTests {

    @Autowired
    private SkillServiceIplm skillServiceIplm;
 @Autowired
 private UserServiceIplm userServiceIplm;

 User u = new User("aqnq"," pham nguyen quoc anh  ",RECRUITER,"123" );

	@Test
	void contextLoads() {
u.setDateOfBirth(LocalDate.now());
u.setEmail("manhtt123@gmail.com");
       userServiceIplm.registerUser(u);
		System.out.println(" insert succesfully"+u);

//				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//				String rawPassword = "123456";
//				String encodedPassword = encoder.encode(rawPassword);
//				System.out.println("Mật khẩu đã mã hóa: " + encodedPassword);
//		String encodedPassword1 = encoder.encode(rawPassword);
//		System.out.println("Mật khẩu đã mã hóa 2: " + encodedPassword1);
//			}}
	}}


