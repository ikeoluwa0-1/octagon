package com.coralpay.octoplus.service;

import com.coralpay.octoplus.model.TransactionRecord;
import com.coralpay.octoplus.model.Acceptor;
import org.apache.poi.ss.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.servlet.view.document.AbstractXlsView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class TransactionRecordsDownloadService extends AbstractXlsView {

    private static final int MAX_ROWS_PER_SHEET = 65535;

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font font = workbook.createFont();
        font.setFontName("Aptos Narrow");
        font.setFontHeightInPoints((short) 11);
        font.setBold(true);
        headerStyle.setFont(font);

        return headerStyle;
    }

    @Override
    protected void buildExcelDocument(Map<String, Object> model, @NotNull Workbook workbook, @NotNull HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<TransactionRecord> transactionRecords = (List<TransactionRecord>) model.get("list");

        response.addHeader("Content-Disposition",
                "attachment;filename=\"Transaction_Records_Report_" +
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xls\"");

        CellStyle headerStyle = createHeaderStyle(workbook);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        int serialNumber = 0;
        int sheetNumber = 1;
        Sheet sheet = createNewSheet(workbook, headerStyle, sheetNumber);

        for (TransactionRecord transactionRecord : transactionRecords) {
            if (sheet.getLastRowNum() >= MAX_ROWS_PER_SHEET - 1) {
                sheetNumber++;
                sheet = createNewSheet(workbook, headerStyle, sheetNumber);
            }

            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            addCellValue(row, 0, ++serialNumber);
            addCellValue(row, 1, transactionRecord.getId());
            addCellValue(row, 2, transactionRecord.getJcardId());
            addCellValue(row, 3, transactionRecord.getGroupId());
            addCellValue(row, 4, transactionRecord.getInstitutionId());
            addCellValue(row, 5, transactionRecord.getAccountType() != null ? transactionRecord.getAccountType().name() : "");
            addCellValue(row, 6, transactionRecord.getToken());
            addCellValue(row, 7, transactionRecord.getCardNo());
            addCellValue(row, 8, transactionRecord.getStan());
            addCellValue(row, 9, transactionRecord.getRrn());
            addCellValue(row, 10, transactionRecord.getTransactionAmount() != null ? transactionRecord.getTransactionAmount().toString() : "");
            addCellValue(row, 11, transactionRecord.getTransactionCurrency());
            addCellValue(row, 12, transactionRecord.getReconciliationAmount() != null ? transactionRecord.getReconciliationAmount().toString() : "");
            addCellValue(row, 13, transactionRecord.getReconciliationCurrency());
            addCellValue(row, 14, transactionRecord.getCardholderBillingAmount() != null ? transactionRecord.getCardholderBillingAmount().toString() : "");
            addCellValue(row, 15, transactionRecord.getCardholderBillingCurrency());
            addCellValue(row, 16, transactionRecord.getCashbackBillingAmount() != null ? transactionRecord.getCashbackBillingAmount().toString() : "");
            addCellValue(row, 17, transactionRecord.getCashbackBillingCurrency());
            addCellValue(row, 18, transactionRecord.getResponseCode());
            addCellValue(row, 19, transactionRecord.isForcePost() ? "True" : "False");
            addCellValue(row, 20, transactionRecord.getStatus() != null ? transactionRecord.getStatus().name() : "");
            addCellValue(row, 21, transactionRecord.getResponseMessage());
            addCellValue(row, 22, transactionRecord.getEventType() != null ? transactionRecord.getEventType().name() : "");
            addCellValue(row, 23, transactionRecord.getSourceAccount());
            addCellValue(row, 24, transactionRecord.getDestinationAccount());

            Acceptor acceptor = transactionRecord.getAcceptor();
            if (acceptor != null) {
                addCellValue(row, 25, acceptor.getName());
                addCellValue(row, 26, acceptor.getAddress());
                addCellValue(row, 27, acceptor.getPostalCode());
                addCellValue(row, 28, acceptor.getCity());
                addCellValue(row, 29, acceptor.getState());
                addCellValue(row, 30, acceptor.getCountry());
                addCellValue(row, 31, acceptor.getMid());
                addCellValue(row, 32, acceptor.getTid());
            }
            addCellValue(row, 33, transactionRecord.getLocalDate() != null ? transactionRecord.getLocalDate().format(dateFormatter) : "");
            addCellValue(row, 34, transactionRecord.getCaptureDate() != null ? transactionRecord.getCaptureDate().format(dateFormatter) : "");
            addCellValue(row, 35, transactionRecord.getCreatedAt() != null ? transactionRecord.getCreatedAt().format(dateFormatter) : "");
        }

        autoSizeColumns(sheet);
    }

    private Sheet createNewSheet(Workbook workbook, CellStyle headerStyle, int sheetNumber) {
        Sheet sheet = workbook.createSheet("Sheet" + sheetNumber);
        Row header = sheet.createRow(0);
        addHeaderCell(header, 0, "S/No", headerStyle);
        addHeaderCell(header, 1, "Transaction ID", headerStyle);
        addHeaderCell(header, 2, "JCard ID", headerStyle);
        addHeaderCell(header, 3, "Group ID", headerStyle);
        addHeaderCell(header, 4, "Institution ID", headerStyle);
        addHeaderCell(header, 5, "Account Type", headerStyle);
        addHeaderCell(header, 6, "Token", headerStyle);
        addHeaderCell(header, 7, "Card Number", headerStyle);
        addHeaderCell(header, 8, "STAN", headerStyle);
        addHeaderCell(header, 9, "RRN", headerStyle);
        addHeaderCell(header, 10, "Transaction Amount", headerStyle);
        addHeaderCell(header, 11, "Transaction Currency", headerStyle);
        addHeaderCell(header, 12, "Reconciliation Amount", headerStyle);
        addHeaderCell(header, 13, "Reconciliation Currency", headerStyle);
        addHeaderCell(header, 14, "Cardholder Billing Amount", headerStyle);
        addHeaderCell(header, 15, "Cardholder Billing Currency", headerStyle);
        addHeaderCell(header, 16, "Cashback Billing Amount", headerStyle);
        addHeaderCell(header, 17, "Cashback Billing Currency", headerStyle);
        addHeaderCell(header, 18, "Response Code", headerStyle);
        addHeaderCell(header, 19, "Force Post", headerStyle);
        addHeaderCell(header, 20, "Status", headerStyle);
        addHeaderCell(header, 21, "Response Message", headerStyle);
        addHeaderCell(header, 22, "Event Type", headerStyle);
        addHeaderCell(header, 23, "Source Account", headerStyle);
        addHeaderCell(header, 24, "Destination Account", headerStyle);
        addHeaderCell(header, 25, "Acceptor Name", headerStyle);
        addHeaderCell(header, 26, "Acceptor Address", headerStyle);
        addHeaderCell(header, 27, "Acceptor Postal Code", headerStyle);
        addHeaderCell(header, 28, "Acceptor City", headerStyle);
        addHeaderCell(header, 29, "Acceptor State", headerStyle);
        addHeaderCell(header, 30, "Acceptor Country", headerStyle);
        addHeaderCell(header, 31, "Acceptor MID", headerStyle);
        addHeaderCell(header, 32, "Acceptor TID", headerStyle);
        addHeaderCell(header, 33, "Local Date", headerStyle);
        addHeaderCell(header, 34, "Capture Date", headerStyle);
        addHeaderCell(header, 35, "Created At", headerStyle);

        return sheet;
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int j = 0; j <= 35; j++) {
            sheet.autoSizeColumn(j);
        }
    }

    //------------------------------- HELPER METHODS -------------------------------

    public static void addHeaderCell(Row header, int headerColumn, String headerName, CellStyle headerStyle) {
        Cell headerCell = header.createCell(headerColumn);
        headerCell.setCellValue(headerName);
        headerCell.setCellStyle(headerStyle);
    }

    public static void addCellValue(Row row, int cellColumn, Object cellValue) {
        Cell cell = row.createCell(cellColumn);
        if (cellValue == null) {
            cell.setCellValue("");
            return;
        }
        if (cellValue instanceof BigDecimal) {
            cell.setCellValue(((BigDecimal) cellValue).setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        } else if (cellValue instanceof Integer) {
            cell.setCellValue((Integer) cellValue);
        } else if (cellValue instanceof Long) {
            cell.setCellValue((Long) cellValue);
        } else {
            cell.setCellValue(cellValue.toString());
        }
    }
}
