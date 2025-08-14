package com.spear.avipoker.service.manager.dto;

/**
 * Created by Igor on 25/11/2020.
 */
public class ManagerHomeDTO {

    private String managerName;
    private Integer nrPlayers;
    private Integer pointsStart;
    private Integer pointsDone;

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public Integer getNrPlayers() {
        return nrPlayers;
    }

    public void setNrPlayers(Integer nrPlayers) {
        this.nrPlayers = nrPlayers;
    }

    public Integer getPointsStart() {
        return pointsStart;
    }

    public void setPointsStart(Integer pointsStart) {
        this.pointsStart = pointsStart;
    }

    public Integer getPointsDone() {
        return pointsDone;
    }

    public void setPointsDone(Integer pointsDone) {
        this.pointsDone = pointsDone;
    }
}
