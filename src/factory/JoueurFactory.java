package factory;

import stable.IJoueur;
import typeJoueur.Humain;
import typeJoueur.MoteurIntelligent;
import typeJoueur.MoteurRandom;

public class JoueurFactory {
    public static IJoueur creerJoueur(String typeJoueur, String couleur, int profondeur){
        if (typeJoueur.equalsIgnoreCase("MoteurIntelligent")) {
            return new MoteurIntelligent(couleur, profondeur);
        }
        else if (typeJoueur.equalsIgnoreCase("MoteurRandom")) {
            return new MoteurRandom(couleur);
        }
        else if (typeJoueur.equalsIgnoreCase("Humain")) {
            return new Humain(couleur);
        }
        else
            return null;
    }
}
