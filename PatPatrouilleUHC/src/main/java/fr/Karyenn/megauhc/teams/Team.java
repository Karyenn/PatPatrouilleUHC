package fr.lyssandre.megauhc.teams;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Représente une équipe de joueurs pendant une partie MegaUHC.
 * Une équipe possède un nom, une couleur d'affichage et un ensemble de membres.
 */
public final class Team {

    private final UUID id;
    private String name;
    private TextColor color;
    private final Set<UUID> members = new LinkedHashSet<>();

    public Team(String name, TextColor color) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.color = color;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TextColor getColor() {
        return color;
    }

    public void setColor(TextColor color) {
        this.color = color;
    }

    /** Nom formaté avec la couleur de l'équipe, prêt à être affiché. */
    public Component getDisplayName() {
        return Component.text(name, color);
    }

    public Set<UUID> getMembers() {
        return members;
    }

    public boolean addMember(UUID playerId) {
        return members.add(playerId);
    }

    public boolean removeMember(UUID playerId) {
        return members.remove(playerId);
    }

    public boolean isMember(UUID playerId) {
        return members.contains(playerId);
    }

    public boolean isFull(int maxSize) {
        return members.size() >= maxSize;
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }
}
