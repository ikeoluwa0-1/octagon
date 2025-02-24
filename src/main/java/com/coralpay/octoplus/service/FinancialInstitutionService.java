package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.FinancialInstitutionRequest;
import com.coralpay.octoplus.dto.request.ToggleStatusRequest;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.FinancialInstitutionResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.VelocityProfileResponse;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.*;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.CardProductRepository;
import com.coralpay.octoplus.repository.FinancialInstitutionRepository;
import com.coralpay.octoplus.repository.VelocityProfileRepository;
import com.coralpay.octoplus.util.LoggerUtility;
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

@Service
@RequiredArgsConstructor
public class FinancialInstitutionService {

    private final FinancialInstitutionRepository financialInstitutionRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final VelocityProfileRepository velocityProfileRepository;
    private final CardProductRepository cardProductRepository;;
    private final ModelMapper modelMapper;
    private final RestTemplate restTemplate;
    @Value("${create.card.product.url}")
    private String cardProductUrl;
    @Value("${create.velocity.profile.url}")
    private String velocityProfileUrl;

    public FinancialInstitution getFinancialInstitutionByBin(String bin) {
        return financialInstitutionRepository.findByBin(bin)
                .orElseThrow(() -> new RuntimeException("Financial institution not found for BIN: " + bin));
    }

    public FinancialInstitutionResponse initiateCreateInstitution(FinancialInstitutionRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        // Validate input fields
        String validationError = validateInstitutionRequest(request);
        if (validationError != null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, validationError);
        }

        // Check if the institution already exists
        if (financialInstitutionRepository.findByInstitutionCode(request.getInstitutionCode()) != null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Financial Institution already exists");
        }

        try {
            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_INSTITUTION);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreateInstitution", "Error while submitting create institution request: " + e.getMessage());
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    public FinancialInstitutionResponse createInstitution(FinancialInstitutionRequest request) {
        String validationError = validateInstitutionRequest(request);
        if (validationError != null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, validationError);
        }

        if (financialInstitutionRepository.findByInstitutionCode(request.getInstitutionCode()) != null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Financial Institution already exists");
        }

        CardProductResponse cardProductResponse = null;
        VelocityProfileResponse velocityProfileResponse = null;
        try {
            LoggerUtility.logInfo("CreateCardProductJcard", "Sending Create Card product to Jcard. URL: " + cardProductUrl + ", Request: " + request.getCardProduct());
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(cardProductUrl, request, String.class);
            LoggerUtility.logInfo("CreateCardProductJcard", "Raw Create Card product from Jcard: " + rawResponse.getBody());
            ObjectMapper objectMapper = new ObjectMapper();
            cardProductResponse = objectMapper.readValue(rawResponse.getBody(), CardProductResponse.class);
        } catch (Exception e) {
            LoggerUtility.logError("CreateCardProductJcard", "Error sending Create Card product to Jcard URL: " + cardProductUrl + ". Error: " + e.getMessage());
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Create Card product to Jcard: " + e.getMessage());
        }

        try {
            LoggerUtility.logInfo("CreateVelocityProfileJcard", "Sending Create Velocity Profile to Jcard. URL: " + cardProductUrl + ", Request: " + request.getVelocityProfile());
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(cardProductUrl, request, String.class);
            LoggerUtility.logInfo("CreateVelocityProfileJcard", "Raw Create Velocity Profile from Jcard: " + rawResponse.getBody());
            ObjectMapper objectMapper = new ObjectMapper();
            velocityProfileResponse = objectMapper.readValue(rawResponse.getBody(), VelocityProfileResponse.class);
        } catch (Exception e) {
            LoggerUtility.logError("CreateVelocityProfileJcard", "Error sending Create Velocity Profile to Jcard URL: " + cardProductUrl + ". Error: " + e.getMessage());
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Create Velocity Profile to Jcard: " + e.getMessage());
        }

