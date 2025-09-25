package com.ewallet.service.dto;

import com.ewallet.service.constants.TrxStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder(toBuilder = true)
public class TransactionResponse {

      private TrxStatus status;

      @JsonProperty("transaction_id")
      private Long transactionId;

      @JsonProperty("new_balance")
      private BigDecimal newBalance;

      private String message;

      @JsonIgnore
      private int httpCode;
}
