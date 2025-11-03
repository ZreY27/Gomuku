package ihm;

import stable.IJoueur;
import stable.IPlateau;
import stable.Joueur;
import typeJoueur.Humain;
import typeJoueur.MoteurRandom;
import typeJoueur.MoteurIntelligent;
import board.Plateau;

import java.util.Scanner;

import static factory.JoueurFactory.creerJoueur;
import static factory.plateauFactory.creerPlateau;

public class Partie {

    private IPlateau plateau;
    private IJoueur blackPlayer;
    private IJoueur whitePlayer;

    public Partie() {
        configurerJoueurs();
        this.plateau = creerPlateau("Plateau",blackPlayer,whitePlayer);
    }

    public void demarrer() {
        Scanner sc = new Scanner(System.in);

        // Étape 1 : Demander la taille du plateau
        System.out.println("= Gomoku Game");
        System.out.println("? Enter board size (between 5 and 25):");
        int taillePlateau = 0;

        while (true) {
            try {
                taillePlateau = Integer.parseInt(sc.nextLine());
                if (taillePlateau >= 5 && taillePlateau <= 25) {
                    break;
                } else {
                    System.out.println("? Invalid size. Enter a number between 5 and 25.");
                }
            } catch (NumberFormatException e) {
                System.out.println("? Invalid input. Enter a number between 5 and 25.");
            }
        }

        // Initialiser le plateau
        plateau.boardsize(taillePlateau);
        System.out.println("= Board size set to " + taillePlateau + "x" + taillePlateau);
        System.out.println(plateau.showboard());

        // Démarrer le jeu
        jouerPartie();
    }

    private void configurerJoueurs() {
        Scanner sc = new Scanner(System.in);

        System.out.println("? Choose game mode:");
        System.out.println("? 1. Player vs Player");
        System.out.println("? 2. Player vs AI");
        System.out.println("? 3. AI vs AI");

        int choixMode = 0;
        while (choixMode < 1 || choixMode > 3) {
            try {
                System.out.print("= Your choice (1/2/3): ");
                choixMode = Integer.parseInt(sc.nextLine());
                if (choixMode < 1 || choixMode > 3) {
                    System.out.println("? Invalid choice. Enter 1, 2, or 3.");
                }
            } catch (NumberFormatException e) {
                System.out.println("? Invalid input. Enter a number.");
            }
        }

        switch (choixMode) {
            case 1 -> {
                System.out.println("= Mode: Player vs Player.");
                blackPlayer = creerJoueur("Humain","black",0);
                whitePlayer = creerJoueur("Humain","white",0);
            }
            case 2 -> {
                System.out.println("= Mode: Player vs AI.");
                System.out.println("? Choose your color (black/white):");
                String couleurHumain = choisirCouleur(sc);

                String couleurIA = couleurHumain.equals("black") ? "white" : "black";
                blackPlayer = couleurHumain.equals("black") ? creerJoueur("Humain","black",0) : creerIA("black", sc);
                whitePlayer = couleurHumain.equals("white") ? creerJoueur("Humain","white",0) : creerIA("white", sc);
            }
            case 3 -> {
                System.out.println("= Mode: AI vs AI.");
                blackPlayer = creerIA("black", sc);
                whitePlayer = creerIA("white", sc);
            }
        }
    }

    private String choisirCouleur(Scanner sc) {
        while (true) {
            String couleur = sc.nextLine().toLowerCase();
            if (couleur.equals("black") || couleur.equals("white")) {
                return couleur;
            }
            System.out.println("? Invalid color. Choose 'black' or 'white':");
        }
    }

    private IJoueur creerIA(String couleur, Scanner sc) {
        System.out.println("? Choose AI type for " + couleur + ":");
        System.out.println("? 1. Random AI");
        System.out.println("? 2. Intelligent AI (Minimax)");

        int choixIA = 0;
        while (choixIA < 1 || choixIA > 2) {
            try {
                System.out.print("= Your choice (1/2): ");
                choixIA = Integer.parseInt(sc.nextLine());
                if (choixIA < 1 || choixIA > 2) {
                    System.out.println("? Invalid choice. Enter 1 or 2.");
                }
            } catch (NumberFormatException e) {
                System.out.println("? Invalid input. Enter a number.");
            }
        }

        if (choixIA == 1) {
            return creerJoueur("MoteurRandom",couleur,0);
        } else {
            System.out.println("? Enter depth for Minimax AI (1-10):");
            int profondeur = 0;
            while (profondeur < 1 || profondeur > 10) {
                try {
                    profondeur = Integer.parseInt(sc.nextLine());
                    if (profondeur < 1 || profondeur > 10) {
                        System.out.println("? Invalid depth. Enter a number between 1 and 10.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("? Invalid input. Enter a number.");
                }
            }
            return creerJoueur("MoteurIntelligent",couleur,profondeur);
        }
    }
    /**
     * Gère le déroulement du jeu en console.
     */
    private void jouerPartie() {
        Scanner sc = new Scanner(System.in);
        String currentPlayer = "black"; // Le joueur qui commence

        System.out.println("? Game start. Enter 'help' for commands.");

        while (true) {
            IJoueur joueurActuel = currentPlayer.equals("black") ? blackPlayer : whitePlayer;

            if (joueurActuel.genmove(plateau) != null) {
                System.out.println("= " + currentPlayer + " (AI) is playing.");
                String coup = plateau.genmove(currentPlayer);
                System.out.println("= " + coup);
                System.out.println(plateau.showboard());

                if (plateau.victoire()) {
                    System.out.println("= " + currentPlayer + " wins!");
                    break;
                }

                if (plateau.plateauPlein()) {
                    System.out.println("= Board is full. Draw!");
                    break;
                }

            } else {
                // Humain : répéter tant qu'il n'a pas joué un coup
                boolean coupJoue = false;
                while (!coupJoue) {
                    System.out.println("? " + currentPlayer + " (Human), your move:");
                    String[] command = sc.nextLine().split(" ");

                    switch (command[0]) {
                        case "help" -> afficherAide();
                        case "showboard" -> System.out.println(plateau.showboard());
                        case "play" -> {
                            if (command.length != 3 || !command[1].equals(currentPlayer)) {
                                System.out.println("? Invalid move. Use 'play black/white xy'.");
                                continue;
                            }

                            boolean ok = plateau.play(command[1], command[2]);
                            if (!ok) {
                                System.out.println("? Illegal move.");
                            } else {
                                if (plateau.victoire()) {
                                    System.out.println("= " + command[1] + " wins!");
                                    return;
                                }
                                coupJoue = true;
                            }
                        }
                        case "quit" -> {
                            System.out.println("= Game ended. Thank you for playing!");
                            return;
                        }
                        default -> System.out.println("? Invalid command. Enter 'help' for commands.");
                    }
                }
            }

            if (plateau.plateauPlein() && !plateau.victoire()) {
                System.out.println("= Board is full. Draw!");
                break;
            }

            currentPlayer = currentPlayer.equals("black") ? "white" : "black";
        }
    }

    /**
     * Affiche l'aide avec les commandes disponibles.
     */
    private void afficherAide() {
        System.out.println("? help : Show available commands");
        System.out.println("? play black/white xy : Place a black/white stone at specified coordinates (e.g., D5)");
        System.out.println("? showboard : Display the board");
        System.out.println("? quit : End the game");
    }
}
