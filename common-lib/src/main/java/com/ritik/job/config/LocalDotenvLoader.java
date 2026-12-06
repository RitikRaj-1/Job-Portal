package com.ritik.job.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.core.Ordered;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads a gitignored {@code .env} file from the working directory or a parent
 * directory so local runs keep using the same secrets without committing them.
 * A non-blank environment variable or system property is left unchanged.
 */
public class LocalDotenvLoader implements EnvironmentPostProcessor, Ordered {

  public static void load() {
    Path dir = Path.of("").toAbsolutePath();
    for (int i = 0; i < 8 && dir != null; i++) {
      Path envFile = dir.resolve(".env");
      if (Files.isRegularFile(envFile)) {
        apply(envFile);
        return;
      }
      dir = dir.getParent();
    }
  }

  @Override
  public void postProcessEnvironment(org.springframework.core.env.ConfigurableEnvironment environment,
                                     SpringApplication application) {
    load();
  }

  private static void apply(Path envFile) {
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
        if (isUnset(key)) {
          System.setProperty(key, value);
        }
      }
    } catch (IOException exception) {
      throw new IllegalStateException("Could not read " + envFile, exception);
    }
  }

  private static boolean isUnset(String key) {
    String env = System.getenv(key);
    if (env != null && !env.isBlank()) {
      return false;
    }
    String property = System.getProperty(key);
    return property == null || property.isBlank();
  }

  private static String stripQuotes(String value) {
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
