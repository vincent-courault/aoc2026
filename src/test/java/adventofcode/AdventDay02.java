package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay02 extends Commun {

    final String COULEURS = "roygbv";

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(23, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(3362, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(103, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(5509, traitementEtape2(inputs));
    }

    public int traitement(List<String> inputs) {
        int resultat = calculeLaDistance(inputs.getFirst());
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }


    public int traitementEtape2(List<String> inputs) {

        // on compte le nombre d'occurence de chaque couleur dans le programme
        Map<Character, Integer> comptage = new LinkedHashMap<>();
        for (char input : inputs.getFirst().toCharArray()) {
            comptage.merge(input, 1, Integer::sum);
        }

        //On reconstitue le programme en commençant par "r" et en prenant ensuite le dernier de la chaine des couleurs non traité

        String programme = "r".repeat(comptage.getOrDefault('r', 0));
        programme += "v".repeat(comptage.getOrDefault('v', 0));
        programme += "b".repeat(comptage.getOrDefault('b', 0));
        programme += "g".repeat(comptage.getOrDefault('g', 0));
        programme += "y".repeat(comptage.getOrDefault('y', 0));
        programme += "o".repeat(comptage.getOrDefault('o', 0));

        int resultat = calculeLaDistance(programme);

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private int calculeLaDistance(String programme) {
        int position = 0;
        int resultat = 0;

        for (Character character : programme.toCharArray()) {
            int positionCouleur = (COULEURS.indexOf(character));
            if (positionCouleur <= position) {
                resultat += COULEURS.length() - position;
                position = 0;
            }
            resultat += positionCouleur - position;
            position = positionCouleur;
        }
        return resultat;
    }

}
