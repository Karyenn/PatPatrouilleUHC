package fr.lyssandre.megauhc.roles;

import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;

public class RyderRole implements Role {

    @Override
    public String getId() {
        return "ryder";
    }

    @Override
    public String getDisplayName() {
        return "Ryder";
    }

    @Override
    public String getDescription() {
        return "Un spécialiste du combat à distance.";
    }

    @Override
    public void onAssign(Player player) {
        player.sendMessage("§aTu es Ryder !");
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta bowmeta = bow.getItemMeta();
        bowmeta.addEnchant(Enchantment.POWER, 7, true);
        bow.setItemMeta(bowmeta);

        player.getInventory().addItem(bow);
        player.getInventory().addItem(new ItemStack(Material.ARROW, 32));

    }

    @Override
    public void onRemove(Player player) {
        // Rien à nettoyer pour le moment.
    }
}