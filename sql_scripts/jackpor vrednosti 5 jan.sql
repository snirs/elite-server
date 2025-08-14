SET SQL_SAFE_UPDATES = 0;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '200', `jackpot_max` = '600' WHERE `big_blind` = '2' AND `small_blind` = '1' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '300', `jackpot_max` = '800' WHERE `big_blind` = '4' AND `small_blind` = '2' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '400', `jackpot_max` = '1000' WHERE `big_blind` = '6' AND `small_blind` = '3' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '500', `jackpot_max` = '2000' WHERE `big_blind` = '10' AND `small_blind` = '5' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '600', `jackpot_max` = '2500' WHERE `big_blind` = '20' AND `small_blind` = '10' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '700', `jackpot_max` = '3000' WHERE `big_blind` = '40' AND `small_blind` = '20' ;
UPDATE `avi_poker`.`casino_table` SET `jackpot_min` = '800', `jackpot_max` = '3500' WHERE `big_blind` = '80' AND `small_blind` = '40' ;
UPDATE `avi_poker`.`casino_table` SET `current_jackpot` = '0';