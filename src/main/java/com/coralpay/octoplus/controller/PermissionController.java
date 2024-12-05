package com.coralpay.octoplus.controller;


import com.coralpay.octoplus.dto.request.PermissionRequest;
import com.coralpay.octoplus.dto.response.PermissionResponse;
import com.coralpay.octoplus.service.PermissionService;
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
@RequestMapping("/api/permission")
@Api(tags = "Permission")

public class PermissionController {

    private final PermissionService permissionService;


    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PostMapping("/create")
    @ApiOperation("Create Permission")
    public ResponseEntity<PermissionResponse> createPermission(@RequestBody PermissionRequest request) {
        PermissionResponse response = permissionService.createPermission(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping("/{id}")
    @ApiOperation("Get Permission by ID")
    public ResponseEntity<PermissionResponse> getPermission(@PathVariable Long id) {
        PermissionResponse response = permissionService.getPermission(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping("/list")
    @ApiOperation("List All Permissions")
    public ResponseEntity<PermissionResponse> listPermissions() {
        PermissionResponse responses = permissionService.getAllPermissions();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @PutMapping("/update")
    @ApiOperation("Update Permission")
    public ResponseEntity<PermissionResponse> updatePermission(@Validated @RequestBody PermissionRequest request) {
        PermissionResponse response = permissionService.updatePermission(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'ADMIN', 'CORALPAY_USER')")
    @DeleteMapping("/delete/{id}")
    @ApiOperation("Delete Permission")
    public ResponseEntity<PermissionResponse> deletePermission(@PathVariable Long id) {
        PermissionResponse response = permissionService.deletePermission(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
