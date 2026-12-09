package adventofcode;

public record Coord(int row, int col) {

    public Coord moved(Direction d) {
        int[] drc = d.drc();
        return movedBy(drc[0], drc[1]);
    }

    public Coord movedBy(int dr, int dc) {
        return new Coord(row + dr, col + dc);
    }


}