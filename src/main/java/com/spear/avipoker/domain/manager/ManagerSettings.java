package com.spear.avipoker.domain.manager;

import com.spear.avipoker.domain.User;
import org.springframework.web.bind.annotation.CrossOrigin;

import javax.persistence.*;
import java.time.ZonedDateTime;

/**
 * Created by Igor on 04/12/2020.
 * Super admin dodaje ova polja ovde, podesava procenat managera i pocetnu sumu
 * posto se vrednosti menjaju cuvamo zapise hronoloski
 */
@Entity
public class ManagerSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    User manager;

    @Column
    Integer percentFromActions;

    @Column
    Integer weeklyAssignedByAdmin;

    @Column
    ZonedDateTime startTime;

    @Column
    ZonedDateTime endTime;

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

    public Integer getPercentFromActions() {
        return percentFromActions;
    }

    public void setPercentFromActions(Integer percentFromActions) {
        this.percentFromActions = percentFromActions;
    }

    public ZonedDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(ZonedDateTime startTime) {
        this.startTime = startTime;
    }

    public ZonedDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(ZonedDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getWeeklyAssignedByAdmin() {
        return weeklyAssignedByAdmin;
    }

    public void setWeeklyAssignedByAdmin(Integer weeklyAssignedByAdmin) {
        this.weeklyAssignedByAdmin = weeklyAssignedByAdmin;
    }
}
