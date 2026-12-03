

package cs360.inventoryapp.common;

public class DatabaseResult<T> {
    private final T data;
    private final String errorMessage;

    private DatabaseResult(T data, String errorMessage) {
        this.data = data;
        this.errorMessage = errorMessage;
    }

    public static <T> DatabaseResult<T> querySuccess(T data) {
        return new DatabaseResult<>(data, null);
    }

    public static <T> DatabaseResult<T> queryFailure(String errorMessage) {
        return new DatabaseResult<>(null, errorMessage);
    }

    public T getData() {
        return data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccess() {
        return errorMessage == null;
    }
}
