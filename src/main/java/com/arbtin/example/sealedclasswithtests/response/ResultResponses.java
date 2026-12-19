package com.arbtin.example.sealedclasswithtests.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public final class ResultResponses {

    private ResultResponses() {}

    public static <T> ResponseEntity<?> toResponse(Result<T> result) {
        return switch (result) {
            case Result.Success(var data) -> ResponseEntity.ok(data);
            case Result.Failure(var error) -> fromError(error);
        };
    }

    public static ResponseEntity<ApiError> fromError(Error error) {
        return switch (error) {
            case Error.NotFound e ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiError(e.message()));

            case Error.Validation e ->
                    ResponseEntity.badRequest()
                            .body(new ApiError(e.message()));

            case Error.Repository e ->
                    ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new ApiError("Internal error"));

            case Error.Unexpected e ->
                    ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new ApiError("Internal error"));
        };
    }
}
