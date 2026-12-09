package fr.lyssandre.megauhc.roles;

import org.bukkit.entity.Player;

/**
 * Contrat que doit respecter tout rôle du plugin.
 *
 * <p>Pour ajouter un nouveau rôle, il suffit de créer une classe qui implémente
 * cette interface puis de l'enregistrer via
 * {@link RoleManager#registerRole(Role)}. Aucune autre partie du code n'a besoin
 * d'être modifiée : c'est le principe d'extensibilité recherché par le plugin.</p>
 */
public interface Role {

    /** Identifiant technique unique du rôle (utilisé en configuration/sauvegarde). */
    String getId();

    /** Nom affiché aux joueurs, peut contenir des codes couleur '&'. */
    String getDisplayName();

    /** Courte description du rôle, affichée dans les GUI et au /role info. */
    String getDescription();

    /** Poids de tirage au sort : plus il est élevé, plus le rôle a de chances d'être distribué. */
    default int getWeight() {
        return 1;
    }

    /** Nombre maximum de joueurs pouvant recevoir ce rôle lors d'une même partie. */
    default int getMaxOccurrences() {
        return 1;
    }

    /**
     * Appelée une seule fois au moment où le rôle est attribué à un joueur
     * (typiquement pendant la phase {@code GRACE_PERIOD}). C'est ici que l'on
     * donne les objets de départ, les effets permanents, etc.
     */
    void onAssign(Player player);

    /**
     * Appelée quand le rôle est retiré du joueur (mort, fin de partie, reset).
     * Permet de nettoyer les effets, inventaires spéciaux, tâches planifiées, etc.
     */
    void onRemove(Player player);
}
