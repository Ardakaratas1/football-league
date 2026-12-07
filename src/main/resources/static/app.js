// ===== TABS =====

// Shows the selected section and hides the others
function showTab(sectionId, button) {
	document.querySelectorAll("section").forEach(s => s.classList.remove("active"));
	document.querySelectorAll(".tabs button").forEach(b => b.classList.remove("active"));

	document.getElementById(sectionId).classList.add("active");
	button.classList.add("active");
}

// ===== SEARCH =====

// Hides the table rows that do not contain the search text
function searchTable(inputId, tableId) {
	const text = document.getElementById(inputId).value.toLowerCase();
	const rows = document.querySelectorAll("#" + tableId + " tr");

	rows.forEach(row => {
		if (row.innerText.toLowerCase().includes(text)) {
			row.style.display = "";
		} else {
			row.style.display = "none";
		}
	});
}

// ===== ADD / EDIT =====

// Which record is being edited in each form (null = adding a new record)
const editingId = { leagueForm: null, teamForm: null, playerForm: null, matchForm: null };

// Puts a form into edit mode
function startEdit(formId, id) {
	editingId[formId] = id;
	const form = document.getElementById(formId);
	form.classList.add("editing");
	form.querySelector("button[type=submit]").textContent = "Update";
	form.scrollIntoView({ behavior: "smooth" });
}

// Puts a form back into add mode
function cancelEdit(formId) {
	editingId[formId] = null;
	const form = document.getElementById(formId);
	form.reset();
	form.classList.remove("editing");
	form.querySelector("button[type=submit]").textContent = "Add";
}

// Sends POST (new record) or PUT (update) and reloads all tables
async function saveRecord(formId, url, data) {
	const id = editingId[formId];

	if (id) {
		await fetch(url + "/" + id, {
			method: "PUT",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(data)
		});
	} else {
		await fetch(url, {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify(data)
		});
	}

	cancelEdit(formId);
	loadAll();
}

function loadAll() {
	loadLeagues();
	loadTeams();
	loadPlayers();
	loadMatches();
}

// ===== LEAGUES =====

async function loadLeagues() {
	const response = await fetch("/leagues");
	const leagues = await response.json();
	document.getElementById("statLeagues").textContent = leagues.length;

	const table = document.getElementById("leagueTable");
	table.innerHTML = "";

	leagues.forEach(league => {
		table.innerHTML += `
			<tr>
				<td>${league.id}</td>
				<td>${league.name}</td>
				<td>${league.country}</td>
				<td>
					<button class="edit" onclick="editLeague(${league.id})">Edit</button>
					<button onclick="deleteLeague(${league.id})">Delete</button>
				</td>
			</tr>`;
	});

	// Fill the league list in the team form
	const select = document.getElementById("teamLeague");
	select.innerHTML = '<option value="">-- No league --</option>';
	leagues.forEach(league => {
		select.innerHTML += `<option value="${league.id}">${league.name}</option>`;
	});

	// Fill the league list in the match form
	fillSelect("matchLeague", "-- League --", leagues, "name");

	// Fill the league filters
	fillSelect("filterTeamLeague", "All leagues", leagues, "name");
	fillSelect("filterMatchLeague", "All leagues", leagues, "name");

	// Fill the standings league list (select the first league if none is selected)
	fillSelect("standingsLeague", "-- Select league --", leagues, "name");
	const standingsSelect = document.getElementById("standingsLeague");
	if (standingsSelect.value === "" && leagues.length > 0) {
		standingsSelect.value = leagues[0].id;
	}
	loadStandings();

	searchTable("leagueSearch", "leagueTable");
}

document.getElementById("leagueForm").addEventListener("submit", async (event) => {
	event.preventDefault();

	const league = {
		name: document.getElementById("leagueName").value,
		country: document.getElementById("leagueCountry").value
	};

	await saveRecord("leagueForm", "/leagues", league);
});

async function editLeague(id) {
	const response = await fetch("/leagues/" + id);
	const league = await response.json();

	document.getElementById("leagueName").value = league.name;
	document.getElementById("leagueCountry").value = league.country;
	startEdit("leagueForm", id);
}

async function deleteLeague(id) {
	const response = await fetch("/leagues/" + id, { method: "DELETE" });
	if (!response.ok) {
		alert("Could not delete! It is used in a match. Delete the match first.");
	}
	loadLeagues();
	loadTeams();
}

// ===== TEAMS =====

