package ihm;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Démarrage de la première partie
        String reponse;
        do {
            Partie partie = new Partie();
            partie.demarrer();

            // Demander si l'utilisateur veut rejouer
            System.out.println("Do you want to play again? (yes/no): ");
            reponse = sc.nextLine().toLowerCase();

            // Tant que la réponse n'est pas 'no' ou 'yes', on redemande
            while (!reponse.equals("yes") && !reponse.equals("no")) {
                System.out.println("Invalid response. Please enter 'yes' or 'no'.");
                reponse = sc.nextLine().toLowerCase();
            }

            if (reponse.equals("no")) {
                System.out.println("Thanks for playing! Goodbye!");
            }

        } while (reponse.equals("yes"));  // Tant que la réponse est 'yes', on recommence une nouvelle partie
    }
}
