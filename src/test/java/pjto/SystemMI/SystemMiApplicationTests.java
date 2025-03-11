package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pjto.SystemMI.model.User;
import pjto.SystemMI.service.SkillServiceIplm;
import pjto.SystemMI.service.UserServiceIplm;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDate;
import pjto.SystemMI.service.PasswordGeneratorRandom;
import static pjto.SystemMI.model.Role.INTERVIEWER;
import static pjto.SystemMI.model.Role.RECRUITER;

@SpringBootTest
class SystemMiApplicationTests {

    @Autowired
    private SkillServiceIplm skillServiceIplm;
 @Autowired
 private UserServiceIplm userServiceIplm;


private PasswordGeneratorRandom passwordGeneratorRandom;


	@Test
	void contextLoads() {
        System.out.println("mat khau la "+passwordGeneratorRandom.generatePassword());


    }}

//				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//				String rawPassword = "123456";
//				String encodedPassword = encoder.encode(rawPassword);
//				System.out.println("Mật khẩu đã mã hóa: " + encodedPassword);
//		String encodedPassword1 = encoder.encode(rawPassword);
//		System.out.println("Mật khẩu đã mã hóa 2: " + encodedPassword1);
//			}}



