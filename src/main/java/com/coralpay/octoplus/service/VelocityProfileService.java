package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.VelocityProfileRequest;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.VelocityProfileResponse;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.model.VelocityProfile;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.VelocityProfileRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VelocityProfileService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final VelocityProfileRepository velocityProfileRepository;
    private final ModelMapper modelMapper;
    private final RestTemplate restTemplate;
    private final RestClient restClient;
    @Value("${create.velocity.profile.url}")
    private String createVelocityProfileUrl;
    @Value("${update.velocity.profile.url}")
    private String updateVelocityProfileUrl;


    public VelocityProfileResponse initiateCreateVelocityProfile(VelocityProfileRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        // Check if the Velocity Profile already exists
        if (velocityProfileRepository.findByName(request.getName()) != null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Velocity Profile already exists");
        }

        try {

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_VELOCITY_PROFILE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreateVelocityProfile", "Error while submitting create Velocity Profile request: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    public VelocityProfileResponse createVelocityProfile(VelocityProfileRequest request) {

        if (velocityProfileRepository.findByName(request.getName()) != null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Velocity Profile already exists");
        }

        VelocityProfileResponse velocityProfileResponse;

        try {
            LoggerUtility.logInfo("CreateVelocityProfileJcard", "Sending Create Velocity Profile to Jcard. URL: " + createVelocityProfileUrl + ", Request: " + request);
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(createVelocityProfileUrl, request, String.class);
            LoggerUtility.logInfo("CreateVelocityProfileJcard", "Raw Create Velocity Profile from Jcard: " + rawResponse.getBody());
            ObjectMapper objectMapper = new ObjectMapper();
            velocityProfileResponse = objectMapper.readValue(rawResponse.getBody(), VelocityProfileResponse.class);
        } catch (Exception e) {
            LoggerUtility.logError("CreateVelocityProfileJcard", "Error sending Create Velocity Profile to Jcard URL: " + createVelocityProfileUrl + ". Error: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Create Velocity Profile to Jcard");
        }

        try {

            VelocityProfile velocityProfile = new VelocityProfile();
            velocityProfile.setInstitutionId(request.getInstitutionId());
            velocityProfile = mapResponseToEntity(velocityProfileResponse, velocityProfile);
            velocityProfile.setCreatedDate(LocalDateTime.now());
            velocityProfileRepository.save(velocityProfile);
            modelMapper.map(velocityProfile, velocityProfileResponse);
            getResponse(velocityProfileResponse, velocityProfile);
            velocityProfileResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            velocityProfileResponse.setResponseMessage("Successful");
            LoggerUtility.logInfo("createVelocityProfile", "Velocity Profile created: " + velocityProfile);
            return velocityProfileResponse;
        } catch (Exception e) {
            LoggerUtility.logError("createVelocityProfile", "Error creating Velocity Profile: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create Velocity Profile");
        }
    }

    public VelocityProfileResponse initiateUpdateVelocityProfile(VelocityProfileRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Velocity Profile id is required");
        }

        try {
            VelocityProfile velocityProfile = velocityProfileRepository.findVelocityProfileById(request.getId());
            if (velocityProfile == null) {
                return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_VELOCITY_PROFILE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdateVelocityProfile", "Error while submitting update velocity profile request: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    public VelocityProfileResponse updateVelocityProfile(VelocityProfileRequest request) {

        if (request.getId() == null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }
        VelocityProfileResponse velocityProfileResponse;
        try {
            VelocityProfile velocityProfile = velocityProfileRepository.findVelocityProfileById(request.getId());
            if (velocityProfile == null) {
                return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id: " + request.getId());
            }
            String url = updateVelocityProfileUrl.replace("{{id}}", velocityProfile.getJcardVelocityProfileId().toString());
            try {
                LoggerUtility.logInfo("UpdateVelocityProfile", "Sending Update Velocity Profile to Jcard. URL: " + url + ", Request: " + request);
                String rawResponse = restClient.defaultPut(url, request, new HashMap<>(), String.class);
                LoggerUtility.logInfo("UpdateVelocityProfile", "Raw Update Velocity Profile from Jcard: " + rawResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                velocityProfileResponse = objectMapper.readValue(rawResponse, VelocityProfileResponse.class);
            } catch (Exception e) {
                LoggerUtility.logError("UpdateVelocityProfile", "Error sending Update Velocity Profile to Jcard URL: " + url + ". Error: " + e.getMessage());
                return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Update Velocity Profile to Jcard");
            }

            velocityProfile = mapResponseToEntity(velocityProfileResponse, velocityProfile);
            velocityProfile.setUpdatedDate(LocalDateTime.now());
            velocityProfileRepository.save(velocityProfile);

            LoggerUtility.logInfo("UpdateVelocityProfile", "The updated velocity profile is: " + velocityProfile);
            modelMapper.map(velocityProfile, velocityProfileResponse);
            getResponse(velocityProfileResponse, velocityProfile);
            velocityProfileResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            velocityProfileResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("UpdateVelocityProfile", "Error encountered while trying to update velocity profile: " + e.getMessage());
            e.printStackTrace();
            velocityProfileResponse = VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update velocity profile");
        }
        LoggerUtility.logInfo("UpdateVelocityProfile", "velocity profile Updated " + velocityProfileResponse);
        return velocityProfileResponse;
    }

    public VelocityProfileResponse findVelocityProfile(Long id) {
        if (id == null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }
        VelocityProfileResponse velocityProfileResponse = new VelocityProfileResponse();

        try {
            VelocityProfile velocityProfile = velocityProfileRepository.findVelocityProfileById(id);
            LoggerUtility.logInfo("findVelocityProfile", "Velocity Profile details: " + velocityProfile);
            modelMapper.map(velocityProfile, velocityProfileResponse);
            getResponse(velocityProfileResponse, velocityProfile);
            velocityProfileResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            velocityProfileResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("findVelocityProfile", "Error encountered while trying to get velocity profile: " + e.getMessage());
            e.printStackTrace();
            velocityProfileResponse = VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get velocity profile");

        }

        LoggerUtility.logInfo("findVelocityProfile", "Velocity Profile: " + velocityProfileResponse);
        return velocityProfileResponse;

    }

    public Response paginatedVelocityProfile(String name, String code, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedVelocityProfile", "Fetching velocity profile list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<VelocityProfile> pagedResult = velocityProfileRepository.searchVelocityProfile(name, pageable);
            LoggerUtility.logInfo("paginatedVelocityProfile", "All txn size is: " + pagedResult.getSize());
            Page<VelocityProfileResponse> velocityProfileResponses = pagedResult.map(this::velocityProfileResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(velocityProfileResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedVelocityProfile", "Exception occurred" + ex1);
        }
        return response;
    }

    private VelocityProfileResponse velocityProfileResponse(VelocityProfile velocityProfile) {
        VelocityProfileResponse response = new VelocityProfileResponse();
        modelMapper.map(velocityProfile, response);
        getResponse(response, velocityProfile);
        return response;
    }

    public VelocityProfile mapResponseToEntity(VelocityProfileResponse response, VelocityProfile velocityProfile) {
        velocityProfile.setJcardVelocityProfileId(response.getId());
        velocityProfile.setInstitutionId(velocityProfile.getInstitutionId());
        velocityProfile.setName(response.getName());
        velocityProfile.setUsageLimit(response.getUsageLimit());
        velocityProfile.setActive(response.isActive());
        velocityProfile.setApprovalsOnly(response.isApprovalsOnly());
        velocityProfile.setScopeCard(response.isScopeCard());
        velocityProfile.setScopeAccount(response.isScopeAccount());
        velocityProfile.setValidOnPurchase(response.isValidOnPurchase());
        velocityProfile.setValidOnWithdrawal(response.isValidOnWithdrawal());
        velocityProfile.setValidOnTransfer(response.isValidOnTransfer());
        velocityProfile.setValidOnCredit(response.isValidOnCredit());
        velocityProfile.setCurrencyCode(response.getCurrencyCode());
        velocityProfile.setAmountLimit(response.getAmountLimit());
        velocityProfile.setNumberOfDays(response.getNumberOfDays());
        velocityProfile.setScopeMonthly(response.isScopeMonthly());
        velocityProfile.setScopeAccount(response.isScopeAccount());
        return velocityProfile;
    }

    private void getResponse(VelocityProfileResponse velocityProfileResponse, VelocityProfile velocityProfile) {

        if (velocityProfile.getVelocityProfileProducts() != null) {
            // Fetching associated Card Products via VelocityProfileProduct mapping
            List<CardProductResponse> cardProductResponses = velocityProfile.getVelocityProfileProducts().stream()
                    .map(velocityProfileProduct -> new CardProductResponse(
                            velocityProfileProduct.getCardProduct().getId(),
                            velocityProfileProduct.getCardProduct().getName()
                    ))
                    .collect(Collectors.toList());

            velocityProfileResponse.setCardProducts(cardProductResponses);
        }

    }
}
