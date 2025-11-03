package tests;

import typeJoueur.Humain;
import stable.IPlateau;
import typeJoueur.MoteurIntelligent;
import board.Coordonnees;
import stable.IJoueur;
import board.Plateau;
import org.junit.jupiter.api.Test;

import static factory.JoueurFactory.creerJoueur;
import static factory.plateauFactory.creerPlateau;
import static org.junit.jupiter.api.Assertions.*;

class MoteurIntelligentTest {

    private IPlateau plateau;

    @Test
    void test() {
        // Initialisation du moteur intelligent et du plateau
        IJoueur moteur = creerJoueur("MoteurIntelligent","black",3);
        IJoueur joueurBlanc = creerJoueur("Humain","white",0); // Adversaire fictif
        plateau = creerPlateau("Plateau", moteur, joueurBlanc);
        plateau.boardsize(9); // Taille du plateau : 9x9

    //testGenmove_EmptyBoard() {
        // Cas où le plateau est vide
        String move1 = moteur.genmove(plateau);

        // Vérifie que le coup généré est valide
        Coordonnees coord1 = plateau.verifPlay(move1);
        assertNotNull(coord1, "Le coup généré doit être valide.");
        plateau.clear_board();

    //testGenmove_NearExistingPions
        // Place un pion initial pour le joueur noir
        Coordonnees initialMove = new Coordonnees(5, 5);
        plateau.setPions(initialMove, moteur.getSymbole());

        // Demande au moteur de générer un coup
        String move2 = moteur.genmove(plateau);

        // Vérifie que le coup généré est autour du pion existant
        Coordonnees coord2 = plateau.verifPlay(move2);
        assertNotNull(coord2, "Le coup généré doit être valide.");
        assertTrue(
                Math.abs(coord2.colonne() - 5) <= 1 && Math.abs(coord2.ligne() - 5) <= 1,
                "Le coup doit être adjacent au pion existant."
        );

        plateau.clear_board();
    //testMinimax_PrioritizeWinningMove
        // Crée une configuration où le moteur peut gagner
        plateau.setPions(new Coordonnees(5, 5), moteur.getSymbole());
        plateau.setPions(new Coordonnees(5, 6), moteur.getSymbole());
        plateau.setPions(new Coordonnees(5, 7), moteur.getSymbole());
        plateau.setPions(new Coordonnees(5, 8), moteur.getSymbole());

        // Génère un coup
        String move3 = moteur.genmove(plateau);

        // Vérifie que le moteur joue le coup gagnant
        assertEquals("E4", move3, "Le moteur doit jouer le coup gagnant pour compléter une ligne.");

        plateau.clear_board();
    //testMinimax_BlockOpponentWinningMove()
        // Crée une configuration où l'adversaire peut gagner
        plateau.setPions(new Coordonnees(5, 5), 'O'); // Symbole de l'adversaire
        plateau.setPions(new Coordonnees(5, 6), 'O');
        plateau.setPions(new Coordonnees(5, 7), 'O');
        plateau.setPions(new Coordonnees(5, 8), 'O');

        // Génère un coup
        String move4 = moteur.genmove(plateau);

        // Vérifie que le moteur bloque le coup gagnant
        assertEquals("E4", move4, "Le moteur doit bloquer le coup gagnant de l'adversaire.");

        plateau.clear_board();
    //testGenmove_PlateauPlein()
        // Remplit tout le plateau sauf une case
        for (int ligne = 1; ligne <= plateau.getTaille(); ligne++) {
            for (int colonne = 1; colonne <= plateau.getTaille(); colonne++) {
                Coordonnees c = new Coordonnees(colonne, ligne);
                plateau.setPions(c, 'O');
            }
        }
        Coordonnees derniereCase = new Coordonnees(9, 9);
        plateau.supprimerPion(derniereCase);

        // Simule un coup pour initialiser dernierJoueur
        plateau.play("black", "I9");

        // Génère un coup
        String move5 = moteur.genmove(plateau);

        // Vérifie que le moteur retourne "pass" si aucune case n'est disponible
        assertEquals("pass", move5, "Le moteur doit passer si aucune case n'est disponible.");

        plateau.clear_board();
    //testGenmove_NoMovesLeft()
        // Remplit entièrement le plateau
        for (int ligne = 1; ligne <= plateau.getTaille(); ligne++) {
            for (int colonne = 1; colonne <= plateau.getTaille(); colonne++) {
                Coordonnees c = new Coordonnees(colonne, ligne);
                plateau.setPions(c, 'O');
            }
        }

        // Génère un coup
        String move6 = moteur.genmove(plateau);

        // Vérifie que le moteur retourne "pass"
        assertEquals("pass", move6, "Le moteur doit passer si aucune case n'est disponible.");
    }
}
