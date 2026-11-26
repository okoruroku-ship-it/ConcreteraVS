package Sql;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

public class Conexion {

    private DataSource dataSource;

    // Credenciales: se leen de db.properties (en el classpath, NO se sube a git)
    // o de las variables de entorno DB_URL, DB_USER, DB_PASSWORD (tienen prioridad).
    // Ver src/java/db.properties.example
    private static final Properties DB_PROPS = cargarPropiedades();
    private static final String JDBC_URL = valor("DB_URL", "db.url");
    private static final String JDBC_USER = valor("DB_USER", "db.user");
    private static final String JDBC_PASSWORD = valor("DB_PASSWORD", "db.password");

    public Conexion() {
        // Inicializacion basica
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = Conexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            } else {
                System.err.println("Aviso: no se encontro db.properties en el classpath; se usaran variables de entorno.");
            }
        } catch (IOException ex) {
            System.err.println("Error al leer db.properties: " + ex.getMessage());
        }
        return props;
    }

    private static String valor(String envVar, String propKey) {
        String env = System.getenv(envVar);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String prop = DB_PROPS.getProperty(propKey);
        return prop == null ? "" : prop.trim();
    }

    public DataSource getDataSource() {
        if (dataSource == null) {
            DriverManagerDataSource ds = new DriverManagerDataSource();
            ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
            ds.setUrl(JDBC_URL);
            ds.setUsername(JDBC_USER);
            ds.setPassword(JDBC_PASSWORD);
            this.dataSource = ds;
        }
        return dataSource;
    }

    public void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ex) {
                System.err.println("Error al cerrar Connection: " + ex.getMessage());
            }
        }
    }

    public void close(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException ex) {
                System.err.println("Error al cerrar Statement: " + ex.getMessage());
            }
        }
    }

    public void close(PreparedStatement pstmt) {
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException ex) {
                System.err.println("Error al cerrar PreparedStatement: " + ex.getMessage());
            }
        }
    }

    public void close(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ex) {
                System.err.println("Error al cerrar ResultSet: " + ex.getMessage());
            }
        }
    }

    public void closeAll(Connection conn, Statement stmt, ResultSet rs) {
        close(rs);
        close(stmt);
        close(conn);
    }

    public void closeAll(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        close(rs);
        close(pstmt);
        close(conn);
    }

    public boolean testConnection() {
        Connection conn = null;
        try {
            conn = getDataSource().getConnection();
            return conn.isValid(2);
        } catch (SQLException e) {
            System.err.println("Error al probar conexion: " + e.getMessage());
            return false;
        } finally {
            close(conn);
        }
    }
}

