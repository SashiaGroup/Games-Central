package ir.sashia.games.central.shared.api;

/** Successful JSON responses. Return an empty response for HTTP 204. */
public record ApiResponse<T>(T data) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data);
    }
}
