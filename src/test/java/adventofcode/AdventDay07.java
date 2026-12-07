package adventofcode;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AdventDay07 extends Commun {
    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals("Coordonnees[x=10185, y=13797]", traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals("Coordonnees[x=11331, y=11094]", traitement(inputs));
    }

    @Test
    public void etape1_lineaire_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals("Coordonnees[x=10185, y=13797]", traitementLineaire(inputs));
    }

    @Test
    public void etape1_lineaire() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals("Coordonnees[x=11331, y=11094]", traitementLineaire(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> traitement(inputs, "X"));
        assertEquals("Position introuvable pour X", exception.getMessage());
    }

    @Test
    public void traitement_calculeLeVoisinManquantAvantLeMilieu() {
        List<String> inputs = List.of("M is at 5,7", "B is at 8,3", "M is between X and B");
        assertEquals("Coordonnees[x=2, y=11]", traitement(inputs, "X"));
    }

    @Test
    public void traitement_calculeLeVoisinManquantApresLeMilieu() {
        List<String> inputs = List.of("M is at 5,7", "A is at 8,3", "M is between A and X");
        assertEquals("Coordonnees[x=2, y=11]", traitement(inputs, "X"));
    }

    @Test
    public void etape2_lineaire() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals("Coordonnees[x=19932, y=13975]", traitementLineaire(inputs, "X"));
    }

    public String traitement(List<String> inputs) {
        return traitement(inputs, "SHOVEL");
    }

    public String traitement(List<String> inputs, String cible) {
        String resultat = "";

        List<String> positionConnues = new ArrayList<>();
        List<String> positionEntre = new ArrayList<>();
        List<String> positionEcart = new ArrayList<>();

        for (String input : inputs) {
            if (input.contains("is at")) {
                positionConnues.add(input);
            } else if (input.contains("between")) {
                positionEntre.add(input);
            } else {
                positionEcart.add(input);
            }
        }
        Map<String, Coordonnees> coordonnees = new HashMap<>();
        for (String position : positionConnues) {
            String[] isAts = position.split(" is at ");
            coordonnees.put(isAts[0], new Coordonnees(Integer.parseInt(isAts[1].trim().split(",")[0]),
                    Integer.parseInt(isAts[1].split(",")[1])));
        }


        while (true) {
            int nombreCoordonneesAvant = coordonnees.size();
            positionEcart = traiterReglesEcartAvecVoisineConnue(positionEcart, coordonnees);
            positionEcart = traiterReglesEcartAvecEntiteConnue(positionEcart, coordonnees);

            positionEntre = traiterReglesEntreAvecExtremitesConnues(positionEntre, coordonnees);
            positionEntre = traiterReglesEntreAvecPremiereExtremiteManquante(positionEntre, coordonnees);
            positionEntre = traiterReglesEntreAvecSecondeExtremiteManquante(positionEntre, coordonnees);

            if (coordonnees.size() == nombreCoordonneesAvant) {
                break;
            }
        }

        Coordonnees coordonneeCible = coordonnees.get(cible);
        if (coordonneeCible == null) {
            throw new IllegalStateException("Position introuvable pour " + cible);
        }
        resultat = coordonneeCible.toString();
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public String traitementLineaire(List<String> inputs) {
        return traitementLineaire(inputs, "SHOVEL");
    }

    public String traitementLineaire(List<String> inputs, String cible) {
        List<Equation> equations = new ArrayList<>();
        Map<String, Integer> indices = new LinkedHashMap<>();

        for (String input : inputs) {
            Map<String, Integer> coefficients = new HashMap<>();
            BigInteger x;
            BigInteger y;
            if (input.contains(" is at ")) {
                String[] isAt = input.split(" is at ");
                String[] position = isAt[1].split(",");
                ajouterCoefficient(coefficients, isAt[0], 1);
                x = new BigInteger(position[0].trim());
                y = new BigInteger(position[1].trim());
            } else if (input.contains(" is between ")) {
                String[] isBetween = input.split(" is between ");
                String[] voisins = isBetween[1].split(" and ");
                ajouterCoefficient(coefficients, isBetween[0], 2);
                ajouterCoefficient(coefficients, voisins[0], -1);
                ajouterCoefficient(coefficients, voisins[1], -1);
                x = BigInteger.ZERO;
                y = BigInteger.ZERO;
            } else {
                String[] isFrom = input.split(" is ");
                String[] displacement = isFrom[1].split(" from ");
                String[] offsets = displacement[0].split(",");
                ajouterCoefficient(coefficients, isFrom[0], 1);
                ajouterCoefficient(coefficients, displacement[1], -1);
                x = new BigInteger(offsets[0].trim());
                y = new BigInteger(offsets[1].trim());
            }
            coefficients.keySet().forEach(entity -> indices.computeIfAbsent(entity, ignored -> indices.size()));
            equations.add(new Equation(coefficients, x, y));
        }

        Integer cibleIndex = indices.get(cible);

        List<LigneAugmentee> matrice = equations.stream()
                .map(equation -> new LigneAugmentee(equation, indices))
                .collect(Collectors.toCollection(ArrayList::new));
        int[] lignePivotParColonne = resoudre(matrice, indices.size());
        if (cibleIndex == null) {
            throw positionIntrouvable(inputs, cible);
        }
        int lignePivot = lignePivotParColonne[cibleIndex];
        if (lignePivot < 0 || matrice.get(lignePivot).coefficients.keySet().stream()
                .anyMatch(colonne -> !Objects.equals(colonne, cibleIndex))) {
            throw positionIntrouvable(inputs, cible);
        }

        LigneAugmentee solution = matrice.get(lignePivot);
        Coordonnees coordonneeCible = new Coordonnees(solution.x.toIntExact(cible), solution.y.toIntExact(cible));
        String resultat = coordonneeCible.toString();
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private record Equation(Map<String, Integer> coefficients, BigInteger x, BigInteger y) {
    }

    private static final class LigneAugmentee {
        private final Map<Integer, Fraction> coefficients = new HashMap<>();
        private Fraction x;
        private Fraction y;

        private LigneAugmentee(Equation equation, Map<String, Integer> indices) {
            equation.coefficients.forEach((entite, coefficient) -> coefficients.put(indices.get(entite), Fraction.of(coefficient)));
            x = Fraction.of(equation.x);
            y = Fraction.of(equation.y);
        }

        private void diviserPar(Fraction diviseur) {
            coefficients.replaceAll((colonne, coefficient) -> coefficient.diviserPar(diviseur));
            x = x.diviserPar(diviseur);
            y = y.diviserPar(diviseur);
        }

        private void soustraire(LigneAugmentee autre, Fraction facteur) {
            autre.coefficients.forEach((colonne, coefficient) -> {
                Fraction nouvelleValeur = coefficients.getOrDefault(colonne, Fraction.ZERO)
                        .soustraire(facteur.multiplierPar(coefficient));
                if (nouvelleValeur.estZero()) {
                    coefficients.remove(colonne);
                } else {
                    coefficients.put(colonne, nouvelleValeur);
                }
            });
            x = x.soustraire(facteur.multiplierPar(autre.x));
            y = y.soustraire(facteur.multiplierPar(autre.y));
        }
    }

    private record Fraction(BigInteger numerateur, BigInteger denominateur) {
        private static final Fraction ZERO = new Fraction(BigInteger.ZERO, BigInteger.ONE);

        private Fraction {
            if (denominateur.signum() == 0) {
                throw new ArithmeticException("Dénominateur nul");
            }
            if (denominateur.signum() < 0) {
                numerateur = numerateur.negate();
                denominateur = denominateur.negate();
            }
            BigInteger pgcd = numerateur.gcd(denominateur);
            numerateur = numerateur.divide(pgcd);
            denominateur = denominateur.divide(pgcd);
        }

        private static Fraction of(int valeur) {
            return of(BigInteger.valueOf(valeur));
        }

        private static Fraction of(BigInteger valeur) {
            return new Fraction(valeur, BigInteger.ONE);
        }

        private Fraction multiplierPar(Fraction autre) {
            return new Fraction(numerateur.multiply(autre.numerateur), denominateur.multiply(autre.denominateur));
        }

        private Fraction diviserPar(Fraction autre) {
            return new Fraction(numerateur.multiply(autre.denominateur), denominateur.multiply(autre.numerateur));
        }

        private Fraction soustraire(Fraction autre) {
            return new Fraction(numerateur.multiply(autre.denominateur).subtract(autre.numerateur.multiply(denominateur)),
                    denominateur.multiply(autre.denominateur));
        }

        private boolean estZero() {
            return numerateur.signum() == 0;
        }

        private int toIntExact(String cible) {
            if (!denominateur.equals(BigInteger.ONE)) {
                throw new IllegalStateException("Coordonnée non entière pour " + cible + " : " + this);
            }
            return numerateur.intValueExact();
        }
    }

    public record Coordonnees(int x, int y) {
    }


    private static void ajouterCoefficient(Map<String, Integer> coefficients, String entite, int valeur) {
        coefficients.merge(entite, valeur, Integer::sum);
        if (coefficients.get(entite) == 0) {
            coefficients.remove(entite);
        }
    }

    private static int[] resoudre(List<LigneAugmentee> matrice, int nombreColonnes) {
        int[] lignePivotParColonne = new int[nombreColonnes];
        java.util.Arrays.fill(lignePivotParColonne, -1);
        boolean[] colonnesPivots = new boolean[nombreColonnes];
        int lignePivot = 0;

        while (lignePivot < matrice.size()) {
            int colonneChoisie = -1;
            int occurrencesMinimales = Integer.MAX_VALUE;
            for (int colonne = 0; colonne < nombreColonnes; colonne++) {
                if (colonnesPivots[colonne]) {
                    continue;
                }
                int occurrences = 0;
                for (int ligne = lignePivot; ligne < matrice.size(); ligne++) {
                    if (matrice.get(ligne).coefficients.containsKey(colonne)) {
                        occurrences++;
                    }
                }
                if (occurrences > 0 && occurrences < occurrencesMinimales) {
                    occurrencesMinimales = occurrences;
                    colonneChoisie = colonne;
                }
            }
            if (colonneChoisie < 0) {
                break;
            }

            int meilleureLigne = -1;
            int tailleMinimale = Integer.MAX_VALUE;
            for (int ligne = lignePivot; ligne < matrice.size(); ligne++) {
                LigneAugmentee candidate = matrice.get(ligne);
                if (candidate.coefficients.containsKey(colonneChoisie) && candidate.coefficients.size() < tailleMinimale) {
                    tailleMinimale = candidate.coefficients.size();
                    meilleureLigne = ligne;
                }
            }
            java.util.Collections.swap(matrice, lignePivot, meilleureLigne);

            LigneAugmentee pivot = matrice.get(lignePivot);
            Fraction valeurPivot = pivot.coefficients.get(colonneChoisie);
            pivot.diviserPar(valeurPivot);
            for (int ligne = 0; ligne < matrice.size(); ligne++) {
                if (ligne == lignePivot) {
                    continue;
                }
                LigneAugmentee autre = matrice.get(ligne);
                Fraction facteur = autre.coefficients.remove(colonneChoisie);
                if (facteur != null) {
                    autre.soustraire(pivot, facteur);
                    autre.coefficients.remove(colonneChoisie);
                }
            }

            colonnesPivots[colonneChoisie] = true;
            lignePivotParColonne[colonneChoisie] = lignePivot;
            lignePivot++;
        }

        for (LigneAugmentee ligne : matrice) {
            if (ligne.coefficients.isEmpty() && (!ligne.x.estZero() || !ligne.y.estZero())) {
                throw new IllegalStateException("Le système d'équations est contradictoire");
            }
        }
        return lignePivotParColonne;
    }

    private static IllegalStateException positionIntrouvable(List<String> inputs, String cible) {
        String contraintesNonResolues = inputs.stream()
                .filter(position -> position.startsWith(cible + " ") || position.contains(" " + cible + " "))
                .collect(Collectors.joining("; "));
        return new IllegalStateException("Position introuvable pour " + cible
                + (contraintesNonResolues.isEmpty() ? "" : " ; contrainte non résolue : " + contraintesNonResolues));
    }

    private static int calculerExtremiteOpposee(int milieu, int extremiteConnue) {
        return Math.toIntExact(2L * milieu - extremiteConnue);
    }

    private @NonNull List<String> traiterReglesEntreAvecExtremitesConnues(List<String> reglesEntre, Map<String, Coordonnees> coordonneesParEntite) {
        ArrayList<String> reglesNonResolues = new ArrayList<>();
        for (String regle : reglesEntre) {
            String[] relationMilieu = regle.split(" is between ");
            String[] extremites = relationMilieu[1].split(" and ");
            String entiteMilieu = relationMilieu[0];
            String extremite1 = extremites[0];
            String extremite2 = extremites[1];
            if (coordonneesParEntite.containsKey(extremite1) && coordonneesParEntite.containsKey(extremite2)
                    && !coordonneesParEntite.containsKey(entiteMilieu)) {
                Coordonnees coordonneesExtremite1 = coordonneesParEntite.get(extremite1);
                Coordonnees coordonneesExtremite2 = coordonneesParEntite.get(extremite2);
                coordonneesParEntite.put(entiteMilieu, new Coordonnees(
                        (coordonneesExtremite1.x + coordonneesExtremite2.x) / 2,
                        (coordonneesExtremite1.y + coordonneesExtremite2.y) / 2));
            }
            if (!(coordonneesParEntite.containsKey(entiteMilieu) && coordonneesParEntite.containsKey(extremite1)
                    && coordonneesParEntite.containsKey(extremite2))) {
                reglesNonResolues.add(regle);
            }
        }
        return reglesNonResolues;
    }

    private @NonNull List<String> traiterReglesEntreAvecPremiereExtremiteManquante(List<String> reglesEntre, Map<String, Coordonnees> coordonneesParEntite) {
        ArrayList<String> reglesNonResolues = new ArrayList<>();
        for (String regle : reglesEntre) {
            String[] relationMilieu = regle.split(" is between ");
            String[] extremites = relationMilieu[1].split(" and ");
            String entiteMilieu = relationMilieu[0];
            String extremite1 = extremites[0];
            String extremite2 = extremites[1];
            if (coordonneesParEntite.containsKey(entiteMilieu) && coordonneesParEntite.containsKey(extremite2)
                    && !coordonneesParEntite.containsKey(extremite1)) {
                Coordonnees coordonneesMilieu = coordonneesParEntite.get(entiteMilieu);
                Coordonnees coordonneesExtremiteConnue = coordonneesParEntite.get(extremite2);
                coordonneesParEntite.put(extremite1, new Coordonnees(
                        calculerExtremiteOpposee(coordonneesMilieu.x, coordonneesExtremiteConnue.x),
                        calculerExtremiteOpposee(coordonneesMilieu.y, coordonneesExtremiteConnue.y)));
            }
            if (!(coordonneesParEntite.containsKey(entiteMilieu) && coordonneesParEntite.containsKey(extremite1)
                    && coordonneesParEntite.containsKey(extremite2))) {
                reglesNonResolues.add(regle);
            }
        }
        return reglesNonResolues;
    }

    private @NonNull List<String> traiterReglesEntreAvecSecondeExtremiteManquante(List<String> reglesEntre, Map<String, Coordonnees> coordonneesParEntite) {
        ArrayList<String> reglesNonResolues = new ArrayList<>();
        for (String regle : reglesEntre) {
            String[] relationMilieu = regle.split(" is between ");
            String[] extremites = relationMilieu[1].split(" and ");
            String entiteMilieu = relationMilieu[0];
            String extremite1 = extremites[0];
            String extremite2 = extremites[1];
            if (coordonneesParEntite.containsKey(entiteMilieu) && coordonneesParEntite.containsKey(extremite1)
                    && !coordonneesParEntite.containsKey(extremite2)) {
                Coordonnees coordonneesMilieu = coordonneesParEntite.get(entiteMilieu);
                Coordonnees coordonneesExtremiteConnue = coordonneesParEntite.get(extremite1);
                coordonneesParEntite.put(extremite2, new Coordonnees(
                        calculerExtremiteOpposee(coordonneesMilieu.x, coordonneesExtremiteConnue.x),
                        calculerExtremiteOpposee(coordonneesMilieu.y, coordonneesExtremiteConnue.y)));
            }
            if (!(coordonneesParEntite.containsKey(entiteMilieu) && coordonneesParEntite.containsKey(extremite1)
                    && coordonneesParEntite.containsKey(extremite2))) {
                reglesNonResolues.add(regle);
            }
        }
        return reglesNonResolues;
    }

    private @NonNull List<String> traiterReglesEcartAvecVoisineConnue(List<String> reglesEcart, Map<String, Coordonnees> coordonneesParEntite) {
        ArrayList<String> reglesNonResolues = new ArrayList<>();
        for (String regle : reglesEcart) {
            String[] relationEcart = regle.split(" is ");
            String[] detailsEcart = relationEcart[1].split(" from ");
            String entiteAPlacer = relationEcart[0];
            String[] composantesEcart = detailsEcart[0].split(",");
            String entiteVoisine = detailsEcart[1];
            if (coordonneesParEntite.containsKey(entiteVoisine) && !coordonneesParEntite.containsKey(entiteAPlacer)) {
                Coordonnees coordonneesVoisine = coordonneesParEntite.get(entiteVoisine);
                coordonneesParEntite.put(entiteAPlacer, new Coordonnees(
                        coordonneesVoisine.x + Integer.parseInt(composantesEcart[0]),
                        coordonneesVoisine.y + Integer.parseInt(composantesEcart[1])));
            }
            if (!(coordonneesParEntite.containsKey(entiteVoisine) && coordonneesParEntite.containsKey(entiteAPlacer))) {
                reglesNonResolues.add(regle);
            }
        }
        return reglesNonResolues;
    }

    private @NonNull List<String> traiterReglesEcartAvecEntiteConnue(List<String> reglesEcart, Map<String, Coordonnees> coordonneesParEntite) {
        ArrayList<String> reglesNonResolues = new ArrayList<>();
        for (String regle : reglesEcart) {
            String[] relationEcart = regle.split(" is ");
            String[] detailsEcart = relationEcart[1].split(" from ");
            String entiteDeReference = relationEcart[0];
            String[] composantesEcart = detailsEcart[0].split(",");
            String entiteVoisine = detailsEcart[1];
            if (coordonneesParEntite.containsKey(entiteDeReference) && !coordonneesParEntite.containsKey(entiteVoisine)) {
                Coordonnees coordonneesReference = coordonneesParEntite.get(entiteDeReference);
                coordonneesParEntite.put(entiteVoisine, new Coordonnees(
                        coordonneesReference.x - Integer.parseInt(composantesEcart[0]),
                        coordonneesReference.y - Integer.parseInt(composantesEcart[1])));
            }
            if (!(coordonneesParEntite.containsKey(entiteDeReference) && coordonneesParEntite.containsKey(entiteVoisine))) {
                reglesNonResolues.add(regle);
            }
        }
        return reglesNonResolues;
    }

}
