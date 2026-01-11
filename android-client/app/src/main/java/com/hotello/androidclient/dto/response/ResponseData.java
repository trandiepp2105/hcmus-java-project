package com.hotello.androidclient.dto.response;

/**
 * Response wrapper for backend ResponseData format
 * 
 * @param <T> Type of data payload
 */
public class ResponseData<T> {
    private int status;
    private String message;
    private T data;

    // Constructors
    public ResponseData() {
    }

    // Getters
    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    // Setters
    public void setStatus(int status) {
        this.status = status;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(T data) {
        this.data = data;
    }
}
