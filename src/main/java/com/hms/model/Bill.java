package com.hms.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Billing record for a patient. */
public class Bill {
    private int id;
    private int patientId;
    private String patientName;
    private String description;
    private BigDecimal amount;
    private String status;
    private LocalDate billDate;
    private String paymentMethod;
    private String paymentReference;
    private LocalDateTime paidAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getBillDate() { return billDate; }
    public void setBillDate(LocalDate billDate) { this.billDate = billDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public String getPaymentMethodLabel() {
        if (paymentMethod == null || paymentMethod.isBlank()) return "Not paid";
        return switch (paymentMethod) {
            case "ESEWA" -> "eSewa";
            case "NMB_BANK" -> "NMB Bank";
            case "KHALTI" -> "Khalti";
            case "CONNECT_IPS" -> "ConnectIPS";
            case "CASH_COUNTER" -> "Cash Counter";
            default -> paymentMethod;
        };
    }
}
