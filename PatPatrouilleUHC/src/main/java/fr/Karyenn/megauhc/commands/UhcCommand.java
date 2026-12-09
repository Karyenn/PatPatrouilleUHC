package fr.lyssandre.megauhc.commands;

import fr.lyssandre.megauhc.Main;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UhcCommand implements CommandExecutor {

    private final Main plugin;

    public UhcCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args

    ) {
        if (args.length == 1 && args[0].equalsIgnoreCase("start")) {
            // Start command logic
            boolean success = plugin.getGameManager().requestStart();

            if (success) {
                sender.sendMessage("§aLa partie va commencer !");
            } 
            else {
                sender.sendMessage("§cImpossible de démarrer la partie.");
            }
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("join")) {
            // Join command logic
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cSeul un joueur peut exécuter cette commande.");
                return true;
            }

            Player player = (Player) sender;
            boolean success = plugin.getGameManager().addParticipant(player);

            if (success) {
                sender.sendMessage("§aVous avez rejoint la partie !");
            } else {
                sender.sendMessage("§cImpossible de rejoindre la partie.");
            }
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("leave")) {
            // Leave command logic
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cSeul un joueur peut exécuter cette commande.");
                return true;
            }

            Player player = (Player) sender;
            boolean success = plugin.getGameManager().removeParticipant(player);

            if (success) {
                sender.sendMessage("§aVous avez quitté la partie !");
            } 
            else {
                sender.sendMessage("§cImpossible de quitter la partie.");
            }
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("phase")) {
            // Status command logic
            sender.sendMessage("§aPhase actuelle de la partie : " + plugin.getGameManager().getPhase());
            return true;
        }


        return true;
    }
}