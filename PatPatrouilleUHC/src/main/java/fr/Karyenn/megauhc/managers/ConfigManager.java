package fr.lyssandre.megauhc.managers;

import fr.lyssandre.megauhc.Main;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

/**
 * Centralise le chargement, l'accès et la sauvegarde de la configuration
 * du plugin (config.yml). Toutes les valeurs réglables par l'administrateur
 * transitent par cette classe afin d'éviter d'éparpiller des accès directs
 * à la configuration Bukkit dans tout le code.
 */
public final class ConfigManager {

    private final Main plugin;
    private File configFile;
    private FileConfiguration config;

    public ConfigManager(Main plugin) {
        this.plugin = plugin;
        setup();
    }

    /**
     * Copie le config.yml embarqué dans le jar (s'il n'existe pas déjà)
     * puis charge le fichier depuis le disque.
     */
    private void setup() {
        configFile = new File(plugin.getDataFolder(), "config.yml");

        if (!configFile.exists()) {
            plugin.getDataFolder().mkdirs();
            plugin.saveResource("config.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(configFile);

        // Fusionne les valeurs par défaut manquantes (utile après une mise à jour du plugin).
        try (InputStreamReader defaultStream = new InputStreamReader(
                plugin.getResource("config.yml"), StandardCharsets.UTF_8)) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(defaultStream);
            config.setDefaults(defaultConfig);
            config.options().copyDefaults(true);
            save();
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Impossible de charger la configuration par défaut.", e);
        }
    }

    /** Recharge la configuration depuis le disque (utile pour /uhc reload). */
    public void reload() {
        config = YamlConfiguration.loadConfiguration(configFile);
    }

    /** Sauvegarde la configuration actuelle sur le disque. */
    public void save() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Impossible de sauvegarder la configuration.", e);
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    // ----- Accès typés aux valeurs les plus utilisées -----

    public int getMinPlayers() {
        return config.getInt("game.min-players", 2);
    }

    public int getMaxPlayers() {
        return config.getInt("game.max-players", 40);
    }

    public int getStartCountdownSeconds() {
        return config.getInt("game.start-countdown-seconds", 30);
    }

    public int getGracePeriodSeconds() {
        return config.getInt("game.grace-period-seconds", 300);
    }

    public int getUhcDurationMinutes() {
        return config.getInt("game.uhc-duration-minutes", 60);
    }

    public int getInitialBorderSize() {
        return config.getInt("border.initial-size", 3000);
    }

    public int getFinalBorderSize() {
        return config.getInt("border.final-size", 100);
    }

    public int getBorderShrinkStartMinute() {
        return config.getInt("border.shrink-start-minute", 20);
    }

    public boolean areRolesEnabled() {
        return config.getBoolean("roles.enabled", true);
    }

    public String getLobbyWorldName() {
        return config.getString("lobby.world", "world");
    }

    /**
     * Récupère la position du lobby telle qu'enregistrée en configuration.
     * Retourne {@code null} si aucune position n'a encore été définie.
     */
    public Location getLobbyLocation() {
        if (!config.contains("lobby.x")) {
            return null;
        }
        World world = plugin.getServer().getWorld(getLobbyWorldName());
        if (world == null) {
            return null;
        }
        double x = config.getDouble("lobby.x");
        double y = config.getDouble("lobby.y");
        double z = config.getDouble("lobby.z");
        float yaw = (float) config.getDouble("lobby.yaw");
        float pitch = (float) config.getDouble("lobby.pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }

    /** Enregistre une nouvelle position de lobby et sauvegarde immédiatement. */
    public void setLobbyLocation(Location location) {
        config.set("lobby.world", location.getWorld().getName());
        config.set("lobby.x", location.getX());
        config.set("lobby.y", location.getY());
        config.set("lobby.z", location.getZ());
        config.set("lobby.yaw", location.getYaw());
        config.set("lobby.pitch", location.getPitch());
        save();
    }
}
