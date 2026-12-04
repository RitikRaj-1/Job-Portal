package com.ritik.job.security;

public final class JwtConstants {

  private JwtConstants() {
  }

  public static String secret() {
    String value = System.getenv("JWT_SECRET");
    if (value == null || value.isBlank()) {
      value = System.getProperty("JWT_SECRET");
    }
    if (value == null || value.isBlank()) {
      throw new IllegalStateException("JWT_SECRET is not set. Add it to the .env file in the project root.");
    }
    return value;
  }
}
