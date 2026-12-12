package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Comparator;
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
        assertEquals(new BigInteger("40"), traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(new BigInteger("151590503417750"), traitementEtape2(inputs));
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

    public BigInteger  traitementEtape2(List<String> inputs) {
        List<Interval> possibles = List.of(new Interval(BigInteger.valueOf(2026), BigInteger.valueOf(2026)));
        for (int i = inputs.size() - 1; i >= 0; i--) {
            possibles = antecedents(inputs.get(i), possibles);
        }
        BigInteger resultat = BigInteger.ZERO;
        for (Interval interval : possibles) {
            BigInteger add = interval.fin().subtract(interval.debut()).add(BigInteger.ONE);
            resultat = resultat.add(add);
        }
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private List<Interval> antecedents(String input, List<Interval> sorties) {
        String[] s = input.split(" ");
        List<Interval> transforme;
        if (s[3].equals("+")) {
            BigInteger decalage = new BigInteger(s[4]).negate();
            transforme = sorties.stream()
                    .map(interval -> new Interval(interval.debut().add(decalage), interval.fin().add(decalage)))
                    .toList();
        } else if (s[3].equals("-")) {
            BigInteger constante = new BigInteger(s[2]);
            transforme = sorties.stream()
                    .map(interval -> new Interval(constante.subtract(interval.fin()), constante.subtract(interval.debut())))
                    .toList();
        } else {
            throw new RuntimeException("Opération non gérée : " + input);
        }

        if (s.length == 5) {
            return fusionne(transforme);
        }
        if (s.length != 9) {
            throw new RuntimeException("Instruction non gérée : " + input);
        }

        BigInteger seuil = new BigInteger(s[8]);
        List<Interval> brancheTransformee;
        List<Interval> brancheIgnoree;
        if (s[7].equals("<")) {
            brancheTransformee = limite(transforme, null, seuil.subtract(BigInteger.ONE));
            brancheIgnoree = limite(sorties, seuil, null);
        } else if (s[7].equals(">")) {
            brancheTransformee = limite(transforme, seuil.add(BigInteger.ONE), null);
            brancheIgnoree = limite(sorties, null, seuil);
        } else {
            throw new RuntimeException("Condition non gérée : " + input);
        }

        List<Interval> resultats = new ArrayList<>(brancheTransformee);
        resultats.addAll(brancheIgnoree);
        return fusionne(resultats);
    }

    private List<Interval> limite(List<Interval> intervalles, BigInteger minimum, BigInteger maximum) {
        List<Interval> resultats = new ArrayList<>();
        for (Interval interval : intervalles) {
            BigInteger debut = minimum == null || minimum.compareTo(interval.debut()) < 0 ? interval.debut() : minimum;
            BigInteger fin = maximum == null || maximum.compareTo(interval.fin()) > 0 ? interval.fin() : maximum;
            if (debut.compareTo(fin) <= 0) {
                resultats.add(new Interval(debut, fin));
            }
        }
        return resultats;
    }

    private List<Interval> fusionne(List<Interval> intervalles) {
        List<Interval> tries = new ArrayList<>(intervalles);
        tries.sort(Comparator.comparing(Interval::debut));
        List<Interval> fusionnes = new ArrayList<>();
        for (Interval interval : tries) {
            if (fusionnes.isEmpty()) {
                fusionnes.add(interval);
                continue;
            }
            Interval precedent = fusionnes.getLast();
            if (precedent.fin().add(BigInteger.ONE).compareTo(interval.debut()) >= 0) {
                BigInteger fin = precedent.fin().max(interval.fin());
                fusionnes.set(fusionnes.size() - 1, new Interval(precedent.debut(), fin));
            } else {
                fusionnes.add(interval);
            }
        }
        return fusionnes;
    }

    private record Interval(BigInteger debut, BigInteger fin) {
    }
}
