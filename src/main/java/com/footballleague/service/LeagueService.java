package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.exception.ResourceNotFoundException;

import com.footballleague.entity.League;
import com.footballleague.entity.Team;
import com.footballleague.repository.LeagueRepository;
import com.footballleague.repository.TeamRepository;

@Service
public class LeagueService {

	@Autowired
	LeagueRepository leaRep;

	@Autowired
	TeamRepository teamRep;

	public List<League> getLeagues() {
		return leaRep.findAll();
	}

	public Optional<League> getLeague(Long id) {
		return leaRep.findById(id);
	}

	public String saveLeague(League l) {
		leaRep.save(l);
		return "League saved!";
	}

	public String deleteLeague(Long id) {
		League league = leaRep.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("League not found: " + id));
		List<Team> teams = league.getTeams();
		for (Team t : teams) {
			t.setLeague(null);
		}
		teamRep.saveAll(teams);

		leaRep.deleteById(id);
		return "League deleted!";
	}

	public String assignTeam(Long leagueId, Long teamId) {
		League league = leaRep.findById(leagueId)
				.orElseThrow(() -> new ResourceNotFoundException("League not found: " + leagueId));
		Team team = teamRep.findById(teamId)
				.orElseThrow(() -> new ResourceNotFoundException("Team not found: " + teamId));

		team.setLeague(league);
		teamRep.save(team);
		return "Team assigned!";
	}

	public String removeTeam(Long teamId) {
		Team team = teamRep.findById(teamId)
				.orElseThrow(() -> new ResourceNotFoundException("Team not found: " + teamId));
		team.setLeague(null);
		teamRep.save(team);

		return "Team removed!";
	}

}
