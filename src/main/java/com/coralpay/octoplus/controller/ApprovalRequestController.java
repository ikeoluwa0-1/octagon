package com.coralpay.octoplus.controller;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.ApprovalRequestDto;
import com.coralpay.octoplus.dto.request.CancelRequestDto;
import com.coralpay.octoplus.dto.response.ApprovalResponseDto;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.service.ApprovalRequestService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/approvalrequest")
@Api(tags = "Approval Request")
public class ApprovalRequestController {

    private final ApprovalRequestService approvalRequestService;


    @PreAuthorize("hasAnyAuthority('CHECKER')")
    @PostMapping(value = "/approverequest")
    @ApiOperation("Approve Request")
    public ResponseEntity<ApprovalResponseDto> approveRequest(@RequestBody ApprovalRequestDto request) {
        ApprovalResponseDto response = approvalRequestService.approveRequest(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER')")
    @PostMapping(value = "/cancelrequest")
    @ApiOperation("Cancel Request")
    public ResponseEntity<ApprovalResponseDto> cancelRequest(@RequestBody CancelRequestDto request) {
        ApprovalResponseDto response = approvalRequestService.cancelRequest(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER', 'CHECKER')")
    @GetMapping
    @ApiOperation("Get Approval Request by Id")
    public ResponseEntity<ApprovalResponseDto> findById(@RequestParam Long requestId) {
        ApprovalResponseDto response = approvalRequestService.findApprovalRequest(requestId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER', 'CHECKER')")
    @GetMapping(value = "/list")
    @ApiOperation("Get all Approval Request")
    public ResponseEntity<?> listApproveRequest(@RequestParam(required = false) ApprovalRequestType requestType,
                                                @RequestParam(required = false) String initiator,
                                                @RequestParam(required = false) String authorizer,
                                                @RequestParam(required = false) ApprovalStatus status,
                                                @RequestParam Long institutionId,
                                                @RequestParam(required = false) String startDate,
                                                @RequestParam(required = false) String endDate,
                                                @RequestParam(defaultValue = "0") Integer page,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTIme = null;
        if (startDate != null) {
            try {
                startDateTime = LocalDateTime.parse(startDate);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid start date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        if (endDate != null) {
            try {
                endDateTIme = LocalDateTime.parse(endDate).with(LocalTime.MAX);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid end date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        Response response = approvalRequestService.paginatedApprovalRequest(requestType, initiator, authorizer,
                status, institutionId, startDateTime, endDateTIme, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PreAuthorize("hasAnyAuthority('MAKER', 'CHECKER')")
    @GetMapping(value = "/pendinglist")
    @ApiOperation("Get all Pending Approval Request")
    public ResponseEntity<?> listPendingApproveRequest(@RequestParam(required = false) ApprovalRequestType requestType,
                                                @RequestParam(required = false) String initiator,
                                                @RequestParam(required = false) String authorizer,
                                                @RequestParam Long institutionId,
                                                @RequestParam(required = false) String startDate,
                                                @RequestParam(required = false) String endDate,
                                                @RequestParam(defaultValue = "0") Integer page,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTIme = null;
        if (startDate != null) {
            try {
                startDateTime = LocalDateTime.parse(startDate);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid start date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        if (endDate != null) {
            try {
                endDateTIme = LocalDateTime.parse(endDate).with(LocalTime.MAX);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid end date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        Response response = approvalRequestService.paginatedPendingApprovalRequest(requestType, initiator, authorizer,
                institutionId, startDateTime, endDateTIme, page, pageSize);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('MAKER', 'CHECKER')")
    @GetMapping(value = "/download")
    @ApiOperation("Download Approval Request")
    public ResponseEntity<?> downloadApproveRequest(@RequestParam(required = false) ApprovalRequestType requestType,
                                                @RequestParam(required = false) String initiator,
                                                @RequestParam(required = false) String authorizer,
                                                @RequestParam(required = false) ApprovalStatus status,
                                                @RequestParam Long institutionId,
                                                @RequestParam(required = false) String startDate,
                                                @RequestParam(required = false) String endDate) {

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTIme = null;
        if (startDate != null) {
            try {
                startDateTime = LocalDateTime.parse(startDate);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid start date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        if (endDate != null) {
            try {
                endDateTIme = LocalDateTime.parse(endDate).with(LocalTime.MAX);
            }catch (DateTimeParseException e) {
                ApprovalResponseDto response = ApprovalResponseDto.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid end date");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }

        Response response = approvalRequestService.downloadApprovalRequest(requestType, initiator, authorizer,
                status, institutionId, startDateTime, endDateTIme);
        if (response.getData() != null){
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", "Audit.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            return new ResponseEntity<>(response.getData(), headers, HttpStatus.OK);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }



}
