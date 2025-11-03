package factory;

import board.Plateau;
import stable.IJoueur;
import stable.IPlateau;

public class plateauFactory {
    public static IPlateau creerPlateau(String typePlateau, IJoueur black, IJoueur white) {
        if (typePlateau.equalsIgnoreCase("Plateau")) {
            return new Plateau(black, white);
        } else
            return null;
    }
}
