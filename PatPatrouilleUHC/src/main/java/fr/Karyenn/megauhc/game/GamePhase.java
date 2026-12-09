package fr.lyssandre.megauhc.game;

/**
 * Représente les différentes phases d'une partie MegaUHC.
 * La phase courante est stockée et gérée par le {@link GameManager}.
 */
public enum GamePhase {

    /** Les joueurs attendent dans le lobby avant le lancement de la partie. */
    LOBBY,

    /** Compte à rebours de démarrage, plus assez de temps pour annuler facilement. */
    STARTING,

    /** Début de partie : PvP désactivé, temps de préparation (grâce). */
    GRACE_PERIOD,

    /** Partie en cours, PvP activé, bordure éventuellement en réduction. */
    PLAYING,

    /** Phase finale resserrée pour forcer la confrontation. */
    DEATHMATCH,

    /** La partie est terminée, affichage des résultats. */
    ENDED
}
