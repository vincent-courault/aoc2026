package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay06 extends Commun {

    private static final int SOMMET_CIBLE_ETAPE_2 = 2026;
    private static final Map<Integer, Coordonnees> ANCRAGES_ETAPE_2 = Map.of(
            1, new Coordonnees(47, 30),
            2, new Coordonnees(29, 59),
            3, new Coordonnees(56, 35)
    );

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(Set.of(6), traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(Set.of(1676), traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        Map<Integer, Coordonnees> ancrages = Map.of(
                1, new Coordonnees(11, 20),
                2, new Coordonnees(10, 22),
                3, new Coordonnees(12, 20)
        );
        assertEquals(new Coordonnees(12, 22), traitementEtape2(inputs, 7, ancrages));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(new Coordonnees(38, 52), traitementEtape2(inputs,SOMMET_CIBLE_ETAPE_2, ANCRAGES_ETAPE_2));
    }

    public Set<Integer> traitement(List<String> inputs) {
        Map<Integer, Set<Integer>> graphe = construireGraphe(inputs);

        Set<Integer> centres = new HashSet<>();
        int excentriciteMinimale = Integer.MAX_VALUE;
        //Pour chaque sommet du graphe on calcule les distances avec tous les autres sommets
        //celui qui l'excentricité la plus faible est le centre
        for (int sommet : graphe.keySet()) {
            Map<Integer, Integer> distances = distancesDepuis(sommet, graphe);
            int excentricite = Collections.max(distances.values());
            if (excentricite < excentriciteMinimale) {
                excentriciteMinimale = excentricite;
                centres.clear();
                centres.add(sommet);
            } else if (excentricite == excentriciteMinimale) {
                centres.add(sommet);
            }
        }

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + centres);
        return centres;
    }

    Coordonnees traitementEtape2(List<String> inputs, int sommetCible, Map<Integer, Coordonnees> ancrages) {
        Set<Integer> identifiantsAncrages = Set.of(1, 2, 3);

        Map<Integer, Set<Integer>> graphe = construireGraphe(inputs);

        // Calcul par BFS de la distance minimale entre chaque ancrage et tous les autres sommets.
        Map<Integer, Map<Integer, Integer>> distancesDepuisAncrages = new HashMap<>();
        for (int sommetAncrage : identifiantsAncrages) {
            Map<Integer, Integer> distances = distancesDepuis(sommetAncrage, graphe);
            distancesDepuisAncrages.put(sommetAncrage, distances);
        }

        // Énumérer les coordonnées à la distance requise de l’ancrage 1,
        // puis ne garder que celles qui respectent aussi les distances aux ancrages 2 et 3.
        // Méthode de trilatération
        Map<Integer, Set<Coordonnees>> candidatsParSommet = new HashMap<>();
        for (int sommet : graphe.keySet()) {
            Set<Coordonnees> candidats = trouverCoordonneesPossibles(sommet, ancrages, distancesDepuisAncrages);
            candidatsParSommet.put(sommet, candidats);
        }

        // Éliminer les candidats incompatibles avec les coordonnées des sommets voisins.
        candidatsParSommet = affinerCandidats(graphe, candidatsParSommet);

        // La position de la cible est déterminée par une coordonnée unique.
        Set<Coordonnees> candidats = candidatsParSommet.get(sommetCible);

        Coordonnees resultat = candidats.iterator().next();
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private Set<Coordonnees> trouverCoordonneesPossibles(int sommet,
                                                         Map<Integer, Coordonnees> ancrages,
                                                         Map<Integer, Map<Integer, Integer>> distancesDepuisAncrages) {
        // Les points à distance de Manhattan d depuis l’ancrage 1 forment un losange.
        Coordonnees ancrage1 = ancrages.get(1);
        int distanceDepuisAncrage1 = distancesDepuisAncrages.get(1).get(sommet);
        Set<Coordonnees> candidats = new HashSet<>();
        for (int x = ancrage1.x() - distanceDepuisAncrage1; x <= ancrage1.x() + distanceDepuisAncrage1; x++) {
            int distanceRestante = distanceDepuisAncrage1 - Math.abs(x - ancrage1.x());
            ajouterCandidat(x, ancrage1.y() + distanceRestante, ancrages, distancesDepuisAncrages, sommet, candidats);
            if (distanceRestante > 0) {
                ajouterCandidat(x, ancrage1.y() - distanceRestante, ancrages, distancesDepuisAncrages, sommet, candidats);
            }
        }
        return candidats;
    }

    private void ajouterCandidat(int x, int y, Map<Integer, Coordonnees> ancrages,
                                 Map<Integer, Map<Integer, Integer>> distancesDepuisAncrages,
                                 int sommet, Set<Coordonnees> candidats) {
        Coordonnees candidat = new Coordonnees(x, y);
        // Une position n’est candidate que si ses distances de Manhattan correspondent
        // aux distances minimales calculées dans le graphe depuis les trois ancrages.
        for (int sommetAncrage : ancrages.keySet()) {
            Coordonnees coordonneesAncrage = ancrages.get(sommetAncrage);
            int distanceManhattan = Math.abs(candidat.x() - coordonneesAncrage.x())
                    + Math.abs(candidat.y() - coordonneesAncrage.y());
            int distanceGraphe = distancesDepuisAncrages.get(sommetAncrage).get(sommet);
            if (distanceManhattan != distanceGraphe) {
                return;
            }
        }
        candidats.add(candidat);
    }

    private Map<Integer, Set<Coordonnees>> affinerCandidats(Map<Integer, Set<Integer>> graphe,
                                                            Map<Integer, Set<Coordonnees>> candidatsParSommet) {
        // Répéter la propagation des contraintes jusqu’à ce qu’aucun candidat ne soit retiré.
        boolean modifie;
        do {
            modifie = false;
            Map<Integer, Set<Coordonnees>> candidatsAffines = new HashMap<>();
            for (int sommet : graphe.keySet()) {
                Set<Coordonnees> candidatsCompatibles = new HashSet<>();
                for (Coordonnees candidat : candidatsParSommet.get(sommet)) {
                    boolean compatible = true;
                    for (int voisin : graphe.get(sommet)) {
                        boolean voisinCompatible = candidatsParSommet.get(voisin).stream()
                                .anyMatch(candidatVoisin -> distanceManhattan(candidat, candidatVoisin) == 1);
                        if (!voisinCompatible) {
                            compatible = false;
                            break;
                        }
                    }
                    if (compatible) {
                        candidatsCompatibles.add(candidat);
                    }
                }
                if (candidatsCompatibles.isEmpty()) {
                    throw new IllegalArgumentException("Aucune coordonnée ne respecte les liaisons du sommet " + sommet + ".");
                }
                if (!candidatsCompatibles.equals(candidatsParSommet.get(sommet))) {
                    modifie = true;
                }
                candidatsAffines.put(sommet, candidatsCompatibles);
            }
            candidatsParSommet = candidatsAffines;
        } while (modifie);
        return candidatsParSommet;
    }

    private int distanceManhattan(Coordonnees premiere, Coordonnees seconde) {
        return Math.abs(premiere.x() - seconde.x()) + Math.abs(premiere.y() - seconde.y());
    }

    Map<Integer, Set<Integer>> construireGraphe(List<String> inputs) {
        Map<Integer, Set<Integer>> graphe = new HashMap<>();

        for (String input : inputs) {

            String[] relation = input.split("-", -1);

            int sommet = Integer.parseInt(relation[0]);
            Set<Integer> voisins = graphe.computeIfAbsent(sommet, s -> new HashSet<>());
            for (String voisinTexte : relation[1].split(",", -1)) {
                int voisin = Integer.parseInt(voisinTexte);
                voisins.add(voisin);
                graphe.computeIfAbsent(voisin, s -> new HashSet<>()).add(sommet);
            }
        }

        return graphe;
    }

    private Map<Integer, Integer> distancesDepuis(int sommetDepart, Map<Integer, Set<Integer>> graphe) {
        Queue<Integer> aExplorer = new ArrayDeque<>();
        Map<Integer, Integer> distances = new HashMap<>();
        distances.put(sommetDepart, 0);
        aExplorer.add(sommetDepart);

        while (!aExplorer.isEmpty()) {
            int sommet = aExplorer.remove();
            for (int voisin : graphe.get(sommet)) {
                if (!distances.containsKey(voisin)) {
                    distances.put(voisin, distances.get(sommet) + 1);
                    aExplorer.add(voisin);
                }
            }
        }

        return distances;
    }

    public record Coordonnees(int x, int y) {
    }

}
