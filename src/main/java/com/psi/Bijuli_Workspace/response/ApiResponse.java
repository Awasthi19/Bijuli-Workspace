package com.psi.Bijuli_Workspace.response;

public class ApiResponse<T> {
    private int code;
    private String status;
    private T data;
    private String message;

    public ApiResponse(int code, String status, T data, String message) {
        this.code = code;
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getStatus() { return status; }
    public T getData() { return data; }
    public String getMessage() { return message; }
}