package typeJoueur;

import stable.IPlateau;
import stable.Joueur;

import java.util.Random;

public class MoteurRandom extends Joueur {

    public MoteurRandom(String couleur) {
        super(couleur);
    }

    @Override
    public String genmove(IPlateau plateau) {
        return playRandomMove(plateau);
    }

    public String playRandomMove(IPlateau plateau) {
        Random random = new Random();
        String xy;
        String couleur;
        if(Character.toString(this.getSymbole()).equals("X"))
            couleur = "black";
        else
            couleur = "white";

        do {
            // Génère une colonne (lettre) et une ligne (nombre) aléatoires
            int x = random.nextInt(plateau.getTaille()) + 1; // Colonne
            int y = random.nextInt(plateau.getTaille()) + 1; // Ligne
            char colonne = (char) ('A' + x - 1);
            xy = colonne + Integer.toString(y);
        } while (!plateau.play(couleur, xy)); // Réessaie si le coup n'est pas valide

        return xy; // Retourne le coup validé
    }
}
