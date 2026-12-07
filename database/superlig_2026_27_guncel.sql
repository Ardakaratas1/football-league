-- =====================================================
-- Football League - Sample data: Trendyol Süper Lig 2026-27
-- Data as of 8 December 2026 (after week 14)
-- Run in MySQL Workbench. WARNING: deletes all existing data first!
-- =====================================================

USE football_league_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE match_player;
TRUNCATE TABLE matches;
TRUNCATE TABLE player;
TRUNCATE TABLE team;
TRUNCATE TABLE league;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- LEAGUE ----------
INSERT INTO league (id, name, country) VALUES
(1, 'Trendyol Süper Lig 2026-27', 'Türkiye');

-- ---------- TEAMS (ordered by the table after week 14) ----------
-- market_value is left empty (NULL): fill it with the Edit button if you want
INSERT INTO team (id, name, city, manager_name, market_value, league_id) VALUES
(1,  'Galatasaray',          'İstanbul',   'Okan Buruk',        NULL, 1),
(2,  'Trabzonspor',          'Trabzon',    'Thomas Reis',       NULL, 1),
(3,  'Beşiktaş',             'İstanbul',   'Vincenzo Italiano', NULL, 1),
(4,  'Amedspor',             'Diyarbakır', 'Besnik Hasi',       NULL, 1),
(5,  'Fenerbahçe',           'İstanbul',   'Emre Belözoğlu',    NULL, 1),
(6,  'Başakşehir',           'İstanbul',   'Nuri Şahin',        NULL, 1),
(7,  'Kocaelispor',          'Kocaeli',    'Selçuk İnan',       NULL, 1),
(8,  'Kasımpaşa',            'İstanbul',   'Alfred Schreuder',  NULL, 1),
(9,  'Çaykur Rizespor',      'Rize',       'Recep Uçar',        NULL, 1),
(10, 'Göztepe',              'İzmir',      'Stanimir Stoilov',  NULL, 1),
(11, 'Arca Çorum FK',        'Çorum',      'Burak Yılmaz',      NULL, 1),
(12, 'Gençlerbirliği',       'Ankara',     'Bernd Storck',      NULL, 1),
(13, 'Erzurumspor FK',       'Erzurum',    'Serkan Özbalta',    NULL, 1),
(14, 'Konyaspor',            'Konya',      'İlhan Palut',       NULL, 1),
(15, 'Corendon Alanyaspor',  'Alanya',     'Uğur Uçar',         NULL, 1),
(16, 'Samsunspor',           'Samsun',     'Nenad Bjelica',     NULL, 1),
(17, 'Gaziantep FK',         'Gaziantep',  'Volkan Demirel',    NULL, 1),
(18, 'Eyüpspor',             'İstanbul',   'Mustafa Dalcı',     NULL, 1);

-- ---------- PLAYERS (top scorers of the season) ----------
INSERT INTO player (id, full_name, position, nationality, jersey_number, age, transfer_value, team_id) VALUES
(1,  'Dušan Vlahović',     'FW', 'Serbia',     NULL, 26, NULL, 3),
(2,  'Gift Orban',         'FW', 'Nigeria',    NULL, 24, NULL, 4),
(3,  'Adrian Benedyczak',  'FW', 'Poland',     NULL, 26, NULL, 8),
(4,  'Mohamed Salah',      'FW', 'Egypt',      NULL, 34, NULL, 2),
(5,  'Victor Osimhen',     'FW', 'Nigeria',    NULL, 27, NULL, 1),
(6,  'Eldor Shomurodov',   'FW', 'Uzbekistan', NULL, 31, NULL, 6),
(7,  'Mason Greenwood',    'FW', 'England',    NULL, 25, NULL, 5),
(8,  'Vedat Muriqi',       'FW', 'Kosovo',     NULL, 32, NULL, 5),
(9,  'Juan',               'FW', 'Brazil',     NULL, NULL, NULL, 10),
(10, 'Ali Sowe',           'FW', 'Gambia',     NULL, 32, NULL, 9),
(11, 'Berkan Kutlu',       'MF', 'Türkiye',    NULL, 28, NULL, 7),
(12, 'Dia Saba',           'MF', 'Israel',     NULL, 34, NULL, 4),
(13, 'Jesús Ramírez',      'FW', 'Venezuela',  NULL, 28, NULL, 11);

-- ---------- MATCHES ----------
-- Week 14 (played 4-7 December 2026, real scores)
INSERT INTO matches (id, match_date, home_score, away_score, league_id, home_team_id, away_team_id) VALUES
(1,  '2026-12-06', 3, 2, 1, 1,  9),
(2,  '2026-12-06', 2, 0, 1, 14, 17),
(3,  '2026-12-06', 1, 1, 1, 4,  15),
(4,  '2026-12-06', 2, 2, 1, 6,  5),
(5,  '2026-12-06', 2, 2, 1, 13, 7),
(6,  '2026-12-06', 0, 0, 1, 12, 18),
(7,  '2026-12-06', 6, 2, 1, 3,  16),
(8,  '2026-12-06', 3, 0, 1, 2,  11),
(9,  '2026-12-06', 1, 1, 1, 8,  10),
-- Week 15 (not played yet, no score)
(10, '2026-12-11', NULL, NULL, 1, 11, 4),
(11, '2026-12-12', NULL, NULL, 1, 13, 8),
(12, '2026-12-12', NULL, NULL, 1, 15, 16),
(13, '2026-12-12', NULL, NULL, 1, 18, 1),
(14, '2026-12-13', NULL, NULL, 1, 7,  12),
(15, '2026-12-13', NULL, NULL, 1, 9,  6),
(16, '2026-12-13', NULL, NULL, 1, 10, 14),
(17, '2026-12-13', NULL, NULL, 1, 5,  2),
(18, '2026-12-14', NULL, NULL, 1, 17, 3);

-- ---------- MATCH PLAYERS (many-to-many, sample line-ups) ----------
INSERT INTO match_player (match_id, player_id) VALUES
(1, 5), (1, 10),
(3, 2), (3, 12),
(4, 6), (4, 7), (4, 8),
(5, 11),
(7, 1),
(8, 4), (8, 13),
(9, 3), (9, 9);
