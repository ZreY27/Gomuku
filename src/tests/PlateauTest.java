package tests;

import typeJoueur.Humain;
import stable.IPlateau;
import board.Coordonnees;
import board.Plateau;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlateauTest {

    
    private IPlateau plateau;

    // Méthode appelée avant chaque test pour initialiser un nouvel objet Plateau
    @BeforeEach
    void setUp() {

        plateau = new Plateau(new Humain("black"), new Humain("white"));
    }

    // Test 1 : Vérifier que le plateau s'affiche bien avec la taille donnée
    @Test
    void testBoardsize() {
        plateau.boardsize(5); // Définir la taille du plateau à 5x5
        String board = plateau.showboard();

        // Vérifier que le plateau a bien la taille définie
        assertTrue(board.contains("A")); // Vérifie si la première ligne contient la lettre A(colonnes)
        assertTrue(board.contains("B")); // Vérifie si la première ligne contient la lettre B(colonnes)
        assertTrue(board.contains("C")); // Vérifie si la première ligne contient la lettre C(colonnes)
        assertTrue(board.contains("D")); // Vérifie si la première ligne contient la lettre D(colonnes)
        assertTrue(board.contains("E")); // Vérifie si la première ligne contient la lettre E(colonnes)

        // Vérifie que la première ligne a bien les coordonnées numériques (lignes)
        assertTrue(board.contains("1"));
        assertTrue(board.contains("2"));
        assertTrue(board.contains("3"));
        assertTrue(board.contains("4"));
        assertTrue(board.contains("5"));
    }

    // Test 2 : Vérifier qu'un coup est jouable
    @Test
    void testPlayValidMove() {
        plateau.boardsize(5);

        // Vérifier que le coup peut être joué pour le joueur "black" à la position "A1"
        boolean result = plateau.play("black", "A1");
        assertTrue(result, "Le coup doit être jouable.");

        // Vérifier si le pion 'X' est bien placé dans la position A1
        String board = plateau.showboard();
        assertTrue(board.contains("X"), "Le pion noir doit être placé à la position A1.");

        // Vérifier que le pion est bien présent dans la HashMap
        Coordonnees coord = new Coordonnees(1, 1); // "A1" correspond à (1,1)
        assertTrue(plateau.getPions().containsKey(coord), "Le pion doit être ajouté dans la HashMap.");
        assertEquals('X', plateau.getPions().get(coord), "Le pion placé à A1 doit être un 'X'.");
    }

    // Test 3 : Vérifier qu'un coup n'est pas jouable
    @Test
    void testPlayInvalidMove() {
        plateau.boardsize(5);

        // Jouer un coup à une position incorrecte (mauvais format)
        boolean result1 = plateau.play("black", "AA");
        assertFalse(result1, "Le coup avec des coordonnées invalides ne doit pas être jouable.");

        // Jouer un coup sur une case déjà occupée
        plateau.play("black", "A1"); // Premier coup "black" à A1
        boolean result2 = plateau.play("white", "A1"); // Tentative de jouer "white" à A1, qui est déjà occupée
        assertFalse(result2, "Un coup sur une case déjà occupée ne doit pas être jouable.");

        // Jouer un coup en dehors des limites du plateau
        boolean result3 = plateau.play("white", "F6"); // "F6" est hors du plateau 5x5
        assertFalse(result3, "Le coup en dehors des limites du plateau ne doit pas être jouable.");
    }

    // Test 4 : Vérifier que la méthode clear_board fonctionne bien
    @Test
    void testClearBoard() {
        // Initialisation du plateau
        plateau.boardsize(5);

        // Jouer quelques coups
        plateau.play("black", "A1");
        plateau.play("white", "B2");

        // Vérifier que les pions sont placés avant de vider le plateau
        String boardBeforeClear = plateau.showboard();  // Utilisation de showboard() pour l'affichage du plateau
        assertTrue(boardBeforeClear.contains("X"));
        assertTrue(boardBeforeClear.contains("O"));

        // Vérifier que les pions sont bien dans la HashMap avant de vider le plateau
        Coordonnees coordBlack = new Coordonnees(1, 1);
        Coordonnees coordWhite = new Coordonnees(2, 2);
        assertTrue(plateau.getPions().containsKey(coordBlack), "Le pion noir doit être dans la HashMap.");
        assertEquals('X', plateau.getPions().get(coordBlack), "Le pion noir dans la HashMap doit être un 'X'.");
        assertTrue(plateau.getPions().containsKey(coordWhite), "Le pion blanc doit être dans la HashMap.");
        assertEquals('O', plateau.getPions().get(coordWhite), "Le pion blanc dans la HashMap doit être un 'O'.");

        // Vider le plateau
        plateau.clear_board();

        // Vérifier que les pions ont bien été enlevés du plateau et de la HashMap
        String boardAfterClear = plateau.showboard();  // Utilisation de showboard() pour l'affichage du plateau
        assertFalse(boardAfterClear.contains("X"));
        assertFalse(boardAfterClear.contains("O"));
        assertFalse(plateau.getPions().containsKey(coordBlack), "Le pion noir ne doit plus être dans la HashMap après clear.");
        assertFalse(plateau.getPions().containsKey(coordWhite), "Le pion blanc ne doit plus être dans la HashMap après clear.");

    }


    // Test 5 : Vérifier l'affichage des scores séparément
    @Test
    void testShowScore() {
        plateau.boardsize(5);

        // Initialiser les scores
        plateau.play("black", "A1");
        plateau.play("white", "B2");

    }
}
