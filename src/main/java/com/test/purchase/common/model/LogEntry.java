package com.test.purchase.common.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class LogEntry {
    private String requestUri;
    private String method;
    private String argument;
    private String clientIp;
    private Object responseData;
    private String errorMsg;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("requestUri='").append(requestUri).append('\'').append(", ");
        sb.append("clientIp='").append(clientIp).append('\'').append(", ");

        if (method != null) sb.append("method='").append(method).append('\'').append(", ");
        if (argument != null) sb.append("argument='").append(argument).append('\'').append(", ");
        if (responseData != null) sb.append("responseData=").append(responseData).append(", ");
        if (errorMsg != null) sb.append("errorMsg='").append(errorMsg).append('\'');

        if (sb.length() > 1 && sb.charAt(sb.length() - 2) == ',')
            sb.setLength(sb.length() - 2);

        sb.append("}");
        return sb.toString();
    }
}
