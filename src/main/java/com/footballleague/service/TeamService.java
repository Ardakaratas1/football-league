package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.entity.Player;
import com.footballleague.entity.Team;
import com.footballleague.repository.LeagueRepository;
import com.footballleague.repository.PlayerRepository;
import com.footballleague.repository.TeamRepository;

import jakarta.transaction.Transactional;

@Service
public class TeamService {

	@Autowired
	TeamRepository teamRep;
	@Autowired
	LeagueRepository leaRep;
	@Autowired
	PlayerRepository playRep;

	public List<Team> getTeams() {
		return teamRep.findAll();
	}
	public Optional<Team> getTeam(Long id) {
		return teamRep.findById(id);
	}
	public String saveTeam(Team t) {
		teamRep.save(t);
		return "Team saved!";
	}
	@Transactional
	public String deleteTeam(Long id) {
		Team team = teamRep.findById(id).get();
		List<Player> players = team.getPlayers();

		for (Player p : players) {
			p.setTeam(null);
		}
		playRep.saveAll(players);

		teamRep.deleteById(id);
		return "Team deleted!";
	}
	public String assignPlayer(Long teamId, Long playerId) {
		Team team = teamRep.findById(teamId).get();
		Player player = playRep.findById(playerId).get();
		player.setTeam(team);
		playRep.save(player);
		return "Player assigned!";
	}
	public String removePlayer(Long playerId) {
		Player player = playRep.findById(playerId).get();
		player.setTeam(null);
		playRep.save(player);

		return "Player removed!";
	}
	public List<Team> getTeamsByLeague(Long leagueId) {
		return teamRep.findByLeagueId(leagueId);
	}
	public String updateTeam(Long id, Team t) {
		Team team = teamRep.findById(id).get();
		team.setName(t.getName());
		team.setCity(t.getCity());
		team.setManagerName(t.getManagerName());
		team.setMarketValue(t.getMarketValue());
		team.setLeague(t.getLeague());
		teamRep.save(team);
		return "Team updated!";
	}
	
}