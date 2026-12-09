package adventofcode;

import java.util.List;
import java.util.stream.Stream;

public class CharGrid {
    private char[][] grid;

    private CharGrid() {
    }

    public static CharGrid parse(List<String> lines) {
        var result = new CharGrid();
        result.grid = lines.stream().map(String::toCharArray).toArray(char[][]::new);
        return result;
    }

    public int rows() {
        return grid.length;
    }

    public int cols() {
        return grid[0].length;
    }

    public boolean isValid(int row, int col) {
        return row >= 0 && row < grid.length && col >= 0 && col < grid[0].length;
    }

    public boolean isValid(Coord p) {
        return isValid(p.row(), p.col());
    }

    public Stream<Coord> getCoords() {
        return Stream.iterate(
                new Coord(0, 0),
                this::isValid,
                l -> l.col() < cols() - 1 ? new Coord(l.row(), l.col() + 1) : new Coord(l.row() + 1, 0));
    }

    public Character get(int row, int col) {
        if (isValid(row, col))
            return grid[row][col];
        else
            return null;
    }

    public Character get(Coord p) {
        return get(p.row(), p.col());
    }

    public Character put(int row, int col, char c) {
        if (isValid(row, col)) {
            char old = grid[row][col];
            grid[row][col] = c;
            return old;
        } else
            return null;
    }

    public Character put(Coord p, char c) {
        return put(p.row(), p.col(), c);
    }

    public Coord findFirst(char c) {
        return getCoords().filter(p -> grid[p.row()][p.col()] == c).findFirst().orElse(null);
    }

    public Stream<Coord> findAll(char c) {
        return getCoords().filter(p -> grid[p.row()][p.col()] == c);
    }

    public String toString() {
        var result = new StringBuilder();
        for (int i = 0; i < rows(); i++) {
            result.append(grid[i]);
            result.append('\n');
        }
        return result.toString();
    }
}