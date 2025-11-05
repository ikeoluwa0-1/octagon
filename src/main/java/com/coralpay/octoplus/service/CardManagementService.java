package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.*;
import com.coralpay.octoplus.dto.response.*;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.model.ApprovalRequest;
import com.coralpay.octoplus.model.FinancialInstitution;
import com.coralpay.octoplus.model.User;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.CardProductRepository;
import com.coralpay.octoplus.repository.FinancialInstitutionRepository;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CardManagementService {

    private final RestClient restClient;
    private final RestTemplate restTemplate;

    private final FinancialInstitutionRepository financialInstitutionRepository;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final CardProductRepository cardProductRepository;

    private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList("application/vnd.ms-excel", "text/csv",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");


    @Value("${create.card.url}")
    private String cardApiUrl;

    @Value("${activate.card.url}")
    private String activateCardUrl;

    @Value("${card.renew.url}")
    private String renewCardUrl;

    @Value("${card.reset.pin.url}")
    private String resetPinUrl;

    @Value("${card.balance.url}")
    private String cardBalanceUrl;

    @Value("${get.all.cards.url}")
    private String getAllCardsUrl;

    @Value("${update.card.state.url}")
    private String updateStateUrl;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.max-size}")
    private long maxFileSize;

    @Value("${sftp.host}")
    private String sftpHost;

    @Value("${sftp.port}")
    private int sftpPort;

    @Value("${sftp.user}")
    private String sftpUser;

    @Value("${sftp.password}")
    private String sftpPassword;

    @Value("${sftp.upload-dir}")
    private String sftpUploadDir;

    @Value("${sftp.processed-dir}")
    private String sftpProcessedDir;

    @Value("${sftp.unprocessed-dir}")
    private String sftpUnprocessedDir;

    @Value("${file.same-server}")
    private Boolean sameServer;

    @Value("${get.card.url}")
    private String getCardApiUrl;

    public CreateCardResponse createCard(CreateCardRequest request) {
        if (request.getBin() == null || request.getBin().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Bin is required");
        }
        if (!request.getBin().matches("^[0-9]{8}$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Bin must be an 8-digit number");
        }
        if (request.getCardHolder() == null || request.getCardHolder().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card holder is required");
        }
        if (request.getCardProduct() == null || request.getCardProduct().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Product is required");
        }
        if (!request.getServiceCode().matches("^[0-9]{3}$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Service Code must be a 3-digit number");
        }
        if (request.getExpiration() == null || request.getExpiration().isEmpty()) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Expiration date is required");
        }
        if (!request.getExpiration().matches("^([0-9]{4}(0[0-9]|1[0-2]))$")) {
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Expiration date must be in the format MMYY");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService", "Sending request to create card: " + request);

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            LoggerUtility.logInfo("CardManagementService","Request URL: {}" + cardApiUrl);


            CreateCardResponse response = restClient.createCardApi(cardApiUrl, request, headers);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while creating card: " + e);
            return CreateCardResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to create card: " + e.getMessage());
        }
    }

    public CardUpdateResponse activateCard(String token) {
        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }

        try {
            String url = String.format(activateCardUrl, token); // Using token in URL path
            LoggerUtility.logInfo("CardManagementService", "Sending request to activate card: " + url);
            LoggerUtility.logInfo("CardManagementService", "Activating card with token: " + token);

            CardUpdateResponse response = restClient.updateCardApi(url, null, new HashMap<>());
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while activating card: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to activate card: " + e.getMessage());
        }
    }

    public CardUpdateResponse renewCard(String token, CardRenewRequest request) {
        if (request.getRenewReason() == null || request.getRenewReason().isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Renew reason is required");
        }

        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService", "Renewing card with token: " + token + " and reason: " + request.getRenewReason());

            JSONObject requestBody = new JSONObject();
            requestBody.put("renewReason", request.getRenewReason());

            String url = String.format(renewCardUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Sending request to renew card: " + url);

            CardUpdateResponse response = restClient.updateCardApi(url, requestBody.toString(), new HashMap<>());

            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while renewing card: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to renew card: " + e.getMessage());
        }
    }

    public CardUpdateResponse resetPin(String token, CardResetPinRequest request) {
        if (request.getPin() == null || request.getPin().isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "New PIN is required");
        }

        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);
            LoggerUtility.logInfo("CardManagementService","Request URL: {}" + resetPinUrl);
            LoggerUtility.logInfo("CardManagementService", "Resetting card pin: " + token + " and pin: " + request.getPin());

            JSONObject requestBody = new JSONObject();
            requestBody.put("pin", request.getPin());

            String url = String.format(resetPinUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Resetting PIN for card token: "  + url);

            CardUpdateResponse response = restClient.updateCardApi(url, requestBody.toString(), new HashMap<>());
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while resetting card PIN: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to reset card PIN: " + e.getMessage());
        }
    }

    public CardBalanceResponse cardBalance(String token) {
        if (token == null || token.isEmpty()) {
            return CardBalanceResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }

        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching balance for card token: " + token);

            String url = String.format(cardBalanceUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            CardBalanceResponse response = restClient.get(url, CardBalanceResponse.class);
            LoggerUtility.logInfo("CardManagementService", "fetching response: " + response);

            if (response != null && ResponseCode.SUCCESSFUL.equals(response.getResponseCode())) {
                LoggerUtility.logInfo("CardManagementService", "Balance retrieved successfully: " + response);
                return response;
            } else {
                LoggerUtility.logInfo("CardManagementService", "Failed to retrieve card balance: " + response);
                return CardBalanceResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to retrieve card balance: Unexpected response");
            }

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching card balance: " + e.getMessage());
            return CardBalanceResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to retrieve card balance: " + e.getMessage());
        }
    }

    public GetCardsResponse getAllCards(GetCardsRequest getCardsRequest) {
        if (getCardsRequest.getStartEmbossingDate() == null) {
            return GetCardsResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Start Embossing Date is required");
        }
        if (getCardsRequest.getEndEmbossingDate() == null) {
            return GetCardsResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "End Embossing Date is required");
        }

        String startEmbossingDate = getCardsRequest.getStartEmbossingDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String endEmbossingDate = getCardsRequest.getEndEmbossingDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        long limit = getCardsRequest.getLimit() != null ? getCardsRequest.getLimit() : 10;
        long offset = getCardsRequest.getOffset() != null ? getCardsRequest.getOffset() : 0;

        String url = getAllCardsUrl + "?startEmbossingDate=" + startEmbossingDate +
                "&endEmbossingDate=" + endEmbossingDate +
                "&limit=" + limit + "&offset=" + offset;

        LoggerUtility.logInfo("CardManagementService", "Request URL: {}" + url);

        Map<String, String> headers = new HashMap<>();

        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching all cards from third-party API");

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            LoggerUtility.logInfo("CardManagementService", "Response body: {}" + response);

            ObjectMapper objectMapper = new ObjectMapper();
            GetCardsResponse getCardsResponse = objectMapper.readValue(response.getBody(), GetCardsResponse.class);

            if (getCardsResponse == null) {
                LoggerUtility.logError("sendTransactionToBank", "Received null response from bank at webhook URL: " + url);
                return GetCardsResponse.fromCodeAndDescription(ResponseCode.FAILED, "Received null response from API service");
            }

            LoggerUtility.logInfo("CardManagementService", "Cards retrieved successfully: " + getCardsResponse);

            LoggerUtility.logInfo("CardManagementService", "Parsed cards successfully");
            return getCardsResponse;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching all cards: " + e.getMessage());
            return GetCardsResponse.fromCodeAndDescription(ResponseCode.FAILED, "Error fetching all cards: " + e.getMessage());
        }
    }

    public CardUpdateResponse updateState(String token, UpdateStatusRequest request) {
        if (token == null || token.isEmpty()) {
            return CardUpdateResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }

        LoggerUtility.logInfo("CardManagementService", "Request body: {}" + request);

        List<String> validCardStates = Arrays.asList(
                "nonactivated", "active", "suspended", "lost", "stolen",
                "fraud", "compliance", "debt", "created", "issued",
                "deleted", "expired", "cancelled"
        );

        if (!validCardStates.contains(request.getCardState())) {
            LoggerUtility.logError("CardManagementService", "Invalid card state: " + request.getCardState());
            return CardUpdateResponse.fromCodeAndDescription(
                    ResponseCode.REQUESTED_FUNCTION_NOT_SUPPORTED,
                    "Invalid card state: " + request.getCardState()
            );
        }

        try {
            String url = String.format(updateStateUrl, token);
            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            // Construct the request body
            JSONObject requestBody = new JSONObject();
            requestBody.put("cardState", request.getCardState());

            LoggerUtility.logInfo("CardManagementService", "Updating Card State for card token: " + token);

            Map<String, String> headers = new HashMap<>();

            // Make the HTTP PUT request
            CardUpdateResponse apiResponse = restClient.updateCardApi(url, requestBody.toString(), headers);
            LoggerUtility.logInfo("CardManagementService", "Response body: " + apiResponse);

            return apiResponse;


        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while updating card state: " + e.getMessage());
            return CardUpdateResponse.fromCodeAndDescription(
                    ResponseCode.FAILED,
                    "Failed to update card state: " + e.getMessage()
            );
        }
    }

    public CardUploadResponse uploadFile(MultipartFile file, Long institutionId) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return CardUploadResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "File is empty");
            }

            // Validate file size
            if (file.getSize() > maxFileSize) {
                return CardUploadResponse.fromCodeAndDescription(ResponseCode.CONFIGURATION_ERROR, "File size exceeds limit 500MB");
            }

            // Validate file type
            if (!ALLOWED_FILE_TYPES.contains(file.getContentType())) {
                return CardUploadResponse.fromCodeAndDescription(ResponseCode.CONFIGURATION_ERROR, "Invalid file type " + file.getContentType());
            }

            if (institutionId == null)  CardUploadResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
            FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(institutionId);
            if (financialInstitution == null) {
                return CardUploadResponse.fromCodeAndDescription(ResponseCode.FAILED, "Invalid institutionId " + institutionId);
            }
