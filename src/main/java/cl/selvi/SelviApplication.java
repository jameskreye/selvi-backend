package cl.selvi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SelviApplication {

	public static void main(String[] args) {
		SpringApplication.run(SelviApplication.class, args);
	}

}
