package com.coralpay.octoplus.dto.response;

import com.coralpay.octoplus.model.Permission;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PermissionResponse {
    private Long id;
    private String name;
    private String responseCode;
    private String responseMessage;
    private List<PermissionResponse> permissions;

    public static PermissionResponse fromEntity(Permission permission, String responseCode, String responseMessage) {
        PermissionResponse response = new PermissionResponse();
        response.setId(permission.getId());
        response.setName(permission.getName());
        response.setResponseCode(responseCode);
        response.setResponseMessage(responseMessage);
        return response;
    }

    public static PermissionResponse fromCodeAndDescription(String code, String description) {
        PermissionResponse response = new PermissionResponse();
        response.setResponseCode(code);
        response.setResponseMessage(description);
        return response;
    }

}
