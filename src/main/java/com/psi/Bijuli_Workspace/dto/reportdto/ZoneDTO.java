package com.psi.Bijuli_Workspace.dto.reportdto;

public class ZoneDTO {
    private Long id;
    private String zoneName;

    public ZoneDTO() {
    }

    public ZoneDTO(Long id, String zoneName) {
        this.id = id;
        this.zoneName = zoneName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }
}
