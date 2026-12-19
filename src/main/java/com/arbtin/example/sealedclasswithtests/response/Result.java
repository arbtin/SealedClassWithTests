package com.arbtin.example.sealedclasswithtests.response;

public sealed interface Result<T> permits Result.Success, Result.Failure {

    record Success<T>(T data) implements Result<T> {}

    record Failure<T>(Error error) implements Result<T> {}

    static <T> Result<T> ok(T data) {
        return new Success<>(data);
    }

    static <T> Result<T> fail(Error error) {
        return new Failure<>(error);
    }
}
