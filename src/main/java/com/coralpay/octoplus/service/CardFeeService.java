package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.CardFeeRequest;
import com.coralpay.octoplus.dto.response.CardFeeResponse;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.CardFee;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.CardFeeRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardFeeService {

    private final CardFeeRepository cardFeeRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final ModelMapper modelMapper;
    private final RestTemplate restTemplate;
    private final RestClient restClient;
    @Value("${create.card.fee.url}")
    private String cardFeeCreateUrl;
    @Value("${update.card.fee.url}")
    private String cardFeeUpdateUrl;

    public CardFeeResponse initiateCreateFee(CardFeeRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        // Validate input fields
        String validationError = validateFeeRequest(request);
        if (validationError != null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, validationError);
        }

        // Check if the cardFee already exists
        if (cardFeeRepository.findByName(request.getName()).isPresent()) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Card Fee already exists");
        }

        try {
            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_CARD_FEE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return CardFeeResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreateFee", "Error while submitting create cardFee request: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    public CardFeeResponse createFee(CardFeeRequest request) {
        String validationError = validateFeeRequest(request);
        if (validationError != null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, validationError);
        }

        if (cardFeeRepository.findByName(request.getName()).isPresent()) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Card Fee already exists");
        }

        CardFeeResponse cardFeeResponse = null;

        try {
            LoggerUtility.logInfo("CreateCardFeeJcard", "Sending Create Card fee to Jcard. URL: " + cardFeeCreateUrl + ", Request: " + request);
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(cardFeeCreateUrl, request, String.class);
            LoggerUtility.logInfo("CreateCardFeeJcard", "Raw Create Card fee response from Jcard: " + rawResponse.getBody());
            ObjectMapper objectMapper = new ObjectMapper();
            cardFeeResponse = objectMapper.readValue(rawResponse.getBody(), CardFeeResponse.class);
        } catch (Exception e) {
            LoggerUtility.logError("CreateCardFeeJcard", "Error sending Create Card fee to Jcard URL: " + cardFeeCreateUrl + ". Error: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Create Card fee to Jcard");
        }

        try {
            CardFee cardFee = mapJcardResponseToEntity(cardFeeResponse);
            cardFee = cardFeeRepository.save(cardFee);

            LoggerUtility.logInfo("createCardFee", "Card Fee created: " + cardFee);
            return mapEntityToResponse(cardFee);
        } catch (Exception e) {
            LoggerUtility.logError("createCardFee", "Error creating card fee: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create card fee");
        }
    }

    public CardFeeResponse initiateUpdateFee(CardFeeRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "FeeId is required");
        }

        try {
            CardFee cardFee = cardFeeRepository.findCardFeeById(request.getId());
            if (cardFee == null) {
                return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid cardFeeId " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_CARD_FEE);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return CardFeeResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdateFee", "Error while submitting update card fee request: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    public CardFeeResponse updateFee(CardFeeRequest request) {

        if (request.getId() == null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "FeeId is required");
        }
        CardFeeResponse cardFeeResponse = new CardFeeResponse();
        try {
            CardFee cardFee = cardFeeRepository.findCardFeeById(request.getId());
            if (cardFee == null) {
                return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid cardFeeId: " + request.getId());
            }

            String url = cardFeeUpdateUrl.replace("{{id}}", cardFee.getJcardCardFeeId().toString());
            request.setId(cardFee.getJcardCardFeeId());

            try {
                LoggerUtility.logInfo("UpdateCardFeeJcard", "Sending Update Card fee to Jcard. URL: " + url + ", Request: " + request);
                String rawResponse = restClient.defaultPut(url, request, new HashMap<>(), String.class);
                LoggerUtility.logInfo("UpdateCardFeeJcard", "Raw Update Card fee Response from Jcard: " + rawResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                CardFeeResponse cardFeeResponse1 = objectMapper.readValue(rawResponse, CardFeeResponse.class);
            } catch (Exception e) {
                LoggerUtility.logError("UpdateCardFeeJcard", "Error sending Update Card fee to Jcard URL: " + url + ". Error: " + e.getMessage());
                return CardFeeResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Update Card fee to Jcard");
            }

            request.setId(cardFee.getId());
            modelMapper.map(request, cardFee);
            cardFee.setUpdatedDate(LocalDateTime.now());
            cardFeeRepository.save(cardFee);

            LoggerUtility.logInfo("updateCardFee", "The updated cardFee is: " + cardFee);
            getResponse(cardFeeResponse, cardFee);
            cardFeeResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            cardFeeResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("updateCardFee", "Error encountered while trying to update Card Fee: " + e.getMessage());
            e.printStackTrace();
            cardFeeResponse = CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update Card Fee");
        }
        LoggerUtility.logInfo("updateCardFee", "Card Fee Updated " + cardFeeResponse);
        return cardFeeResponse;
    }

    public CardFeeResponse findFee(Long cardFeeId) {
        if (cardFeeId == null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "cardFeeId is required");
        }
        CardFeeResponse cardFeeResponse = new CardFeeResponse();

        try {
            CardFee cardFee = cardFeeRepository.findCardFeeById(cardFeeId);
            LoggerUtility.logInfo("findFee", "Fee details: " + cardFee);
            getResponse(cardFeeResponse, cardFee);
            cardFeeResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            cardFeeResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("findFee", "Error encountered while trying to get cardFee: " + e.getMessage());
            e.printStackTrace();
            cardFeeResponse = CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get cardFee");

        }

        LoggerUtility.logInfo("findFee", "cardFee " + cardFeeResponse);
        return cardFeeResponse;

    }

    public Response paginatedFee(String name, String type, BigDecimal amount, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedFee", "Fetching cardFee list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<CardFee> pagedResult = cardFeeRepository.searchCardFee(name, type, amount, pageable);
            LoggerUtility.logInfo("paginatedFee", "All txn size is: " + pagedResult.getSize());
            Page<CardFeeResponse> cardFeeResponses = pagedResult.map(this::cardFeeResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(cardFeeResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedFee", "Exception occurred" + ex1);
        }
        return response;
    }

    private CardFeeResponse cardFeeResponse(CardFee cardFee) {
        CardFeeResponse response = new CardFeeResponse();
        getResponse(response, cardFee);
        return response;
    }

    private String validateFeeRequest(CardFeeRequest request) {
        if (request.getName() == null || request.getName().isEmpty()) return "Fee name is required";
        if (request.getType() == null || request.getType().isEmpty()) return "Type is required";
        if (request.getAmount() == null) return "Amount is required";
        return null;
    }

    private CardFee mapJcardResponseToEntity(CardFeeResponse response) {
        CardFee cardFee = new CardFee();
        cardFee.setJcardCardFeeId(response.getId());
        cardFee.setName(response.getName());
        cardFee.setType(response.getType());
        cardFee.setAmount(response.getAmount());
        cardFee.setStartDate(response.getStartDate());
        cardFee.setEndDate(response.getEndDate());
        cardFee.setStartAmount(response.getStartAmount());
        cardFee.setEndAmount(response.getEndAmount());
        cardFee.setCreatedDate(LocalDateTime.now());
        return cardFee;
    }

    private CardFeeResponse mapEntityToResponse(CardFee cardFee) {
        CardFeeResponse response = new CardFeeResponse();
        response.setResponseCode(ResponseCode.SUCCESSFUL);
        response.setResponseMessage("Fee created successfully");
        getResponse(response, cardFee);
        return response;
    }

    private void getResponse(CardFeeResponse cardFeeResponse, CardFee cardFee) {
        cardFeeResponse.setId(cardFee.getId());
        cardFeeResponse.setName(cardFee.getName());
        cardFeeResponse.setType(cardFee.getType());
        cardFeeResponse.setAmount(cardFee.getAmount());
        cardFeeResponse.setStartDate(cardFee.getStartDate());
        cardFeeResponse.setEndDate(cardFee.getEndDate());
        cardFeeResponse.setStartAmount(cardFee.getStartAmount());
        cardFeeResponse.setEndAmount(cardFee.getEndAmount());
        cardFeeResponse.setCreatedDate(cardFee.getCreatedDate());

        if (cardFee.getFeeProducts() != null) {
            // Fetching associated Card Products via FeeProduct mapping
            List<CardProductResponse> cardProductResponses = cardFee.getFeeProducts().stream()
                    .map(feeProduct -> new CardProductResponse(
                            feeProduct.getCardProduct().getId(),
                            feeProduct.getCardProduct().getName()
                    ))
                    .collect(Collectors.toList());

            cardFeeResponse.setCardProducts(cardProductResponses);
        }

    }
}
