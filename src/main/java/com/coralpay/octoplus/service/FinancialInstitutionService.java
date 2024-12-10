package com.coralpay.octoplus.service;

import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.FinancialInstitutionRequest;
import com.coralpay.octoplus.dto.request.ToggleStatusRequest;
import com.coralpay.octoplus.dto.response.FinancialInstitutionResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.repository.FinancialInstitutionRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FinancialInstitutionService {

    private final FinancialInstitutionRepository financialInstitutionRepository;
    private final ModelMapper modelMapper;

    public FinancialInstitution getFinancialInstitutionByBin(String bin) {
        return financialInstitutionRepository.findByBin(bin)
                .orElseThrow(() -> new RuntimeException("Financial institution not found for BIN: " + bin));  // Assumes you have a method in the repo to find by BIN
    }

    public FinancialInstitutionResponse createInstitution(FinancialInstitutionRequest request) {
        FinancialInstitutionResponse financialInstitutionResponse = new FinancialInstitutionResponse();
        
        try {
            if (request.getBin() == null || request.getBin().isEmpty()) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "bin is required");
            }
            if (request.getName() == null || request.getName().isEmpty()) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Institution name is required");
            }
            if (request.getWebhookUrl() == null || request.getWebhookUrl().isEmpty()) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "webhookUrl is required");
            }
            if (request.getInstitutionCode() == null || request.getInstitutionCode().isEmpty()) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Institution code is required");
            }


            FinancialInstitution financialInstitution = financialInstitutionRepository.findByInstitutionCode(request.getInstitutionCode());
            if (financialInstitution != null) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Financial Institution already exist");
            }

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

            financialInstitutionRepository.save(institution);
            LoggerUtility.logInfo("createFinancialInstitution", "Financial Institution created - " + institution);

            financialInstitutionResponse.setBin(institution.getBin());
            financialInstitutionResponse.setInstitutionCode(institution.getInstitutionCode());
            financialInstitutionResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            financialInstitutionResponse.setResponseMessage("institution Created Successfully");
            getResponse(financialInstitutionResponse, institution);

        } catch (Exception e) {
            LoggerUtility.logInfo("createFinancialInstitution", "Error encountered while trying to create financial institution: " + e.getMessage());
            e.printStackTrace();
            financialInstitutionResponse = FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create financial institution");

        }
        LoggerUtility.logInfo("createFinancialInstitution", "" + financialInstitutionResponse);
        return financialInstitutionResponse;
    }

    private void getResponse(FinancialInstitutionResponse financialInstitutionResponse, FinancialInstitution institution) {
        financialInstitutionResponse.setId(institution.getId());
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

    public FinancialInstitutionResponse updateInstitution(FinancialInstitutionRequest request) {

        if (request.getInstitutionId() == null) {
            return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "InstitutionId is required");
        }
        FinancialInstitutionResponse financialInstitutionResponse = new FinancialInstitutionResponse();
        try {
            FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(request.getInstitutionId());
            if (financialInstitution == null) {
                return FinancialInstitutionResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId: " + request.getInstitutionId());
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
}
