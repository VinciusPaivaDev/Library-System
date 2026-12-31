package br.com.librarysystem.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;


public class Database {

    private static final Properties PROPS = loadProperties();
    private static final String URL = PROPS.getProperty("dburl");

    private Database() { }

    /** Devolve SEMPRE uma conexão nova. Quem chama é responsável por fechar. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, PROPS);
    }

    private static Properties loadProperties() {
        try (InputStream fs = new FileInputStream("src/database.properties")) {
            Properties props = new Properties();
            props.load(fs);
            return props;
        } catch (IOException ex) {
            throw new RuntimeException("Erro ao ler database.properties", ex);
        }
    }

}
