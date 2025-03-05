package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.SkillServiceIplm;
import pjto.SystemMI.service.UserServiceIplm;

import static pjto.SystemMI.model.Role.RECRUITER;

@SpringBootTest
class SystemMiApplicationTests {

    @Autowired
    private SkillServiceIplm skillServiceIplm;
 @Autowired
 private UserServiceIplm userServiceIplm;
 User u = new User("hoanUser"," NGUYEN HAI HOAN ",RECRUITER,"hoan123" );
	@Test
	void contextLoads() {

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


