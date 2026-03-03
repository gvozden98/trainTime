package komunikacija;

import java.io.Serializable;

public class Response implements Serializable {

    private ResponseStatus status;
    private Object response;
    private String message;

    public Response(String message, Object response, ResponseStatus status) {
        this.message = message;
        this.response = response;
        this.status = status;
    }

    public Response() {
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }

    public Object getResponse() {
        return response;
    }

    public void setResponse(Object response) {
        this.response = response;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
