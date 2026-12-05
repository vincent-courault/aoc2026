package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.lang.Integer.parseInt;
import static java.lang.Integer.toOctalString;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay05 extends Commun {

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
        int resultat;
        List<String> boutons = Arrays.stream(inputs.getFirst().split(" ")).toList();
        Set<Integer> valeurs = new HashSet<>();

        List<List<String>> combinaisons = listesJusquaKElements(boutons, 3).toList();
        for (List<String> combinaison : combinaisons) {
            valeurs.add(calcule(combinaison, "0"));
        }
        resultat = valeurs.stream().mapToInt(valeur -> valeur).sum();

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public int traitementEtape2(List<String> inputs) {
        int resultat;
        List<String> boutons = Arrays.stream(inputs.getFirst().split(" ")).toList();
        Set<Integer> valeurs = new HashSet<>(List.of(0));
        Set<Integer> valeursNouvelles = new HashSet<>(valeurs);

        while (!valeursNouvelles.isEmpty()) {
            Set<Integer> valeursObtenues = new HashSet<>(valeurs);
            for (int valeur : valeursNouvelles) {
                for (String combinaison : boutons) {
                    valeursObtenues.add(calcule(List.of(combinaison), String.valueOf(valeur)));
                }
            }
            valeursNouvelles = new HashSet<>();
            for (int valeur : valeursObtenues) {
                if (!valeurs.contains(valeur)) {
                    valeursNouvelles.add(valeur);
                }
            }
            valeurs.addAll(valeursObtenues);
        }

        resultat = valeurs.stream().mapToInt(valeur -> valeur).sum();

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private Integer calcule(List<String> combinaison, String valeur) {

        for (String bouton : combinaison) {
            if (bouton.contains("*")) {
                int calcul = parseInt(valeur) * parseInt(bouton.substring(2, 3));
                if (calcul < 9999) {
                    valeur = String.valueOf(calcul);
                }
            } else if (bouton.contains("/")) {
                int calcul = parseInt(valeur) / parseInt(bouton.substring(2, 3));
                if (calcul < 9999) {
                    valeur = String.valueOf(calcul);
                }
            } else if (bouton.contains("->")) {
                valeur = valeur.replace(bouton.charAt(1), bouton.charAt(4));

            } else if (bouton.contains("oct")) {
                if (Integer.parseInt(toOctalString(parseInt(valeur))) < 9999) {
                    valeur = toOctalString(parseInt(valeur));
                }

            } else if (bouton.contains("bksp")) {
                valeur = valeur.substring(0, valeur.length() - 1);
                if (valeur.isEmpty()) {
                    valeur = "0";
                }
            } else {
                if (valeur.length() < 4) {
                    valeur = valeur + bouton.charAt(1);
                }
            }
        }
        return parseInt(valeur);
    }

    public <T> Stream<List<T>> listesJusquaKElements(List<T> items, int kMax) {
        int n = items.size();
        return IntStream.rangeClosed(1, kMax).boxed().flatMap(len ->
                IntStream.range(0, (int) Math.pow(n, len)).mapToObj(code -> {
                    List<T> l = new ArrayList<>(len);
                    for (int p = 0, c = code; p < len; p++, c /= n) {
                        l.add(items.get(c % n));
                    }
                    return List.copyOf(l);
                }));
    }
}
