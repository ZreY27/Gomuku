package typeJoueur;

import stable.IPlateau;
import stable.Joueur;
import board.Coordonnees;

import java.util.*;

public class MoteurIntelligent extends Joueur {
    private final int depth; // Profondeur pour l'algorithme Minimax

    public MoteurIntelligent(String couleur, int depth) {
        super(couleur);
        this.depth = depth;
    }

    @Override
    public String genmove(IPlateau plateau) {
        // Vérifie si le plateau est vide
        if (plateau.getPions().isEmpty()) {
            return genererCoupAleatoire(plateau);
        }

        // Variables pour stocker le meilleur score et le meilleur coup
        int meilleurScore = Integer.MIN_VALUE;
        Coordonnees meilleurCoup = null;

        // Récupère les coups possibles autour des pions déjà joués
        Set<Coordonnees> coupsPossibles = getCoupsPossibles(plateau);

        // Parcourt tous les coups possibles pour trouver le meilleur
        for (Coordonnees coup : coupsPossibles) {
            // Simule le coup
            plateau.setPions(coup, this.getSymbole());

            // Appelle Minimax pour évaluer ce coup
            int score = minimax(plateau, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, false);

            // Annule le coup
            plateau.getPions().remove(coup);

            // Mise à jour du meilleur score et coup
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleurCoup = coup;
            }
        }

        // Joue le meilleur coup trouvé
        if (meilleurCoup != null) {
            int colonneIndex = meilleurCoup.colonne(); // X (colonne, 1-indexé)
            int ligne = meilleurCoup.ligne();         // Y (ligne, 1-indexé)

            char colonne = (char) ('A' + colonneIndex - 1); // Convertit l'index en lettre
            return colonne + Integer.toString(ligne); // Exemple : "C3"
        }

