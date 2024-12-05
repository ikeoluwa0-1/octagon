package com.coralpay.octoplus.dto.request;

import com.coralpay.octoplus.enums.FeeType;
import lombok.*;

import java.math.BigDecimal;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Fee {
        private String currency;
        private BigDecimal amount;
        private FeeType type;
}
