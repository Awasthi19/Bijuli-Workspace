package com.psi.Bijuli_Workspace.dto;

public class SearchResponseCustomerDetailDTO {

    private Long customerId;
    private String customerNo;
    private String customersNameEnglish;
    private String addressEnglish;
    private String mobileNumber;
    private CustomerTypeInfoDTO customerTypeInfo;
    private AmpereRatingInfoDTO ampereRatingInfo;
    private boolean active;

    // --- Inner DTOs ---

    public static class CustomerTypeInfoDTO {
        private Long id;
        private String customerTypeName;

        public CustomerTypeInfoDTO(Long id, String customerTypeName) {
            this.id = id;
            this.customerTypeName = customerTypeName;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCustomerTypeName() {
            return customerTypeName;
        }

        public void setCustomerTypeName(String customerTypeName) {
            this.customerTypeName = customerTypeName;
        }
    }

    public static class AmpereRatingInfoDTO {
        private Long id;
        private String ampereRating;

        public AmpereRatingInfoDTO(Long id, String ampereRating) {
            this.id = id;
            this.ampereRating = ampereRating;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getAmpereRating() {
            return ampereRating;
        }

        public void setAmpereRating(String ampereRating) {
            this.ampereRating = ampereRating;
        }
    }

    // --- Constructor ---

    public SearchResponseCustomerDetailDTO(Long customerId, String customerNo, String customersNameEnglish,
            String addressEnglish, String mobileNumber,
            Long customerTypeId, String customerTypeName,
            Long ampereRatingId, String ampereRating, boolean active) {
        this.customerId = customerId;
        this.customerNo = customerNo;
        this.customersNameEnglish = customersNameEnglish;
        this.addressEnglish = addressEnglish;
        this.mobileNumber = mobileNumber;
        this.customerTypeInfo = new CustomerTypeInfoDTO(customerTypeId, customerTypeName);
        this.ampereRatingInfo = new AmpereRatingInfoDTO(ampereRatingId, ampereRating);
        this.active = active;
    }

    // --- Getters and Setters ---

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getCustomersNameEnglish() {
        return customersNameEnglish;
    }

    public void setCustomersNameEnglish(String customersNameEnglish) {
        this.customersNameEnglish = customersNameEnglish;
    }

    public String getAddressEnglish() {
        return addressEnglish;
    }

    public void setAddressEnglish(String addressEnglish) {
        this.addressEnglish = addressEnglish;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public CustomerTypeInfoDTO getCustomerTypeInfo() {
        return customerTypeInfo;
    }

    public void setCustomerTypeInfo(CustomerTypeInfoDTO customerTypeInfo) {
        this.customerTypeInfo = customerTypeInfo;
    }

    public AmpereRatingInfoDTO getAmpereRatingInfo() {
        return ampereRatingInfo;
    }

    public void setAmpereRatingInfo(AmpereRatingInfoDTO ampereRatingInfo) {
        this.ampereRatingInfo = ampereRatingInfo;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
