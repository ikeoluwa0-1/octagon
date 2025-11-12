package com.coralpay.octoplus.service;

import com.coralpay.octoplus.config.CustomUserDetailsService;
import com.coralpay.octoplus.constants.ResponseCode;
import com.coralpay.octoplus.dto.request.TransactionRequest;
import com.coralpay.octoplus.dto.response.BalanceDto;
import com.coralpay.octoplus.dto.response.DashboardMetrics;
import com.coralpay.octoplus.dto.response.Response;
import com.coralpay.octoplus.dto.response.TransactionResponse;
import com.coralpay.octoplus.enums.AccountType;
import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.EventType;
import com.coralpay.octoplus.enums.Status;
import com.coralpay.octoplus.model.*;
import com.coralpay.octoplus.repository.ApprovalRequestRepository;
import com.coralpay.octoplus.repository.TransactionRecordRepository;
import com.coralpay.octoplus.util.DbUtil;
import com.coralpay.octoplus.util.LoggerUtility;
import com.coralpay.octoplus.util.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.*;


@Service
@RequiredArgsConstructor
public class TransactionService {

    private final FinancialInstitutionService financialInstitutionService;
    private final RestTemplate restTemplate;
    private final CustomUserDetailsService customUserDetailsService;
    private final ApprovalRequestRepository approvalRequestRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final ModelMapper modelMapper;
    private final RestClient restClient;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${use.mocked.response}")
    private boolean useMockResponse;

    @Value("${jcard.auth.token}")
    private String jcardAuthToken;

    public TransactionResponse processTransaction(TransactionRequest transactionRequest, String authToken) {
        TransactionResponse transactionResponse = validateProcessTransaction(transactionRequest, authToken);
        if (transactionResponse != null) {
            return transactionResponse;
        }
        try {
            handleDateTimeFields(transactionRequest);
            LoggerUtility.logInfo("ProcessTransaction", "Transaction request from JCARD: " + transactionRequest);

            if (transactionRequest.getTransactionAmount() != null) {
                BigDecimal approvalInKobo = transactionRequest.getTransactionAmount().divide(new BigDecimal("100"), 0, RoundingMode.DOWN);
                transactionRequest.setTransactionAmount(approvalInKobo);
                LoggerUtility.logInfo("processTransaction", "Converted JCard approvalAmount to Kobo: " + approvalInKobo);
            }

            // Extract the BIN (first 8 digits of the card number) from the card number
            String bin = transactionRequest.getCardNo().substring(0, 8);

            // Retrieve the Financial Institution details using the BIN
            FinancialInstitution financialInstitution = financialInstitutionService.getFinancialInstitutionByBin(bin);
            TransactionRecord existRrn = transactionRecordRepository.findByRrn(transactionRequest.getRrn()).orElse(null);
            if(existRrn != null) {
                return TransactionResponse.fromCodeAndDescription(ResponseCode.DUPLICATE_ENTITY, "Duplicate RRN");
            }

            // Validate that the financial institution and its webhook URL exist
            //seperate conditions
            if (financialInstitution == null || financialInstitution.getWebhookUrl() == null) {
                LoggerUtility.logInfo("processTransaction", "Missing financial institution or webhook URL for BIN: " + bin);
                return TransactionResponse.fromCodeAndDescription(
                        ResponseCode.GENERAL_ERROR, "Missing financial institution or webhook URL for BIN: " + bin);
            }

            if (!jcardAuthToken.equals(authToken)) {
                LoggerUtility.logInfo("processTransaction", "Failed JCard authentication attempt with token: " + authToken);
                return TransactionResponse.fromCodeAndDescription(
                        ResponseCode.GENERAL_ERROR, "Invalid financial institution authorization key for BIN: " + bin);
            }

            ModelMapper modelMapper = new ModelMapper();
            Converter<String, LocalDateTime> stringToLocalDateTimeConverter = ctx -> {
                if (ctx.getSource() == null) return null;
                try {
                    return LocalDateTime.parse(ctx.getSource());
                } catch (DateTimeParseException e) {
                    LoggerUtility.logError("processTransaction", "Invalid date format: " + ctx.getSource());
                    throw new IllegalArgumentException("Invalid date format: " + ctx.getSource(), e);
                }
            };

            modelMapper.typeMap(TransactionRequest.class, TransactionRecord.class).addMappings(mapper -> {
                mapper.using(stringToLocalDateTimeConverter).map(TransactionRequest::getLocalDate, TransactionRecord::setLocalDate);
                mapper.using(stringToLocalDateTimeConverter).map(TransactionRequest::getCaptureDate, TransactionRecord::setCaptureDate);
            });


            TransactionRecord transaction = modelMapper.map(transactionRequest, TransactionRecord.class);
            transaction.setJcardId(transactionRequest.getId());
            transaction.setInstitutionId(financialInstitution.getId());
            transaction.setStatus(Status.PENDING);
            transaction.setCreatedAt(LocalDateTime.now());

            transactionRecordRepository.save(transaction);

            String webhookUrl = financialInstitution.getWebhookUrl();
            LoggerUtility.logInfo("ProcessTransaction", "Transaction record sent to financial institution: " + transaction);
            TransactionResponse response = sendTransactionToBank(webhookUrl, transactionRequest, financialInstitution);
            LoggerUtility.logInfo("ProcessTransaction", "Transaction Response from financial institution: " + response);

            transactionRecordRepository.findByRrn(response.getRrn()).ifPresent(existingTransaction -> {
                    if ("success".equalsIgnoreCase(response.getResponseMessage())) {
                    existingTransaction.setStatus(Status.SUCCESSFUL);
                    } else {
                    existingTransaction.setStatus(Status.FAILED);
                    }
                    existingTransaction.setResponseCode(response.getResponseCode());
                    existingTransaction.setResponseMessage(response.getResponseMessage());
                    existingTransaction.setStatus(response.isSuccess() ? Status.SUCCESSFUL : Status.FAILED);
                transactionRecordRepository.save(existingTransaction);
            });

            LoggerUtility.logInfo("ProcessTransaction",
                    "Transaction record sent to financial institution: " + financialInstitution.getName() + " - " + transaction);
            return response;

        } catch (Exception e) {
            LoggerUtility.logError("processTransaction", "Error processing transaction: " + e.getMessage());
            return TransactionResponse.fromCodeAndDescription(
                    ResponseCode.GENERAL_ERROR, "Error processing transaction: " + e.getMessage());
        }
    }

