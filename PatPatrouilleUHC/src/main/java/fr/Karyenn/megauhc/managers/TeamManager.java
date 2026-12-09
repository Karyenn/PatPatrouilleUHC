package fr.lyssandre.megauhc.managers;

import fr.lyssandre.megauhc.Main;
import fr.lyssandre.megauhc.teams.Team;
import net.kyori.adventure.text.format.TextColor;

import org.bukkit.entity.Player;

import java.util.*;

/**
 * Gère le cycle de vie des équipes : création, suppression, adhésion et
 * recherche de l'équipe d'un joueur. Les règles (taille max, friendly-fire)
 * sont lues depuis la configuration via {@link ConfigManager}.
 */
public final class TeamManager {

    private final Main plugin;
    private final Map<UUID, Team> teamsById = new LinkedHashMap<>();

    public TeamManager(Main plugin) {
        this.plugin = plugin;
    }

    /** Crée une nouvelle équipe avec un nom donné et une couleur assignée automatiquement. */
    public Team createTeam(String name, TextColor color) {
        Team team = new Team(name, color);
        team.setName(name);
        teamsById.put(team.getId(), team);
        return team;
    }

    public void deleteTeam(UUID teamId) {
        teamsById.remove(teamId);
    }

    public Collection<Team> getTeams() {
        return Collections.unmodifiableCollection(teamsById.values());
    }

    public Optional<Team> getTeam(UUID teamId) {
        return Optional.ofNullable(teamsById.get(teamId));
    }

    /** Recherche l'équipe à laquelle appartient un joueur, si elle existe. */
    public Optional<Team> getTeamOf(Player player) {
        return teamsById.values().stream()
                .filter(team -> team.isMember(player.getUniqueId()))
                .findFirst();
    }

    /**
     * Fait rejoindre une équipe à un joueur, en respectant la taille maximale
     * configurée. Retire automatiquement le joueur de son équipe précédente.
     *
     * @return true si l'adhésion a réussi, false si l'équipe est pleine.
     */
    public boolean joinTeam(Player player, Team team) {
        int maxSize = plugin.getConfigManager().getConfig().getInt("teams.max-team-size", 2);
        if (team.isFull(maxSize)) {
            return false;
        }
        leaveCurrentTeam(player);
        team.addMember(player.getUniqueId());
        return true;
    }

    /** Retire le joueur de son équipe actuelle, en supprimant l'équipe si elle devient vide. */
    public void leaveCurrentTeam(Player player) {
        getTeamOf(player).ifPresent(team -> {
            team.removeMember(player.getUniqueId());
            if (team.isEmpty()) {
                deleteTeam(team.getId());
            }
        });
    }

    /** Vérifie si deux joueurs appartiennent à la même équipe (utile pour le friendly-fire). */
    public boolean areTeammates(Player a, Player b) {
        Optional<Team> teamA = getTeamOf(a);
        Optional<Team> teamB = getTeamOf(b);
        return teamA.isPresent() && teamA.equals(teamB);
    }

    public boolean isFriendlyFireEnabled() {
        return plugin.getConfigManager().getConfig().getBoolean("teams.friendly-fire", false);
    }

    /** Supprime toutes les équipes (appelé en fin de partie / reset). */
    public void clearAll() {
        teamsById.clear();
    }
}
