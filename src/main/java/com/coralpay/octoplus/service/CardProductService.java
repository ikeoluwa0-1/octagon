package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.AddRemoveFeeProduct;
import com.coralpay.octoplus.dto.request.FeeProductRequest;
import com.coralpay.octoplus.dto.request.UpdateCardProductDto;
import com.coralpay.octoplus.dto.response.CardFeeResponse;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.*;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.CardFeeRepository;
import com.coralpay.octoplus.repository.CardProductRepository;
import com.coralpay.octoplus.repository.FeeProductRepository;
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
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardProductService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final CardProductRepository cardProductRepository;
    private final CardFeeRepository cardFeeRepository;
    private final FeeProductRepository feeProductRepository;
    private final ModelMapper modelMapper;
    private final RestClient restClient;
    @Value("${update.card.product.url}")
    private String updateCardProductUrl;
    @Value("${add.remove.fee.url}")
    private String addOrRemoveFeeUrl;



    public CardProductResponse initiateUpdateCardProduct(UpdateCardProductDto request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        if (request.getId() == null) {
            return CardProductResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Product id is required");
        }

        try {
            CardProduct cardProduct = cardProductRepository.findCardProductById(request.getId());
            if (cardProduct == null) {
                return CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id " + request.getId());
            }

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.UPDATE_CARD_PRODUCT);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return CardProductResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Update request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateUpdateInstitution", "Error while submitting update card product request: " + e.getMessage());
            return CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit update request.");
        }
    }

    public CardProductResponse updateCardProduct(UpdateCardProductDto request) {

        if (request.getId() == null) {
            return CardProductResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }
        CardProductResponse cardProductResponse;
        try {
            CardProduct cardProduct = cardProductRepository.findCardProductById(request.getId());
            if (cardProduct == null) {
                return CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid id: " + request.getId());
            }
            String url = updateCardProductUrl.replace("{{id}}", cardProduct.getJcardCardProductId().toString());
            try {
                LoggerUtility.logInfo("UpdateCardProduct", "Sending Update Card product to Jcard. URL: " + url + ", Request: " + request);
                String rawResponse = restClient.defaultPut(url, request, new HashMap<>(), String.class);
                LoggerUtility.logInfo("UpdateCardProduct", "Raw Update Card product from Jcard: " + rawResponse);
                ObjectMapper objectMapper = new ObjectMapper();
                cardProductResponse = objectMapper.readValue(rawResponse, CardProductResponse.class);
            } catch (Exception e) {
                LoggerUtility.logError("UpdateCardProduct", "Error sending Update Card product to Jcard URL: " + url + ". Error: " + e.getMessage());
                return CardProductResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Update Card product to Jcard");
            }

            cardProduct = mapResponseToEntity(cardProductResponse, cardProduct);
            cardProduct.setUpdatedDate(LocalDateTime.now());
            cardProductRepository.save(cardProduct);

            LoggerUtility.logInfo("UpdateCardProduct", "The updated card product is: " + cardProduct);
            modelMapper.map(cardProduct, cardProductResponse);
            cardProductResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            cardProductResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("UpdateCardProduct", "Error encountered while trying to update card product: " + e.getMessage());
            e.printStackTrace();
            cardProductResponse = CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to update card product");
        }
        LoggerUtility.logInfo("UpdateCardProduct", "card product Updated " + cardProductResponse);
        return cardProductResponse;
    }

    public CardProductResponse findCardProduct(Long id) {
        if (id == null) {
            return CardProductResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "id is required");
        }
        CardProductResponse cardProductResponse = new CardProductResponse();

        try {
            CardProduct cardProduct = cardProductRepository.findCardProductById(id);
            LoggerUtility.logInfo("findCardProduct", "Card Product details: " + cardProduct);
            modelMapper.map(cardProduct, cardProductResponse);
            if (cardProduct.getFeeProducts() != null) {
                // Fetching associated Card Fees via FeeProduct mapping
                List<CardFeeResponse> cardFeeResponses = cardProduct.getFeeProducts().stream()
                        .map(feeProduct -> new CardFeeResponse(
                                feeProduct.getCardFee().getId(),
                                feeProduct.getCardFee().getName()
                        ))
                        .collect(Collectors.toList());

                cardProductResponse.setCardFees(cardFeeResponses);
            }
            cardProductResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            cardProductResponse.setResponseMessage("Successful");
        } catch (Exception e) {
            LoggerUtility.logInfo("findCardProduct", "Error encountered while trying to get card product: " + e.getMessage());
            e.printStackTrace();
            cardProductResponse = CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to get card product");

        }

        LoggerUtility.logInfo("findCardProduct", "Card Product: " + cardProductResponse);
        return cardProductResponse;

    }

    public Response paginatedCardProduct(String name, String code, int page, int pageSize) {

        Response response = new Response();

        LoggerUtility.logInfo("paginatedCardProduct", "Fetching card product list...");
        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));
            Page<CardProduct> pagedResult = cardProductRepository.searchCardProduct(name, code, pageable);
            LoggerUtility.logInfo("paginatedCardProduct", "All txn size is: " + pagedResult.getSize());
            Page<CardProductResponse> cardProductResponses = pagedResult.map(this::cardProductResponse);
            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Record fetched successfully");
            response.setData(cardProductResponses);
        } catch (Exception ex1) {
            LoggerUtility.logError("paginatedCardProduct", "Exception occurred" + ex1);
        }
        return response;
    }

    private CardProductResponse cardProductResponse(CardProduct cardProduct) {
        CardProductResponse response = new CardProductResponse();
        modelMapper.map(cardProduct, response);
        if (cardProduct.getFeeProducts() != null) {
            // Fetching associated Card Fees via FeeProduct mapping
            List<CardFeeResponse> cardFeeResponses = cardProduct.getFeeProducts().stream()
                    .map(feeProduct -> new CardFeeResponse(
                            feeProduct.getCardFee().getId(),
                            feeProduct.getCardFee().getName()
                    ))
                    .collect(Collectors.toList());

            response.setCardFees(cardFeeResponses);
        }
        return response;
    }

    public CardProduct mapResponseToEntity(CardProductResponse response, CardProduct cardProduct) {
        cardProduct.setJcardCardProductId(response.getId());
        cardProduct.setInstitutionId(cardProduct.getInstitutionId());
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

    @Transactional
    public CardFeeResponse addOrRemoveFee(Long cardProductId, FeeProductRequest request) {
        String action = request.getAction();
        if (action == null || action.trim().isEmpty()) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid action: Action cannot be null or empty");
        }

        boolean isAdding;
        if ("add".equalsIgnoreCase(action)) {
            isAdding = true;
        } else if ("remove".equalsIgnoreCase(action)) {
            isAdding = false;
        } else {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Invalid action: Must be 'add' or 'remove'");
        }


        CardProduct cardProduct = cardProductRepository.findCardProductById(cardProductId);
        if (cardProduct == null) {
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid card product id: " + cardProductId);
        }
        String url = addOrRemoveFeeUrl.replace("{{id}}", cardProduct.getJcardCardProductId().toString());
        LoggerUtility.logInfo("addOrRemoveFee", "Sending addOrRemoveFee request to Jcard. URL: " + url + ", Request: " + request.getFees());

        try {
            List<Long> jcardCardFeeIds = new ArrayList<>();
            for (Long id : request.getFees()) {
                Long jcardCardFeeId = cardFeeRepository.findJcardCardFeeIdById(id);
                if (jcardCardFeeId == null) {
                    return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid card fee Id: " + id);
                }
                jcardCardFeeIds.add(jcardCardFeeId);
            }

            AddRemoveFeeProduct addRemoveFeeProduct = new AddRemoveFeeProduct();
            addRemoveFeeProduct.setFees(jcardCardFeeIds);

            LoggerUtility.logInfo("addOrRemoveFee", "Sending addOrRemoveFee Request: " + addRemoveFeeProduct);

            restClient.defaultPut(url, addRemoveFeeProduct, new HashMap<>(), String.class);
            LoggerUtility.logInfo("addOrRemoveFee", "Successfully sent addOrRemoveFee request to Jcard.");
        } catch (Exception e) {
            LoggerUtility.logError("addOrRemoveFee", "Error sending request to Jcard: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error communicating with Jcard.");
        }

        try {
            if (isAdding) {
                List<FeeProduct> newFeeProducts = new ArrayList<>();

                for (Long feeId : request.getFees()) {
                    CardFee cardFee = cardFeeRepository.findCardFeeById(feeId);
                    if (cardFee == null) {
                        return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Card Fee not found for id: " + feeId);
                    }

                    if (feeProductRepository.existsByCardProductAndCardFee(cardProduct, cardFee)) {
                        return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED,
                                "Fee Product already exists for card fee id = " + feeId + " and card product id = " + cardProductId);
                    }

                    FeeProduct feeProduct = new FeeProduct(cardProduct, cardFee);
                    feeProduct.setCreatedDate(LocalDateTime.now());
                    newFeeProducts.add(feeProduct);
                }
                feeProductRepository.saveAll(newFeeProducts);
            } else {
                List<CardFee> fees = cardFeeRepository.findAllById(request.getFees());
                List<FeeProduct> existingFees = feeProductRepository.findByCardProductAndCardFeeIn(cardProduct, fees);
                if (existingFees.size() != request.getFees().size()) {
                    return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Some fees do not exist for removal.");
                }
                feeProductRepository.deleteAll(existingFees);

//                int deletedCount = feeProductRepository.deleteByCardProductAndCardFeeIn(cardProduct, fees);
//
//                if (deletedCount == 0) {
//                    return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Some fees do not exist for removal.");
//                }
            }
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Successful");
        } catch (Exception e) {
            LoggerUtility.logError("addOrRemoveFee", "Database operation failed: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to process fee update.");
        }
    }
}