async function loadTeams() {
	const response = await fetch("/teams");
	const teams = await response.json();
	document.getElementById("statTeams").textContent = teams.length;

	// If a league is selected in the filter, get only that league's teams
	let tableTeams = teams;
	const leagueId = document.getElementById("filterTeamLeague").value;
	if (leagueId) {
		const filterResponse = await fetch("/teams/league/" + leagueId);
		tableTeams = await filterResponse.json();
	}

	const table = document.getElementById("teamTable");
	table.innerHTML = "";

	tableTeams.forEach(team => {
		const leagueName = team.league ? team.league.name : "-";
		table.innerHTML += `
			<tr>
				<td>${team.id}</td>
				<td><a href="#" onclick="showSquad(${team.id}); return false;">${team.name}</a></td>
				<td>${team.city}</td>
				<td>${team.managerName}</td>
				<td>${team.marketValue}</td>
				<td>${leagueName}</td>
				<td>
					<button class="edit" onclick="editTeam(${team.id})">Edit</button>
					<button onclick="deleteTeam(${team.id})">Delete</button>
				</td>
			</tr>`;
	});

	// Fill the team list in the player form
	const select = document.getElementById("playerTeam");
	select.innerHTML = '<option value="">-- No team --</option>';
	teams.forEach(team => {
		select.innerHTML += `<option value="${team.id}">${team.name}</option>`;
	});

	// Fill the home and away team lists in the match form
	fillSelect("matchHome", "-- Home team --", teams, "name");
	fillSelect("matchAway", "-- Away team --", teams, "name");

	// Fill the team filter
	fillSelect("filterPlayerTeam", "All teams", teams, "name");

	searchTable("teamSearch", "teamTable");
}

document.getElementById("teamForm").addEventListener("submit", async (event) => {
	event.preventDefault();

	const leagueId = document.getElementById("teamLeague").value;

	const team = {
		name: document.getElementById("teamName").value,
		city: document.getElementById("teamCity").value,
		managerName: document.getElementById("teamManager").value,
		marketValue: document.getElementById("teamValue").value,
		league: leagueId ? { id: leagueId } : null
	};

	await saveRecord("teamForm", "/teams", team);
});

async function editTeam(id) {
	const response = await fetch("/teams/" + id);
	const team = await response.json();

	document.getElementById("teamName").value = team.name;
	document.getElementById("teamCity").value = team.city;
	document.getElementById("teamManager").value = team.managerName;
	document.getElementById("teamValue").value = team.marketValue;
	document.getElementById("teamLeague").value = team.league ? team.league.id : "";
	startEdit("teamForm", id);
}

// Shows the players of a team under the team table
async function showSquad(teamId) {
	const teamResponse = await fetch("/teams/" + teamId);
	const team = await teamResponse.json();

	const response = await fetch("/players/team/" + teamId);
	const players = await response.json();

	let html = `<h3>${team.name} - Squad (${players.length} players)</h3>`;

	if (players.length === 0) {
		html += "<p>No players in this team yet.</p>";
	} else {
		html += "<table><thead><tr><th>No</th><th>Name</th><th>Position</th><th>Nationality</th><th>Age</th></tr></thead><tbody>";
		players.forEach(player => {
			html += `<tr><td>${player.jerseyNumber}</td><td>${player.fullName}</td><td>${player.position}</td><td>${player.nationality}</td><td>${player.age}</td></tr>`;
		});
		html += "</tbody></table>";
	}

	html += `<p><button onclick="closeSquad()">Close</button></p>`;
	document.getElementById("squadBox").innerHTML = html;
}

function closeSquad() {
	document.getElementById("squadBox").innerHTML = "";
}

async function deleteTeam(id) {
	const response = await fetch("/teams/" + id, { method: "DELETE" });
	if (!response.ok) {
		alert("Could not delete! It is used in a match. Delete the match first.");
	}
	loadTeams();
	loadPlayers();
}

// ===== PLAYERS =====

async function loadPlayers() {
	const response = await fetch("/players");
	const players = await response.json();
	document.getElementById("statPlayers").textContent = players.length;

	// If a team is selected in the filter, get only that team's players
	let tablePlayers = players;
	const teamId = document.getElementById("filterPlayerTeam").value;
	if (teamId) {
		const filterResponse = await fetch("/players/team/" + teamId);
		tablePlayers = await filterResponse.json();
	}

	// Count how many matches each player played (from the match_player table)
	const matchResponse = await fetch("/matches");
	const matches = await matchResponse.json();
	const apps = {};
	matches.forEach(match => {
		match.players.forEach(p => {
			apps[p.id] = (apps[p.id] || 0) + 1;
		});
	});

	const table = document.getElementById("playerTable");
	table.innerHTML = "";

	tablePlayers.forEach(player => {
		const teamName = player.team ? player.team.name : "-";
		table.innerHTML += `
			<tr>
				<td>${player.id}</td>
				<td>${player.fullName}</td>
				<td>${player.position}</td>
				<td>${player.nationality}</td>
				<td>${player.jerseyNumber}</td>
				<td>${player.age}</td>
				<td>${player.transferValue}</td>
				<td>${apps[player.id] || 0}</td>
				<td>${teamName}</td>
				<td>
					<button class="edit" onclick="editPlayer(${player.id})">Edit</button>
					<button onclick="deletePlayer(${player.id})">Delete</button>
				</td>
			</tr>`;
	});

	// Fill the player list in the match-player form
	fillSelect("mpPlayer", "-- Player --", players, "fullName");

	searchTable("playerSearch", "playerTable");
}

