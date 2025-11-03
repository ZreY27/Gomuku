package stable;

import board.Coordonnees;

import java.util.HashMap;

public interface IPlateau {
     /**
      * Défini la taille du plateau en deux dimension : n*n
      * @param n : taille du plateau de jeu.
      */
     void boardsize(int n);

     /**
      * Supprime les pions du plateau de jeu.
      */
     void clear_board();

     /**
      * Vérifie que le coup est jouable.
      * @param couleur : Couleur du joueur (black/white)
      * @param xy : la position à jouer.
      * @return Boolean
      */
     Boolean  play(String couleur, String xy);

     /**
      * Permet de "générer un coup aléatoire".
      * @param couleur : Couleur du joueur (black/white)
      * @return String
      */
     String genmove(String couleur);

     /**
      * Affiche le plateau de jeu.
      * @return String
      */
     String showboard();


     void setPions(Coordonnees pions, Character symbole);

     Coordonnees verifPlay(String xy);

     boolean victoire();

     int getTaille();

     HashMap<Coordonnees, Character> getPions();

    void supprimerPion(Coordonnees c);

    int evaluate(String couleur);

     boolean plateauPlein();
}