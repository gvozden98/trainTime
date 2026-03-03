package komunikacija;

import java.io.Serializable;

public class Response implements Serializable {

    private ResponseStatus status;
    private Object result;
    private Exception exception;

    public Response() {
    }

    public Response(ResponseStatus status, Object result, Exception exception) {
        this.status = status;
        this.result = result;
        this.exception = exception;
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }

    public Object getResponse() {
        return result;
    }

    public void setResponse(Object result) {
        this.result = result;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

}
