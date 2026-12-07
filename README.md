# Football League Management System

A Spring Boot REST API with a vanilla JavaScript frontend for managing football leagues, teams, players and matches. The sample data is based on the Trendyol Süper Lig 2026-27 season.

## Tech Stack

- Java 17
- Spring Boot 4.2 (Web, Data JPA, DevTools)
- Hibernate / Spring Data JPA
- MySQL
- springdoc-openapi 3.2.1 (Swagger UI)
- HTML, CSS and vanilla JavaScript (Fetch API)

## Entities and Relationships

| Entity | Fields | Relationships |
|--------|--------|---------------|
| League | id, name, country | One league has many teams and many matches |
| Team | id, name, city, managerName, marketValue | Many teams belong to one league; one team has many players |
| Player | id, fullName, position, nationality, jerseyNumber, age, transferValue | Many players belong to one team |
| Match | id, matchDate, homeScore, awayScore | Belongs to one league, has a home team and an away team; Many-to-Many with Player |

- League 1 — N Team (`team.league_id`)
- Team 1 — N Player (`player.team_id`)
- League 1 — N Match (`matches.league_id`)
- Team 1 — N Match as home team and as away team (`home_team_id`, `away_team_id`)
- Match N — N Player through the join table `match_player` (players who played in the match)

The match table is called `matches` because `MATCH` is a reserved word in MySQL.

## Features

- Create, list, edit and delete leagues, teams, players and matches
- Assign or remove teams to/from leagues and players to/from teams
- Add or remove players who played in a match (Many-to-Many)
- Search boxes and filters (teams by league, players by team, matches by league)
- Squad view for each team
- Appearance count (Apps) for each player
- Standings table calculated from match results (3 points for a win, 1 for a draw)
- Dashboard cards showing the number of leagues, teams, players and matches
- Delete operations are `@Transactional`, so a failed delete rolls back all changes

## Project Structure

```
football-league
├── database
│   └── superlig_2026_27_guncel.sql      # sample data
├── src/main/java/com/footballleague
│   ├── controller                        # REST controllers
│   ├── entity                            # JPA entities
│   ├── repository                        # Spring Data repositories
│   └── service                           # business logic
├── src/main/resources
│   ├── application.properties
│   └── static                            # frontend (index.html, app.js, style.css)
└── pom.xml
```

## REST API Endpoints

### Leagues (`/leagues`)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /leagues | List all leagues |
| GET | /leagues/{id} | Get a league |
| POST | /leagues | Create a league |
| PUT | /leagues/{id} | Update a league |
| DELETE | /leagues/{id} | Delete a league |
| PUT | /leagues/{leagueId}/{teamId} | Assign a team to a league |
| PUT | /leagues/remove/{teamId} | Remove a team from its league |

### Teams (`/teams`)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /teams | List all teams |
| GET | /teams/{id} | Get a team |
| GET | /teams/league/{leagueId} | List teams of a league |
| POST | /teams | Create a team |
| PUT | /teams/{id} | Update a team |
| DELETE | /teams/{id} | Delete a team |
| PUT | /teams/{teamId}/{playerId} | Add a player to a team |
| PUT | /teams/remove/{playerId} | Remove a player from their team |

### Players (`/players`)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /players | List all players |
| GET | /players/{id} | Get a player |
| GET | /players/team/{teamId} | List players of a team |
| POST | /players | Create a player |
| PUT | /players/{id} | Update a player |
| DELETE | /players/{id} | Delete a player |
| PUT | /players/{playerId}/{teamId} | Assign a player to a team |
| PUT | /players/remove/{playerId} | Remove a player from their team |

### Matches (`/matches`)
| Method | URL | Description |
|--------|-----|-------------|
| GET | /matches | List all matches |
| GET | /matches/{id} | Get a match |
| GET | /matches/league/{leagueId} | List matches of a league |
| POST | /matches | Create a match |
| PUT | /matches/{id} | Update a match |
| DELETE | /matches/{id} | Delete a match |
| PUT | /matches/{matchId}/players/{playerId} | Add a player to a match |
| PUT | /matches/{matchId}/players/remove/{playerId} | Remove a player from a match |

Example request body for creating a match:

```json
{
  "matchDate": "2026-12-13",
  "homeScore": 2,
  "awayScore": 1,
  "league":   { "id": 1 },
  "homeTeam": { "id": 1 },
  "awayTeam": { "id": 2 }
}
```

## How to Run

1. **Start MySQL.** The database `football_league_db` is created automatically on first run (`createDatabaseIfNotExist=true`).
2. **Import the project** in Eclipse: `File > Import > Maven > Existing Maven Projects` and select the `football-league` folder.
3. **Set the database password.** `application.properties` reads it from the `DB_PASSWORD` environment variable. In Eclipse: `Run > Run Configurations > Environment > Add` → name `DB_PASSWORD`, value your MySQL password. (Alternatively, write your password directly in `spring.datasource.password`.)
4. **Run** `FootballLeagueApplication` as a Spring Boot / Java application. Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`).
5. **Load the sample data (optional):** open `database/superlig_2026_27_guncel.sql` in MySQL Workbench and run it. It clears the tables and inserts the Süper Lig 2026-27 data.
6. **Open in the browser:**
   - Frontend: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui/index.html
