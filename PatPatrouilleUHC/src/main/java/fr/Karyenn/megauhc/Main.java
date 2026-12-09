package fr.lyssandre.megauhc;

import fr.lyssandre.megauhc.managers.BorderManager;
import fr.lyssandre.megauhc.managers.ConfigManager;
import fr.lyssandre.megauhc.managers.GameManager;
import fr.lyssandre.megauhc.managers.RoleManager;
import fr.lyssandre.megauhc.managers.TeamManager;
import fr.lyssandre.megauhc.timers.TimerManager;
import org.bukkit.plugin.java.JavaPlugin;
import fr.lyssandre.megauhc.roles.ArcherRole;
import fr.lyssandre.megauhc.commands.UhcCommand;
import fr.lyssandre.megauhc.listeners.PlayerCombatListener;

/**
 * Point d'entrée du plugin MegaUHC.
 *
 * <p>Cette classe ne contient volontairement AUCUNE logique métier : son
 * unique rôle est d'initialiser les managers dans le bon ordre, de les
 * exposer aux autres classes du plugin, et de gérer proprement l'activation
 * / désactivation. Toute la logique réelle (jeu, rôles, teams, bordure...)
 * vit dans les packages dédiés.</p>
 */
public final class Main extends JavaPlugin {

    private static Main instance;

    // Managers principaux, initialisés dans onEnable().
    private ConfigManager configManager;
    private TimerManager timerManager;
    private GameManager gameManager;
    private TeamManager teamManager;
    private RoleManager roleManager;
    private BorderManager borderManager;

    @Override
    public void onEnable() {
        instance = this;

        // L'ordre d'initialisation compte : ConfigManager doit être prêt en premier
        // car les autres managers lisent la configuration dans leur constructeur.
        this.configManager = new ConfigManager(this);
        this.timerManager = new TimerManager(this);
        this.borderManager = new BorderManager(this);
        this.teamManager = new TeamManager(this);
        this.roleManager = new RoleManager(this);
        this.gameManager = new GameManager(this);

        registerCommands();
        registerListeners();
        registerDefaultRoles();

        getLogger().info("MegaUHC activé avec succès.");
    }

    @Override
    public void onDisable() {
        if (timerManager != null) {
            timerManager.cancelAll();
        }
        if (configManager != null) {
            configManager.save();
        }
        getLogger().info("MegaUHC désactivé.");
    }

    /**
     * Enregistrement des commandes (/uhc, /role, /team...).
     * Sera complété avec les classes du package {@code commands} à l'étape suivante.
     */
    private void registerCommands() {
        // Ex : getCommand("uhc").setExecutor(new UhcCommand(this));
        getCommand("uhc").setExecutor(new UhcCommand(this));
    }

    /**
     * Enregistrement des listeners Bukkit (dégâts, morts, connexions...).
     * Sera complété avec les classes du package {@code listeners}.
     */
    private void registerListeners() {
        // Ex : getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerCombatListener(this), this);
    }

    /**
     * Enregistre les rôles fournis nativement par le plugin auprès du
     * {@link RoleManager}. Les développeurs souhaitant ajouter leurs propres
     * rôles peuvent s'inspirer de cette méthode ou appeler
     * {@code getRoleManager().registerRole(...)} depuis un autre plugin.
     */
    private void registerDefaultRoles() {
        roleManager.registerRole(new ArcherRole());
        // Ex : roleManager.registerRole(new HunterRole());
    }

    public static Main getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public TimerManager getTimerManager() {
        return timerManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public RoleManager getRoleManager() {
        return roleManager;
    }

    public BorderManager getBorderManager() {
        return borderManager;
    }
}
