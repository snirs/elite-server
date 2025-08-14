package com.spear.avipoker.domain;

import javax.persistence.*;

/**
 * Created by Igor on 16/12/2020.
 */
@Entity
public class ManagerWeek {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User manager;

    @Column
    private Integer weekNr;

    @Column
    private Integer assignedByAdmin;

    @Column
    private Integer addedByAdmin;

    @Column
    private Integer assignedToPlayers;

    @Column
    private Integer addedToPlayers;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public Integer getAssignedByAdmin() {
        if (assignedByAdmin == null) return null;
        return assignedByAdmin;
    }

    public void setAssignedByAdmin(Integer assignedByAdmin) {
        this.assignedByAdmin = assignedByAdmin;
    }

    public Integer getAddedByAdmin() {
        if (addedByAdmin ==null) return  0;
        return addedByAdmin;
    }

    public void setAddedByAdmin(Integer addedByAdmin) {
        this.addedByAdmin = addedByAdmin;
    }

    public Integer getAssignedToPlayers() {
        if (assignedToPlayers == null) return 0;
        return assignedToPlayers;
    }

    public void setAssignedToPlayers(Integer assignedToPlayers) {
        this.assignedToPlayers = assignedToPlayers;
    }

    public Integer getAddedToPlayers() {
        if (addedToPlayers == null ) return 0;
        return addedToPlayers;
    }

    public void setAddedToPlayers(Integer addedToPlayers) {
        this.addedToPlayers = addedToPlayers;
    }

    public Integer getRemainingAmount()
    {

        return (getAssignedByAdmin() + getAddedByAdmin()) - (getAssignedToPlayers() + getAddedToPlayers());
    }
}