document.getElementById("playerForm").addEventListener("submit", async (event) => {
	event.preventDefault();

	const teamId = document.getElementById("playerTeam").value;

	const player = {
		fullName: document.getElementById("playerName").value,
		position: document.getElementById("playerPosition").value,
		nationality: document.getElementById("playerNationality").value,
		jerseyNumber: document.getElementById("playerNumber").value,
		age: document.getElementById("playerAge").value,
		transferValue: document.getElementById("playerValue").value,
		team: teamId ? { id: teamId } : null
	};

	await saveRecord("playerForm", "/players", player);
});

async function editPlayer(id) {
	const response = await fetch("/players/" + id);
	const player = await response.json();

	document.getElementById("playerName").value = player.fullName;
	document.getElementById("playerPosition").value = player.position;
	document.getElementById("playerNationality").value = player.nationality;
	document.getElementById("playerNumber").value = player.jerseyNumber;
	document.getElementById("playerAge").value = player.age;
	document.getElementById("playerValue").value = player.transferValue;
	document.getElementById("playerTeam").value = player.team ? player.team.id : "";
	startEdit("playerForm", id);
}

async function deletePlayer(id) {
	const response = await fetch("/players/" + id, { method: "DELETE" });
	if (!response.ok) {
		alert("Could not delete! It is used in a match. Delete the match first.");
	}
	loadPlayers();
}

// ===== MATCHES =====

// Fills a dropdown list with the given records
function fillSelect(selectId, firstText, items, field) {
	const select = document.getElementById(selectId);
	const oldValue = select.value; // keep the current selection
	select.innerHTML = `<option value="">${firstText}</option>`;
	items.forEach(item => {
		select.innerHTML += `<option value="${item.id}">${item[field]}</option>`;
	});
	select.value = oldValue;
	if (select.value !== oldValue) {
		select.value = ""; // the selected record was deleted
	}
}

async function loadMatches() {
	const response = await fetch("/matches");
	const matches = await response.json();
	document.getElementById("statMatches").textContent = matches.length;

	// If a league is selected in the filter, get only that league's matches
	let tableMatches = matches;
	const leagueId = document.getElementById("filterMatchLeague").value;
	if (leagueId) {
		const filterResponse = await fetch("/matches/league/" + leagueId);
		tableMatches = await filterResponse.json();
	}

	const table = document.getElementById("matchTable");
	table.innerHTML = "";

	tableMatches.forEach(match => {
		const leagueName = match.league ? match.league.name : "-";
		const homeName = match.homeTeam ? match.homeTeam.name : "-";
		const awayName = match.awayTeam ? match.awayTeam.name : "-";
		const playerNames = match.players.map(p => p.fullName).join(", ");

		table.innerHTML += `
			<tr>
				<td>${match.id}</td>
				<td>${match.matchDate}</td>
				<td>${leagueName}</td>
				<td>${homeName}</td>
				<td>${match.homeScore} - ${match.awayScore}</td>
				<td>${awayName}</td>
				<td>${playerNames}</td>
				<td>
					<button class="edit" onclick="editMatch(${match.id})">Edit</button>
					<button onclick="deleteMatch(${match.id})">Delete</button>
				</td>
			</tr>`;
	});

	// Fill the match list in the match-player form
	const select = document.getElementById("mpMatch");
	select.innerHTML = '<option value="">-- Match --</option>';
	matches.forEach(match => {
		const homeName = match.homeTeam ? match.homeTeam.name : "-";
		const awayName = match.awayTeam ? match.awayTeam.name : "-";
		select.innerHTML += `<option value="${match.id}">${homeName} - ${awayName} (${match.matchDate})</option>`;
	});

	searchTable("matchSearch", "matchTable");
	loadStandings();
}

