package com.davidskyspace.cleanarch.domain.core;

import java.util.List;

/**
 * Error-as-value wrapper used across the domain/application layers so that
 * business failures never rely on unchecked exceptions for control flow.
 */
public final class Result<T> {

    private final boolean success;
    private final List<String> errors;
    private final T value;

    private Result(boolean success, List<String> errors, T value) {
        if (success && errors != null && !errors.isEmpty()) {
            throw new IllegalStateException("Successful result can't have error");
        }
        if (!success && (errors == null || errors.isEmpty())) {
            throw new IllegalStateException("Failed result must have error");
        }
        this.success = success;
        this.errors = errors;
        this.value = value;
    }

    public static <U> Result<U> ok(U value) {
        return new Result<>(true, null, value);
    }

    public static <U> Result<U> fail(String error) {
        return new Result<>(false, List.of(error), null);
    }

    public static <U> Result<U> fail(List<String> errors) {
        return new Result<>(false, errors, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    public List<String> getErrors() {
        return errors;
    }

    public T getValue() {
        if (isFailure()) {
            throw new IllegalStateException("Can't get value of a failed result. Error: " + String.join(", ", errors));
        }
        return value;
    }
}
