package mx.taller.cuentas.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.repository.CuentaRepository;

@SpringBootApplication(scanBasePackages = "mx.taller.cuentas")
@EntityScan(basePackageClasses = Cuenta.class)
@EnableJpaRepositories(basePackageClasses = CuentaRepository.class)
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
