package formHandling;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads the properties file kept outside the web application (by default
 * ~/.multitaskr/db.properties, or wherever -Dmultitaskr.dbConfig points).
 *
 * Originally this held only the database credentials, hence the file and
 * system property names; it now also carries the admin password hash, since
 * that is exactly the same kind of value (a secret that must never be
 * committed to source) and duplicating the load-a-file-outside-the-webroot
 * logic in a second class would just be two places to keep in sync. See
 * db.properties.example for the format.
 */
final class Config {

	private static final String CONFIG_PATH_PROPERTY = "multitaskr.dbConfig";

	private static final Properties PROPERTIES = load();

	private Config() {
	}

	static String require(String key) {
		String value = PROPERTIES.getProperty(key);
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalStateException("Config is missing '" + key + "'");
		}
		return value.trim();
	}

	private static Properties load() {
		String configured = System.getProperty(CONFIG_PATH_PROPERTY);
		Path path = Paths.get(configured != null
				? configured
				: System.getProperty("user.home") + "/.multitaskr/db.properties");

		if (!Files.isReadable(path)) {
			throw new IllegalStateException("Config not found at " + path
					+ ". Copy db.properties.example there (or point -D" + CONFIG_PATH_PROPERTY
					+ " at another location) and fill in real values.");
		}

		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(path)) {
			props.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read config at " + path, e);
		}
		return props;
	}
}
