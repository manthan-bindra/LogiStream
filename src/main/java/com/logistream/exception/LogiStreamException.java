package com.logistream.exception;
public class LogiStreamException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public LogiStreamException(String message) { super(message); }
    public LogiStreamException(String message, Throwable cause) { super(message, cause); }
}
