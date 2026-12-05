package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay04 extends Commun {

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(16, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(7897, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier2(this, true);
        assertEquals(16, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(1589, traitementEtape2(inputs));
    }

    public int traitement(List<String> inputs) {
        int resultat = 0;

        for (String barcode : inputs) {
            int n = colorsNeeded(barcode);
            resultat += n;
        }

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public int traitementEtape2(List<String> inputs) {
        int resultat;

        resultat=colorsNeeded(String.join("", inputs));

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    int colorsNeeded(String barcode) {
        for (int n = 1; ; n++) {
            if (canColorWith(barcode, n)) {
                return n;
            }
        }
    }

    boolean differentColor(char a, char b) {
        return a != '?' && b != '?' && a != b;
    }

    boolean canColorWith(String barcode, int n) {
        // A pattern of length n repeats at positions separated by n.
        for (int patternPosition = 0; patternPosition < n; patternPosition++) {
            char knownColor = '?';
            for (int barcodePosition = patternPosition; barcodePosition < barcode.length(); barcodePosition += n) {
                char currentColor = barcode.charAt(barcodePosition);
                // Ignore unknown colors; all known colors in this position must match.
                if (differentColor(knownColor, currentColor)) {
                    return false;
                }
                if (currentColor != '?') {
                    knownColor = currentColor;
                }
            }
        }
        return true;
    }
}
