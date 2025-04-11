package com.coralpay.octoplus.controller;


import com.coralpay.octoplus.dto.request.VelocityProfileRequest;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.VelocityProfileResponse;
import com.coralpay.octoplus.service.VelocityProfileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/velocityprofile")
@Api(tags = "Velocity Profile")
public class VelocityProfileController {

    private final VelocityProfileService velocityProfileService;

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiatecreatevelocityprofile")
    @ApiOperation("Initiate Create Velocity Profile")
    public ResponseEntity<VelocityProfileResponse> createVelocityProfile(@RequestBody VelocityProfileRequest request) {
        VelocityProfileResponse response = velocityProfileService.initiateCreateVelocityProfile(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/initiateupdatevelocityprofile")
    @ApiOperation("Initiate Update Velocity Profile")
    public ResponseEntity<VelocityProfileResponse> initiateUpdateVelocityProfile(@RequestBody VelocityProfileRequest request) {
        VelocityProfileResponse response = velocityProfileService.initiateUpdateVelocityProfile(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping
    @ApiOperation("Get Velocity Profile by Id")
    public ResponseEntity<VelocityProfileResponse> findVelocityProfile(@RequestParam Long id) {
        VelocityProfileResponse response = velocityProfileService.findVelocityProfile(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN', 'CORALPAY_ADMIN', 'CUSTOMER_SUPPORT', 'CORALPAY_USER')")
    @GetMapping(value = "/list")
    @ApiOperation("Get all Velocity Profiles")
    public ResponseEntity<?> listVelocityProfile(@RequestParam(required = false) String name,
                                             @RequestParam(required = false) String code,
                                             @RequestParam(defaultValue = "0") Integer page,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Response response = velocityProfileService.paginatedVelocityProfile(name, code, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
