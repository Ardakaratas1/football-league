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

import com.footballleague.entity.Match;
import com.footballleague.service.MatchService;

@RestController
@RequestMapping("matches")
public class MatchController {
	@Autowired
	MatchService matchSer;
	@GetMapping
	public List<Match> getAll() {
		return matchSer.getMatches();
	}
	@GetMapping("{id}")
	public Optional<Match> getMatch(@PathVariable Long id) {
		return matchSer.getMatch(id);
	}
	@GetMapping("league/{leagueId}")
	public List<Match> getByLeague(@PathVariable Long leagueId) {
		return matchSer.getMatchesByLeague(leagueId);
	}
	@PostMapping
	public String save(@RequestBody Match m) {
		return matchSer.saveMatch(m);
	}
	@DeleteMapping("{id}")
	public String delete(@PathVariable Long id) {
		return matchSer.deleteMatch(id);
	}
	@PutMapping("{matchId}/players/{playerId}")
	public String addPlayer(@PathVariable Long matchId, @PathVariable Long playerId) {
		return matchSer.addPlayer(matchId, playerId);
	}
	@PutMapping("{matchId}/players/remove/{playerId}")
	public String removePlayer(@PathVariable Long matchId, @PathVariable Long playerId) {
		return matchSer.removePlayer(matchId, playerId);
	}
	@PutMapping("{id}")
	public String update(@PathVariable Long id, @RequestBody Match m) {
		return matchSer.updateMatch(id, m);
	}}