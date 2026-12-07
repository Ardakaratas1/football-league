package com.footballleague.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.footballleague.exception.ResourceNotFoundException;
import com.footballleague.entity.Player;
import com.footballleague.service.PlayerService;

@RestController
@RequestMapping("players")

public class PlayerController {

	@Autowired
	PlayerService playSer;
	@GetMapping
	public List<Player> getAll() {
		return playSer.getPlayers();
	}
	@GetMapping("{id}")
	public Player getPlayer(@PathVariable Long id) {
		return playSer.getPlayer(id)
				.orElseThrow(() -> new ResourceNotFoundException("Player not found: " + id));
	}
	@PostMapping
	public String save(@RequestBody Player p) {
		return playSer.savePlayer(p);
	}
	@DeleteMapping("{id}")
	public String delete(@PathVariable Long id) {
		return playSer.deletePlayer(id);
	}
	@PutMapping("{playerId}/{teamId}")
	public String assignTeam(@PathVariable Long playerId, @PathVariable Long teamId) {
		return playSer.assignTeam(playerId, teamId);
	}
	@PutMapping("remove/{playerId}")
	public String removeTeam(@PathVariable Long playerId) {
		return playSer.removeTeam(playerId);
	}}
