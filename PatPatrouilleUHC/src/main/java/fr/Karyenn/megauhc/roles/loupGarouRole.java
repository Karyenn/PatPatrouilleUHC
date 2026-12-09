package fr.lyssandre.megauhc.roles;

import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffect;

import org.bukkit.World;
/**
 * loupGarou
 */
public class loupGarouRole implements Role {

    @Override
    public String getId() {
        return "loupGarou";
    }

    @Override
    public String getDisplayName() {
        return "Loup-Garou";
    }

    @Override
    public String getDescription() {
        return "Un loup-garou qui attaque les villageois la nuit.";
    }

    @Override
    public void onAssign(Player player) {
        player.sendMessage("§aTu es le Loup-Garou !");
        // Ajoutez ici les effets ou objets spécifiques au rôle de loup-garou.
        long time = player.getWorld().getTime();

        if (time >= 13000 && time < 23000) {
            // C'est la nuit 🌙
            player.addPotionEffect(new PotionEffect(org.bukkit.potion.PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));
        }

        if (player.getWorld().getEnvironment() == World.Environment.THE_END) {
            // Le joueur est dans l'Ender 🌌
            player.addPotionEffect(new PotionEffect(org.bukkit.potion.PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1));
        }
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta swordMeta = sword.getItemMeta();
        swordMeta.addEnchant(Enchantment.SHARPNESS, 3, true);
        sword.setItemMeta(swordMeta);
        player.getInventory().addItem(sword);
        
    }

    @Override
    public void onRemove(Player player) {
        // Nettoyage des effets ou objets spécifiques au rôle de loup-garou.
        player.removePotionEffect(org.bukkit.potion.PotionEffectType.STRENGTH);
    }

    
}