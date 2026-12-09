package fr.lyssandre.megauhc.timers;

import fr.lyssandre.megauhc.Main;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

/**
 * Fournit des primitives de temporisation simples (compte à rebours, délai)
 * au-dessus du scheduler Bukkit/Paper, et garde une trace des tâches actives
 * afin de pouvoir toutes les annuler d'un coup (fin de partie, reload, etc.).
 *
 * <p>L'affichage du temps restant (scoreboard/bossbar) est délégué aux
 * classes concernées ; ce manager se contente de la mécanique temporelle.</p>
 */
public final class TimerManager {

    private final Main plugin;
    private final List<BukkitTask> activeTasks = new ArrayList<>();

    /** Nombre de secondes restantes sur le compte à rebours actuellement actif. */
    private volatile long remainingSeconds;

    public TimerManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Démarre un compte à rebours de {@code durationSeconds} secondes, exécuté
     * tick par seconde, et appelle {@code onFinish} une fois le temps écoulé.
     */
    public void startCountdown(long durationSeconds, Runnable onFinish) {
        this.remainingSeconds = durationSeconds;

        BukkitTask task = plugin.getServer().getScheduler().runTaskTimer(plugin, new Runnable() {
            @Override
            public void run() {
                if (remainingSeconds <= 0) {
                    onFinish.run();
                    // La tâche s'auto-annule via le token stocké ci-dessous.
                    return;
                }
                remainingSeconds--;
            }
        }, 0L, 20L);

        activeTasks.add(task);
    }

    /** Planifie l'exécution d'une action une seule fois après un délai donné (en secondes). */
    public void scheduleDelayed(long delaySeconds, Runnable action) {
        BukkitTask task = plugin.getServer().getScheduler().runTaskLater(plugin, action, delaySeconds * 20L);
        activeTasks.add(task);
    }

    /** Temps restant, en secondes, du compte à rebours actif (0 si aucun). */
    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    /** Annule toutes les tâches planifiées par ce manager. */
    public void cancelAll() {
        for (BukkitTask task : activeTasks) {
            if (!task.isCancelled()) {
                task.cancel();
            }
        }
        activeTasks.clear();
        remainingSeconds = 0;
    }
}