//            List<Long> cardProductIds = cardProductRepository.findCardProductIdsByInstitutionId(financialInstitution.getId());
//            if (cardProductIds == null) {
//                return CardUploadResponse.fromCodeAndDescription(ResponseCode.FAILED, "No Card Product belongs to this institution " + institutionId);
//            }

            // Normalize file name
            String fileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
//            String cardProductIdPattern = cardProductIds.stream()
//                    .map(String::valueOf)
//                    .collect(Collectors.joining("|"));
            if (!isValidFileName(fileName, financialInstitution.getInstitutionCode())) {
                return CardUploadResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Invalid file name: " + fileName);
            }

            if (sameServer) {
                // Ensure directory exists
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Check for duplicate file
                Path destinationPath = uploadPath.resolve(fileName);
                if (Files.exists(destinationPath)) {
                    return CardUploadResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_ENTITY, "File already exists: " + fileName);
                }

                // Save file
                Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);
            } else {
                CardUploadResponse sftpResponse = uploadFileToSFTP(file.getBytes(), fileName);
                if (sftpResponse != null) {
                    return sftpResponse;
                }
            }
            return CardUploadResponse.fromCodeAndDescription(ResponseCode.SUCCESSFUL, "File uploaded successfully: " + fileName);

        } catch (Exception e) {
            return CardUploadResponse.fromCodeAndDescription(ResponseCode.FAILED, "File upload failed: " + e.getMessage());
        }
    }

    private boolean isValidFileName(String fileName, String institutionCode) {
        // Get today's date in the format DDMMYYYY
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        // Corrected regex pattern
        String pattern = "^" + institutionCode + "_" + today + "_[A-Z]+(\\.(xlsx|xls|csv))?$";

        return fileName.matches(pattern);
    }

    private CardUploadResponse uploadFileToSFTP(byte[] fileData, String fileName) throws Exception {
        Session session = createSftpSession();

        ChannelSftp channelSftp = (ChannelSftp) session.openChannel("sftp");
        channelSftp.connect();
        channelSftp.cd(sftpUploadDir);

        // Check if the file already exists
        try {
            channelSftp.lstat(fileName); // If this succeeds, file exists
            return CardUploadResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_ENTITY, "File already exists on SFTP: " + fileName);
        } catch (SftpException e) {
            if (e.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                throw e; // Rethrow any unexpected SFTP exception
            }
        }

        // Proceed with upload since file does not exist
        channelSftp.put(new ByteArrayInputStream(fileData), fileName);

        closeSftpConnection(channelSftp, session);

        return null; // No issues, return null so caller knows it's a success
    }

    public Response searchProcessedFiles(Long id, int page, int pageSize) {
        Response response = new Response();
        List<CardFileResponse> fileList = new ArrayList<>();
        Session session = null;
        ChannelSftp channelSftp = null;

        FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(id);
        if (financialInstitution == null) {
            return new Response(ResponseCode.FAILED, "Invalid institutionId: " + id);
        }

        try {
            session = createSftpSession();
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            // Navigate to the directory and list files
            channelSftp.cd(sftpProcessedDir);
            Vector<ChannelSftp.LsEntry> fileListEntries = channelSftp.ls(".");

            fileList = fileListEntries.stream()
                    .filter(entry -> !entry.getAttrs().isDir() && entry.getFilename().contains(financialInstitution.getName()))
                    .map(entry -> new CardFileResponse(
                            //sftpBaseDir + "/" + entry.getFilename(),
                            entry.getFilename(),
                            entry.getAttrs().getMtimeString() // Unix timestamp format
                    ))
                    .toList(); // Use `.toList()` instead of `.collect(Collectors.toList())` (Java 16+)

            int total = fileList.size();
            int fromIndex = Math.min(page * pageSize, total);
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<CardFileResponse> paginatedFiles = fileList.subList(fromIndex, toIndex);

            Page<CardFileResponse> pagedResult = new PageImpl<>(paginatedFiles, PageRequest.of(page, pageSize), total);

            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Processed Files fetched successfully");
            response.setData(pagedResult);
        } catch (SftpException | JSchException e) {
            e.printStackTrace();
            LoggerUtility.logError("searchProcessedFiles", "Exception occurred: " + e.getMessage());
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching Processed Files.");
        } finally {
            closeSftpConnection(channelSftp, session);
        }
        return response;
    }

    public ResponseEntity<InputStreamResource> downloadProcessedFile(String fileName) {
        Session session = null;
        ChannelSftp channelSftp = null;

        try {
            session = createSftpSession();
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            String filePath = sftpProcessedDir.endsWith("/") ? sftpProcessedDir + fileName : sftpProcessedDir + "/" + fileName;
            InputStream fileInputStream = channelSftp.get(filePath); // Get file as stream

            try {
                User user = customUserDetailsService.getLoggedInUsername();
                ApprovalRequest auditTrail = new ApprovalRequest();
                auditTrail.setRequestType(ApprovalRequestType.DOWNLOAD_FILE);
                auditTrail.setInitiator(user.getFirstname() + " " + user.getLastname());
                auditTrail.setCreatedDate(LocalDateTime.now());
                auditTrail.setInstitutionId(user.getInstitutionId());
                approvalRequestRepository.save(auditTrail);
            } catch (Exception ex) {
                LoggerUtility.logError("downloadProcessedFile", "Failed to save audit trail: " + ex.getMessage());
            }

            // Set HTTP response headers
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(fileInputStream));

        } catch (SftpException e) {
            System.err.println("SFTP Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (JSchException e) {
            System.err.println("JSch Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }

    public Response searchUnprocessedFiles(Long id, int page, int pageSize) {
        Response response = new Response();
        List<CardFileResponse> fileList = new ArrayList<>();
        Session session = null;
        ChannelSftp channelSftp = null;

        FinancialInstitution financialInstitution = financialInstitutionRepository.findFinancialInstitutionById(id);
        if (financialInstitution == null) {
            return new Response(ResponseCode.FAILED, "Invalid institutionId: " + id);
        }

        try {
            session = createSftpSession();
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            // Navigate to the directory and list files
            channelSftp.cd(sftpUnprocessedDir);
            Vector<ChannelSftp.LsEntry> fileListEntries = channelSftp.ls(".");

            fileList = fileListEntries.stream()
                    .filter(entry -> !entry.getAttrs().isDir() && entry.getFilename().contains(financialInstitution.getName()))
                    .map(entry -> new CardFileResponse(
                            //sftpBaseDir + "/" + entry.getFilename(),
                            entry.getFilename(),
                            entry.getAttrs().getMtimeString() // Unix timestamp format
                    ))
                    .toList(); // Use `.toList()` instead of `.collect(Collectors.toList())` (Java 16+)

            int total = fileList.size();
            int fromIndex = Math.min(page * pageSize, total);
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<CardFileResponse> paginatedFiles = fileList.subList(fromIndex, toIndex);

            Page<CardFileResponse> pagedResult = new PageImpl<>(paginatedFiles, PageRequest.of(page, pageSize), total);

            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Unprocessed Files fetched successfully");
            response.setData(pagedResult);
        } catch (SftpException | JSchException e) {
            e.printStackTrace();
            LoggerUtility.logError("searchUnprocessedFiles", "Exception occurred: " + e.getMessage());
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching Unprocessed Files.");
        } finally {
            closeSftpConnection(channelSftp, session);
        }
        return response;
    }

    public ResponseEntity<InputStreamResource> downloadUnprocessedFile(String fileName) {
        Session session = null;
        ChannelSftp channelSftp = null;

        try {
            session = createSftpSession();
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            String filePath = sftpUnprocessedDir.endsWith("/") ? sftpUnprocessedDir + fileName : sftpUnprocessedDir + "/" + fileName;
            InputStream fileInputStream = channelSftp.get(filePath); // Get file as stream

            try {
                User user = customUserDetailsService.getLoggedInUsername();
                ApprovalRequest auditTrail = new ApprovalRequest();
                auditTrail.setRequestType(ApprovalRequestType.DOWNLOAD_FILE);
                auditTrail.setInitiator(user.getFirstname() + " " + user.getLastname());
                auditTrail.setCreatedDate(LocalDateTime.now());
                auditTrail.setInstitutionId(user.getInstitutionId());
                approvalRequestRepository.save(auditTrail);
            } catch (Exception ex) {
                LoggerUtility.logError("downloadUnprocessedFile", "Failed to save audit trail: " + ex.getMessage());
            }

            // Set HTTP response headers
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(fileInputStream));

        } catch (SftpException e) {
            System.err.println("SFTP Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (JSchException e) {
            System.err.println("JSch Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }

    public CardStatusResponse cardState(String token) {

        if (token == null || token.isEmpty()) {
            return CardStatusResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card Token is required");
        }
        try {
            LoggerUtility.logInfo("CardManagementService", "Fetching card state with token: " + token);
            String url = String.format(getCardApiUrl, token);

            LoggerUtility.logInfo("CardManagementService", "Sending request to get card state: " + url);

            CardStatusResponse response = restClient.get(url, CardStatusResponse.class);
            LoggerUtility.logInfo("CardManagementService", "Request URL: " + url);

            return response;

        } catch (Exception e) {
            LoggerUtility.logError("CardManagementService", "Error encountered while fetching card state: " + e.getMessage());
            return CardStatusResponse.fromCodeAndDescription(ResponseCode.FAILED, "Failed to get card state: " + e.getMessage());
        }
    }

    private Session createSftpSession() throws JSchException {
        JSch jsch = new JSch();
        Session session = jsch.getSession(sftpUser, sftpHost, sftpPort);
        session.setPassword(sftpPassword);
        session.setConfig("StrictHostKeyChecking", "no"); // Disable host key checking
        session.connect();
        return session;
    }

    private void closeSftpConnection(ChannelSftp channelSftp, Session session) {
        if (channelSftp != null && channelSftp.isConnected()) {
            channelSftp.disconnect();
        }
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
    }
}

