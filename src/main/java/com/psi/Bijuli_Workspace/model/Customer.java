package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerNo;
    private String customersNameEnglish;
    private String customersNameNepali;
    private String nibedanDartaNumber;
    private String registrationDate;

    private String gender;
    private String spouseName;
    private String fatherName;
    private String grandFatherName;
    private String dob;
    private String citizenshipNo;
    private String citizenshipIssueDate;
    private String citizenshipIssueDistrict;
    private String panNumber;
    private String addressEnglish;
    private String addressNepali;
    private String marga;
    private String mobileNumber;
    private String numberOfConsumers;

    @ManyToOne
    @JoinColumn(name = "customer_type_id")
    private CustomerType customerType;

    @ManyToOne
    @JoinColumn(name = "ampere_rating_id")
    private AmpereRating ampereRating;

    @ManyToOne
    @JoinColumn(name = "transformer_id")
    private Transformer transformer;

    @ManyToOne
    @JoinColumn(name = "zone_id")
    private Zone zone;

    private String meterSerial;
    private BigDecimal meterInitialReading;

    private boolean active = true;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getCustomersNameEnglish() {
        return customersNameEnglish;
    }

    public void setCustomersNameEnglish(String customersNameEnglish) {
        this.customersNameEnglish = customersNameEnglish;
    }

    public String getCustomersNameNepali() {
        return customersNameNepali;
    }

    public void setCustomersNameNepali(String customersNameNepali) {
        this.customersNameNepali = customersNameNepali;
    }

    public String getCitizenshipNo() {
        return citizenshipNo;
    }

    public void setCitizenshipNo(String citizenshipNo) {
        this.citizenshipNo = citizenshipNo;
    }

    public String getCitizenshipIssueDate() {
        return citizenshipIssueDate;
    }

    public void setCitizenshipIssueDate(String citizenshipIssueDate) {
        this.citizenshipIssueDate = citizenshipIssueDate;
    }

    public String getCitizenshipIssueDistrict() {
        return citizenshipIssueDistrict;
    }

    public void setCitizenshipIssueDistrict(String citizenshipIssueDistrict) {
        this.citizenshipIssueDistrict = citizenshipIssueDistrict;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getAddressEnglish() {
        return addressEnglish;
    }

    public void setAddressEnglish(String addressEnglish) {
        this.addressEnglish = addressEnglish;
    }

    public String getAddressNepali() {
        return addressNepali;
    }

    public void setAddressNepali(String addressNepali) {
        this.addressNepali = addressNepali;
    }

    public String getMarga() {
        return marga;
    }

    public void setMarga(String marga) {
        this.marga = marga;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public String getMeterSerial() {
        return meterSerial;
    }

    public void setMeterSerial(String meterSerial) {
        this.meterSerial = meterSerial;
    }

    public BigDecimal getMeterInitialReading() {
        return meterInitialReading;
    }

    public void setMeterInitialReading(BigDecimal meterInitialReading) {
        this.meterInitialReading = meterInitialReading;
    }

    public String getNumberOfConsumers() {
        return numberOfConsumers;
    }

    public void setNumberOfConsumers(String numberOfConsumers) {
        this.numberOfConsumers = numberOfConsumers;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getSpouseName() {
        return spouseName;
    }

    public void setSpouseName(String spouseName) {
        this.spouseName = spouseName;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getGrandFatherName() {
        return grandFatherName;
    }

    public void setGrandFatherName(String grandFatherName) {
        this.grandFatherName = grandFatherName;
    }

    public String getNibedanDartaNumber() {
        return nibedanDartaNumber;
    }

    public void setNibedanDartaNumber(String nibedanDartaNumber) {
        this.nibedanDartaNumber = nibedanDartaNumber;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public AmpereRating getAmpereRating() {
        return ampereRating;
    }

    public void setAmpereRating(AmpereRating ampereRating) {
        this.ampereRating = ampereRating;
    }

    public Transformer getTransformer() {
        return transformer;
    }

    public void setTransformer(Transformer transformer) {
        this.transformer = transformer;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

}
