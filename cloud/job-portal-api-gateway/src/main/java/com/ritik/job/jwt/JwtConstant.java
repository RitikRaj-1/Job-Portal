package com.ritik.job.jwt;

public class JwtConstant {

  public static final String TOKEN_PREFIX = "Bearer ";

  public static final String JWT_HEADER = "Authorization";

  private JwtConstant() {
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
