package stable;

import board.Coordonnees;

public abstract class Joueur implements IJoueur {

    private char symbole;

    public Joueur(String couleur) {
        if (couleur.equals("black")) {
            symbole = 'X';
        }
        else if (couleur.equals("white")) {
            symbole = 'O';
        }
    }


    @Override
    public void play(Coordonnees c, IPlateau p) {
        p.setPions(c,symbole);
    }


    @Override
    public String genmove(IPlateau p) {
      return null;
    }

    public char getSymbole() {
        return symbole;
    }

}
