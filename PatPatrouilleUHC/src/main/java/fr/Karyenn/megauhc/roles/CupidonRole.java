package fr.lyssandre.megauhc.roles;
import org.bukkit.entity.Player;

import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class CupidonRole implements Role {

    @Override
    public String getId() {
        return "cupidon";
    }

    @Override
    public String getDisplayName() {
        return "Cupidon";
    }

    public String getDescription() {
        return "Cupidon peut lier deux joueurs ensemble.";
    }

    public void onAssign(Player player) {
        player.sendMessage("§aTu es Cupidon !");
        // Ajoutez ici les effets ou objets spécifiques au rôle de Cupidon.
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta bowMeta = bow.getItemMeta();
        bowMeta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, new AttributeModifier(UUID.randomUUID(), "custom_damage", 0, AttributeModifier.Operation.ADD_NUMBER));
        bowMeta.addEnchant(Enchantment.INFINITY, 1, true);
        bowMeta.displayName(Component.text("Arc de Cupidon", NamedTextColor.LIGHT_PURPLE));
        bowMeta.lore(java.util.Arrays.asList(
            Component.text("Spécialité: Lier deux joueurs ensemble. Tirez une flèche sur un joueur pour le lier à un autre joueur.", NamedTextColor.GRAY),
            Component.text("Vous ne pouvez tirer que sur deux joueurs seulement.", NamedTextColor.GRAY)));
        bow.setItemMeta(bowMeta);
        player.getInventory().addItem(bow);
        player.getInventory().addItem(new ItemStack(Material.ARROW, 1));
    }

    public void onRemove(Player player) {
        // Nettoyage des effets ou objets spécifiques au rôle de Cupidon.
        player.getInventory().remove(Material.BOW);
        player.getInventory().remove(Material.ARROW);
    }
    
}