    public Response paginatedTransactionRecords(Long institutionId, AccountType accountType, String token, String cardNo,
                                                EventType eventType, String stan, Status status, String rrn,
                                                LocalDateTime startDate, LocalDateTime endDate, int page,
                                                int pageSize) {
        Response response = new Response();

        if (institutionId == null) {
            LoggerUtility.logInfo("paginatedTransactionRecords", "Bad Request. Missing key field: institutionId");
            return new Response(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }

        LoggerUtility.logInfo("paginatedTransactionRecords", "Fetching Transaction Record list...");

        if (institutionId == 1) {
            institutionId = null;
        }

        try {
            Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "id"));

            LocalDateTime endNewDate = null;
            if (endDate != null) {
                endNewDate = endDate.with(LocalTime.MAX);
            }

            String first8 = null;
            String last4 = null;
            if (cardNo != null) {
                //cardNo = cardNo.length() <= 8 ? cardNo : cardNo.substring(0, 8);
                first8 = cardNo.length() >= 8 ? cardNo.substring(0, 8) : cardNo;
                last4 = cardNo.length() >= 4 ? cardNo.substring(cardNo.length() - 4) : cardNo;
            }

            Page<TransactionRecord> pagedResult = transactionRecordRepository.searchTransactions(
                    institutionId, accountType, token, first8, last4, eventType, stan, status, rrn, startDate, endNewDate, pageable);

            LoggerUtility.logInfo("paginatedTransactionRecords", "Transaction Record size is: " + pagedResult.getTotalElements());

            response.setCode(ResponseCode.SUCCESSFUL);
            response.setDescription("Transaction Records fetched successfully");
            response.setData(pagedResult);

        } catch (Exception ex) {
            LoggerUtility.logError("paginatedTransactionRecords", "Exception occurred: " + ex);
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching transaction records.");
        }

