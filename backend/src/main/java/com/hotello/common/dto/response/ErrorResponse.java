package com.hotello.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse implements Serializable {
    private int status;
    private String message;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorCode;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Object details;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String path;
    
    private LocalDateTime timestamp;
}
