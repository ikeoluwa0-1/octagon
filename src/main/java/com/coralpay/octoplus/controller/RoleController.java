package com.coralpay.octoplus.controller;


import com.coralpay.octoplus.dto.request.RoleRequest;
import com.coralpay.octoplus.dto.response.RoleResponse;
import com.coralpay.octoplus.service.RoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/role")
@Api(tags = "Role")
public class RoleController {

    private final RoleService roleService;

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiatecreaterole")
    @ApiOperation("Initiate Create Role")
    public ResponseEntity<RoleResponse> initiateCreateRole(@RequestBody RoleRequest request) {
        RoleResponse response = roleService.initiateCreateRole(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiateupdaterole")
    @ApiOperation("Initiate Update Role")
    public ResponseEntity<RoleResponse> initiateUpdateRole(@RequestBody RoleRequest request) {
        RoleResponse response = roleService.initiateUpdateRole(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'CORALPAY_USER', 'API_USER')")
    @GetMapping("/{id}")
    @ApiOperation("Get Role by ID")
    public ResponseEntity<RoleResponse> getRole(@PathVariable Long id) {
        RoleResponse roleResponse = roleService.getRole(id);
        return new ResponseEntity<>(roleResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'CORALPAY_USER', 'API_USER')")
    @GetMapping("/list")
    @ApiOperation("List All Roles")
    public ResponseEntity<RoleResponse> listRoles() {
        RoleResponse roleResponse = roleService.getAllRoles();
        return new ResponseEntity<>(roleResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN')")
    @DeleteMapping("/delete/{id}")
    @ApiOperation("Delete Role")
    public ResponseEntity<RoleResponse> deleteRole(@PathVariable Long id) {
        RoleResponse response = roleService.deleteRole(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