        return response;
    }

    public Response getTransactionDetailsById(Long transactionId) {
        Response response = new Response();
        try {
            Optional<TransactionRecord> transactionRecord = transactionRecordRepository.findById(transactionId);
            if (transactionRecord.isPresent()) {
                response.setCode(ResponseCode.SUCCESSFUL);
                response.setDescription("Transaction record fetched successfully.");
                response.setData(transactionRecord.get());
            } else {
                response.setCode(ResponseCode.ORIGINAL_NOT_FOUND);
                response.setDescription("Transaction record not found.");
            }
        } catch (Exception ex) {
            response.setCode(ResponseCode.FAILED);
            response.setDescription("An error occurred while fetching the transaction record.");
        }
        return response;
    }

    public List<TransactionRecord> getFilteredTransactionRecords(Long institutionId, String accountType, String token,
                                                                 String cardNo, String eventType, String stan,
                                                                 String status, String rrn, LocalDateTime startDate,
                                                                 LocalDateTime endDate) {

        LocalDateTime endNewDate = null;
        if (endDate != null) {
            endNewDate = endDate.with(LocalTime.MAX);
        }

        String first8 = null;
        String last4 = null;
        if (cardNo != null) {
            //cardNo = cardNo.length() <= 8 ? cardNo : cardNo.substring(0, 8);
            first8 = cardNo.length() >= 8 ? cardNo.substring(0, 8) : cardNo;
            last4 = cardNo.length() >= 4 ? cardNo.substring(cardNo.length() - 4) : cardNo;
        }

        try {
            User user = customUserDetailsService.getLoggedInUsername();
            ApprovalRequest auditTrail = new ApprovalRequest();
            auditTrail.setRequestType(ApprovalRequestType.DOWNLOAD_TRANSACTION);
            auditTrail.setInitiator(user.getFirstname() + " " + user.getLastname());
            auditTrail.setCreatedDate(LocalDateTime.now());
            auditTrail.setInstitutionId(user.getInstitutionId());
            approvalRequestRepository.save(auditTrail);
        } catch (Exception ex) {
            LoggerUtility.logError("getFilteredTransactionRecords", "Failed to save audit trail: " + ex.getMessage());
        }

        List<Object[]> rows = transactionRecordRepository.getFilteredTransactionRecords(
                institutionId, accountType, token, first8, last4, eventType, stan, status, rrn,
                startDate, endNewDate);

        List<TransactionRecord> results = new ArrayList<>();

        for (Object[] row : rows) {
            TransactionRecord record = new TransactionRecord();

            record.setId(DbUtil.toLong(row[0]));
            record.setJcardId(DbUtil.toLong(row[1]));
            record.setGroupId(DbUtil.toString(row[2]));
            record.setInstitutionId(DbUtil.toLong(row[3]));

            String accountTypeString = DbUtil.toString(row[4]);
            record.setAccountType(accountTypeString != null ? AccountType.valueOf(accountTypeString) : AccountType.UNKNOWN);

            record.setToken(DbUtil.toString(row[5]));
            String cardNoString = DbUtil.toString(row[6]);
            String firstEight = cardNoString.substring(0, 8);
            String lastFour = cardNoString.substring(cardNoString.length() - 4);
            record.setCardNo(firstEight + "******" + lastFour);
            record.setStan(DbUtil.toString(row[7]));
            record.setRrn(DbUtil.toString(row[8]));
            record.setTransactionAmount(DbUtil.toBigDecimal(row[9]));
            record.setTransactionCurrency(DbUtil.toString(row[10]));
            record.setReconciliationAmount(DbUtil.toBigDecimal(row[11]));
            record.setReconciliationCurrency(DbUtil.toString(row[12]));
            record.setCardholderBillingAmount(DbUtil.toBigDecimal(row[13]));
            record.setCardholderBillingCurrency(DbUtil.toString(row[14]));
            record.setCashbackBillingAmount(DbUtil.toBigDecimal(row[15]));
            record.setCashbackBillingCurrency(DbUtil.toString(row[16]));
            record.setResponseCode(DbUtil.toString(row[17]));
            record.setForcePost(DbUtil.toBoolean(row[18]));

            String statusString = DbUtil.toString(row[19]);
            record.setStatus(statusString != null ? Status.valueOf(statusString) : Status.PENDING);

            record.setResponseMessage(DbUtil.toString(row[20]));

            String eventTypeString = DbUtil.toString(row[21]);
            record.setEventType(eventTypeString != null ? EventType.valueOf(eventTypeString) : EventType.UNKNOWN);

            record.setSourceAccount(DbUtil.toString(row[22]));
            record.setDestinationAccount(DbUtil.toString(row[23]));

            Acceptor acceptor = new Acceptor();
            acceptor.setName(DbUtil.toString(row[24]));
            acceptor.setAddress(DbUtil.toString(row[25]));
            acceptor.setPostalCode(DbUtil.toString(row[26]));
            acceptor.setCity(DbUtil.toString(row[27]));
            acceptor.setState(DbUtil.toString(row[28]));
            acceptor.setCountry(DbUtil.toString(row[29]));
            acceptor.setMid(DbUtil.toString(row[30]));
            acceptor.setTid(DbUtil.toString(row[31]));
            record.setAcceptor(acceptor);

            record.setLocalDate(DbUtil.toLocalDateTime(row[32]));
            record.setCaptureDate(DbUtil.toLocalDateTime(row[33]));
            record.setCreatedAt(DbUtil.toLocalDateTime(row[34]));

            results.add(record);
        }
        return results;
    }

    private void handleDateTimeFields(TransactionRequest transactionRequest) {

        DateTimeFormatter isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");
        DateTimeFormatter localFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (transactionRequest.getLocalDate() != null && !transactionRequest.getLocalDate().isEmpty()) {
            transactionRequest.setLocalDate(parseDate(transactionRequest.getLocalDate(), isoFormatter, localFormatter));
        } else {
            transactionRequest.setLocalDate(LocalDateTime.now().toString());
        }

        if (transactionRequest.getCaptureDate() != null && !transactionRequest.getCaptureDate().isEmpty()) {
            transactionRequest.setCaptureDate(parseDate(transactionRequest.getCaptureDate(), isoFormatter, localFormatter));
        } else {
            transactionRequest.setCaptureDate(LocalDateTime.now().toString());
        }
    }

    private String parseDate(String dateStr, DateTimeFormatter isoFormatter, DateTimeFormatter localFormatter) {
        try {
            return OffsetDateTime.parse(dateStr, isoFormatter).toLocalDateTime().toString();
        } catch (DateTimeParseException e1) {
            try {
                return LocalDateTime.parse(dateStr, localFormatter).toString();
            } catch (DateTimeParseException e2) {
                throw new IllegalArgumentException("Invalid date format: " + dateStr, e2);
            }
        }
    }

    private TransactionResponse sendTransactionToBank(String webhookUrl, TransactionRequest request, FinancialInstitution financialInstitution) {
        try {
            if (useMockResponse) {
                return sendTransactionToBankMock(request);
            }

            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");

            if (financialInstitution.getAuthKey() != null && !financialInstitution.getAuthKey().isEmpty()) {
                headers.put("Authorization", financialInstitution.getAuthKey());
            }

            LoggerUtility.logInfo("sendTransactionToBank", "Request URL: " + webhookUrl);

            TransactionResponse response = restClient.sendTransactionApi(webhookUrl, request, headers);
            LoggerUtility.logInfo("sendTransactionToBank", "Response body: " + response);

            if (response != null && response.getApprovalAmount() != null) {
                BigDecimal approvalInNaira = response.getApprovalAmount()
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
                response.setApprovalAmount(approvalInNaira);
            }
            return response;

        } catch (Exception e) {
            LoggerUtility.logError("sendTransactionToBank", "Error sending transaction to bank at webhook URL: " + webhookUrl + ". Error: " + e.getMessage());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.GENERAL_ERROR, "Error sending transaction to bank: " + e.getMessage());
        }
    }

    private TransactionResponse sendTransactionToBankMock(TransactionRequest request) {
        TransactionResponse response = new TransactionResponse();

        String currency = request.getTransactionCurrency();
        BigDecimal requestAmount = request.getTransactionAmount();
        String approvalCode = String.format("%06d", (int) (Math.random() * 1_000_000));
        BigDecimal approvalAmount = new BigDecimal(String.valueOf(requestAmount)).add(BigDecimal.valueOf(200));

        BalanceDto balanceDto = new BalanceDto();
        balanceDto.setCurrency(currency);
        balanceDto.setAmount(BigDecimal.valueOf(100000));

        response.setRrn(request.getRrn());

        // Simulate success or failure based on request amount
        if (useMockResponse && requestAmount != null && requestAmount.compareTo(BigDecimal.valueOf(50000)) > 0) {
            LoggerUtility.logInfo("sendTransactionToBankMock",
                    "Simulator response: Transaction failed for RRN " + request.getRrn() +
                            " due to 'Usage Limit Reached'. Request amount: " + requestAmount);
                response.setResponseCode("1817");
                response.setResponseMessage("Transaction failed: Usage Limit Reached");
                response.setSuccess(false);
        } else {
            LoggerUtility.logInfo("sendTransactionToBankMock",
                    "Simulator response: Transaction succeeded for RRN " + request.getRrn() +
                            " with approval code: " + approvalCode + ", Request amount: " + requestAmount);
            response.setResponseCode("0000");
            response.setResponseMessage("success");
            response.setAvailableBalance(balanceDto);
            response.setLedgerBalance(balanceDto);
            response.setSuccess(true);
            response.setApprovalCode(approvalCode);
            response.setApprovalAmount(approvalAmount);
        }
        return response;
    }

    private TransactionResponse validateProcessTransaction(TransactionRequest request, String authToken) {
        if (authToken == null || authToken.isEmpty()) {
            LoggerUtility.logInfo("processTransaction", "Invalid or Missing Authorization Token in request header");
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "authToken is required");
        }
        if (request == null) {
            LoggerUtility.logInfo("processTransaction", "Request cannot be null");
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Request cannot be null");
        }

        if (request.getTransactionAmount() == null || request.getTransactionAmount().compareTo(BigDecimal.ZERO) <= 0) {
            LoggerUtility.logInfo("processTransaction", "Transaction Amount must be greater than zero " + request.getTransactionAmount());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.INVALID_AMOUNT, "Transaction Amount must be greater than zero ");
        }

        if (request.getTransactionCurrency() == null || request.getTransactionCurrency().isEmpty()) {
            LoggerUtility.logInfo("processTransaction", "Transaction Currency cannot be empty " + request.getTransactionCurrency());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Transaction Currency cannot be empty ");
        }

        if (request.getCardNo() == null || request.getCardNo().length() < 16 || request.getCardNo().length() > 19) {
            LoggerUtility.logInfo("processTransaction", "Card number must be between 16 and 19 digits long: " + request.getCardNo());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "Card number must be between 16 and 19 digits long");
        }

        if (request.getStan() == null || request.getStan().isEmpty()) {
            LoggerUtility.logInfo("processTransaction", "STAN cannot be null or empty" + request.getStan());
            return TransactionResponse.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "STAN cannot be null or empty");
        }
        return null;
    }

    public DashboardMetrics getDashboardMetrics(Long institutionId) {
        DashboardMetrics dashboardMetrics = new DashboardMetrics();

        if (institutionId == null) {
            LoggerUtility.logInfo("getDashboardMetrics", "Bad Request. Missing key field: institutionId");
            return DashboardMetrics.fromCodeAndDescription(ResponseCode.MISSING_FIELDS, "institutionId is required");
        }

        LocalDateTime today = LocalDate.now().atStartOfDay();
        LocalDateTime startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        int currentYear = today.getYear();
        int currentMonth = today.getMonthValue();

        if (institutionId == 1) {
            institutionId = null;
        }

        // Total Amount Successful Today
        try {
            BigDecimal total = transactionRecordRepository.getTotalSuccessfulToday(today, institutionId);
            if (total != null){
                dashboardMetrics.setTotalSuccessfulToday(total.setScale(2, RoundingMode.HALF_UP));
            } else{
                dashboardMetrics.setTotalSuccessfulToday(BigDecimal.valueOf(0).setScale(2, RoundingMode.HALF_UP));
            }
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating TotalSuccessfulToday");
            e.printStackTrace();
        }

        // Successful Today Count
        try {
            Long count = transactionRecordRepository.getSuccessfulTodayCount(today, institutionId);
            dashboardMetrics.setSuccessfulTodayCount(count != null ? count : 0L);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating SuccessfulTodayCount");
            e.printStackTrace();
        }

        // Total Amount Failed Today
        try {
            BigDecimal total = transactionRecordRepository.getTotalFailedToday(today, institutionId);
            if (total != null){
                dashboardMetrics.setTotalFailedToday(total.setScale(2, RoundingMode.HALF_UP));
            } else{
                dashboardMetrics.setTotalFailedToday(BigDecimal.valueOf(0).setScale(2, RoundingMode.HALF_UP));
            }
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating TotalFailedToday");
            e.printStackTrace();
        }

        // Failed Today Count
        try {
            Long count = transactionRecordRepository.getFailedTodayCount(today, institutionId);
            dashboardMetrics.setFailedTodayCount(count != null ? count : 0L);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating FailedTodayCount");
            e.printStackTrace();
        }

        //Daily Success Trend
        try {
            Map<DayOfWeek, BigDecimal> dailySuccessTrend = new EnumMap<>(DayOfWeek.class);
            for (DayOfWeek day : DayOfWeek.values()) {
                int sqlDay = (day.getValue() % 7) + 1;
                BigDecimal total = transactionRecordRepository.sumAmountByDayOfWeekAndStatus(sqlDay, startOfWeek, endOfWeek, institutionId);
                if (total != null){
                    dailySuccessTrend.put(day, total.setScale(2, RoundingMode.HALF_UP));
                } else {
                    dailySuccessTrend.put(day, new BigDecimal(0).setScale(2, RoundingMode.HALF_UP));
                }
            }
            dashboardMetrics.setDailySuccessTrend(dailySuccessTrend);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating DailySuccessTrend");
            e.printStackTrace();
        }

        //Weekly Success Trend
        try {
            Map<String, BigDecimal> weeklySuccessTrend = new HashMap<>();
            for (int week = 1; week <= 5; week++) {
                BigDecimal total = transactionRecordRepository.sumAmountByWeekOfMonthAndStatus(week, currentYear, currentMonth, institutionId);
                if (total != null){
                    weeklySuccessTrend.put("Week " + week, total.setScale(2, RoundingMode.HALF_UP));
                } else {
                    weeklySuccessTrend.put("Week " + week, new BigDecimal(0).setScale(2, RoundingMode.HALF_UP));
                }
            }
            dashboardMetrics.setWeeklySuccessTrend(weeklySuccessTrend);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating WeeklySuccessTrend");
            e.printStackTrace();
        }

        //Weekly Failure Trend
        try {
            Map<String, BigDecimal> weeklyFailedTrend = new HashMap<>();
            for (int week = 1; week <= 5; week++) {
                BigDecimal total = transactionRecordRepository.sumAmountByWeekOfMonthAndFailedStatuses(week, currentYear, currentMonth, institutionId);
                if (total != null){
                    weeklyFailedTrend.put("Week " + week, total.setScale(2, RoundingMode.HALF_UP));
                } else {
                    weeklyFailedTrend.put("Week " + week, new BigDecimal(0).setScale(2, RoundingMode.HALF_UP));
                }
            }
            dashboardMetrics.setWeeklyFailureTrend(weeklyFailedTrend);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating WeeklyFailureTrend");
            e.printStackTrace();
        }

        try {
            Long totalTransactionCount = transactionRecordRepository.countTransactionsByInstitutionId(institutionId);
            dashboardMetrics.setTotalTransactionCount(totalTransactionCount);
        } catch (Exception e) {
            LoggerUtility.logError("getDashboardMetrics", "Error calculating TotalTransactionCount");
            e.printStackTrace();
        }

        dashboardMetrics.setResponseCode(ResponseCode.SUCCESSFUL);
        dashboardMetrics.setResponseMessage("Record fetched successfully");

        return dashboardMetrics;
    }
}
