package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay12 extends Commun {
    private static final int NOMBRE_CONSTRUCTIONS = 9;
    private static final int HAUT = 0;
    private static final int DROITE = 1;
    private static final int BAS = 2;
    private static final int GAUCHE = 3;
    private static final long INFINI = Long.MAX_VALUE / 4;

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(19_472_200L, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(900_676_207_871_750L, traitement(inputs));
    }

    /**
     * Calcule le plus court chemin entre les bords gauche et droit de T sans matérialiser la grille développée.
     * Les pièces sont analysées, puis résumées récursivement par leurs ouvertures et distances entre bords
     * les résumés intermédiaires sont mémorisés pour éviter les calculs répétés.
     * Ce calcul fonctionne, car les ouvertures de chaque pièce sont alignées, au milieu de chaque côté.
     * Il n'est pas nécessaire de faire le parcours, seulement de savoir si le trajet entre deux cotés est réalisable.
     */
    public long traitement(List<String> inputs) {
        Map<Character, Piece> pieces = parsePieces(inputs);
        Map<EtatPiece, DistancesBords> memo = new HashMap<>();
        long resultat = distancesBords('T', NOMBRE_CONSTRUCTIONS, pieces, memo).distances()[GAUCHE][DROITE];

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    /**
     * Renvoie le résumé des distances et ouvertures d'une pièce à la profondeur demandée, avec mémoïsation.
     */
    private DistancesBords distancesBords(char nom, int constructions, Map<Character, Piece> pieces,
                                          Map<EtatPiece, DistancesBords> memo) {
        EtatPiece etat = new EtatPiece(nom, constructions);
        DistancesBords resultatMemo = memo.get(etat);
        if (resultatMemo != null) {
            return resultatMemo;
        }

        Piece piece = pieces.get(nom);
        if (piece == null) {
            throw new IllegalArgumentException("Pièce introuvable : " + nom);
        }
        DistancesBords resultat = constructions == 0
                ? distancesBordsBase(piece)
                : distancesBordsEtendue(piece, constructions, pieces, memo);
        memo.put(etat, resultat);
        return resultat;
    }

    /**
     * Calcule par parcours en largeur les distances entre bords dans la forme de base (`.` praticables).
     */
    private DistancesBords distancesBordsBase(Piece piece) {
        int hauteur = piece.forme().size();
        int largeur = piece.forme().getFirst().length();
        long[][] distances = new long[4][4];
        boolean[] ouvertures = new boolean[4];
        for (long[] ligne : distances) {
            Arrays.fill(ligne, INFINI);
        }

        for (int entree = 0; entree < 4; entree++) {
            int[] distancesCases = new int[hauteur * largeur];
            Arrays.fill(distancesCases, -1);
            ArrayList<Integer> file = new ArrayList<>();
            for (int y = 0; y < hauteur; y++) {
                for (int x = 0; x < largeur; x++) {
                    if (piece.forme().get(y).charAt(x) == '.' && estSurBord(entree, x, y, largeur, hauteur)) {
                        int index = y * largeur + x;
                        distancesCases[index] = 0;
                        file.add(index);
                        ouvertures[entree] = true;
                    }
                }
            }

            for (int i = 0; i < file.size(); i++) {
                int index = file.get(i);
                int x = index % largeur;
                int y = index / largeur;
                for (int direction = 0; direction < 4; direction++) {
                    int nx = x + deltaX(direction);
                    int ny = y + deltaY(direction);
                    if (nx < 0 || nx >= largeur || ny < 0 || ny >= hauteur
                            || piece.forme().get(ny).charAt(nx) != '.') {
                        continue;
                    }
                    int voisin = ny * largeur + nx;
                    if (distancesCases[voisin] == -1) {
                        distancesCases[voisin] = distancesCases[index] + 1;
                        file.add(voisin);
                    }
                }
            }

            for (int sortie = 0; sortie < 4; sortie++) {
                for (int y = 0; y < hauteur; y++) {
                    for (int x = 0; x < largeur; x++) {
                        int distance = distancesCases[y * largeur + x];
                        if (distance >= 0 && estSurBord(sortie, x, y, largeur, hauteur)) {
                            distances[entree][sortie] = Math.min(distances[entree][sortie], distance);
                        }
                    }
                }
            }
        }
        return new DistancesBords(distances, ouvertures);
    }

    /**
     * Remplace chaque lettre par son résumé récursif, puis combine les blocs adjacents de la pièce.
     */
    private DistancesBords distancesBordsEtendue(Piece piece, int constructions, Map<Character, Piece> pieces,
                                                 Map<EtatPiece, DistancesBords> memo) {
        int hauteur = piece.forme().size();
        int largeur = piece.forme().getFirst().length();
        Bloc[] blocs = new Bloc[hauteur * largeur];
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                char sousPiece = piece.lettres().get(y).charAt(x);
                DistancesBords sousDistances = distancesBords(sousPiece, constructions - 1, pieces, memo);
                blocs[y * largeur + x] = new Bloc(sousDistances.distances(), sousDistances.ouvertures());
            }
        }

        long[][] distances = new long[4][4];
        boolean[] ouvertures = new boolean[4];
        for (long[] ligne : distances) {
            Arrays.fill(ligne, INFINI);
        }
        for (int cote = 0; cote < 4; cote++) {
            for (int y = 0; y < hauteur; y++) {
                for (int x = 0; x < largeur; x++) {
                    if (estSurBord(cote, x, y, largeur, hauteur)
                            && blocs[y * largeur + x].ouvertures()[cote]) {
                        ouvertures[cote] = true;
                    }
                }
            }
            calculeDistancesDepuisBord(cote, largeur, hauteur, blocs, distances[cote]);
        }
        return new DistancesBords(distances, ouvertures);
    }

    /**
     * Lance Dijkstra depuis un bord et calcule les distances minimales vers les quatre bords de la pièce.
     */
    private void calculeDistancesDepuisBord(int depart, int largeur, int hauteur, Bloc[] blocs,
                                            long[] distancesVersBords) {
        long[] distances = new long[largeur * hauteur * 4];
        Arrays.fill(distances, INFINI);
        PriorityQueue<EtatDistance> file = new PriorityQueue<>((a, b) -> Long.compare(a.distance(), b.distance()));
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                if (estSurBord(depart, x, y, largeur, hauteur)) {
                    Bloc bloc = blocs[y * largeur + x];
                    if (bloc.ouvertures()[depart]) {
                        int etat = (y * largeur + x) * 4 + depart;
                        distances[etat] = 0;
                        file.add(new EtatDistance(etat, 0));
                    }
                }
            }
        }

        while (!file.isEmpty()) {
            EtatDistance courant = file.remove();
            if (courant.distance() != distances[courant.etat()]) {
                continue;
            }
            int cellule = courant.etat() / 4;
            int entree = courant.etat() % 4;
            int x = cellule % largeur;
            int y = cellule / largeur;
            Bloc bloc = blocs[cellule];
            for (int sortie = 0; sortie < 4; sortie++) {
                long distanceInterne = bloc.distances()[entree][sortie];
                if (distanceInterne == INFINI || !bloc.ouvertures()[sortie]) {
                    continue;
                }
                long distance = courant.distance() + distanceInterne;
                if (estSurBord(sortie, x, y, largeur, hauteur)) {
                    distancesVersBords[sortie] = Math.min(distancesVersBords[sortie], distance);
                }
                int nx = x + deltaX(sortie);
                int ny = y + deltaY(sortie);
                if (nx < 0 || nx >= largeur || ny < 0 || ny >= hauteur) {
                    continue;
                }
                int entreeVoisin = oppose(sortie);
                Bloc voisin = blocs[ny * largeur + nx];
                if (!voisin.ouvertures()[entreeVoisin]) {
                    continue;
                }
                int etatVoisin = (ny * largeur + nx) * 4 + entreeVoisin;
                long distanceVoisin = distance + 1;
                if (distanceVoisin < distances[etatVoisin]) {
                    distances[etatVoisin] = distanceVoisin;
                    file.add(new EtatDistance(etatVoisin, distanceVoisin));
                }
            }
        }
    }

    /**
     * Indique si la coordonnée appartient au bord demandé.
     */
    private boolean estSurBord(int bord, int x, int y, int largeur, int hauteur) {
        return switch (bord) {
            case HAUT -> y == 0;
            case DROITE -> x == largeur - 1;
            case BAS -> y == hauteur - 1;
            case GAUCHE -> x == 0;
            default -> throw new IllegalArgumentException("Bord inconnu : " + bord);
        };
    }

    /**
     * Donne le déplacement horizontal associé à une direction.
     */
    private int deltaX(int direction) {
        return direction == DROITE ? 1 : direction == GAUCHE ? -1 : 0;
    }

    /**
     * Donne le déplacement vertical associé à une direction.
     */
    private int deltaY(int direction) {
        return direction == BAS ? 1 : direction == HAUT ? -1 : 0;
    }

    /**
     * Renvoie le bord opposé à la direction indiquée.
     */
    private int oppose(int direction) {
        return (direction + 2) % 4;
    }

    /**
     * Lit les définitions de pièces et vérifie que chaque lettre référencée possède une définition.
     */
    private Map<Character, Piece> parsePieces(List<String> inputs) {
        Map<Character, Piece> pieces = new LinkedHashMap<>();
        for (int i = 0; i < inputs.size(); i++) {
            String ligne = inputs.get(i);
            if (!ligne.startsWith("Room ")) {
                continue;
            }
            char nom = ligne.split("\"")[1].charAt(0);
            i=i+2;

            List<String> lettres = new ArrayList<>();
            while (!inputs.get(i).isBlank()) {
                lettres.add(inputs.get(i++));
            }
            i++;

            List<String> forme = new ArrayList<>();
            while (i < inputs.size() && !inputs.get(i).isBlank()) {
                forme.add(inputs.get(i++));
            }

            pieces.put(nom, new Piece(lettres, forme));
        }
        return pieces;
    }

    private record Piece(List<String> lettres, List<String> forme) {
    }

    private record Bloc(long[][] distances, boolean[] ouvertures) {
    }

    private record DistancesBords(long[][] distances, boolean[] ouvertures) {
    }

    private record EtatDistance(int etat, long distance) {
    }

    private record EtatPiece(char nom, int constructions) {
    }

}
