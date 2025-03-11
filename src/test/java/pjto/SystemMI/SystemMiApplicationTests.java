package pjto.SystemMI;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import pjto.SystemMI.service.PasswordGeneratorRandom;

@SpringBootTest
class SystemMiApplicationTests {

private PasswordGeneratorRandom passwordGeneratorRandom;


	@Test
	void contextLoads() {
        System.out.println("mat khau la "+passwordGeneratorRandom.generatePassword());
    }
}