package formHandling;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * The one place the database connection is configured.
 *
 * Credentials do not belong in the source tree, so they are read from a
 * properties file kept outside the web application: by default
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

	private static final String CONFIG_PATH_PROPERTY = "multitaskr.dbConfig";

	private static final String URL;
	private static final String USER;
	private static final String PASSWORD;

	static {
		Properties config = loadConfig();
		URL = require(config, "db.url");
		USER = require(config, "db.user");
		PASSWORD = require(config, "db.password");
	}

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

	private static Properties loadConfig() {
		String configured = System.getProperty(CONFIG_PATH_PROPERTY);
		Path path = Paths.get(configured != null
				? configured
				: System.getProperty("user.home") + "/.multitaskr/db.properties");

		if (!Files.isReadable(path)) {
			throw new IllegalStateException("Database config not found at " + path
					+ ". Copy db.properties.example there (or point -D" + CONFIG_PATH_PROPERTY
					+ " at another location) and fill in real credentials.");
		}

		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(path)) {
			props.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read database config at " + path, e);
		}
		return props;
	}

	private static String require(Properties props, String key) {
		String value = props.getProperty(key);
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalStateException("Database config is missing '" + key + "'");
		}
		return value.trim();
	}
}
