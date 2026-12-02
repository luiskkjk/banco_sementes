package hiragi.innovatracker.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

import java.sql.SQLException;
import java.util.List;

/**
 * Dispara a criação do banco/schema assim que o application.yaml foi lido e antes de o Spring
 * abrir a conexão. Lê as mesmas propriedades do DataSource, então basta configurar em um lugar só.
 *
 * Para desligar (ex.: produção, onde o banco é criado pela infraestrutura):
 * {@code app.database.auto-create=false} ou variável de ambiente DB_AUTO_CREATE=false.
 */
@Slf4j
public class DatabaseBootstrapListener implements ApplicationListener<ApplicationEnvironmentPreparedEvent>, Ordered {

    @Override
    public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        ConfigurableEnvironment env = event.getEnvironment();

        if (!env.getProperty("app.database.auto-create", Boolean.class, true)) {
            log.info("Criação automática do banco desativada (app.database.auto-create=false).");
            return;
        }

        String url = env.getProperty("spring.datasource.url");
        String usuario = env.getProperty("spring.datasource.username");
        String senha = env.getProperty("spring.datasource.password");

        try {
            List<String> criados = DatabaseBootstrap.garantir(url, usuario, senha);
            if (criados.isEmpty()) {
                log.info("Banco e schema já existem.");
            } else {
                log.info("Criado automaticamente: {}", String.join(" e ", criados));
            }
        } catch (SQLException | IllegalArgumentException e) {
            // Não derruba a aplicação aqui: se o problema for real, o erro de conexão do Spring
            // vem logo em seguida, e esta mensagem diz o que verificar.
            log.warn("Não foi possível criar o banco/schema automaticamente: {}. "
                    + "Confira usuário, senha e se o PostgreSQL está rodando "
                    + "(o usuário precisa da permissão CREATEDB).", e.getMessage());
        }
    }

    /** Roda depois do carregamento do application.yaml (que é feito com precedência alta). */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
