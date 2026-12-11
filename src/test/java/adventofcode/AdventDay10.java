package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay10 extends Commun {

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(48384, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(39055785984L, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(11424, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(821887500L, traitementEtape2(inputs));
    }

    public long traitement(List<String> inputs) {
        long resultat = 1;
        List<String> labyrinthe = new ArrayList<>();
        for (String input : inputs) {
            if (input.isBlank()) {
                resultat *= distanceTotale(labyrinthe);
                labyrinthe.clear();
            } else {
                labyrinthe.add(input);
            }
        }
        resultat *= distanceTotale(labyrinthe);

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public long traitementEtape2(List<String> inputs) {
        long resultat = 1;
        List<String> labyrinthe = new ArrayList<>();
        for (String input : inputs) {
            if (input.isBlank()) {
                if (!labyrinthe.isEmpty()) {
                    resultat *= instructionsCommunes(labyrinthe);
                    labyrinthe.clear();
                }
            } else {
                labyrinthe.add(input);
            }
        }
        if (!labyrinthe.isEmpty()) {
            resultat *= instructionsCommunes(labyrinthe);
        }

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    private int instructionsCommunes(List<String> lignes) {
        CharGrid grid = CharGrid.parse(lignes);
        int cols = grid.cols();
        List<Coord> casesAccessibles = grid.getCoords().filter(coord -> grid.get(coord) != '#').toList();
        int[] indexParCellule = new int[grid.rows() * cols];
        Arrays.fill(indexParCellule, -1);
        for (int i = 0; i < casesAccessibles.size(); i++) {
            Coord coord = casesAccessibles.get(i);
            indexParCellule[coord.row() * cols + coord.col()] = i;
        }

        int[] positionsInitiales = grid.findAll('@')
                .mapToInt(robot -> indexParCellule[robot.row() * cols + robot.col()])
                .toArray();
        if (positionsInitiales.length == 0) {
            return 0;
        }

        boolean[] abris = new boolean[casesAccessibles.size()];
        grid.findAll('S').forEach(abri -> abris[indexParCellule[abri.row() * cols + abri.col()]] = true);

        int[][] prochains = new int[Direction.MAIN_DIRECTIONS.size()][casesAccessibles.size()];
        int[][][] precedents = new int[Direction.MAIN_DIRECTIONS.size()][casesAccessibles.size()][2];
        byte[][] nombrePrecedents = new byte[Direction.MAIN_DIRECTIONS.size()][casesAccessibles.size()];
        for (int position = 0; position < casesAccessibles.size(); position++) {
            Coord coord = casesAccessibles.get(position);
            for (int direction = 0; direction < Direction.MAIN_DIRECTIONS.size(); direction++) {
                Coord voisine = coord.moved(Direction.MAIN_DIRECTIONS.get(direction));
                int suivante = grid.isValid(voisine) && grid.get(voisine) != '#'
                        ? indexParCellule[voisine.row() * cols + voisine.col()]
                        : position;
                prochains[direction][position] = suivante;
                precedents[direction][suivante][nombrePrecedents[direction][suivante]++] = position;
            }
        }

        int[][] distancesPaires = distancesPaires(abris, precedents, nombrePrecedents);
        EtatRobots depart = new EtatRobots(positionsInitiales);
        if (positionsInitiales.length <= 2) {
            int distance = distancesPaires[depart.positions[0]][depart.positions[positionsInitiales.length - 1]];
            if (distance < 0) {
                throw new IllegalStateException("Aucune séquence commune ne mène tous les robots à un abri");
            }
            return distance;
        }

        PriorityQueue<NoeudRecherche> aVisiter = new PriorityQueue<>((a, b) -> {
            int comparaison = Integer.compare(a.distance + a.estimation, b.distance + b.estimation);
            return comparaison != 0 ? comparaison : Integer.compare(b.distance, a.distance);
        });
        Map<EtatRobots, Integer> meilleuresDistances = new HashMap<>();
        int estimationDepart = estimationParPaires(depart.positions, distancesPaires);
        if (estimationDepart < 0) {
            throw new IllegalStateException("Aucune séquence commune ne mène tous les robots à un abri");
        }
        aVisiter.add(new NoeudRecherche(depart, 0, estimationDepart));
        meilleuresDistances.put(depart, 0);

        while (!aVisiter.isEmpty()) {
            NoeudRecherche noeud = aVisiter.remove();
            EtatRobots etat = noeud.etat;
            if (noeud.distance != meilleuresDistances.get(etat)) {
                continue;
            }
            if (tousSurUnAbri(etat.positions, abris)) {
                return noeud.distance;
            }

            for (int[] prochain : prochains) {
                int[] nouvellesPositions = new int[etat.positions.length];
                for (int i = 0; i < etat.positions.length; i++) {
                    nouvellesPositions[i] = prochain[etat.positions[i]];
                }
                EtatRobots suivant = new EtatRobots(nouvellesPositions);
                int nouvelleDistance = noeud.distance + 1;
                Integer distanceConnue = meilleuresDistances.get(suivant);
                if (distanceConnue == null || nouvelleDistance < distanceConnue) {
                    int estimation = estimationParPaires(suivant.positions, distancesPaires);
                    if (estimation >= 0) {
                        meilleuresDistances.put(suivant, nouvelleDistance);
                        aVisiter.add(new NoeudRecherche(suivant, nouvelleDistance, estimation));
                    }
                }
            }
        }
        throw new IllegalStateException("Aucune séquence commune ne mène tous les robots à un abri");
    }

    private int[][] distancesPaires(boolean[] abris, int[][][] precedents, byte[][] nombrePrecedents) {
        int nombreCases = abris.length;
        int[][] distances = new int[nombreCases][nombreCases];
        for (int[] ligne : distances) {
            Arrays.fill(ligne, -1);
        }

        int[] aVisiter = new int[nombreCases * nombreCases];
        int fin = 0;
        for (int premiere = 0; premiere < nombreCases; premiere++) {
            if (!abris[premiere]) {
                continue;
            }
            for (int seconde = 0; seconde < nombreCases; seconde++) {
                if (abris[seconde]) {
                    distances[premiere][seconde] = 0;
                    aVisiter[fin++] = premiere * nombreCases + seconde;
                }
            }
        }

        int debut = 0;
        while (debut < fin) {
            int etat = aVisiter[debut++];
            int premiere = etat / nombreCases;
            int seconde = etat % nombreCases;
            int nouvelleDistance = distances[premiere][seconde] + 1;
            for (int direction = 0; direction < precedents.length; direction++) {
                for (int i = 0; i < nombrePrecedents[direction][premiere]; i++) {
                    int precedentPremiere = precedents[direction][premiere][i];
                    for (int j = 0; j < nombrePrecedents[direction][seconde]; j++) {
                        int precedentSeconde = precedents[direction][seconde][j];
                        if (distances[precedentPremiere][precedentSeconde] == -1) {
                            distances[precedentPremiere][precedentSeconde] = nouvelleDistance;
                            aVisiter[fin++] = precedentPremiere * nombreCases + precedentSeconde;
                        }
                    }
                }
            }
        }
        return distances;
    }

    private int estimationParPaires(int[] positions, int[][] distancesPaires) {
        int estimation = 0;
        for (int i = 0; i < positions.length; i++) {
            for (int j = i + 1; j < positions.length; j++) {
                int distance = distancesPaires[positions[i]][positions[j]];
                if (distance < 0) {
                    return -1;
                }
                estimation = Math.max(estimation, distance);
            }
        }
        return estimation;
    }

    private boolean tousSurUnAbri(int[] positions, boolean[] abris) {
        for (int position : positions) {
            if (!abris[position]) {
                return false;
            }
        }
        return true;
    }

    private static class EtatRobots {
        private final int[] positions;
        private final int hashCode;

        private EtatRobots(int[] positions) {
            Arrays.sort(positions);
            this.positions = positions;
            this.hashCode = Arrays.hashCode(positions);
        }

        @Override
        public boolean equals(Object autre) {
            return autre instanceof EtatRobots etat && Arrays.equals(positions, etat.positions);
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }

    private record NoeudRecherche(EtatRobots etat, int distance, int estimation) {
    }

    private int distanceTotale(List<String> lignes) {
        if (lignes.isEmpty()) {
            return 0;
        }

        CharGrid grid = CharGrid.parse(lignes);
        int resultat = 0;
        for (Coord robot : grid.findAll('@').toList()) {
            resultat += distanceJusquaUnS(grid, robot);
        }
        return resultat;
    }

    private int distanceJusquaUnS(CharGrid grid, Coord depart) {
        int[][] distances = new int[grid.rows()][grid.cols()];
        for (int[] ligne : distances) {
            Arrays.fill(ligne, -1);
        }

        Queue<Coord> aVisiter = new ArrayDeque<>();
        distances[depart.row()][depart.col()] = 0;
        aVisiter.add(depart);

        while (!aVisiter.isEmpty()) {
            Coord courante = aVisiter.remove();
            if (grid.get(courante) == 'S') {
                return distances[courante.row()][courante.col()];
            }

            for (Direction direction : Direction.MAIN_DIRECTIONS) {
                Coord voisine = courante.moved(direction);
                if (grid.isValid(voisine)
                        && grid.get(voisine) != '#'
                        && distances[voisine.row()][voisine.col()] == -1) {
                    distances[voisine.row()][voisine.col()] = distances[courante.row()][courante.col()] + 1;
                    aVisiter.add(voisine);
                }
            }
        }

        throw new IllegalStateException("Aucun S accessible depuis le robot en " + depart);
    }

}
