package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay11 extends Commun {


    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(new BigInteger("3545"), traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(new BigInteger("3154962"), traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(0, traitement(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(0, traitement(inputs));
    }

    public BigInteger traitement(List<String> inputs) {
        BigInteger resultat;
        BigInteger acc = new BigInteger("2026");
        for (String input : inputs) {
            String[] s = input.split(" ");
            if (s.length == 5) {
                acc = calcule(s, acc);
            } else if (s.length == 9) {
                if (s[7].equals("<")) {
                    if (acc.compareTo(BigInteger.valueOf(Long.parseLong(s[8]))) < 0) {
                        acc = calcule(s, acc);
                    }
                } else if (s[7].equals(">")) {
                    if (acc.compareTo(BigInteger.valueOf(Long.parseLong(s[8]))) > 0) {
                        acc = calcule(s, acc);
                    }
                } else {
                    System.out.println("ohoh");
                }

            } else {
                System.out.println(input);
            }
        }
        resultat = acc;
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private BigInteger calcule(String[] s, BigInteger acc) {
        if (s[3].equals("-")) {
            acc = new BigInteger(s[2]).subtract(acc);
        } else if (s[3].equals("+")) {
            acc = new BigInteger(s[4]).add(acc);
        } else {
            throw new RuntimeException("Cas non géré");
        }
        return acc;
    }
}
