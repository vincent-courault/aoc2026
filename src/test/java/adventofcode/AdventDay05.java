package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import static java.lang.Integer.parseInt;
import static java.lang.Integer.toOctalString;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay05 extends Commun {
    private static final int LIMITE_CALCUL = 9999;
    private static final int LONGUEUR_MAXIMALE = 4;
    private static final int LONGUEUR_MAX_COMBINAISON = 3;

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(4268, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(17676, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(35332647, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(40180768, traitementEtape2(inputs));
    }

    public int traitement(List<String> inputs) {
        List<String> boutons = lireBoutons(inputs);
        int resultat = valeursAtteignables(boutons, LONGUEUR_MAX_COMBINAISON).stream()
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public int traitementEtape2(List<String> inputs) {
        List<String> boutons = lireBoutons(inputs);
        int resultat = valeursAtteignables(boutons).stream().mapToInt(Integer::intValue).sum();

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private Set<Integer> valeursAtteignables(List<String> boutons) {
        return valeursAtteignables(boutons, Integer.MAX_VALUE);
    }

    private Set<Integer> valeursAtteignables(List<String> boutons, int iterationsMax) {
        Set<Integer> valeurs = new HashSet<>();
        Queue<Integer> aExplorer = new ArrayDeque<>();
        valeurs.add(0);
        aExplorer.add(0);

        for (int iteration = 0; iteration < iterationsMax && !aExplorer.isEmpty(); iteration++) {
            int valeursDansCeNiveau = aExplorer.size();
            for (int index = 0; index < valeursDansCeNiveau; index++) {
                int valeur = aExplorer.remove();
                for (String bouton : boutons) {
                    int valeurObtenue = calcule(List.of(bouton), valeur);
                    if (valeurs.add(valeurObtenue)) {
                        aExplorer.add(valeurObtenue);
                    }
                }
            }
        }

        return valeurs;
    }

    private List<String> lireBoutons(List<String> inputs) {
        return Arrays.asList(inputs.getFirst().split(" "));
    }

    private int calcule(List<String> combinaison, int valeurInitiale) {
        String valeur = String.valueOf(valeurInitiale);
        for (String bouton : combinaison) {
            if (bouton.contains("*")) {
                int calcul = parseInt(valeur) * parseInt(bouton.substring(2, 3));
                if (calcul < LIMITE_CALCUL) {
                    valeur = String.valueOf(calcul);
                }
            } else if (bouton.contains("/")) {
                int calcul = parseInt(valeur) / parseInt(bouton.substring(2, 3));
                if (calcul < LIMITE_CALCUL) {
                    valeur = String.valueOf(calcul);
                }
            } else if (bouton.contains("->")) {
                valeur = valeur.replace(bouton.charAt(1), bouton.charAt(4));

            } else if (bouton.contains("oct")) {
                if (parseInt(toOctalString(parseInt(valeur))) < LIMITE_CALCUL) {
                    valeur = toOctalString(parseInt(valeur));
                }

            } else if (bouton.contains("bksp")) {
                valeur = valeur.substring(0, valeur.length() - 1);
                if (valeur.isEmpty()) {
                    valeur = "0";
                }
            } else {
                if (valeur.length() < LONGUEUR_MAXIMALE) {
                    valeur = valeur + bouton.charAt(1);
                }
            }
        }
        return parseInt(valeur);
    }

}
