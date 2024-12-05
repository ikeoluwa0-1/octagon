package com.coralpay.octoplus.dto.response;

import com.coralpay.octoplus.model.Permission;
import com.coralpay.octoplus.model.Role;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RoleResponse {
    private Long id;
    private String name;
    private Set<String> permissions;
    private String responseCode;
    private String responseMessage;
    private List<RoleResponse> roles;

    public static RoleResponse fromRole(Role role, String responseCode, String responseMessage) {
        RoleResponse response = new RoleResponse();
        response.setId(role.getId());
        response.setName(role.getName());
        response.setPermissions(
                role.getPermissions() != null ?
                        role.getPermissions().stream().map(Permission::getName).collect(Collectors.toSet()) :
                        null
        );
        response.setResponseCode(responseCode);
        response.setResponseMessage(responseMessage);
        return response;
    }

    public static RoleResponse fromCodeAndDescription(String responseCode, String responseMessage) {
        RoleResponse response = new RoleResponse();
        response.setResponseCode(responseCode);
        response.setResponseMessage(responseMessage);
        return response;
    }
}
