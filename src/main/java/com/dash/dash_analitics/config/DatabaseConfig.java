package com.dash.dash_analitics.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Configuração do banco de dados
 */
@Configuration
public class DatabaseConfig {
    
    @Value("${spring.datasource.url}")
    private String dataSourceUrl;
    
    @Value("${spring.datasource.username}")
    private String username;
    
    /**
     * Bean para testar a conexão com o banco de dados
     */
    @Bean
    @Profile("!test")
    public DatabaseConnectionTester databaseConnectionTester(DataSource dataSource) {
        return new DatabaseConnectionTester(dataSource);
    }
    
    /**
     * Classe interna para testar a conexão
     */
    public static class DatabaseConnectionTester {
        private final DataSource dataSource;
        
        public DatabaseConnectionTester(DataSource dataSource) {
            this.dataSource = dataSource;
            testConnection();
        }
        
        private void testConnection() {
            try (Connection connection = dataSource.getConnection()) {
                System.out.println("✅ Conexão com o banco de dados estabelecida com sucesso!");
                System.out.println("📊 URL: " + connection.getMetaData().getURL());
                System.out.println("👤 Usuário: " + connection.getMetaData().getUserName());
                System.out.println("🗄️  Driver: " + connection.getMetaData().getDriverName());
                System.out.println("🔢 Versão: " + connection.getMetaData().getDatabaseProductVersion());
            } catch (SQLException e) {
                System.err.println("❌ Erro ao conectar com o banco de dados: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

