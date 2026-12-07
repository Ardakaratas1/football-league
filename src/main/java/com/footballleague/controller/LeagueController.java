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

import com.footballleague.entity.League;
import com.footballleague.service.LeagueService;

@RestController
@RequestMapping("leagues")
public class LeagueController {
	@Autowired
	LeagueService leagueSer;
	@GetMapping
	public List<League> getAll() {
		return leagueSer.getLeagues();
	}
	@GetMapping("{id}")
	public Optional<League> getLeague(@PathVariable Long id) {
		return leagueSer.getLeague(id);
	}
	@PostMapping
	public String save(@RequestBody League l) {
		leagueSer.saveLeague(l);
		return "League saved!";
	}
	@DeleteMapping("{id}")
	public String delete(@PathVariable Long id) {
		return leagueSer.deleteLeague(id);
	}
	@PutMapping("{leagueId}/{teamId}")
	public String assignTeam(@PathVariable Long leagueId, @PathVariable Long teamId) {
		return leagueSer.assignTeam(leagueId, teamId);
	}
	@PutMapping("remove/{teamId}")
	public String removeTeam(@PathVariable Long teamId) {
		return leagueSer.removeTeam(teamId);
	}
	@PutMapping("{id}")
	public String update(@PathVariable Long id, @RequestBody League l) {
		return leagueSer.updateLeague(id, l);
	}}
