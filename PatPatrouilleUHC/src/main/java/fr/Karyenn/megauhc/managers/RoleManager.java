package fr.lyssandre.megauhc.managers;

import fr.lyssandre.megauhc.Main;
import fr.lyssandre.megauhc.roles.Role;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Registre central des rôles disponibles et responsable de leur distribution
 * aléatoire aux joueurs en début de partie.
 *
 * <p>Cette classe constitue l'API interne d'extension du plugin : tout
 * développeur souhaitant ajouter un rôle doit uniquement implémenter
 * {@link Role} puis appeler {@link #registerRole(Role)}, en général dans
 * {@code Main#onEnable()}.</p>
 */
public final class RoleManager {

    private final Main plugin;

    /** Rôles enregistrés, indexés par identifiant technique. */
    private final Map<String, Role> registeredRoles = new LinkedHashMap<>();

    /** Rôle actuellement attribué à chaque joueur (UUID -> id du rôle). */
    private final Map<UUID, String> assignedRoles = new HashMap<>();

    private final Random random = new Random();

    public RoleManager(Main plugin) {
        this.plugin = plugin;
    }

    /**
     * Enregistre un nouveau rôle dans le plugin.
     * Si un rôle avec le même identifiant existe déjà,
     * une exception est levée.
     */
    public void registerRole(Role role) {
        if (registeredRoles.containsKey(role.getId())) {
            throw new IllegalArgumentException(
            "Impossible d'enregistrer le rôle '" + role.getId() + "' : un rôle avec cet identifiant existe déjà."
            );
        }
        registeredRoles.put(role.getId(), role);
        plugin.getLogger().info("Rôle enregistré : " + role.getId());
    }

    public void unregisterRole(String id) {
        registeredRoles.remove(id);
    }

    public Optional<Role> getRole(String id) {
        return Optional.ofNullable(registeredRoles.get(id));
    }

    public Collection<Role> getRegisteredRoles() {
        return Collections.unmodifiableCollection(registeredRoles.values());
    }

    /**
     * Distribue aléatoirement les rôles enregistrés parmi la liste de joueurs
     * fournie, en respectant le poids ({@link Role#getWeight()}) et le nombre
     * maximum d'occurrences ({@link Role#getMaxOccurrences()}) de chaque rôle,
     * ainsi que la limite globale définie en configuration.
     */
    public void distributeRoles(List<Player> players) {
        if (!plugin.getConfigManager().areRolesEnabled() || registeredRoles.isEmpty()) {
            return;
        }

        List<Player> shuffled = new ArrayList<>(players);
        Collections.shuffle(shuffled, random);

        int maxSpecialRoles = Math.min(
                plugin.getConfigManager().getConfig().getInt("roles.max-special-roles", 5),
                shuffled.size()
        );

        // Construit un "sac à pioche" pondéré à partir des rôles disponibles.
        List<Role> weightedPool = buildWeightedPool();
        Map<String, Integer> occurrenceCount = new HashMap<>();

        int assigned = 0;
        int index = 0;
        while (assigned < maxSpecialRoles && index < shuffled.size() && !weightedPool.isEmpty()) {
            Role chosen = weightedPool.get(random.nextInt(weightedPool.size()));
            int current = occurrenceCount.getOrDefault(chosen.getId(), 0);

            if (current >= chosen.getMaxOccurrences()) {
                weightedPool.removeIf(r -> r.getId().equals(chosen.getId()));
                continue;
            }

            Player target = shuffled.get(index++);
            assignRole(target, chosen);
            occurrenceCount.merge(chosen.getId(), 1, Integer::sum);
            assigned++;
        }
    }

    /** Construit la liste pondérée servant au tirage aléatoire. */
    private List<Role> buildWeightedPool() {
        List<Role> pool = new ArrayList<>();
        for (Role role : registeredRoles.values()) {
            for (int i = 0; i < Math.max(1, role.getWeight()); i++) {
                pool.add(role);
            }
        }
        return pool;
    }

    /** Attribue manuellement un rôle précis à un joueur (ex : commande /role give). */
    public void assignRole(Player player, Role role) {
        removeRole(player); // On retire un éventuel rôle précédent avant d'en assigner un nouveau.
        assignedRoles.put(player.getUniqueId(), role.getId());
        role.onAssign(player);
    }

    /** Retire le rôle actuel d'un joueur, s'il en a un. */
    public void removeRole(Player player) {
        String currentId = assignedRoles.remove(player.getUniqueId());
        if (currentId != null) {
            getRole(currentId).ifPresent(role -> role.onRemove(player));
        }
    }

    /** Retourne le rôle actuellement assigné à un joueur, s'il existe. */
    public Optional<Role> getPlayerRole(Player player) {
        String id = assignedRoles.get(player.getUniqueId());
        return id == null ? Optional.empty() : getRole(id);
    }

    /** Réinitialise toutes les attributions (appelé en fin de partie). */
    public void clearAssignments() {
        assignedRoles.clear();
    }
    public List<UUID> getPlayersWithRole(String roleId) {
        List<UUID> players = new ArrayList<>();

        for (Map.Entry<UUID, String> entry : assignedRoles.entrySet()) {
        if (entry.getValue().equals(roleId)) {
            players.add(entry.getKey());
        }
        }

     return players;
    }
}
