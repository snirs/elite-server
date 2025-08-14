package com.spear.avipoker.domain;

import javax.persistence.*;

@Entity
public class Game {

    public static final int TEXAS_HOLDEM_ID = 1;
    public static final int OMAHA_ID = 2;
    public static final int PINEAPPLE_ID = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
