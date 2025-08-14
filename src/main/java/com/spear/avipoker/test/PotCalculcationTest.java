package com.spear.avipoker.test;

import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.domain.game.data.PotData;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PotCalculcationTest {

    private List<PlayerTest> players = new ArrayList<>();
    private List<PotTest> pots = new ArrayList<>();
    public void test()
    {
        pots.add(new PotTest());
        PlayerTest mamisita = new PlayerTest("Mamisita", BigDecimal.valueOf(535));
        PlayerTest simple89 = new PlayerTest("Simple89", BigDecimal.valueOf(851.43));
        PlayerTest soso = new PlayerTest("Soso", BigDecimal.valueOf(1039.15));
        PlayerTest toto = new PlayerTest("Toto", BigDecimal.valueOf(2019.46));
        PlayerTest chiro = new PlayerTest("Chiro", BigDecimal.valueOf(4855.2));
        PlayerTest kooap = new PlayerTest("Kooap", BigDecimal.valueOf(174));
        PlayerTest winer = new PlayerTest("Winer", BigDecimal.valueOf(50));
        PlayerTest kaliber = new PlayerTest("Kaliber", BigDecimal.valueOf(5484.43));

        players.add(mamisita);
        players.add(simple89);
        players.add(soso);
        players.add(toto);
        players.add(chiro);
        players.add(kooap);
        players.add(winer);
        players.add(kaliber);
        playerAction(mamisita,PlayerGameActionType.RAISE, BigDecimal.valueOf(3));//sb
        playerAction(simple89,PlayerGameActionType.RAISE, BigDecimal.valueOf(6));//bb


        playerAction( soso ,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( toto,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( chiro,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( kooap,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( winer ,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( kaliber,PlayerGameActionType.CALL, BigDecimal.valueOf(6));
        playerAction( mamisita,PlayerGameActionType.CALL, BigDecimal.valueOf(6));

        playerAction( simple89 ,PlayerGameActionType.RAISE, BigDecimal.valueOf(42));
        playerAction( soso,PlayerGameActionType.CALL, BigDecimal.valueOf(42));
        playerAction( toto,PlayerGameActionType.CALL, BigDecimal.valueOf(42));
        playerAction( chiro,PlayerGameActionType.CALL, BigDecimal.valueOf(42));
        playerAction( kooap,PlayerGameActionType.CALL, BigDecimal.valueOf(42));
        playerAction( winer,PlayerGameActionType.CALL, BigDecimal.valueOf(42));
        playerAction( kaliber,PlayerGameActionType.CALL, BigDecimal.valueOf(42));

        playerAction( mamisita,PlayerGameActionType.RAISE, BigDecimal.valueOf(84));
        playerAction( simple89,PlayerGameActionType.ALL_IN, BigDecimal.valueOf(851.43));

        soso.action = PlayerGameActionType.FOLD;
        toto.action = PlayerGameActionType.FOLD;
        chiro.action = PlayerGameActionType.FOLD;

        playerAction( kooap ,PlayerGameActionType.ALL_IN, BigDecimal.valueOf(174));


       // OVDE JE GRESKA
        playerAction( winer,PlayerGameActionType.ALL_IN, BigDecimal.valueOf(50));

        kaliber.action = PlayerGameActionType.FOLD;

        playerAction( mamisita,PlayerGameActionType.ALL_IN, BigDecimal.valueOf(535));

        checkPots();

        int i = 1;
        for (PotTest potTest: pots){
            System.out.println("pot " + i  + ": value " + potTest.getValue());
            i++;
        }

    }


    private void playerAction(PlayerTest currentPlayer, PlayerGameActionType action, BigDecimal absoluteAmount){

        //racunamo samo razliku u odnosu na round bet amount
       BigDecimal actionAmount = absoluteAmount.subtract(currentPlayer.roundBetAmount);

        this.addToPotValue(actionAmount, currentPlayer);
        currentPlayer.action = action;
        currentPlayer.addBetAmount(actionAmount);
        currentPlayer.setActionAmount(actionAmount);
        currentPlayer.addAmount(actionAmount.negate());
        BigDecimal roundBetAmount = currentPlayer.roundBetAmount.add(actionAmount);
        currentPlayer.setRoundBetAmount(roundBetAmount);
    }

    private void addToPotValue(BigDecimal actionValue, PlayerTest playerData){
        BigDecimal amountLeft = playerData.getRoundBetAmount();
        BigDecimal betAmount = actionValue;
        int potSize = pots.size();
        for (int i = 0; i<potSize;i++){
            System.out.println("racunica za pot sa indeksom " + i);
            PotTest potData = pots.get(i);
            if(i+1 != potSize){ //ako nije poslednji

                if(amountLeft.compareTo(potData.getCurrentBet())  >= 0){
                    amountLeft = amountLeft.subtract(potData.getCurrentBet());
                }else {
                    if(potData.getCurrentBet().compareTo(betAmount.add(amountLeft))  >  0 ){//user je uradio call koliko je mogao... nisam siguran da li ce ovaj slucaj raditi kako treba
                        BigDecimal addedToPotValue =amountLeft.add(betAmount);
                        amountLeft = BigDecimal.ZERO;
                        betAmount  = BigDecimal.ZERO;
                        potData.addValue(actionValue);   ///PROMENA!!!!!!!!
                        PotTest nextPot = pots.get(i+1);

                        for(int j=0; j<potData.playersNicknames.size();j++){
                            System.out.printf("for loop 1, j: " + j + ", nick: " + potData.playersNicknames.get(j));
                            for (PlayerTest playerInPot: players) {
                                System.out.println("  player in pot: " + playerInPot.nickname + ", round bet amont: " + playerInPot.roundBetAmount);
                                if(playerInPot.getAction()!=PlayerGameActionType.FOLD && playerInPot.nickname.equals(potData.playersNicknames.get(j))){ ///PROMENA
                                    if(playerInPot.getRoundBetAmount().compareTo(actionValue.add (playerData.getRoundBetAmount())) > 0){
                                        System.out.println("     inside if ");

                                        this.addPlayerToPot(playerInPot,nextPot);

                                        //koliko hocemo da prebacimo u drugi pot, ima tri slucaje
                                        //igrac je ulozio manje od potrebne vrednosti za pot, prebaci to sto ima
                                        //igrac je ulozio tacno koliko je potreban vrednost za pot, prebaci celu sumu (isti slucaj kao  i da je vise)
                                        //igraj je ulozio vise od vrednosti pota - onda mu skinu tu vrednost pota (ostatak je vec u drugom potu)
                                        BigDecimal valueToTransfer = potData.getCurrentBet();
                                        if (playerInPot.roundBetAmount.compareTo(valueToTransfer) < 0){
                                            //ovaj igra nema koliko je current bet, uzmi sve sto ima
                                            valueToTransfer = playerInPot.roundBetAmount;
                                        }
                                        System.out.println("     value to transfer temp: " + valueToTransfer);
                                        System.out.println("     next pot current value: " + nextPot.getValue() + ", adding value: " + valueToTransfer.subtract(addedToPotValue));
                                        System.out.println("     curr pot current value: " + potData.getValue() + ", adding value: " + addedToPotValue.subtract(valueToTransfer));

                                        nextPot.addValue(valueToTransfer.subtract(addedToPotValue));
                                        potData.addValue(addedToPotValue.subtract(valueToTransfer));

                                       // nextPot.addValue(playerInPot.getRoundBetAmount().subtract(addedToPotValue));
                                       // potData.addValue(addedToPotValue.subtract(playerInPot.getRoundBetAmount()));


//                                        nextPot.addValue(potData.getCurrentBet().subtract(addedToPotValue));
//                                        potData.addValue(addedToPotValue.subtract(potData.getCurrentBet()));
                                    }
                                    break;   ////PROMENA!!!!
                                }

                            }
                        }
                        potData.setCurrentBet(addedToPotValue);
                    }else {
                        BigDecimal addedToPotValue =potData.getCurrentBet().subtract(amountLeft);
                        betAmount = betAmount.subtract(addedToPotValue);
                        amountLeft = BigDecimal.ZERO;
                        potData.addValue(addedToPotValue);
                        this.addPlayerToPot(playerData,potData);
                    }
                }

            }else {// ako je poslednji
                if(potData.getCurrentBet().compareTo(betAmount.add(amountLeft))  >  0 ){
                    BigDecimal newCurrentBetValue = amountLeft.add(betAmount);
                    potData.addValue(betAmount);
                    amountLeft = BigDecimal.ZERO;
                    betAmount = BigDecimal.ZERO;
                    this.addPlayerToPot(playerData,potData);
                    // long valueToMove = potData.getCurrentBet()-newCurrentBetValue;

                    this.createNextPot(playerData.getRoundBetAmount().add(actionValue), potData);
                    potData.setCurrentBet(newCurrentBetValue);
                }else {
                    BigDecimal newCurrentBet= betAmount.add(amountLeft).subtract(potData.getCurrentBet());
                    potData.addValue(betAmount);
                    this.addPlayerToPot(playerData,potData);
                    betAmount = BigDecimal.ZERO;
                    amountLeft =BigDecimal.ZERO;
                    potData.setCurrentBet(potData.getCurrentBet().add(newCurrentBet));
                }
            }
            if(amountLeft.compareTo(BigDecimal.ZERO) ==0 && betAmount.compareTo(BigDecimal.ZERO) ==0){
                break;
            }
        }
    }

    protected void checkPots() {
        int indexOfFirst = 0;
        for (int i = indexOfFirst; i < players.size() + indexOfFirst; i++) {
            PlayerTest playerData = players.get(i % players.size());
            if (playerData.getAction() != PlayerGameActionType.FOLD) {
                this.checkPotValueForPlayer(playerData);
            }

        }
    }

    protected void checkPotValueForPlayer(PlayerTest playerData){
        BigDecimal amountLeft = playerData.getRoundBetAmount();
        int potSize = pots.size();
        for (int i = 0; i<potSize;i++){
            PotTest potData = pots.get(i);


            boolean isInThisPot = false;
            for (String nickname: potData.playersNicknames){
                if (playerData.nickname.equals(nickname)){
                    isInThisPot = true;
                    break;
                }
            }
            if (isInThisPot==false){
                break;
            }


            if(i+1 != potSize){ //ako nije poslednji pot

                if(amountLeft.compareTo(potData.getCurrentBet())  >= 0){ // ima dovoljno da pokrije trenutni pot idi dalje
                    amountLeft =  amountLeft.subtract(potData.getCurrentBet());
                }else {
                    //nema da pokrije trenutni pot, smanji trenutni pot i ostatak prebaci u sledeci pot
                    BigDecimal valueLeftInPot = amountLeft;
                    amountLeft = BigDecimal.ZERO;
                    // potData.addValue(addedToPotValue);
                    PotTest nextPot = pots.get(i+1);

                    for(int j=0; j<potData.playersNicknames.size();j++){
                        for (PlayerTest playerInPot: players) {
                            if(playerInPot.getAction()!=PlayerGameActionType.FOLD && playerInPot.nickname.equals(potData.playersNicknames.get(j))){
                                if(playerInPot.getRoundBetAmount().compareTo(playerData.getRoundBetAmount()) > 0 ){
                                    this.addPlayerToPot(playerInPot,nextPot);
                                    nextPot.addValue( potData.getCurrentBet().subtract(valueLeftInPot));
                                    potData.addValue( valueLeftInPot.subtract( potData.getCurrentBet() ));
                                }
                            }

                        }
                    }
                    potData.setCurrentBet(valueLeftInPot);

                }

            }else {// ako je poslednji pot
                if(potData.getCurrentBet().compareTo(amountLeft) > 0 ){ // ako nema da pokrije poslednji pot, smanji ga i napravi novi
                    BigDecimal valueLeftInPot =amountLeft;
                    amountLeft = BigDecimal.ZERO;
                    //long valueToMove = potData.getCurrentBet()-valueLeftInPot;
                    this.createNextPot(playerData.getRoundBetAmount(), potData);
                    potData.setCurrentBet(valueLeftInPot);
                }else if(potData.getCurrentBet().compareTo(amountLeft) <0) { //ako mu posle toga jos ostalo onda ga prebaci u naredni pot, nebi trebao ovde da ulazi
                    PotTest newPot = new PotTest();
                    List<String> playerNicknames = new ArrayList<>();
                    playerNicknames.add(playerData.nickname);
                    newPot.playersNicknames = playerNicknames;
                    newPot.setValue(amountLeft);
                    newPot.setCurrentBet(amountLeft);
                    amountLeft =  BigDecimal.ZERO;
                }else { // uredu je zadnji pot
                    amountLeft = BigDecimal.ZERO;
                }
            }

            //druga dva uslova su specijala, kada da moze da pravi nove potove kada all in igraci vec imaju sumu na nuli
            if(amountLeft.compareTo(BigDecimal.ZERO) ==0){
                //ako nije all in radi uvek brake
                if (playerData.getAction()!= PlayerGameActionType.ALL_IN )
                {
                    break;
                }
                else {
                    //ako je all-in proveri da li je u ovoj rundi ulozio pare
                    if (playerData.getRoundBetAmount().compareTo(BigDecimal.ZERO) > 0 ) {
                        break;
                    }
                    else {
                        //isao je all in, ali niju ulozio u ovoj rundi, nastavi u sledeci pot, da proveris da li je u sledecom potu current bet vece od nulo
                        //to znaci da treba da napravis novi pot, zato sto ovaj igrac ne moze da ih prati
                        continue;
                    }
                }

            }





        }
    }

    private void createNextPot(BigDecimal minValueInPot, PotTest lastPot){
        PotTest newPot = new PotTest();
        newPot.setCurrentBet(BigDecimal.ZERO);

        for(int i=0; i<lastPot.playersNicknames.size();i++){
            for (PlayerTest playerData: players) {
                if(playerData.getAction()!=PlayerGameActionType.FOLD && playerData.nickname.equals(lastPot.playersNicknames.get(i))){
                    if(playerData.getRoundBetAmount().compareTo(minValueInPot) > 0){
                        newPot.playersNicknames.add(playerData.nickname);
                        BigDecimal valueToRemove = playerData.getRoundBetAmount().subtract(minValueInPot);
                        // if(valueToRemove.compareTo(lastPot.getCurrentBet())  >0 ){ // cista provera
                        if(valueToRemove.compareTo(newPot.getCurrentBet())  >0 ){ // cista provera
                            // valueToRemove = lastPot.getCurrentBet();
                            newPot.setCurrentBet(valueToRemove);
                        }
                        newPot.addValue(valueToRemove);
                        //  newPot.setCurrentBet(valueToRemove);
                        lastPot.addValue(valueToRemove.negate());
                    }

                }

            }
        }
        pots.add(newPot);

    }

    private void addPlayerToPot(PlayerTest playerData, PotTest potData){

        boolean found = false;
        for(int i = 0; i<potData.playersNicknames.size();i++){
            if(playerData.nickname.equals(potData.playersNicknames.get(i))){
                found =true;
                break;
            }
        }
        if (!found){
            potData.playersNicknames.add(playerData.nickname);
        }

    }
}
