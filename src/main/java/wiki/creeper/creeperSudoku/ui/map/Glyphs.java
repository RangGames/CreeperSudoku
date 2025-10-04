package wiki.creeper.creeperSudoku.ui.map;

public final class Glyphs {

    private static final byte[][][] DIGITS = new byte[][][]{
            pattern(".###.","##.##","##.##","##.##","##.##","##.##",".###."), // 0
            pattern(".##..","##...",".##..",".##..",".##..",".##..","#####"), // 1
            pattern(".###.","##.##","...##","..##.",".##..","##...","#####"), // 2
            pattern(".###.","##.##","...##","..##.","...##","##.##",".###."), // 3
            pattern("..##.",".###.","##.##","##.##","#####","...##","...##"), // 4
            pattern("#####","##...","####.","...##","...##","##.##",".###."), // 5
            pattern(".###.","##.##","##...","####.","##.##","##.##",".###."), // 6
            pattern("#####","...##","..##.","..##.",".##..",".##..",".##.."), // 7
            pattern(".###.","##.##","##.##",".###.","##.##","##.##",".###."), // 8
            pattern(".###.","##.##","##.##",".####","...##","##.##",".###.") // 9
    };

    private Glyphs() {
    }

    private static byte[][] pattern(String... rows) {
        byte[][] matrix = new byte[rows.length][rows[0].length()];
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); x++) {
                matrix[y][x] = (byte) (row.charAt(x) == '#' ? 1 : 0);
            }
        }
        return matrix;
    }

    public static byte[][] digit(int value) {
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Digit out of range: " + value);
        }
        return DIGITS[value];
    }
}
