

start transaction;
SELECT * FROM avi_poker.casino_table;
update casino_table set name=  REPLACE(name, '1-2','1/2') ;
update casino_table set name=  REPLACE(name, '2-4','2/4') ;
update casino_table set name=  REPLACE(name, '3-6','3/6') ;
update casino_table set name=  REPLACE(name, '5-10','5/10') ;
commit; 
rollback;

SELECT * FROM avi_poker.casino_table;

start transaction;
-- ubaci 3 stola 2/4
INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 2/4",1,			  2,					4,					200,				 2000,				"ACTIVE","NO_LIMIT",	800,				  300,				0, 						 670,			    "f1314c98-8a8e-4b3a-a314-5cae7f28103e");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 2/4",2,			  2,					4,					200,				 2000,				"ACTIVE","NO_LIMIT",	800,				  300,				0, 						 770,			    "9905f5ac-22a4-43c0-a8c1-39dd4c48bc89");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 2/4",3,			  2,					4,					200,				 2000,				"ACTIVE","NO_LIMIT",	800,				  300,				0, 						 692,			    "31d9ad36-a4d6-4b97-a2f2-91eeaa569e47");

-- ubaci za 3 i 6
INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 3/6",1,			  3,					6,					300,				 3000,				"ACTIVE","NO_LIMIT",	1000,				  400,				0, 						 970,			    "a29c5d9c-bc9c-492a-84a4-33cae49570cb");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 3/6",2,			  3,					6,					300,				 3000,				"ACTIVE","NO_LIMIT",	1000,				  400,				0, 						 912,			    "ce51f73e-2985-466a-9f9a-5b90a1a08886");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 3/6",3,			  3,					6,					300,				 3000,				"ACTIVE","NO_LIMIT",	1000,				  400,				0, 						 874,			    "5675818d-998e-40c8-81da-9e45c6308435");


-- ubaci za 5 i 10
INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 5/10",1,			  5,					10,				500,				 5000,				"ACTIVE","NO_LIMIT",	2000,				  500,				0, 						 1270,			    "00743293-5056-4a0f-af5c-b9f55dca33b8");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 5/10",2,			  5,					10,				500,				 5000,				"ACTIVE","NO_LIMIT",	2000,				  500,				0, 						 1318,			    "42312e78-a60c-487b-a240-526a678b47d6");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 5/10",3,			  5,					10,				500,				 5000,				"ACTIVE","NO_LIMIT",	2000,				  500,				0, 						 1718,			    "2a2cc337-f519-4db0-8c15-84c3e877c729");

-- ubazi za 10-20
INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 10/20",1,			  10,					20,				1000,				 10000,				"ACTIVE","NO_LIMIT",	4000,				  1000,				0, 						 3333,			    "2b2292d7-282c-468b-9b68-e55475fabaf6");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 10/20",2,			  10,					20,				1000,				 10000,				"ACTIVE","NO_LIMIT",	4000,				  1000,				0, 						 2881,			    "ad032a58-2a4e-4c91-8b18-606f2f459ae8");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 10/20",3,			  10,					20,				1000,				 10000,				"ACTIVE","NO_LIMIT",	4000,				  1000,				0, 						 1200,			    "41203f9b-9f46-468a-89ed-3f4fbe5e5332");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 20/40",1,			  20,					40,				2000,				 20000,				"ACTIVE","NO_LIMIT",	8000,				  2000,				0, 						 6333,			    "55c88bb4-0f64-40d8-a6e3-46fd725c4f9e");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 20/40",2,			  20,					40,				2000,				 20000,				"ACTIVE","NO_LIMIT",	8000,				  2000,				0, 						 3900,			    "fc2eb184-27c2-4801-b970-4db6579cd15c");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 20/40",3,			  20,					40,				2000,				 20000,				"ACTIVE","NO_LIMIT",	8000,				  2000,				0, 						 7453,			    "50aca74c-5b6e-4b8f-a0db-17fe3099aac3");

-- 40 do 80


INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Holdem 40/80",1,			  40,					80,				4000,				 40000,				"ACTIVE","NO_LIMIT",	16000,				  4000,				0, 						 12365,			    "879ff42f-cf81-4657-bd85-ccf2d98ea255");

INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Omaha 40/80",2,			  40,					80,				4000,				 40000,				"ACTIVE","NO_LIMIT",	16000,				  4000,				0, 						 11872,			    "2d8409cf-2e67-4e8a-9dd6-49a9c23250a4");


INSERT INTO `casino_table`
(`max_players`,`name`, 		`game_id`, `small_blind`, `big_blind`,`min_buy_in`,`max_buy_in`,`status`,	`type`,			  `jackpot_max`,`jackpot_min`,`current_jackpot`,`next_jackpot`,`uuid`)
VALUES
(5,					"Pineapple 40/80",3,			  40,					80,				4000,				 40000,				"ACTIVE","NO_LIMIT",	16000,				  4000,				0, 						 8134,			    "3be4f017-6fa1-46ac-bcbd-8006899bb4d5");






