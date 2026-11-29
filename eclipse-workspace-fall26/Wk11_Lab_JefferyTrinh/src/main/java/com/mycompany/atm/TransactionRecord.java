package com.mycompany.atm;

import java.math.BigDecimal;

public class TransactionRecord
{
    private long transactionId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String transactionTime;

    public TransactionRecord(
            long transactionId,
            String transactionType,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String transactionTime)
    {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId()
    {
        return transactionId;
    }

    public String getTransactionType()
    {
        return transactionType;
    }

    public BigDecimal getAmount()
    {
        return amount;
    }

    public BigDecimal getBalanceAfter()
    {
        return balanceAfter;
    }

    public String getTransactionTime()
    {
        return transactionTime;
    }
}