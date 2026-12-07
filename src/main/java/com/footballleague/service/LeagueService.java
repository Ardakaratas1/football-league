package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.entity.League;
import com.footballleague.entity.Team;
import com.footballleague.repository.LeagueRepository;
import com.footballleague.repository.TeamRepository;

import jakarta.transaction.Transactional;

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
	@Transactional
	public String deleteLeague(Long id) {
		League league = leaRep.findById(id).get();
		List<Team> teams = league.getTeams();
		for (Team t : teams) {
			t.setLeague(null);
		}
		teamRep.saveAll(teams);

		leaRep.deleteById(id);
		return "League deleted!";
	}

	public String assignTeam(Long leagueId, Long teamId) {
		League league = leaRep.findById(leagueId).get();
		Team team = teamRep.findById(teamId).get();

		team.setLeague(league);
		teamRep.save(team);
		return "Team assigned!";
	}

	public String removeTeam(Long teamId) {
		Team team = teamRep.findById(teamId).get();
		team.setLeague(null);
		teamRep.save(team);

		return "Team removed!";
	}
	public String updateLeague(Long id, League l) {
		League league = leaRep.findById(id).get();
		league.setName(l.getName());
		league.setCountry(l.getCountry());
		leaRep.save(league);
		return "League updated!";
	}
}
