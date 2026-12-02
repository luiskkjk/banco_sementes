package hiragi.innovatracker;


import hiragi.innovatracker.config.DatabaseBootstrapListener;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;


@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class BSApp {


	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(BSApp.class);
		// cria o banco e o schema, se faltarem, antes de a conexão ser aberta
		app.addListeners(new DatabaseBootstrapListener());
		app.run(args);
	}
}