        return genererCoupAleatoire(plateau); // Va jouer un coup aléatoire
    }

    // Génère un coup aléatoire si le plateau est vide ou que minimax ne trouve plus de meilleur coup
    private String genererCoupAleatoire(IPlateau plateau) {
        Random random = new Random();
        int taille = plateau.getTaille(); // Récupère la taille du plateau
        HashMap<Coordonnees, Character> pions = plateau.getPions(); // Récupère les pions joués

        List<String> casesDisponibles = new ArrayList<>();

        // Parcourt toutes les cases possibles sur le plateau pour trouver les cases disponibles
        for (int ligne = 1; ligne <= taille; ligne++) {
            for (int colonneIndex = 1; colonneIndex <= taille; colonneIndex++) {
                char colonne = (char) ('A' + colonneIndex - 1);
                Coordonnees coord = new Coordonnees(colonneIndex, ligne);
                if (!pions.containsKey(coord)) { // Si la case est vide
                    casesDisponibles.add(colonne + Integer.toString(ligne));
                }
            }
        }

        if (casesDisponibles.isEmpty()) {
            return "pass"; // Aucune case disponible
        }

        // Choisit une case disponible aléatoirement
        return casesDisponibles.get(random.nextInt(casesDisponibles.size()));
    }

    // Méthode Minimax avec élagage alpha-bêta
    public int minimax(IPlateau plateau, int depth, int alpha, int beta, boolean maximizingPlayer) {
        // Condition d'arrêt : profondeur atteinte ou victoire/défaite
        if (depth == 0 || plateau.victoire()) {
            return evaluateBoard(plateau);
        }

        // Récupère les coups possibles
        Set<Coordonnees> coupsPossibles = getCoupsPossibles(plateau);

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (Coordonnees coup : coupsPossibles) {
                plateau.setPions(coup, this.getSymbole());
                int eval = minimax(plateau, depth - 1, alpha, beta, false);
                plateau.getPions().remove(coup);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break; // Élagage
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            char adversaire = adversaireSymbole(this.getSymbole());
            for (Coordonnees coup : coupsPossibles) {
                plateau.setPions(coup, adversaire);
                int eval = minimax(plateau, depth - 1, alpha, beta, true);
                plateau.getPions().remove(coup);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break; // Élagage
            }
            return minEval;
        }
    }

    // Évaluation du plateau
    private int evaluateBoard(IPlateau plateau) {
        int score = 0;
        char joueurSymbole = this.getSymbole();
        char adversaireSymbole = adversaireSymbole(joueurSymbole);

        // Compte les alignements favorables au joueur et défavorables à l'adversaire
        for (Coordonnees c : plateau.getPions().keySet()) {
            char symbole = plateau.getPions().get(c);

            if (symbole == joueurSymbole) {
                score += compterAlignements(plateau, c, joueurSymbole);
            } else if (symbole == adversaireSymbole) {
                score -= compterAlignements(plateau, c, adversaireSymbole);
            }
        }

        return score;
    }

    // Méthode pour obtenir les coups possibles autour des pions déjà joués
    private Set<Coordonnees> getCoupsPossibles(IPlateau plateau) {
        Set<Coordonnees> coups = new HashSet<>();

        // Parcourt les pions existants pour trouver les cases adjacentes
        for (Coordonnees c : plateau.getPions().keySet()) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue; // Ignore la case elle-même
                    Coordonnees voisin = new Coordonnees(c.colonne() + dx, c.ligne() + dy);
                    if (!plateau.getPions().containsKey(voisin) && estDansLimites(voisin, plateau.getTaille())) {
                        coups.add(voisin);
                    }
                }
            }
        }

        return coups;
    }

    // Vérifie si une coordonnée est dans les limites du plateau
    private boolean estDansLimites(Coordonnees coord, int taille) {
        return coord.colonne() >= 1 && coord.colonne() <= taille
                && coord.ligne() >= 1 && coord.ligne() <= taille;
    }

    // Récupère le symbole de l'adversaire
    private char adversaireSymbole(char joueurSymbole) {
        return joueurSymbole == 'X' ? 'O' : 'X';
    }

    // Compte les alignements pour évaluer le plateau
    private int compterAlignements(IPlateau plateau, Coordonnees c, char symbole) {
        int score = 0;
        int[][] directions = {
                {1, 0},  // Horizontal
                {0, 1},  // Vertical
                {1, 1},  // Diagonale descendante
                {1, -1}  // Diagonale montante
        };

        for (int[] dir : directions) {
            int count = 1; // Compte le pion actuel
            boolean bloqueDirect = false, bloqueInverse = false;

            // Direction directe
            count += compterPionsDirection(plateau, c, dir[0], dir[1], symbole);
            Coordonnees directVoisin = new Coordonnees(c.colonne() + dir[0], c.ligne() + dir[1]);
            if (plateau.getPions().getOrDefault(directVoisin, ' ') != ' ') {
                bloqueDirect = true;
            }

            // Direction opposée
            count += compterPionsDirection(plateau, c, -dir[0], -dir[1], symbole);
            Coordonnees inverseVoisin = new Coordonnees(c.colonne() - dir[0], c.ligne() - dir[1]);
            if (plateau.getPions().getOrDefault(inverseVoisin, ' ') != ' ') {
                bloqueInverse = true;
            }

            // Score en fonction de la longueur de l'alignement
            if (count >= 5) score += 10000; // Victoire
            else if (count == 4 && (!bloqueDirect || !bloqueInverse)) score += 5000; // Alignement gagnant bloquable
            else if (count == 3) score += 100; // Alignement dangereux ou prometteur
            else if (count == 2) score += 10;
        }
        return score;
    }

    // Compte les pions dans une direction donnée
    private int compterPionsDirection(IPlateau plateau, Coordonnees c, int dx, int dy, char symbole) {
        int count = 0;
        int x = c.colonne();
        int y = c.ligne();

        for (int i = 0; i < 4; i++) { // Vérifie 4 positions max
            x += dx;
            y += dy;
            Coordonnees nouvelleCoord = new Coordonnees(x, y);
            if (plateau.getPions().getOrDefault(nouvelleCoord, ' ') == symbole) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
}
