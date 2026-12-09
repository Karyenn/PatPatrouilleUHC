package fr.lyssandre.megauhc.managers;

import fr.lyssandre.megauhc.Main;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;

/**
 * Gère la bordure de monde utilisée pendant la partie : taille initiale,
 * centre, et réduction progressive et automatique déclenchée par le
 * {@code TimerManager} en fonction du temps écoulé.
 */
public final class BorderManager {

    private final Main plugin;
    private World gameWorld;

    public BorderManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Initialise la bordure au début de partie : centre sur le lobby (ou la
     * position donnée) et taille initiale définie en configuration.
     */
    public void initializeBorder(World world, Location center) {
        this.gameWorld = world;
        WorldBorder border = world.getWorldBorder();
        int initialSize = plugin.getConfigManager().getInitialBorderSize();

        border.setCenter(center);
        border.setSize(initialSize);
        border.setWarningDistance(10);
        border.setWarningTime(15);
        border.setDamageAmount(0.5);
        border.setDamageBuffer(2.0);
    }

    /**
     * Lance la réduction progressive de la bordure vers sa taille finale,
     * répartie sur la durée (en secondes) fournie par l'appelant (en général
     * le temps restant avant le deathmatch).
     */
    public void shrinkBorder(long durationSeconds) {
        if (gameWorld == null) {
            return;
        }
        WorldBorder border = gameWorld.getWorldBorder();
        int finalSize = plugin.getConfigManager().getFinalBorderSize();
        border.setSize(finalSize, durationSeconds);
    }

    /** Réduit immédiatement la bordure à sa taille finale (utilisé pour le deathmatch). */
    public void forceFinalSize() {
        if (gameWorld == null) {
            return;
        }
        int finalSize = plugin.getConfigManager().getFinalBorderSize();
        gameWorld.getWorldBorder().setSize(finalSize, 30L);
    }

    /** Réinitialise la bordure à sa valeur par défaut (utilisé au reset de partie). */
    public void resetBorder() {
        if (gameWorld == null) {
            return;
        }
        gameWorld.getWorldBorder().reset();
        gameWorld = null;
    }

    public double getCurrentSize() {
        return gameWorld == null ? 0 : gameWorld.getWorldBorder().getSize();
    }
}
