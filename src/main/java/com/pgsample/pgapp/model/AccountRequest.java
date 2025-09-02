package com.pgsample.pgapp.model;


import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountRequest {
    private String accountId;
    private BigDecimal balance;
}