package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class AdventDay09 extends Commun {

    private static final Direction[] GRID_DIRECTIONS = {Direction.N, Direction.W, Direction.S, Direction.E};
    private static final int[] OPPOSITE_DIRECTION_INDEX = {2, 3, 0, 1};
    private static final int[] CONNECTOR_DIRECTION_MASKS = new int[6];
    private static final byte[][] COMPATIBLE_NEIGHBOR_MASKS = new byte[4][6];
    private static final byte[][][] REVISED_DOMAINS = new byte[4][64][64];
    private static final byte[] POSSIBLE_DIRECTION_MASKS = new byte[64];

    static {
        for (Connector connector : Connector.values()) {
            if (connector.time > 0) {
                int mask = 0;
                for (int i = 0; i < GRID_DIRECTIONS.length; i++) {
                    if (connector.directions.contains(GRID_DIRECTIONS[i])) {
                        mask |= 1 << i;
                    }
                }
                CONNECTOR_DIRECTION_MASKS[connector.ordinal()] = mask;
            }
        }

        for (int direction = 0; direction < GRID_DIRECTIONS.length; direction++) {
            int oppositeDirection = OPPOSITE_DIRECTION_INDEX[direction];
            for (int candidate = 0; candidate < Connector.DAMAGED.ordinal(); candidate++) {
                boolean connects = (CONNECTOR_DIRECTION_MASKS[candidate] & (1 << direction)) != 0;
                int compatibleNeighbors = 0;
                for (int neighborCandidate = 0; neighborCandidate < Connector.DAMAGED.ordinal(); neighborCandidate++) {
                    boolean neighborConnects = (CONNECTOR_DIRECTION_MASKS[neighborCandidate] & (1 << oppositeDirection)) != 0;
                    if (connects == neighborConnects) {
                        compatibleNeighbors |= 1 << neighborCandidate;
                    }
                }
                COMPATIBLE_NEIGHBOR_MASKS[direction][candidate] = (byte) compatibleNeighbors;
            }

            for (int currentDomain = 0; currentDomain < 64; currentDomain++) {
                for (int neighborDomain = 0; neighborDomain < 64; neighborDomain++) {
                    int revisedDomain = 0;
                    for (int candidate = 0; candidate < Connector.DAMAGED.ordinal(); candidate++) {
                        int candidateBit = 1 << candidate;
                        if ((currentDomain & candidateBit) != 0
                                && (COMPATIBLE_NEIGHBOR_MASKS[direction][candidate] & neighborDomain) != 0) {
                            revisedDomain |= candidateBit;
                        }
                    }
                    REVISED_DOMAINS[direction][currentDomain][neighborDomain] = (byte) revisedDomain;
                }
            }
        }

        for (int domain = 0; domain < POSSIBLE_DIRECTION_MASKS.length; domain++) {
            int directions = 0;
            for (int candidate = 0; candidate < Connector.DAMAGED.ordinal(); candidate++) {
                if ((domain & (1 << candidate)) != 0) {
                    directions |= CONNECTOR_DIRECTION_MASKS[candidate];
                }
            }
            POSSIBLE_DIRECTION_MASKS[domain] = (byte) directions;
        }
    }


    CharGrid grid;
    Map<Character, Connector> connectors = new HashMap<>();

    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(1853455L, traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(7959231091L, traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals(2663193, traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals(8720442845L, traitementEtape2(inputs));
    }

    public long traitement(List<String> inputs) {
        long resultat = 0;
        for (Connector c : Connector.values()) {
            connectors.put(c.symbol, c);
        }

        grid = CharGrid.parse(inputs);
        while (deduceConnectors(grid)) ;

        resultat = cost();
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public long traitementEtape2(List<String> inputs) {
        long resultat;
        for (Connector c : Connector.values()) {
            connectors.put(c.symbol, c);
        }

        grid = CharGrid.parse(inputs);
        if (!complete(grid)) {
            throw new IllegalStateException("Aucune solution complète pour la grille de l'étape 2");
        }
        resultat = cost();

        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    boolean isCompatible(CharGrid grid, Coord coord, Connector connector) {
        if (connector.time == 0) {
            return false;
        }
        for (Direction d : Direction.MAIN_DIRECTIONS) {
            Character n = grid.get(coord.moved(d));
            if (connector.directions.contains(d)) {
                if (n == null) {
                    return false;
                }
                Connector neighbor = connectors.get(n);
                if (!neighbor.directions.contains(d.opposite())) {
                    return false;
                }
            } else if (n != null) {
                Connector neighbor = connectors.get(n);
                if (neighbor.directions.contains(d.opposite()) && neighbor.time > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    boolean deduceConnectors(CharGrid grid) {
        boolean progress = false;
        for (Coord coord : grid.findAll('.').toList()) {
            int compatibles = 0;
            Connector compatible = null;
            for (Connector connector : Connector.values()) {
                if (isCompatible(grid, coord, connector)) {
                    compatible = connector;
                    compatibles++;
                }
            }
            if (compatibles == 1) {
                grid.put(coord, compatible.symbol);
                progress = true;
            }
        }
        return progress;
    }

    int cost(Coord l) {
        return 1 + l.row() + 1000 * l.col();
    }

    long cost() {
        long sum = 0;
        for (Coord l : grid.getCoords().toList()) {
            sum += (long) cost(l) * connectors.get(grid.get(l)).time;
        }
        return sum;

    }

    boolean complete(CharGrid grid) {
        for (Connector connector : Connector.values()) {
            connectors.put(connector.symbol, connector);
        }

        int rows = grid.rows();
        int cols = grid.cols();
        int cellCount = rows * cols;
        char[] symbols = new char[cellCount];
        int[] neighbors = new int[cellCount * GRID_DIRECTIONS.length];
        byte[] domains = new byte[cellCount];
        int activeCells = 0;
        int firstActiveCell = -1;
        for (int position = 0; position < domains.length; position++) {
            int row = position / cols;
            int col = position % cols;
            symbols[position] = grid.get(row, col);
            int neighborOffset = position * GRID_DIRECTIONS.length;
            neighbors[neighborOffset] = row > 0 ? position - cols : -1;
            neighbors[neighborOffset + 1] = col > 0 ? position - 1 : -1;
            neighbors[neighborOffset + 2] = row + 1 < rows ? position + cols : -1;
            neighbors[neighborOffset + 3] = col + 1 < cols ? position + 1 : -1;
        }
        for (int position = 0; position < domains.length; position++) {
            char symbol = symbols[position];
            if (symbol == '#') {
                continue;
            }
            activeCells++;
            if (firstActiveCell < 0) {
                firstActiveCell = position;
            }
            Connector connector = connectors.get(symbol);
            if (connector == null || connector.time == 0 && symbol != '.') {
                throw new IllegalArgumentException("Connecteur inconnu dans la grille : " + symbol);
            }

            int domain = symbol == '.' ? (1 << Connector.DAMAGED.ordinal()) - 1 : 1 << connector.ordinal();
            for (int candidate = 0; candidate < Connector.DAMAGED.ordinal(); candidate++) {
                int candidateBit = 1 << candidate;
                if ((domain & candidateBit) == 0) {
                    continue;
                }
                for (int direction = 0; direction < GRID_DIRECTIONS.length; direction++) {
                    if ((CONNECTOR_DIRECTION_MASKS[candidate] & (1 << direction)) == 0) {
                        continue;
                    }
                    int neighbor = neighbors[position * GRID_DIRECTIONS.length + direction];
                    if (neighbor < 0 || symbols[neighbor] == '#') {
                        domain &= ~candidateBit;
                        break;
                    }
                }
            }
            if (domain == 0) {
                return false;
            }
            domains[position] = (byte) domain;
        }

        SearchWorkspace workspace = new SearchWorkspace(cellCount);
        initializeArcs(domains, neighbors, workspace.arcs);
        if (!search(domains, neighbors, activeCells, 0, firstActiveCell, workspace)) {
            return false;
        }
        for (int position = 0; position < domains.length; position++) {
            if (symbols[position] == '.') {
                int connectorIndex = Integer.numberOfTrailingZeros(domains[position]);
                grid.put(position / cols, position % cols, Connector.values()[connectorIndex].symbol);
            }
        }
        return true;
    }

    private boolean search(byte[] domains, int[] neighbors, int activeCells, int firstBranchPosition,
                           int connectivityStart, SearchWorkspace workspace) {
        int entryMark = workspace.trailSize;
        if (!propagate(domains, neighbors, workspace)
                || !canConnectAll(domains, neighbors, activeCells, connectivityStart, workspace)) {
            workspace.rollback(domains, entryMark);
            return false;
        }

        int branchPosition = -1;
        for (int position = firstBranchPosition; position < domains.length; position++) {
            int domainSize = Integer.bitCount(Byte.toUnsignedInt(domains[position]));
            if (domainSize > 1) {
                branchPosition = position;
                break;
            }
        }
        if (branchPosition < 0) {
            return true;
        }

        int domain = Byte.toUnsignedInt(domains[branchPosition]);
        for (int candidate = 0; candidate < Connector.DAMAGED.ordinal(); candidate++) {
            int candidateBit = 1 << candidate;
            if ((domain & candidateBit) == 0) {
                continue;
            }
            int branchMark = workspace.trailSize;
            workspace.setDomain(domains, branchPosition, (byte) candidateBit);
            addNeighborArcs(branchPosition, domains, neighbors, workspace.arcs);
            if (search(domains, neighbors, activeCells, branchPosition + 1, connectivityStart, workspace)) {
                return true;
            }
            workspace.rollback(domains, branchMark);
        }
        workspace.rollback(domains, entryMark);
        return false;
    }

    private void initializeArcs(byte[] domains, int[] neighbors, IntQueue arcs) {
        arcs.clear();
        for (int position = 0; position < domains.length; position++) {
            if (domains[position] == 0) {
                continue;
            }
            for (int direction = 0; direction < GRID_DIRECTIONS.length; direction++) {
                int neighbor = neighbors[position * GRID_DIRECTIONS.length + direction];
                if (neighbor >= 0 && domains[neighbor] != 0) {
                    arcs.add(position * GRID_DIRECTIONS.length + direction);
                }
            }
        }
    }

    private void addNeighborArcs(int position, byte[] domains, int[] neighbors, IntQueue arcs) {
        int neighborOffset = position * GRID_DIRECTIONS.length;
        for (int direction = 0; direction < GRID_DIRECTIONS.length; direction++) {
            int neighbor = neighbors[neighborOffset + direction];
            if (neighbor >= 0 && domains[neighbor] != 0) {
                arcs.add(neighbor * GRID_DIRECTIONS.length + OPPOSITE_DIRECTION_INDEX[direction]);
            }
        }
    }

    private boolean propagate(byte[] domains, int[] neighbors, SearchWorkspace workspace) {
        IntQueue arcs = workspace.arcs;
        while (!arcs.isEmpty()) {
            int arc = arcs.remove();
            int position = arc / GRID_DIRECTIONS.length;
            int direction = arc % GRID_DIRECTIONS.length;
            int neighborOffset = position * GRID_DIRECTIONS.length;
            int neighbor = neighbors[neighborOffset + direction];
            int neighborDomain = Byte.toUnsignedInt(domains[neighbor]);
            int currentDomain = Byte.toUnsignedInt(domains[position]);
            int revisedDomain = Byte.toUnsignedInt(REVISED_DOMAINS[direction][currentDomain][neighborDomain]);

            if (revisedDomain == currentDomain) {
                continue;
            }
            if (revisedDomain == 0) {
                arcs.clear();
                return false;
            }
            workspace.setDomain(domains, position, (byte) revisedDomain);
            for (int otherDirection = 0; otherDirection < GRID_DIRECTIONS.length; otherDirection++) {
                if (otherDirection == direction) {
                    continue;
                }
                int otherNeighbor = neighbors[neighborOffset + otherDirection];
                if (otherNeighbor >= 0 && domains[otherNeighbor] != 0) {
                    arcs.add(otherNeighbor * GRID_DIRECTIONS.length + OPPOSITE_DIRECTION_INDEX[otherDirection]);
                }
            }
        }
        return true;
    }

    private boolean canConnectAll(byte[] domains, int[] neighbors, int activeCells, int start,
                                  SearchWorkspace workspace) {
        if (start < 0) {
            return activeCells == 0;
        }

        int generation = ++workspace.visitGeneration;
        if (generation == 0) {
            Arrays.fill(workspace.visited, 0);
            generation = ++workspace.visitGeneration;
        }
        int head = 0;
        int tail = 0;
        workspace.positions[tail++] = start;
        workspace.visited[start] = generation;
        int reached = 0;
        while (head < tail) {
            int position = workspace.positions[head++];
            reached++;
            int currentDirections = Byte.toUnsignedInt(POSSIBLE_DIRECTION_MASKS[Byte.toUnsignedInt(domains[position])]);
            int neighborOffset = position * GRID_DIRECTIONS.length;
            for (int direction = 0; direction < GRID_DIRECTIONS.length; direction++) {
                int neighbor = neighbors[neighborOffset + direction];
                if (neighbor < 0 || domains[neighbor] == 0 || workspace.visited[neighbor] == generation) {
                    continue;
                }
                int neighborDirections = Byte.toUnsignedInt(POSSIBLE_DIRECTION_MASKS[Byte.toUnsignedInt(domains[neighbor])]);
                if ((currentDirections & (1 << direction)) != 0
                        && (neighborDirections & (1 << OPPOSITE_DIRECTION_INDEX[direction])) != 0) {
                    workspace.visited[neighbor] = generation;
                    workspace.positions[tail++] = neighbor;
                }
            }
        }
        return reached == activeCells;
    }

    private static final class SearchWorkspace {
        final IntQueue arcs;
        final int[] visited;
        final int[] positions;
        private int[] trailPositions;
        private byte[] previousDomains;
        int trailSize;
        int visitGeneration;

        SearchWorkspace(int cellCount) {
            arcs = new IntQueue(cellCount * GRID_DIRECTIONS.length);
            visited = new int[cellCount];
            positions = new int[cellCount];
            trailPositions = new int[Math.max(16, cellCount * 4)];
            previousDomains = new byte[trailPositions.length];
        }

        void setDomain(byte[] domains, int position, byte domain) {
            if (trailSize == trailPositions.length) {
                trailPositions = Arrays.copyOf(trailPositions, trailPositions.length * 2);
                previousDomains = Arrays.copyOf(previousDomains, previousDomains.length * 2);
            }
            trailPositions[trailSize] = position;
            previousDomains[trailSize] = domains[position];
            trailSize++;
            domains[position] = domain;
        }

        void rollback(byte[] domains, int mark) {
            while (trailSize > mark) {
                int change = --trailSize;
                domains[trailPositions[change]] = previousDomains[change];
            }
        }
    }

    private static final class IntQueue {
        private int[] values;
        private int head;
        private int tail;
        private int size;

        IntQueue(int capacity) {
            values = new int[Math.max(16, capacity)];
        }

        boolean isEmpty() {
            return size == 0;
        }

        void clear() {
            head = 0;
            tail = 0;
            size = 0;
        }

        void add(int value) {
            if (size == values.length) {
                grow();
            }
            values[tail] = value;
            tail++;
            if (tail == values.length) {
                tail = 0;
            }
            size++;
        }

        int remove() {
            int value = values[head];
            head++;
            if (head == values.length) {
                head = 0;
            }
            size--;
            return value;
        }

        private void grow() {
            int[] expanded = new int[values.length * 2];
            int firstPart = Math.min(size, values.length - head);
            System.arraycopy(values, head, expanded, 0, firstPart);
            System.arraycopy(values, 0, expanded, firstPart, size - firstPart);
            values = expanded;
            head = 0;
            tail = size;
        }
    }

    enum Connector {
        NS('|', Set.of(Direction.N, Direction.S), 2),
        EW('-', Set.of(Direction.E, Direction.W), 3),
        SE('F', Set.of(Direction.S, Direction.E), 5),
        SW('7', Set.of(Direction.S, Direction.W), 7),
        NE('L', Set.of(Direction.N, Direction.E), 11),
        NW('J', Set.of(Direction.N, Direction.W), 13),
        DAMAGED('.', Set.of(Direction.N, Direction.S, Direction.E, Direction.W), 0),
        OBSTRUCTION('#', Set.of(), 0);

        final char symbol;
        final Set<Direction> directions;
        final int time;

        Connector(char symbol, Set<Direction> directions, int time) {
            this.symbol = symbol;
            this.directions = directions;
            this.time = time;
        }
    }


}
