package fr.lyssandre.megauhc.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;

import fr.lyssandre.megauhc.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class PlayerCombatListener implements Listener {
    private final Main plugin;

    public PlayerCombatListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (plugin.getRoleManager().getPlayersWithRole("archer").contains(player.getUniqueId())) {
            System.out.println("L'Archer vient de tirer !");
        }

        if (plugin.getRoleManager().getPlayersWithRole("cupidon").contains(player.getUniqueId())) {
            if (event.getBow() != null && event.getBow().getItemMeta() != null) {
                Component displayName = event.getBow().getItemMeta().displayName();
                if (displayName != null && displayName.equals(Component.text("Arc de Cupidon", NamedTextColor.LIGHT_PURPLE))) {
                    System.out.println("Cupidon a tiré une flèche !");
                }
            }
        }
    }
}