document.getElementById("matchForm").addEventListener("submit", async (event) => {
	event.preventDefault();

	const homeId = document.getElementById("matchHome").value;
	const awayId = document.getElementById("matchAway").value;

	if (homeId === awayId) {
		alert("Home and away team cannot be the same!");
		return;
	}

	const match = {
		matchDate: document.getElementById("matchDate").value,
		homeScore: document.getElementById("matchHomeScore").value,
		awayScore: document.getElementById("matchAwayScore").value,
		league: { id: document.getElementById("matchLeague").value },
		homeTeam: { id: homeId },
		awayTeam: { id: awayId }
	};

	await saveRecord("matchForm", "/matches", match);
});

async function editMatch(id) {
	const response = await fetch("/matches/" + id);
	const match = await response.json();

	document.getElementById("matchDate").value = match.matchDate;
	document.getElementById("matchLeague").value = match.league ? match.league.id : "";
	document.getElementById("matchHome").value = match.homeTeam ? match.homeTeam.id : "";
	document.getElementById("matchAway").value = match.awayTeam ? match.awayTeam.id : "";
	document.getElementById("matchHomeScore").value = match.homeScore;
	document.getElementById("matchAwayScore").value = match.awayScore;
	startEdit("matchForm", id);
}

async function deleteMatch(id) {
	await fetch("/matches/" + id, { method: "DELETE" });
	loadMatches();
	loadPlayers();
}

// Add a player to a match (many-to-many relation)
document.getElementById("matchPlayerForm").addEventListener("submit", async (event) => {
	event.preventDefault();

	const matchId = document.getElementById("mpMatch").value;
	const playerId = document.getElementById("mpPlayer").value;

	const response = await fetch("/matches/" + matchId + "/players/" + playerId, { method: "PUT" });
	alert(await response.text());
	loadMatches();
	loadPlayers();
});

// Remove a player from a match
async function removePlayerFromMatch() {
	const matchId = document.getElementById("mpMatch").value;
	const playerId = document.getElementById("mpPlayer").value;

	if (!matchId || !playerId) {
		alert("Select a match and a player!");
		return;
	}

	const response = await fetch("/matches/" + matchId + "/players/remove/" + playerId, { method: "PUT" });
	alert(await response.text());
	loadMatches();
	loadPlayers();
}

// ===== STANDINGS =====

async function loadStandings() {
	const table = document.getElementById("standingsTable");
	const leagueId = document.getElementById("standingsLeague").value;

	if (!leagueId) {
		table.innerHTML = "";
		return;
	}

	const teamResponse = await fetch("/teams/league/" + leagueId);
	const teams = await teamResponse.json();

	const matchResponse = await fetch("/matches/league/" + leagueId);
	const matches = await matchResponse.json();

	// Create an empty row for every team in the league
	const stats = {};
	teams.forEach(team => {
		stats[team.id] = { name: team.name, played: 0, won: 0, drawn: 0, lost: 0, goalsFor: 0, goalsAgainst: 0, points: 0 };
	});

	// Go through every match and update both teams
	matches.forEach(match => {
		if (match.homeScore == null || match.awayScore == null) {
			return; // match has no score yet
		}

		const home = stats[match.homeTeam.id];
		const away = stats[match.awayTeam.id];
		if (!home || !away) {
			return; // one of the teams is not in this league anymore
		}

		home.played++;
		away.played++;
		home.goalsFor += match.homeScore;
		home.goalsAgainst += match.awayScore;
		away.goalsFor += match.awayScore;
		away.goalsAgainst += match.homeScore;

		if (match.homeScore > match.awayScore) {
			home.won++;
			away.lost++;
			home.points += 3;
		} else if (match.homeScore < match.awayScore) {
			away.won++;
			home.lost++;
			away.points += 3;
		} else {
			home.drawn++;
			away.drawn++;
			home.points += 1;
			away.points += 1;
		}
	});

	// Sort by points, then goal difference, then goals for
	const rows = Object.values(stats);
	rows.sort((a, b) =>
		(b.points - a.points) ||
		((b.goalsFor - b.goalsAgainst) - (a.goalsFor - a.goalsAgainst)) ||
		(b.goalsFor - a.goalsFor)
	);

	table.innerHTML = "";
	rows.forEach((row, index) => {
		table.innerHTML += `
			<tr>
				<td>${index + 1}</td>
				<td>${row.name}</td>
				<td>${row.played}</td>
				<td>${row.won}</td>
				<td>${row.drawn}</td>
				<td>${row.lost}</td>
				<td>${row.goalsFor}</td>
				<td>${row.goalsAgainst}</td>
				<td>${row.goalsFor - row.goalsAgainst}</td>
				<td class="points">${row.points}</td>
			</tr>`;
	});
}

// Load data when the page opens
loadLeagues();
loadTeams();
loadPlayers();
loadMatches();
