package com.ritik.job.client.support;

public class DownstreamServiceException extends RuntimeException {

  private final int status;

  public DownstreamServiceException(int status, String message) {
    super(message);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }

  public boolean indicatesNotFound() {
    if (status == 404) {
      return true;
    }
    String text = getMessage() == null ? "" : getMessage().toLowerCase();
    return text.contains("not found");
  }
}
