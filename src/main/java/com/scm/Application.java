package com.scm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(Application.class);
		application.setDefaultProperties(loadDotEnv());
		application.run(args);
	}

	private static Map<String, Object> loadDotEnv() {
		Path envFile = Path.of(".env");
		Map<String, Object> properties = new LinkedHashMap<>();

		if (!Files.exists(envFile)) {
			return properties;
		}

		try {
			List<String> lines = Files.readAllLines(envFile);
			for (String rawLine : lines) {
				String line = rawLine.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}

				int separatorIndex = line.indexOf('=');
				if (separatorIndex <= 0) {
					continue;
				}

				String key = line.substring(0, separatorIndex).trim();
				String value = line.substring(separatorIndex + 1).trim();

				if ((value.startsWith("\"") && value.endsWith("\""))
						|| (value.startsWith("'") && value.endsWith("'"))) {
					value = value.substring(1, value.length() - 1);
				}

				// Respect real environment variables and JVM system properties when present.
				if (System.getenv(key) == null && System.getProperty(key) == null) {
					properties.put(key, value);
				}
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Failed to read .env file", ex);
		}

		return properties;
	}

}
