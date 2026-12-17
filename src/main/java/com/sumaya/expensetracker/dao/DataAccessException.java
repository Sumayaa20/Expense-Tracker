package com.sumaya.expensetracker.dao;

/** Wraps database errors so the UI doesn't need to know about SQLException. */
public class DataAccessException extends Exception {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