        try {
            FinancialInstitution institution = mapRequestToEntity(request);
            institution = financialInstitutionRepository.save(institution);

            CardProduct cardProduct = mapResponseToEntity(cardProductResponse, institution.getId());
            cardProduct = cardProductRepository.save(cardProduct);

            VelocityProfile velocityProfile = mapResponseToEntity(velocityProfileResponse, institution.getId());
            velocityProfile = velocityProfileRepository.save(velocityProfile);

            LoggerUtility.logInfo("createFinancialInstitution", "Financial Institution created: " + institution);
            return mapEntityToResponse(institution);
        } catch (Exception e) {
            LoggerUtility.logError("createFinancialInstitution", "Error creating financial institution: " + e.getMessage());
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create financial institution");
        }
    }

    private void getResponse(FinancialInstitutionResponse financialInstitutionResponse, FinancialInstitution institution) {
        financialInstitutionResponse.setId(institution.getId());
        financialInstitutionResponse.setBin(institution.getBin());
        financialInstitutionResponse.setName(institution.getName());
        financialInstitutionResponse.setInstitutionCode(institution.getInstitutionCode());
        financialInstitutionResponse.setCountry(institution.getCountry());
        financialInstitutionResponse.setContactName(institution.getContactName());
        financialInstitutionResponse.setContactEmail(institution.getContactEmail());
        financialInstitutionResponse.setContactPhoneNumber(institution.getContactPhoneNumber());
        financialInstitutionResponse.setContactAddress(institution.getContactAddress());
        financialInstitutionResponse.setIsActive(institution.getIsActive());
        financialInstitutionResponse.setWebhookUrl(institution.getWebhookUrl());
        financialInstitutionResponse.setAuthKey(institution.getAuthKey());
        financialInstitutionResponse.setCreatedDate(institution.getCreatedDate());
    }

    public FinancialInstitutionResponse initiateUpdateInstitution(FinancialInstitutionRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "InstitutionId is required");
        }

        try {
            FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(request.getId());
            if (financialInstitution == null) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_INSTITUTION);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdateInstitution", "Error while submitting update institution request: " + e.getMessage());
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    public FinancialInstitutionResponse updateInstitution(FinancialInstitutionRequest request) {

        if (request.getId() == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "InstitutionId is required");
        }
        FinancialInstitutionResponse financialInstitutionResponse = new FinancialInstitutionResponse();
        try {
            FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(request.getId());
            if (financialInstitution == null) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId: " + request.getId());
            }
            modelMapper.map(request, financialInstitution);
            financialInstitution.setUpdatedDate(LocalDateTime.now());
            financialInstitutionRepository.save(financialInstitution);

            LoggerUtility.logInfo("updateFinancialInstitution", "The updated institution is: " + financialInstitution);
            getResponse(financialInstitutionResponse, financialInstitution);
            financialInstitutionResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            financialInstitutionResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateFinancialInstitution", "Error encountered while trying to update financial Institution: " + e.getMessage());
            e.printStackTrace();
            financialInstitutionResponse = FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update financial Institution");
        }
        LoggerUtility.logInfo("updateFinancialInstitution", "financial Institution Updated " + financialInstitutionResponse);
        return financialInstitutionResponse;
    }

    public FinancialInstitutionResponse findInstitution(Long institutionId) {
        if (institutionId == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }
        FinancialInstitutionResponse financialInstitutionResponse = new FinancialInstitutionResponse();

        try {
            FinancialInstitution institution = financialInstitutionRepository.findFinancialInstitutionById(institutionId);
            LoggerUtility.logInfo("findInstitution", "Institution details: " + institution);
            getResponse(financialInstitutionResponse, institution);
            financialInstitutionResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            financialInstitutionResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("findInstitution", "Error encountered while trying to get institution: " + e.getMessage());
            e.printStackTrace();
            financialInstitutionResponse = FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get institution");

        }

        LoggerUtility.logInfo("findInstitution", "institution " + financialInstitutionResponse);
        return financialInstitutionResponse;

    }

    public Response paginatedInstitution(String name, String bin, String institutionCode, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedInstitution", "Fetching institution list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<FinancialInstitution> pagedResult = financialInstitutionRepository.searchInstitution(name, bin,
                    institutionCode, pageable);
            LoggerUtility.logInfo("paginatedInstitution", "All txn size is: " + pagedResult.getSize());
            Page<FinancialInstitutionResponse> financialInstitutionResponses = pagedResult.map(this::financialInstitutionResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(financialInstitutionResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedInstitution", "Exception occurred" + ex1);
        }
        return response;
    }

    private FinancialInstitutionResponse financialInstitutionResponse(FinancialInstitution institution) {
        FinancialInstitutionResponse response = new FinancialInstitutionResponse();
        getResponse(response, institution);
        return response;
    }

    public FinancialInstitutionResponse toggleInstitutionStatus(ToggleStatusRequest toggleStatusRequest) {
        if (toggleStatusRequest.getId() == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }
        if (toggleStatusRequest.getIsActive() == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "isActive is required");
        }

        FinancialInstitutionResponse response = new FinancialInstitutionResponse();
        try {
            FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(toggleStatusRequest.getId());
            boolean findInstitution = false;
            if (financialInstitution != null) {
                LoggerUtility.logInfo("Financial Institution details is: {}", financialInstitution.toString());
                findInstitution = true;
            }

            if (!findInstitution) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Financial Institution  does not exist");
            }

            LoggerUtility.logInfo("toggleInstitutionStatus", "Financial Institution details: " + financialInstitution);

            if (financialInstitution.getIsActive().equals(toggleStatusRequest.getIsActive())) {
                String status = toggleStatusRequest.getIsActive() ? "active" : "inactive";
                LoggerUtility.logInfo("toggleInstitutionStatus", "The Financial Institution is already " + status);
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_ENTITY, "Already " + status);
            }

            financialInstitution.setIsActive(toggleStatusRequest.getIsActive());
            financialInstitution.setUpdatedDate(LocalDateTime.now());
            financialInstitutionRepository.save(financialInstitution);

            LoggerUtility.logInfo("toggleInstitutionStatus", "The updated Financial Institution is: " + financialInstitution);
            getResponse(response, financialInstitution);
            response.setResponseCode(ResponseCode.SUCCESSFUL);
            response.setResponseMessage(financialInstitution.getName() + " status has been updated");
        } catch (Exception e) {
            LoggerUtility.logInfo("toggleInstitutionStatus", "Error encountered while trying to update financial institution status: " + e.getMessage());
            e.printStackTrace();
            response = FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update financial institution status");

        }
        LoggerUtility.logInfo("toggleInstitutionStatus", "Financial institution status updated " + response);
        return response;
    }

    private String validateInstitutionRequest(FinancialInstitutionRequest request) {
        if (request.getBin() == null || request.getBin().isEmpty()) return "Bin is required";
        if (request.getName() == null || request.getName().isEmpty()) return "Institution name is required";
        if (request.getWebhookUrl() == null || request.getWebhookUrl().isEmpty()) return "Webhook URL is required";
        if (request.getInstitutionCode() == null || request.getInstitutionCode().isEmpty()) return "Institution code is required";
        return null;
    }

    private FinancialInstitution mapRequestToEntity(FinancialInstitutionRequest request) {
        FinancialInstitution institution = new FinancialInstitution();
        institution.setBin(request.getBin());
        institution.setName(request.getName());
        institution.setInstitutionCode(request.getInstitutionCode());
        institution.setCountry(request.getCountry());
        institution.setContactName(request.getContactName());
        institution.setContactEmail(request.getContactEmail());
        institution.setContactPhoneNumber(request.getContactPhoneNumber());
        institution.setContactAddress(request.getContactAddress());
        institution.setIsActive(true);
        institution.setWebhookUrl(request.getWebhookUrl());
        institution.setCreatedDate(LocalDateTime.now());
        return institution;
    }

    private CardProduct mapResponseToEntity(CardProductResponse response, Long id) {
        CardProduct cardProduct = new CardProduct();
        cardProduct.setJcardCardProductId(response.getId());
        cardProduct.setInstitutionId(id);
        cardProduct.setName(response.getName());
        cardProduct.setCode(response.getCode());
        cardProduct.setStartDate(response.getStartDate());
        cardProduct.setEndDate(response.getEndDate());
        cardProduct.setActive(response.isActive());
        cardProduct.setAtm(response.isAtm());
        cardProduct.setPos(response.isPos());
        cardProduct.setMoto(response.isMoto());
        cardProduct.setEcommerce(response.isEcommerce());
        cardProduct.setTips(response.isTips());
        cardProduct.setAnonymous(response.isAnonymous());
        cardProduct.setIssuerId(response.getIssuerId());
        cardProduct.setIssuedAccountCode(response.getIssuedAccountCode());
        cardProduct.setFeeAccountCode(response.getFeeAccountCode());
        cardProduct.setLossesAccountCode(response.getLossesAccountCode());
        cardProduct.setBin(response.getBin());
        cardProduct.setCardNumberLength(response.getCardNumberLength());
        cardProduct.setSmart(response.isSmart());
        cardProduct.setRandomCardNumber(response.isRandomCardNumber());
        cardProduct.setCardType(response.getCardType());
        cardProduct.setRenewable(response.isRenewable());
        cardProduct.setExpAfterMonth(response.getExpAfterMonth());
        cardProduct.setPanLength(response.getPanLength());
        cardProduct.setIssuedAccount(response.getIssuedAccount());
        cardProduct.setFeeAccount(response.getFeeAccount());
        cardProduct.setBankCode(response.getBankCode());
        return cardProduct;
    }

    private VelocityProfile mapResponseToEntity(VelocityProfileResponse response, Long id) {
        VelocityProfile velocityProfile = new VelocityProfile();
        velocityProfile.setJcardVelocityProfileId(response.getId());
        velocityProfile.setInstitutionId(id);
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

    private FinancialInstitutionResponse mapEntityToResponse(FinancialInstitution institution) {
        FinancialInstitutionResponse response = new FinancialInstitutionResponse();
        response.setBin(institution.getBin());
        response.setInstitutionCode(institution.getInstitutionCode());
        response.setResponseCode(ResponseCode.SUCCESSFUL);
        response.setResponseMessage("Institution created successfully");
        getResponse(response, institution);
        return response;
    }
}
