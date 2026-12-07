package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.entity.Match;
import com.footballleague.entity.Player;
import com.footballleague.repository.MatchRepository;
import com.footballleague.repository.PlayerRepository;

@Service
public class MatchService {

	@Autowired
	MatchRepository matchRep;

	@Autowired
	PlayerRepository playRep;

	public List<Match> getMatches() {
		return matchRep.findAll();
	}

	public Optional<Match> getMatch(Long id) {
		return matchRep.findById(id);
	}

	public List<Match> getMatchesByLeague(Long leagueId) {
		return matchRep.findByLeagueId(leagueId);
	}

	public String saveMatch(Match m) {
		matchRep.save(m);
		return "Match saved!";
	}

	public String deleteMatch(Long id) {
		matchRep.deleteById(id);
		return "Match deleted!";
	}

	public String addPlayer(Long matchId, Long playerId) {
		Match match = matchRep.findById(matchId).get();
		Player player = playRep.findById(playerId).get();

		if (match.getPlayers().contains(player)) {
			return "Player is already in this match!";
		}

		match.getPlayers().add(player);
		matchRep.save(match);
		return "Player added to match!";
	}

	public String removePlayer(Long matchId, Long playerId) {
		Match match = matchRep.findById(matchId).get();
		Player player = playRep.findById(playerId).get();

		match.getPlayers().remove(player);
		matchRep.save(match);
		return "Player removed from match!";
	}
	public String updateMatch(Long id, Match m) {
		Match match = matchRep.findById(id).get();
		match.setMatchDate(m.getMatchDate());
		match.setHomeScore(m.getHomeScore());
		match.setAwayScore(m.getAwayScore());
		match.setLeague(m.getLeague());
		match.setHomeTeam(m.getHomeTeam());
		match.setAwayTeam(m.getAwayTeam());
		matchRep.save(match);
		return "Match updated!";
	}
}