package com.spear.avipoker.service.admin.dto;

import java.util.List;

public class AdminWeekReportDTO {

    private Integer weekNr;

    private List<AdminWeekReportManagerItemDTO> managers;

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public List<AdminWeekReportManagerItemDTO> getManagers() {
        return managers;
    }

    public void setManagers(List<AdminWeekReportManagerItemDTO> managers) {
        this.managers = managers;
    }
}
