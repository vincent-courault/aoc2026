package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay01 extends Commun {

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(186276, traitementEtape1(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(134626765, traitementEtape1(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(193050, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(220355787, traitementEtape2(inputs));
    }

    public int traitementEtape1(List<String> inputs) {
        Map<Integer, Integer> frequences = new LinkedHashMap<>();
        for (String input : inputs) {
            frequences.merge(Integer.parseInt(input), 1, Integer::sum);
        }
        int resultat = frequences.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(3)
                .mapToInt(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b);
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public int traitementEtape2(List<String> inputs) {
        Map<Integer, Integer> frequences = new LinkedHashMap<>();
        for (String input : inputs) {
            frequences.merge(Integer.parseInt(input), 1, Integer::sum);
        }
        int resultat = frequences.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue())
                .limit(3)
                .mapToInt(Map.Entry::getKey)
                .reduce(1, (a, b) -> a * b);
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

}
