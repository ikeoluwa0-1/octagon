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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/role")
@Api(tags = "Role")
public class RoleController {

    private final RoleService roleService;


    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PostMapping("/create")
    @ApiOperation("Create Role")
    public ResponseEntity<RoleResponse> createRole(@RequestBody RoleRequest roleRequest) {
        RoleResponse roleResponse = roleService.createRole(roleRequest);
        return new ResponseEntity<>(roleResponse, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'CORALPAY_USER')")
    @GetMapping("/{id}")
    @ApiOperation("Get Role by ID")
    public ResponseEntity<RoleResponse> getRole(@PathVariable Long id) {
        RoleResponse roleResponse = roleService.getRole(id);
        return new ResponseEntity<>(roleResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'INSTITUTION_ADMIN', 'CORALPAY_USER')")
    @GetMapping("/list")
    @ApiOperation("List All Roles")
    public ResponseEntity<RoleResponse> listRoles() {
        RoleResponse roleResponse = roleService.getAllRoles();
        return new ResponseEntity<>(roleResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PutMapping("/update")
    @ApiOperation("Update Role")
    public ResponseEntity<RoleResponse> updateRole(@Validated @RequestBody RoleRequest roleRequest) {
        RoleResponse roleResponse = roleService.updateRole(roleRequest);
        return new ResponseEntity<>(roleResponse, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @DeleteMapping("/delete/{id}")
    @ApiOperation("Delete Role")
    public ResponseEntity<RoleResponse> deleteRole(@PathVariable Long id) {
        RoleResponse response = roleService.deleteRole(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
