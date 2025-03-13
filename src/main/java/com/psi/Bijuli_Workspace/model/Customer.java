package com.psi.Bijuli_Workspace.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerNo;
    private LocalDate registrationDate;
    private LocalDate meterConnectedDate;
    private String customersNameEnglish;
    private String customersNameNepali;
    private String citizenshipNo;
    private LocalDate citizenshipIssueDate;
    private String citizenshipIssueDistrict;
    private String addressEnglish;
    private String addressNepali;
    private String marga;
    private String mobileNumber;
    private String meterStatus;
    private String customerType;
    private String ampereRating;
    private String meterSerial;
    private String meterInitialReading;
    private LocalDate readingEffectiveDate;
    private String numberOfConsumers;
    private String gender;
    private String spouseName;
    private String fatherName;
    private String grandFatherName;
    private String nibedanDartaNumber;
    private LocalDate dob;
    private String transformer;

    private boolean active = true;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public LocalDate getMeterConnectedDate() { return meterConnectedDate; }
    public void setMeterConnectedDate(LocalDate meterConnectedDate) { this.meterConnectedDate = meterConnectedDate; }
    public String getCustomersNameEnglish() { return customersNameEnglish; }
    public void setCustomersNameEnglish(String customersNameEnglish) { this.customersNameEnglish = customersNameEnglish; }
    public String getCustomersNameNepali() { return customersNameNepali; }
    public void setCustomersNameNepali(String customersNameNepali) { this.customersNameNepali = customersNameNepali; }
    public String getCitizenshipNo() { return citizenshipNo; }
    public void setCitizenshipNo(String citizenshipNo) { this.citizenshipNo = citizenshipNo; }
    public LocalDate getCitizenshipIssueDate() { return citizenshipIssueDate; }
    public void setCitizenshipIssueDate(LocalDate citizenshipIssueDate) { this.citizenshipIssueDate = citizenshipIssueDate; }
    public String getCitizenshipIssueDistrict() { return citizenshipIssueDistrict; }
    public void setCitizenshipIssueDistrict(String citizenshipIssueDistrict) { this.citizenshipIssueDistrict = citizenshipIssueDistrict; }
    public String getAddressEnglish() { return addressEnglish; }
    public void setAddressEnglish(String addressEnglish) { this.addressEnglish = addressEnglish; }
    public String getAddressNepali() { return addressNepali; }
    public void setAddressNepali(String addressNepali) { this.addressNepali = addressNepali; }
    public String getMarga() { return marga; }
    public void setMarga(String marga) { this.marga = marga; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getMeterStatus() { return meterStatus; }
    public void setMeterStatus(String meterStatus) { this.meterStatus = meterStatus; }
    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }
    public String getAmpereRating() { return ampereRating; }
    public void setAmpereRating(String ampereRating) { this.ampereRating = ampereRating; }
    public String getMeterSerial() { return meterSerial; }
    public void setMeterSerial(String meterSerial) { this.meterSerial = meterSerial; }
    public String getMeterInitialReading() { return meterInitialReading; }
    public void setMeterInitialReading(String meterInitialReading) { this.meterInitialReading = meterInitialReading; }
    public LocalDate getReadingEffectiveDate() { return readingEffectiveDate; }
    public void setReadingEffectiveDate(LocalDate readingEffectiveDate) { this.readingEffectiveDate = readingEffectiveDate; }
    public String getNumberOfConsumers() { return numberOfConsumers; }
    public void setNumberOfConsumers(String numberOfConsumers) { this.numberOfConsumers = numberOfConsumers; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getSpouseName() { return spouseName; }
    public void setSpouseName(String spouseName) { this.spouseName = spouseName; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getGrandFatherName() { return grandFatherName; }
    public void setGrandFatherName(String grandFatherName) { this.grandFatherName = grandFatherName; }
    public String getNibedanDartaNumber() { return nibedanDartaNumber; }
    public void setNibedanDartaNumber(String nibedanDartaNumber) { this.nibedanDartaNumber = nibedanDartaNumber; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public String getTransformer() { return transformer; }
    public void setTransformer(String transformer) { this.transformer = transformer; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}