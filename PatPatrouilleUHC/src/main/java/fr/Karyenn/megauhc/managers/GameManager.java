package fr.lyssandre.megauhc.managers;

import fr.lyssandre.megauhc.Main;
import fr.lyssandre.megauhc.game.GamePhase;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Chef d'orchestre de la partie : détient la phase courante ({@link GamePhase})
 * et coordonne les autres managers (rôles, bordure, teams, timers) lors des
 * transitions d'état. Ne contient volontairement pas de logique détaillée de
 * bordure/rôles/etc. : celle-ci reste dans les managers dédiés, conformément
 * au principe de responsabilité unique.
 */
public final class GameManager {

    private final Main plugin;
    private GamePhase phase = GamePhase.LOBBY;

    /** Joueurs actuellement inscrits à la partie (présents dans le lobby ou en jeu). */
    private final Set<UUID> participants = new LinkedHashSet<>();

    public GameManager(Main plugin) {
        this.plugin = plugin;
    }

    public GamePhase getPhase() {
        return phase;
    }

    private void setPhase(GamePhase newPhase) {
        this.phase = newPhase;
        plugin.getLogger().info("Phase de partie -> " + newPhase);
    }

    // ----- Gestion des participants -----

    public boolean addParticipant(Player player) {
        if (phase != GamePhase.LOBBY) {
            return false; // Impossible de rejoindre une partie déjà lancée.
        }
        return participants.add(player.getUniqueId());
    }

    public boolean removeParticipant(Player player) {
        return participants.remove(player.getUniqueId());
    }

    public boolean isParticipant(Player player) {
        return participants.contains(player.getUniqueId());
    }

    public int getParticipantCount() {
        return participants.size();
    }

    public Set<UUID> getParticipants() {
        return participants;
    }

    // ----- Transitions de la state machine -----

    /**
     * Tente de démarrer le compte à rebours de la partie. Échoue si le
     * nombre minimum de joueurs n'est pas atteint ou si une partie est déjà
     * en cours.
     */
    public boolean requestStart() {
        if (phase != GamePhase.LOBBY) {
            return false;
        }
        if (participants.size() < plugin.getConfigManager().getMinPlayers()) {
            return false;
        }
        setPhase(GamePhase.STARTING);
        plugin.getTimerManager().startCountdown(plugin.getConfigManager().getStartCountdownSeconds(),
                this::beginGracePeriod);
        return true;
    }

    /** Appelée automatiquement à la fin du compte à rebours de démarrage. */
    private void beginGracePeriod() {
        setPhase(GamePhase.GRACE_PERIOD);

        Location worldSpawn = participants.isEmpty()
                ? null
                : plugin.getServer().getWorlds().get(0).getSpawnLocation();

        if (worldSpawn != null) {
            plugin.getBorderManager().initializeBorder(worldSpawn.getWorld(), worldSpawn);
        }

        teleportParticipantsToGame();
        plugin.getRoleManager().distributeRoles(getOnlineParticipants());

        plugin.getTimerManager().startCountdown(plugin.getConfigManager().getGracePeriodSeconds(),
                this::beginPlaying);
    }

    /** Appelée à la fin de la période de grâce : le PvP devient actif. */
    private void beginPlaying() {
        setPhase(GamePhase.PLAYING);

        int durationMinutes = plugin.getConfigManager().getUhcDurationMinutes();
        int shrinkStartMinute = plugin.getConfigManager().getBorderShrinkStartMinute();
        long delaySeconds = shrinkStartMinute * 60L;
        long shrinkDurationSeconds = Math.max(60, (durationMinutes - shrinkStartMinute) * 60L);

        plugin.getTimerManager().scheduleDelayed(delaySeconds,
                () -> plugin.getBorderManager().shrinkBorder(shrinkDurationSeconds));

        plugin.getTimerManager().startCountdown(durationMinutes * 60L, this::beginDeathmatch);
    }

    /** Déclenche la phase finale : bordure resserrée immédiatement. */
    private void beginDeathmatch() {
        setPhase(GamePhase.DEATHMATCH);
        plugin.getBorderManager().forceFinalSize();
    }

    /** Termine la partie et réinitialise l'état interne pour permettre une nouvelle partie. */
    public void endGame() {
        setPhase(GamePhase.ENDED);
        plugin.getTimerManager().cancelAll();
        plugin.getBorderManager().resetBorder();
        plugin.getRoleManager().clearAssignments();
        plugin.getTeamManager().clearAll();
        participants.clear();
        setPhase(GamePhase.LOBBY);
    }

    private void teleportParticipantsToGame() {
        Location spawn = plugin.getServer().getWorlds().get(0).getSpawnLocation();
        for (Player player : getOnlineParticipants()) {
            player.teleport(spawn);
            player.setGameMode(GameMode.SURVIVAL);
        }
    }

    private java.util.List<Player> getOnlineParticipants() {
        return participants.stream()
                .map(plugin.getServer()::getPlayer)
                .filter(java.util.Objects::nonNull)
                .toList();
    }
}
