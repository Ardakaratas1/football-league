package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.exception.ResourceNotFoundException;

import com.footballleague.entity.Player;
import com.footballleague.entity.Team;
import com.footballleague.repository.PlayerRepository;
import com.footballleague.repository.TeamRepository;

@Service
public class PlayerService {

	@Autowired
	PlayerRepository playRep;

	@Autowired
	TeamRepository teamRep;

	public List<Player> getPlayers() {
		return playRep.findAll();
	}

	public Optional<Player> getPlayer(Long id) {
		return playRep.findById(id);
	}

	public String savePlayer(Player p) {
		playRep.save(p);
		return "Player saved!";
	}

	public String deletePlayer(Long id) {
		Player player = playRep.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Player not found: " + id));
		player.setTeam(null);
		playRep.save(player);

		playRep.deleteById(id);
		return "Player deleted!";
	}

	public String assignTeam(Long playerId, Long teamId) {
		Player player = playRep.findById(playerId)
				.orElseThrow(() -> new ResourceNotFoundException("Player not found: " + playerId));
		Team team = teamRep.findById(teamId)
				.orElseThrow(() -> new ResourceNotFoundException("Team not found: " + teamId));

		player.setTeam(team);
		playRep.save(player);
		return "Team assigned to player!";
	}

	public String removeTeam(Long playerId) {
		Player player = playRep.findById(playerId)
				.orElseThrow(() -> new ResourceNotFoundException("Player not found: " + playerId));
		player.setTeam(null);
		playRep.save(player);

		return "Team removed from player!";
	}

}
