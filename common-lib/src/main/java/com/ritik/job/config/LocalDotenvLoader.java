package com.ritik.job.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads a gitignored {@code .env} file from the working directory or a parent
 * directory so local runs keep using the same secrets without committing them.
 * Existing environment variables and system properties are left unchanged.
 */
public class LocalDotenvLoader implements EnvironmentPostProcessor, Ordered {

  @Override
  public void postProcessEnvironment(org.springframework.core.env.ConfigurableEnvironment environment,
                                     SpringApplication application) {
    Path dir = Path.of("").toAbsolutePath();
    for (int i = 0; i < 8 && dir != null; i++) {
      Path envFile = dir.resolve(".env");
      if (Files.isRegularFile(envFile)) {
        load(envFile);
        return;
      }
      dir = dir.getParent();
    }
  }

  private void load(Path envFile) {
    try {
      for (String rawLine : Files.readAllLines(envFile)) {
        String line = rawLine.trim();
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        int separator = line.indexOf('=');
        if (separator <= 0) {
          continue;
        }
        String key = line.substring(0, separator).trim();
        if (key.startsWith("\uFEFF")) {
          key = key.substring(1);
        }
        String value = stripQuotes(line.substring(separator + 1).trim());
        if (key.isEmpty() || value.isEmpty()) {
          continue;
        }
        if (System.getenv(key) == null && System.getProperty(key) == null) {
          System.setProperty(key, value);
        }
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Could not read " + envFile, exception);
    }
  }

  private String stripQuotes(String value) {
    if (value.length() >= 2
      && ((value.startsWith("\"") && value.endsWith("\""))
      || (value.startsWith("'") && value.endsWith("'")))) {
      return value.substring(1, value.length() - 1);
    }
    return value;
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE;
  }
}
