package stable;

import board.Coordonnees;

public interface IJoueur {

    void play(Coordonnees c, IPlateau p);
    String genmove(IPlateau p);

    char getSymbole();
}
