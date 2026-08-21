package formHandling;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * The one place the database connection is configured.
 *
 * Credentials do not belong in the source tree, so they are read via Config
 * from a properties file kept outside the web application: by default
 * ~/.multitaskr/db.properties, or wherever -Dmultitaskr.dbConfig points.
 * See db.properties.example for the format. A missing or incomplete file
 * fails at class load time rather than falling back to a built in default.
 *
 * Least privilege: the configured account can only SELECT/INSERT/UPDATE/
 * DELETE on login_info.users and login_info.comments, nothing else on the
 * server. Granted per table rather than with ON login_info.*, because
 * writing a database level grant crashes this MariaDB (mysql.db is damaged).
 */
public final class Database {

	private static final String URL = Config.require("db.url");
	private static final String USER = Config.require("db.user");
	private static final String PASSWORD = Config.require("db.password");

	private Database() {
	}

	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new SQLException("MySQL JDBC driver missing from WEB-INF/lib", e);
		}
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
}
