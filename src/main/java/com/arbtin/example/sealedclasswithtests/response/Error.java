package com.arbtin.example.sealedclasswithtests.response;

public sealed interface Error
        permits Error.NotFound, Error.Validation, Error.Repository, Error.Unexpected {

    String message();

    record NotFound(String message) implements Error {}

    record Validation(String message) implements Error {}

    record Repository(String message, Throwable cause) implements Error {
        public Repository(String message) {
            this(message, null);
        }
    }

    record Unexpected(String message, Throwable cause) implements Error {
        public Unexpected(String message) {
            this(message, null);
        }
    }
}
