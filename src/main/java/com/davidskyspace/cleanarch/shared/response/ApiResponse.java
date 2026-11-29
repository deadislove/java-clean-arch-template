package com.davidskyspace.cleanarch.shared.response;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.davidskyspace.cleanarch.domain.core.Result;

import lombok.Builder;
import lombok.Getter;

/**
 * Uniform HTTP envelope that unwraps a domain/application Result into a
 * ResponseEntity, so controllers never branch on success/failure manually.
 */
@Getter
@Builder
public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final List<String> errors;

    public static <T> ResponseEntity<ApiResponse<T>> from(Result<T> result) {
        return from(result, HttpStatus.BAD_REQUEST);
    }

    public static <T> ResponseEntity<ApiResponse<T>> from(Result<T> result, HttpStatus failureStatus) {
        if (result.isSuccess()) {
            ApiResponse<T> body = ApiResponse.<T>builder()
                    .success(true)
                    .data(result.getValue())
                    .build();
            return ResponseEntity.ok(body);
        }

        ApiResponse<T> body = ApiResponse.<T>builder()
                .success(false)
                .errors(result.getErrors())
                .build();
        return ResponseEntity.status(failureStatus).body(body);
    }
}
