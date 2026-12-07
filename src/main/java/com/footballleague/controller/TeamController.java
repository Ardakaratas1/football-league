package com.footballleague.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.footballleague.entity.Team;
import com.footballleague.service.TeamService;

@RestController
@RequestMapping("teams")
public class TeamController {
	@Autowired
	TeamService teamSer;
	@GetMapping
	public List<Team> getAll() {
		return teamSer.getTeams();
	}
	@GetMapping("{id}")
	public Optional<Team> getTeam(@PathVariable Long id) {
		return teamSer.getTeam(id);
	}
	@PostMapping
	public String save(@RequestBody Team t) {
		return teamSer.saveTeam(t);
	}
	@DeleteMapping("{id}")
	public String delete(@PathVariable Long id) {
		return teamSer.deleteTeam(id);
	}
	@PutMapping("{teamId}/{playerId}")
	public String assignPlayer(@PathVariable Long teamId, @PathVariable Long playerId) {
		return teamSer.assignPlayer(teamId, playerId);
	}
	@PutMapping("remove/{playerId}")
	public String removePlayer(@PathVariable Long playerId) {
		return teamSer.removePlayer(playerId);
	}
	@GetMapping("league/{leagueId}")
	public List<Team> getByLeague(@PathVariable Long leagueId) {
		return teamSer.getTeamsByLeague(leagueId);
	}	
	@PutMapping("{id}")
	public String update(@PathVariable Long id, @RequestBody Team t) {
		return teamSer.updateTeam(id, t);
	}
}
