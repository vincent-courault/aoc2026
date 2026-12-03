package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay03 extends Commun {

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(5, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(418, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier2(this, true);
        assertEquals(196, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(2544, traitementEtape2(inputs));
    }

    public int traitement(List<String> inputs) {
        int resultat = 0;
        if (!inputs.isEmpty()) {
            int hauteur = inputs.size();
            int largeur = inputs.getFirst().length();
            for (int haut = 0; haut < hauteur; haut++) {
                for (int cote = 1; haut + cote < hauteur && cote < largeur; cote++) {
                    int bas = haut + cote;
                    for (int gauche = 0; gauche + cote < largeur; gauche++) {
                        int droite = gauche + cote;
                        if (inputs.get(haut).charAt(gauche) == '#'
                                && inputs.get(haut).charAt(droite) == '#'
                                && inputs.get(bas).charAt(gauche) == '#'
                                && inputs.get(bas).charAt(droite) == '#') {
                            resultat++;
                        }
                    }
                }
            }
        }
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public int traitementEtape2(List<String> inputs) {
        List<int[]> arbres = new ArrayList<>();
        // On mémorise les coordonnées de tous les arbres pour pouvoir tester des sommets quelconques.
        for (int ligne = 0; ligne < inputs.size(); ligne++) {
            for (int colonne = 0; colonne < inputs.get(ligne).length(); colonne++) {
                if (inputs.get(ligne).charAt(colonne) == '#') {
                    arbres.add(new int[]{ligne, colonne});
                }
            }
        }

        int resultat = 0;
        // Chaque paire d'arbres peut être une paire de sommets opposés d'un carré.
        for (int premier = 0; premier < arbres.size(); premier++) {
            int[] a = arbres.get(premier);
            for (int second = premier + 1; second < arbres.size(); second++) {
                int[] c = arbres.get(second);
                // Le milieu de la diagonale AC est décrit par les sommes ; son vecteur par les différences.
                int differenceLigne = c[0] - a[0];
                int differenceColonne = c[1] - a[1];
                int sommeLigne = a[0] + c[0];
                int sommeColonne = a[1] + c[1];

                // Les deux autres sommets sont à des coordonnées entières seulement si ces sommes sont paires.
                if ((sommeLigne - differenceColonne) % 2 != 0
                        || (sommeColonne + differenceLigne) % 2 != 0) {
                    continue;
                }

                // On fait pivoter la demi-diagonale AC de 90° dans les deux sens autour de son milieu.
                int ligneB = (sommeLigne - differenceColonne) / 2;
                int colonneB = (sommeColonne + differenceLigne) / 2;
                int ligneD = (sommeLigne + differenceColonne) / 2;
                int colonneD = (sommeColonne - differenceLigne) / 2;

                // Le carré compte si les deux sommets calculés sont aussi des arbres dans la grille.
                if (estUnArbre(inputs, ligneB, colonneB)
                        && estUnArbre(inputs, ligneD, colonneD)) {
                    resultat++;
                }
            }
        }

        // Un carré est trouvé deux fois, une fois pour chacune de ses deux diagonales.
        resultat /= 2;
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private boolean estUnArbre(List<String> inputs, int ligne, int colonne) {
        return ligne >= 0 && ligne < inputs.size()
                && colonne >= 0 && colonne < inputs.get(ligne).length()
                && inputs.get(ligne).charAt(colonne) == '#';
    }

}
