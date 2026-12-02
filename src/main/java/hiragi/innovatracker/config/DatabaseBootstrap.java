package hiragi.innovatracker.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cria o banco de dados e o schema do PostgreSQL quando ainda não existem.
 *
 * O Spring só consegue conectar a um banco que já existe, por isso isto precisa rodar ANTES de
 * o DataSource ser criado. Quem chama é o {@link DatabaseBootstrapListener}. Não usa Spring:
 * é JDBC puro.
 */
public final class DatabaseBootstrap {

    /** Letras, números e _ : o suficiente para nomes de banco/schema e seguro para montar SQL. */
    private static final Pattern IDENTIFICADOR = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern URL_POSTGRES =
            Pattern.compile("^jdbc:postgresql://([^/:?]+)(?::(\\d+))?/([^?]+)(?:\\?(.*))?$");
    private static final String SQLSTATE_BANCO_JA_EXISTE = "42P04";

    public record Alvo(String host, int porta, String banco, String schema) {

        String urlDe(String nomeBanco) {
            return "jdbc:postgresql://" + host + ":" + porta + "/" + nomeBanco;
        }
    }

    private DatabaseBootstrap() {
    }

    /** Extrai host, porta, banco e schema (currentSchema) de uma URL JDBC do PostgreSQL. */
    public static Optional<Alvo> interpretar(String url) {
        if (url == null) {
            return Optional.empty();
        }
        Matcher m = URL_POSTGRES.matcher(url.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        int porta = m.group(2) != null ? Integer.parseInt(m.group(2)) : 5432;
        String schema = "public";
        if (m.group(4) != null) {
            for (String par : m.group(4).split("&")) {
                if (par.startsWith("currentSchema=")) {
                    schema = par.substring("currentSchema=".length());
                }
            }
        }
        return Optional.of(new Alvo(m.group(1), porta, m.group(3), schema));
    }

    /**
     * Garante a existência do banco e do schema.
     *
     * @return mensagens do que foi criado (lista vazia se já existia tudo)
     * @throws SQLException se não conseguir conectar ou se o usuário não tiver permissão
     */
    public static List<String> garantir(String url, String usuario, String senha) throws SQLException {
        Alvo alvo = interpretar(url).orElseThrow(() ->
                new IllegalArgumentException("URL não reconhecida (esperado jdbc:postgresql://host:porta/banco): " + url));

        if (!IDENTIFICADOR.matcher(alvo.banco()).matches() || !IDENTIFICADOR.matcher(alvo.schema()).matches()) {
            throw new IllegalArgumentException(
                    "Nome de banco ou schema inválido (use letras, números e _): " + alvo.banco() + " / " + alvo.schema());
        }

        List<String> criados = new ArrayList<>();

        // 1) O banco "postgres" sempre existe: é por ele que se cria o banco da aplicação.
        try (Connection admin = DriverManager.getConnection(alvo.urlDe("postgres"), usuario, senha)) {
            if (!bancoExiste(admin, alvo.banco())) {
                try (Statement st = admin.createStatement()) {
                    st.execute("CREATE DATABASE \"" + alvo.banco() + "\"");
                    criados.add("banco '" + alvo.banco() + "'");
                } catch (SQLException e) {
                    // duas instâncias subindo ao mesmo tempo: a outra criou primeiro
                    if (!SQLSTATE_BANCO_JA_EXISTE.equals(e.getSQLState())) {
                        throw e;
                    }
                }
            }
        }

        // 2) O schema é criado dentro do banco da aplicação.
        try (Connection conexao = DriverManager.getConnection(alvo.urlDe(alvo.banco()), usuario, senha);
             Statement st = conexao.createStatement()) {
            if (!schemaExiste(conexao, alvo.schema())) {
                st.execute("CREATE SCHEMA IF NOT EXISTS \"" + alvo.schema() + "\"");
                criados.add("schema '" + alvo.schema() + "'");
            }
        }

        return criados;
    }

    private static boolean bancoExiste(Connection c, String nome) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pg_database WHERE datname = ?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean schemaExiste(Connection c, String nome) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM information_schema.schemata WHERE schema_name = ?")) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
