package com.footballleague.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.footballleague.entity.Player;
import com.footballleague.entity.Team;
import com.footballleague.repository.PlayerRepository;
import com.footballleague.repository.TeamRepository;

import jakarta.transaction.Transactional;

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
	@Transactional
	public String deletePlayer(Long id) {
		Player player = playRep.findById(id).get();
		player.setTeam(null);
		playRep.save(player);

		playRep.deleteById(id);
		return "Player deleted!";
	}

	public String assignTeam(Long playerId, Long teamId) {
		Player player = playRep.findById(playerId).get();
		Team team = teamRep.findById(teamId).get();

		player.setTeam(team);
		playRep.save(player);
		return "Team assigned to player!";
	}

	public String removeTeam(Long playerId) {
		Player player = playRep.findById(playerId).get();
		player.setTeam(null);
		playRep.save(player);

		return "Team removed from player!";
	}
	public List<Player> getPlayersByTeam(Long teamId) {
		return playRep.findByTeamId(teamId);
	}
	public String updatePlayer(Long id, Player p) {
		Player player = playRep.findById(id).get();
		player.setFullName(p.getFullName());
		player.setPosition(p.getPosition());
		player.setNationality(p.getNationality());
		player.setJerseyNumber(p.getJerseyNumber());
		player.setAge(p.getAge());
		player.setTransferValue(p.getTransferValue());
		player.setTeam(p.getTeam());
		playRep.save(player);
		return "Player updated!";
	}
}
