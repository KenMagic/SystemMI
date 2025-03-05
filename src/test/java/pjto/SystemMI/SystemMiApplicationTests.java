package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pjto.SystemMI.model.InterviewSchedule;
import pjto.SystemMI.repository.InterviewScheduleRepository;

import java.time.LocalDateTime;

@SpringBootTest
class SystemMiApplicationTests {
@Autowired
	InterviewScheduleRepository interviewScheduleRepository;
InterviewSchedule it = new InterviewSchedule("2","Dm c","Dm c", LocalDateTime.now(),"Dm c","Dm c","Dm c");
	@Test
	void contextLoads() {

interviewScheduleRepository.save(it);

//				BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//				String rawPassword = "123456";
//				String encodedPassword = encoder.encode(rawPassword);
//				System.out.println("Mật khẩu đã mã hóa: " + encodedPassword);
			}
		}


