package com.coralpay.octoplus.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ToggleStatusRequest {
	private Long id;
	private Boolean isActive;
}
