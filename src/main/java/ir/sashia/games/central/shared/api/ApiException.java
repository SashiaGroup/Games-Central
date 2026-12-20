package ir.sashia.games.central.shared.api;

import org.springframework.http.HttpStatus;

/** Expected failures raised at the HTTP boundary. Never include request data in codes. */
public final class ApiException extends RuntimeException {

    public enum Reason {
        NOT_FOUND(HttpStatus.NOT_FOUND),
        CONFLICT(HttpStatus.CONFLICT),
        INVALID_REQUEST(HttpStatus.BAD_REQUEST);

        private final HttpStatus status;

        Reason(HttpStatus status) {
            this.status = status;
        }
    }

    private final Reason reason;

    public ApiException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public HttpStatus status() {
        return reason.status;
    }
}
