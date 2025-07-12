package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.CardProductRequest;
import com.coralpay.octoplus.dto.request.FeeProductRequest;
import com.coralpay.octoplus.dto.request.VelocityProductRequest;
import com.coralpay.octoplus.dto.response.CardFeeResponse;
import com.coralpay.octoplus.dto.response.CardProductResponse;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.VelocityProfileResponse;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.coralpay.octoplus.model.*;
import com.coralpay.octoplus.repository.*;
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
    private final RestTemplate restTemplate;
    private final VelocityProfileRepository velocityProfileRepository;
    private final VelocityProfileProductRepository velocityProfileProductRepository;
    @Value("${create.card.product.url}")
    private String createCardProductUrl;
    @Value("${update.card.product.url}")
    private String updateCardProductUrl;
    @Value("${add.remove.fee.url}")
    private String addOrRemoveFeeUrl;
    @Value("${add.remove.velocity.profile.url}")
    private String addOrRemoveVP;


    public CardProductResponse initiateCreateCardProduct(CardProductRequest request) {
        User user = customUserDetailsService.getLoggedInUsername();
        String initiator = user.getFirstname() + " " + user.getLastname();

        // Check if the Card Product already exists
        if (cardProductRepository.findByNameAndCode(request.getName(), request.getCode()) != null) {
            return CardProductResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Card Product already exists");
        }

        try {

            ApprovalRequest approvalRequest = new ApprovalRequest();
            approvalRequest.setRequestType(ApprovalRequestType.CREATE_CARD_PRODUCT);
            approvalRequest.setRequestPayload(new ObjectMapper().writeValueAsString(request));
            approvalRequest.setInitiator(initiator);
            approvalRequest.setStatus(ApprovalStatus.PENDING);
            approvalRequest.setCreatedDate(LocalDateTime.now());
            approvalRequest.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(approvalRequest);

            return CardProductResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Request submitted for approval.");
        } catch (Exception e) {
            LoggerUtility.logError("initiateCreateCardProduct", "Error while submitting create card product request: " + e.getMessage());
            return CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to submit request.");
        }
    }

    public CardProductResponse createCardProduct(CardProductRequest request) {

        if (cardProductRepository.findByNameAndCode(request.getName(), request.getCode()) != null) {
            return CardProductResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_OR_CONFLICT, "Card Product already exists");
        }

        CardProductResponse cardProductResponse;

        try {
            LoggerUtility.logInfo("CreateCardProductJcard", "Sending Create Card product to Jcard. URL: " + createCardProductUrl + ", Request: " + request);
            ResponseEntity<String> rawResponse = restTemplate.postForEntity(createCardProductUrl, request, String.class);
            LoggerUtility.logInfo("CreateCardProductJcard", "Raw Create Card product from Jcard: " + rawResponse.getBody());
            ObjectMapper objectMapper = new ObjectMapper();
            cardProductResponse = objectMapper.readValue(rawResponse.getBody(), CardProductResponse.class);
        } catch (Exception e) {
            LoggerUtility.logError("CreateCardProductJcard", "Error sending Create Card product to Jcard URL: " + createCardProductUrl + ". Error: " + e.getMessage());
            return CardProductResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending Create Card product to Jcard");
        }

        try {

            CardProduct cardProduct = new CardProduct();
            cardProduct.setInstitutionId(request.getInstitutionId());
            cardProduct = mapResponseToEntity(cardProductResponse, cardProduct);
            cardProduct.setCreatedDate(LocalDateTime.now());
            cardProductRepository.save(cardProduct);
            modelMapper.map(cardProduct, cardProductResponse);
            cardProductResponse.setResponseCode(ResponseCode.SUCCESSFUL);
            cardProductResponse.setResponseMessage("Successful");
            LoggerUtility.logInfo("createCardProduct", "Card Product created: " + cardProduct);
            return cardProductResponse;
        } catch (Exception e) {
            LoggerUtility.logError("createCardProduct", "Error creating Card Product: " + e.getMessage());
            return CardProductResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to create Card Product");
        }
    }

    public CardProductResponse initiateUpdateCardProduct(CardProductRequest request) {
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

    public CardProductResponse updateCardProduct(CardProductRequest request) {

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
            if (cardProduct.getVelocityProfileProducts() != null) {
                // Fetching associated Velocity profiles via VelocityProfileProduct mapping
                List<VelocityProfileResponse> velocityProfileResponses = cardProduct.getVelocityProfileProducts().stream()
                        .map(velocityProfileProduct -> new VelocityProfileResponse(
                                velocityProfileProduct.getVelocityProfile().getId(),
                                velocityProfileProduct.getVelocityProfile().getName()
                        ))
                        .collect(Collectors.toList());

                cardProductResponse.setVelocityProfiles(velocityProfileResponses);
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
        if (cardProduct.getVelocityProfileProducts() != null) {
            // Fetching associated Velocity profiles via VelocityProfileProduct mapping
            List<VelocityProfileResponse> velocityProfileResponses = cardProduct.getVelocityProfileProducts().stream()
                    .map(velocityProfileProduct -> new VelocityProfileResponse(
                            velocityProfileProduct.getVelocityProfile().getId(),
                            velocityProfileProduct.getVelocityProfile().getName()
                    ))
                    .collect(Collectors.toList());

            response.setVelocityProfiles(velocityProfileResponses);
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
        cardProduct.setPanStart(response.getPanStart());
        cardProduct.setPanEnd(response.getPanEnd());
        cardProduct.setKeySetId(response.getKeySetId());
        return cardProduct;
    }

    @Transactional
    public CardFeeResponse addCardProductFees(Long cardProductId, FeeProductRequest request) {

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

            FeeProductRequest feeProductRequest = new FeeProductRequest();
            feeProductRequest.setFees(jcardCardFeeIds);

            LoggerUtility.logInfo("addOrRemoveFee", "Sending addOrRemoveFee Request: " + feeProductRequest);

            restClient.defaultPut(url, feeProductRequest, new HashMap<>(), String.class);
            LoggerUtility.logInfo("addOrRemoveFee", "Successfully sent addOrRemoveFee request to Jcard.");
        } catch (Exception e) {
            LoggerUtility.logError("addOrRemoveFee", "Error sending request to Jcard: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error communicating with Jcard.");
        }

        try {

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

                feeProductRepository.saveAll(newFeeProducts);
            }
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Card Product Fee added Successfully");
        } catch (Exception e) {
            LoggerUtility.logError("addOrRemoveFee", "Database operation failed: " + e.getMessage());
            return CardFeeResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to process fee update.");
        }
    }

    @Transactional
    public VelocityProfileResponse addCardProductVP(Long cardProductId, VelocityProductRequest request) {

        CardProduct cardProduct = cardProductRepository.findCardProductById(cardProductId);
        if (cardProduct == null) {
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid card product id: " + cardProductId);
        }
        String url = addOrRemoveVP.replace("{{id}}", cardProduct.getJcardCardProductId().toString());
        LoggerUtility.logInfo("addCardProductVP", "Sending addCardProductVP request to Jcard. URL: " + url + ", Request: " + request.getVelocityProfiles());

        try {
            List<Long> jcardVPIds = new ArrayList<>();
            for (Long id : request.getVelocityProfiles()) {
                Long jcardVPId = velocityProfileRepository.findJcardVelocityProfileIdById(id);
                if (jcardVPId == null) {
                    return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid velocity profile Id: " + id);
                }
                jcardVPIds.add(jcardVPId);
            }

            VelocityProductRequest velocityProductRequest = new VelocityProductRequest();
            velocityProductRequest.setVelocityProfiles(jcardVPIds);

            LoggerUtility.logInfo("addCardProductVP", "Sending addCardProductVP Request: " + velocityProductRequest);

            restClient.defaultPut(url, velocityProductRequest, new HashMap<>(), String.class);
            LoggerUtility.logInfo("addCardProductVP", "Successfully sent addCardProductVP request to Jcard.");
        } catch (Exception e) {
            LoggerUtility.logError("addCardProductVP", "Error sending request to Jcard: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error communicating with Jcard.");
        }

        try {

            List<VelocityProfileProduct> newVelocityProfileProducts = new ArrayList<>();

            for (Long velocityProfileId : request.getVelocityProfiles()) {
                VelocityProfile velocityProfile = velocityProfileRepository.findVelocityProfileById(velocityProfileId);
                if (velocityProfile == null) {
                    return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Velocity Profile not found for id: " + velocityProfileId);
                }

                if (velocityProfileProductRepository.existsByCardProductAndVelocityProfile(cardProduct, velocityProfile)) {
                    return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED,
                            "Velocity Profile Product already exists for velocity profile id = " + velocityProfileId + " and card product id = " + cardProductId);
                }

                VelocityProfileProduct velocityProfileProduct = new VelocityProfileProduct(cardProduct, velocityProfile);
                velocityProfileProduct.setCreatedDate(LocalDateTime.now());
                newVelocityProfileProducts.add(velocityProfileProduct);

                velocityProfileProductRepository.saveAll(newVelocityProfileProducts);
            }
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "Card Product Velocity Profile added Successfully");
        } catch (Exception e) {
            LoggerUtility.logError("addCardProductVP", "Database operation failed: " + e.getMessage());
            return VelocityProfileResponse.fromCodeAndDescription(ResponseCode.FAILED, "Unable to process velocity profile update.");
        }
    }
}
