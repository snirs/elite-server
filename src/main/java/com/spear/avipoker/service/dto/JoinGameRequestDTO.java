package com.spear.avipoker.service.dto;

public class JoinGameRequestDTO extends BuyInRequestDTO {


    public int seatNum;

    public JoinGameRequestDTO(){

    }

    public JoinGameRequestDTO(int seatNum){
        this.seatNum = seatNum;
    }

    public int getSeatNum() {
        return seatNum;
    }

    public void setSeatNum(int seatNum) {
        this.seatNum = seatNum;
    }
}
