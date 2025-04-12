package com.coralpay.octoplus.dto.response;

import com.coralpay.octoplus.enums.ApprovalRequestType;
import com.coralpay.octoplus.enums.ApprovalStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ApprovalResponseDto {
	private String responseCode;
	private String responseMessage;
	private Long id;
	@Enumerated(EnumType.STRING)
	private ApprovalRequestType requestType;
	private Object requestPayload;
	private String initiator;
	private String authorizer;
	@Enumerated(EnumType.STRING)
	private ApprovalStatus status;
	private String rejectionReason;
	private Long institutionId;
	private LocalDateTime createdDate;
	private LocalDateTime updatedDate;
	private List<ApprovalResponseDto> approvalResponse;

	public static ApprovalResponseDto fromCodeAndDescription(String code, String description) {
		ApprovalResponseDto approvalResponseDto = new ApprovalResponseDto();
		approvalResponseDto.setResponseCode(code);
		approvalResponseDto.setResponseMessage(description);
		return approvalResponseDto;
	}

}
