package board;

import stable.IJoueur;
import stable.IPlateau;
import java.util.HashMap;

public class Plateau implements IPlateau {
    private HashMap<Coordonnees, Character> pions;
    private IJoueur black;
    private IJoueur white;
    private IJoueur dernierJoueur;
    private Coordonnees derniereCoord;
    private int taille;

    public Plateau(IJoueur black, IJoueur white) {
        this.black = black;
        this.white = white;
        this.pions = new HashMap<>();
        this.taille = 0;
    }

    @Override
    public void boardsize(int n) {
        assert (n > 1 && n < 25);
        taille = n;
    }

    @Override
    public int getTaille() {
        return taille;
    }

    @Override
    public void clear_board() {
        pions.clear();
    }

    @Override
    public Boolean play(String couleur, String xy) {
        Coordonnees correctMove;

        correctMove = verifPlay(xy);

        if (correctMove != null) {
            if (couleur.equals("black")) {
                black.play(correctMove, this);
                dernierJoueur = black;
                derniereCoord = correctMove;
                return true;
            }
            if (couleur.equals("white")) {
                white.play(correctMove, this);
                dernierJoueur = white;
                derniereCoord = correctMove;
                return true;
            }
        }
        return false;
    }


    public Coordonnees verifPlay(String xy) {
        Coordonnees c = new Coordonnees(99, 99);
        int x = Character.toUpperCase(xy.charAt(0)) - 'A' + 1;

        if (xy.length() == 3) { // Si les coordonnées sont >10
            if (!Character.isLetter(xy.charAt(0)) || !Character.isDigit(xy.charAt(1)) || !Character.isDigit(xy.charAt(2))) {
                return null;
            }

            int zy = Integer.parseInt(xy.substring(1));

            if (zy > taille) {
                return null;
            }
            c = new Coordonnees(x, zy);
        } else if (xy.length() == 2) { // Si les coordonnées sont <10
            // Vérification que les coordonnées sont aux bons formats
            if (!Character.isLetter(xy.charAt(0)) || !Character.isDigit(xy.charAt(1))) {
                return null;
            }
            int y = Character.getNumericValue(xy.charAt(1));

            if (y > taille) {
                return null;
            }

            c = new Coordonnees(x, y);
        }

        if (pions.containsKey(c))
            return null;
        return c;
    }

    @Override
    public void setPions(Coordonnees c, Character p) {
        pions.put(c, p);
    }

    @Override
    public void supprimerPion(Coordonnees c) {
        pions.remove(c);
    }

    @Override
    public int evaluate(String couleur) {
        int score = 0;
        char symbole = couleur.equals("black") ? black.getSymbole() : white.getSymbole();
        char adversaire = couleur.equals("black") ? white.getSymbole() : black.getSymbole();
        for (Coordonnees c : pions.keySet()) {
            if (pions.get(c).equals(symbole)) {
                dernierJoueur = couleur.equals("black") ? black : white;
                derniereCoord = c;
                if (victoire()) {
                    return 10;
                }
                score += 1;
            }
            if (pions.get(c).equals(adversaire)) {
                dernierJoueur = couleur.equals("black") ? white : black;
                derniereCoord = c;
                if (victoire()) {
                    return -10;
                }
                score -= 1;
            }
        }
        if (!victoire() && pions.size() == taille * taille)
            return 0;
        return score;
    }

    @Override
    public String genmove(String couleur) {
        String coordonnees;

        if (couleur.equals("black")) {
            coordonnees = black.genmove(this);
            play(couleur, coordonnees);
            return coordonnees;
        } else if (couleur.equals("white")) {
            coordonnees = white.genmove(this);
            play(couleur, coordonnees);
            return coordonnees;
        } else
            return "error";
    }

    @Override
    public String showboard() {
        StringBuilder s = new StringBuilder();
        for (int ligne = 0; ligne <= taille + 1; ligne++) {

            if (ligne == 0 || ligne == taille + 1) {
                s.append("  ");
                for (char x = 'A'; x < 'A' + taille; x++) {
                    s.append(String.format("%-3s", " " + x));
                }
            } else {
                for (int colonne = 0; colonne <= taille + 1; colonne++) {
                    if (colonne == 0 || colonne == taille + 1) {
                        s.append(String.format("%-3s", ligne));
                    } else {
                        Coordonnees c = new Coordonnees(colonne, ligne);
                        if (pions.containsKey(c)) {
                            s.append(String.format("%-3s", pions.get(c)));
                        } else s.append(String.format("%-3s", "."));
                    }
                }
            }
            s.append("\n");
        }

        return s.toString();
    }

    public boolean victoire() {
        if (dernierJoueur == null || derniereCoord == null) {
            return false; // Aucun coup n'a été joué, pas de victoire possible
        }

        int[][] directions = {
                {1, 0},
                {0, 1},
                {1, 1},
                {1, -1}
        };

        for (int[] direction : directions) {
            int count = 1;
            count += comptePions(derniereCoord, direction[0], direction[1], dernierJoueur.getSymbole());
            count += comptePions(derniereCoord, -direction[0], -direction[1], dernierJoueur.getSymbole());

            if (count >= 5) {
                return true;
            }
        }

        return false;
    }


    private int comptePions(Coordonnees derniere, int dx, int dy, char symbole) {
        int count = 0;
        int colonne = derniere.colonne();
        int ligne = derniere.ligne();

        for (int i = 0; i < 4; i++) {
            colonne += dx;
            ligne += dy;

            Coordonnees nouvelleCoord = new Coordonnees(colonne, ligne);
            if (pions.getOrDefault(nouvelleCoord, 'A').equals(symbole)) {
                count++;
            } else {
                break;
            }
        }

        return count;
    }

    public HashMap<Coordonnees, Character> getPions() {
        return pions;
    }

    public boolean plateauPlein() {
        return pions.size() == taille * taille;
    }

    public void quit() {
        System.out.println("Merci d'avoir joué. À bientôt !");
        System.exit(0);
    }
}
