SELECT * FROM avi_poker.casino_table;

INSERT INTO `avi_poker`.`casino_table` (`id`, `max_players`, `name`, `game_id`, `small_blind`, `big_blind`, `min_buy_in`, `max_buy_in`, `status`, `uuid`, `type`, `jackpot_max`, `jackpot_min`, `current_jackpot`, `next_jackpot`, `locked`, `is_apple_table`) 
VALUES ('100', '9', 'Holdem Fun', '1', '1', '2', '100', '1000', 'ACTIVE', 'aaa32c7a-0884-21eb-adc1-0242ac120001', 'NO_LIMIT', '600', '200', '211.83', '359.00', 0,1);


INSERT INTO `avi_poker`.`casino_table` (`id`, `max_players`, `name`, `game_id`, `small_blind`, `big_blind`, `min_buy_in`, `max_buy_in`, `status`, `uuid`, `type`, `jackpot_max`, `jackpot_min`, `current_jackpot`, `next_jackpot`, `locked`, `is_apple_table`) 
VALUES ('101', '5', 'Omaha Challenge Fun', '2', '1', '2', '100', '1000', 'ACTIVE', 'aaa32c7a-0884-21eb-adc1-0242ac120001', 'NO_LIMIT', '600', '200', '211.83', '359.00', 0,1);

INSERT INTO `avi_poker`.`casino_table` (`id`, `max_players`, `name`, `game_id`, `small_blind`, `big_blind`, `min_buy_in`, `max_buy_in`, `status`, `uuid`, `type`, `jackpot_max`, `jackpot_min`, `current_jackpot`, `next_jackpot`, `locked`, `is_apple_table`) 
VALUES ('102', '5', 'Pineapple Juice', '3', '1', '2', '100', '1000', 'ACTIVE', 'aaa32c7a-0884-21eb-adc1-0242ac120001', 'NO_LIMIT', '600', '200', '211.83', '359.00', 0,1);

update casino_table set is_apple_table = 0 where is_apple_table is null;