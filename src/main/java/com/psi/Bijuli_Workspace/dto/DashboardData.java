
package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class DashboardData {
    private BigDecimal advance; // Positive balance
    private BigDecimal due;     // Negative balance (as positive amount owed)
    private Long customerNo; // Customer number
    private String logo;        // Branch logo
    private String photo;       // Branch photo
    private String titlephoto;  // Branch title photo

    public BigDecimal getAdvance() { return advance; }
    public BigDecimal getDue() { return due; }
    public Long getCustomerNo() { return customerNo; }
    public String getLogo() { return logo; }
    public String getPhoto() { return photo; }
    public String getTitlephoto() { return titlephoto; }
    // Setters
    public void setAdvance(BigDecimal advance) { this.advance = advance; }
    public void setDue(BigDecimal due) { this.due = due; }
    public void setCustomerNo(Long customerNo) { this.customerNo = customerNo;}
    public void setLogo(String logo) { this.logo = logo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public void setTitlephoto(String titlephoto) { this.titlephoto = titlephoto; }
    

}
