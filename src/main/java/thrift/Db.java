package thrift;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * MEMBER A. The only class that talks to MySQL.
 * Every page calls query() to read and update() to change data.
 */
public class Db {

    /** Column names and rows returned by a SELECT. */
    public record QueryResult(List<String> columns, List<Object[]> rows) { }

    /** A few statements that must succeed or fail together. */
    public interface Work {
        void run(Connection con) throws SQLException;
    }

    private static Properties config;

    private static Properties config() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream("config.properties")) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("config.properties not found. Copy config.properties.example "
                        + "to config.properties and run the program from the project folder.");
            }
            config = p;
        }
        return config;
    }

    public static Connection getConnection() throws SQLException {
        Properties c = config();
        return DriverManager.getConnection(
                c.getProperty("db.url"), c.getProperty("db.user"), c.getProperty("db.password"));
    }

    /** Run a SELECT. Put ? in the SQL and pass the values after it. */
    public static QueryResult query(String sql, Object... params) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                List<String> columns = new ArrayList<>();
                for (int i = 1; i <= n; i++) {
                    columns.add(md.getColumnLabel(i));
                }
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) {
                    Object[] row = new Object[n];
                    for (int i = 1; i <= n; i++) {
                        row[i - 1] = rs.getObject(i);
                    }
                    rows.add(row);
                }
                return new QueryResult(columns, rows);
            }
        }
    }

    /** Run an INSERT, UPDATE or DELETE. It is saved immediately. Returns rows changed. */
    public static int update(String sql, Object... params) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /**
     * Run several statements as ONE transaction: all are saved, or (if any fails) none are.
     * Inside, use exec(con, sql, params) for each statement.
     */
    public static void transaction(Work work) throws SQLException {
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            try {
                work.run(con);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** One INSERT/UPDATE/DELETE inside a transaction(). */
    public static int exec(Connection con, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
