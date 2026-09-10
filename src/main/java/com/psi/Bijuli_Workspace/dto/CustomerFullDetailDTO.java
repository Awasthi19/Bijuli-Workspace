package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class CustomerFullDetailDTO {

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
    private CustomerTypeInfo customerType;
    private AmpereRatingInfo ampereRating;
    private TransformerInfo transformer;
    private ZoneInfo zone;
    private String meterSerial;
    private BigDecimal currentReading;
    private boolean active;
    private BigDecimal totalDue;

    public static class CustomerTypeInfo {
        private Long id;
        private String customerTypeName;

        public CustomerTypeInfo(Long id, String customerTypeName) {
            this.id = id;
            this.customerTypeName = customerTypeName;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCustomerTypeName() { return customerTypeName; }
        public void setCustomerTypeName(String v) { this.customerTypeName = v; }
    }

    public static class AmpereRatingInfo {
        private Long id;
        private String ampereRating;

        public AmpereRatingInfo(Long id, String ampereRating) {
            this.id = id;
            this.ampereRating = ampereRating;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getAmpereRating() { return ampereRating; }
        public void setAmpereRating(String v) { this.ampereRating = v; }
    }

    public static class TransformerInfo {
        private Long id;
        private String transformerName;

        public TransformerInfo(Long id, String transformerName) {
            this.id = id;
            this.transformerName = transformerName;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTransformerName() { return transformerName; }
        public void setTransformerName(String v) { this.transformerName = v; }
    }

    public static class ZoneInfo {
        private Long id;
        private String zoneName;

        public ZoneInfo(Long id, String zoneName) {
            this.id = id;
            this.zoneName = zoneName;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getZoneName() { return zoneName; }
        public void setZoneName(String v) { this.zoneName = v; }
    }

    public CustomerFullDetailDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }

    public String getCustomersNameEnglish() { return customersNameEnglish; }
    public void setCustomersNameEnglish(String v) { this.customersNameEnglish = v; }

    public String getCustomersNameNepali() { return customersNameNepali; }
    public void setCustomersNameNepali(String v) { this.customersNameNepali = v; }

    public String getNibedanDartaNumber() { return nibedanDartaNumber; }
    public void setNibedanDartaNumber(String v) { this.nibedanDartaNumber = v; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String v) { this.registrationDate = v; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getSpouseName() { return spouseName; }
    public void setSpouseName(String v) { this.spouseName = v; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String v) { this.fatherName = v; }

    public String getGrandFatherName() { return grandFatherName; }
    public void setGrandFatherName(String v) { this.grandFatherName = v; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getCitizenshipNo() { return citizenshipNo; }
    public void setCitizenshipNo(String v) { this.citizenshipNo = v; }

    public String getCitizenshipIssueDate() { return citizenshipIssueDate; }
    public void setCitizenshipIssueDate(String v) { this.citizenshipIssueDate = v; }

    public String getCitizenshipIssueDistrict() { return citizenshipIssueDistrict; }
    public void setCitizenshipIssueDistrict(String v) { this.citizenshipIssueDistrict = v; }

    public String getPanNumber() { return panNumber; }
    public void setPanNumber(String v) { this.panNumber = v; }

    public String getAddressEnglish() { return addressEnglish; }
    public void setAddressEnglish(String v) { this.addressEnglish = v; }

    public String getAddressNepali() { return addressNepali; }
    public void setAddressNepali(String v) { this.addressNepali = v; }

    public String getMarga() { return marga; }
    public void setMarga(String marga) { this.marga = marga; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String v) { this.mobileNumber = v; }

    public String getNumberOfConsumers() { return numberOfConsumers; }
    public void setNumberOfConsumers(String v) { this.numberOfConsumers = v; }

    public CustomerTypeInfo getCustomerType() { return customerType; }
    public void setCustomerType(CustomerTypeInfo v) { this.customerType = v; }

    public AmpereRatingInfo getAmpereRating() { return ampereRating; }
    public void setAmpereRating(AmpereRatingInfo v) { this.ampereRating = v; }

    public TransformerInfo getTransformer() { return transformer; }
    public void setTransformer(TransformerInfo v) { this.transformer = v; }

    public ZoneInfo getZone() { return zone; }
    public void setZone(ZoneInfo v) { this.zone = v; }

    public String getMeterSerial() { return meterSerial; }
    public void setMeterSerial(String v) { this.meterSerial = v; }

    public BigDecimal getCurrentReading() { return currentReading; }
    public void setCurrentReading(BigDecimal v) { this.currentReading = v; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public BigDecimal getTotalDue() { return totalDue; }
    public void setTotalDue(BigDecimal v) { this.totalDue = v; }
}
