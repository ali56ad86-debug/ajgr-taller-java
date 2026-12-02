package mx.taller.cuentas.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "mx.taller.cuentas")
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
