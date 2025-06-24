package com.psi.Bijuli_Workspace.dto.nepalpay;

import java.math.BigDecimal;

public class TransactionDetailDto {
    private String sessionSrlNo;
    private String recDate;
    private String instructionId;
    private String nQrTxnId;
    private String acquirerId;
    private String issuerId;
    private String network;
    private String issuerNetwork;
    private BigDecimal amount;
    private BigDecimal interchangeFee;
    private BigDecimal transactionFee;
    private String debitStatus;
    private String creditStatus;
    private String payerName;
    private String tranType;
    private String payerMobileNumber;
    private String merchantName;
    private String merchantTxnRef;
    private String terminal;
    private String merchantBillNo;
    private String instrument;
    private String validationTraceId;
    private String merchantPan;
    private String nfcTxnId;

    // Default constructor
    public TransactionDetailDto() {
    }

    // Getters and setters
    public String getSessionSrlNo() {
        return sessionSrlNo;
    }

    public void setSessionSrlNo(String sessionSrlNo) {
        this.sessionSrlNo = sessionSrlNo;
    }

    public String getRecDate() {
        return recDate;
    }

    public void setRecDate(String recDate) {
        this.recDate = recDate;
    }

    public String getInstructionId() {
        return instructionId;
    }

    public void setInstructionId(String instructionId) {
        this.instructionId = instructionId;
    }

    public String getNQrTxnId() {
        return nQrTxnId;
    }

    public void setNQrTxnId(String nQrTxnId) {
        this.nQrTxnId = nQrTxnId;
    }

    public String getAcquirerId() {
        return acquirerId;
    }

    public void setAcquirerId(String acquirerId) {
        this.acquirerId = acquirerId;
    }

    public String getIssuerId() {
        return issuerId;
    }

    public void setIssuerId(String issuerId) {
        this.issuerId = issuerId;
    }

    public String getNetwork() {
        return network;
    }

    public void setNetwork(String network) {
        this.network = network;
    }

    public String getIssuerNetwork() {
        return issuerNetwork;
    }

    public void setIssuerNetwork(String issuerNetwork) {
        this.issuerNetwork = issuerNetwork;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getInterchangeFee() {
        return interchangeFee;
    }

    public void setInterchangeFee(BigDecimal interchangeFee) {
        this.interchangeFee = interchangeFee;
    }

    public BigDecimal getTransactionFee() {
        return transactionFee;
    }

    public void setTransactionFee(BigDecimal transactionFee) {
        this.transactionFee = transactionFee;
    }

    public String getDebitStatus() {
        return debitStatus;
    }

    public void setDebitStatus(String debitStatus) {
        this.debitStatus = debitStatus;
    }

    public String getCreditStatus() {
        return creditStatus;
    }

    public void setCreditStatus(String creditStatus) {
        this.creditStatus = creditStatus;
    }

    public String getPayerName() {
        return payerName;
    }

    public void setPayerName(String payerName) {
        this.payerName = payerName;
    }

    public String getTranType() {
        return tranType;
    }

    public void setTranType(String tranType) {
        this.tranType = tranType;
    }

    public String getPayerMobileNumber() {
        return payerMobileNumber;
    }

    public void setPayerMobileNumber(String payerMobileNumber) {
        this.payerMobileNumber = payerMobileNumber;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getMerchantTxnRef() {
        return merchantTxnRef;
    }

    public void setMerchantTxnRef(String merchantTxnRef) {
        this.merchantTxnRef = merchantTxnRef;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public String getMerchantBillNo() {
        return merchantBillNo;
    }

    public void setMerchantBillNo(String merchantBillNo) {
        this.merchantBillNo = merchantBillNo;
    }

    public String getInstrument() {
        return instrument;
    }

    public void setInstrument(String instrument) {
        this.instrument = instrument;
    }

    public String getValidationTraceId() {
        return validationTraceId;
    }

    public void setValidationTraceId(String validationTraceId) {
        this.validationTraceId = validationTraceId;
    }

    public String getMerchantPan() {
        return merchantPan;
    }

    public void setMerchantPan(String merchantPan) {
        this.merchantPan = merchantPan;
    }

    public String getNfcTxnId() {
        return nfcTxnId;
    }

    public void setNfcTxnId(String nfcTxnId) {
        this.nfcTxnId = nfcTxnId;
    }
}
