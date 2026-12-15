package me.marzshop.transaction;

public record TransactionResult(Status status, String message) {

    public enum Status {
        SUCCESS,
        PARTIAL,
        FAILED
    }

    public static TransactionResult success(String message) {
        return new TransactionResult(Status.SUCCESS, message);
    }

    public static TransactionResult partial(String message) {
        return new TransactionResult(Status.PARTIAL, message);
    }

    public static TransactionResult fail(String message) {
        return new TransactionResult(Status.FAILED, message);
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS || status == Status.PARTIAL;
    }
}
