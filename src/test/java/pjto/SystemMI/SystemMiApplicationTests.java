package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pjto.SystemMI.repository.InterviewScheduleRepository;
import pjto.SystemMI.service.InterviewScheduleService;
import pjto.SystemMI.service.PasswordGeneratorRandom;

import java.time.LocalDate;

@SpringBootTest
class SystemMiApplicationTests {

private PasswordGeneratorRandom passwordGeneratorRandom;
@Autowired
    InterviewScheduleRepository interviewScheduleRepository;

	@Test
	void contextLoads() {
        InterviewScheduleService i = new InterviewScheduleService(interviewScheduleRepository);
        System.out.println("đây là kết quả :");
        System.out.println( i.filterGetResult(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1)));
;

    }
}