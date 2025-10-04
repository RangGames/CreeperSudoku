package wiki.creeper.creeperSudoku.ui.map;

import java.util.Objects;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import wiki.creeper.creeperSudoku.domain.board.BoardState;

public class SudokuMapRenderer extends MapRenderer {

    private static final int CELL_SIZE = 12;
    private static final int MARGIN = 5;
    private static final int THIN = 1;
    private static final int THICK = 2;

    private final BoardState boardState;
    private volatile boolean dirty = true;

    public SudokuMapRenderer(BoardState boardState) {
        super(true);
        this.boardState = Objects.requireNonNull(boardState);
    }

    @Override
    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        if (!dirty) {
            return;
        }
        dirty = false;
        drawBackground(mapCanvas);
        drawGrid(mapCanvas);
        drawCells(mapCanvas);
    }

    public void markDirty() {
        this.dirty = true;
    }

    private void drawBackground(MapCanvas canvas) {
        byte color = MapPalette.matchColor(240, 240, 240);
        for (int x = 0; x < 128; x++) {
            for (int y = 0; y < 128; y++) {
                canvas.setPixel(x, y, color);
            }
        }
    }

    private void drawGrid(MapCanvas canvas) {
        byte thinColor = MapPalette.matchColor(120, 120, 120);
        byte thickColor = MapPalette.matchColor(30, 30, 30);

        for (int i = 0; i <= boardState.size(); i++) {
            drawVerticalLine(canvas, lineOffset(i), isThick(i) ? thickColor : thinColor,
                    isThick(i) ? THICK : THIN);
            drawHorizontalLine(canvas, lineOffset(i), isThick(i) ? thickColor : thinColor,
                    isThick(i) ? THICK : THIN);
        }
    }

    private void drawCells(MapCanvas canvas) {
        for (int row = 0; row < boardState.size(); row++) {
            for (int col = 0; col < boardState.size(); col++) {
                int index = boardState.index(row, col);
                int value = boardState.getValue(index);
                boolean given = boardState.isGiven(index);
                if (value > 0) {
                    drawDigit(canvas, row, col, value, given);
                } else {
                    fillCell(canvas, row, col, MapPalette.matchColor(240, 240, 240));
                }
            }
        }
    }

    private void fillCell(MapCanvas canvas, int row, int col, byte color) {
        int startX = cellOffset(col);
        int startY = cellOffset(row);
        for (int x = 1; x < CELL_SIZE - 1; x++) {
            for (int y = 1; y < CELL_SIZE - 1; y++) {
                canvas.setPixel(startX + x, startY + y, color);
            }
        }
    }

    private void drawDigit(MapCanvas canvas, int row, int col, int value, boolean given) {
        fillCell(canvas, row, col, given ? MapPalette.matchColor(200, 200, 200)
                : MapPalette.matchColor(220, 230, 255));
        byte[][] glyph = Glyphs.digit(value);
        byte color = given ? MapPalette.matchColor(20, 20, 20) : MapPalette.matchColor(20, 60, 200);
        int offsetX = cellOffset(col) + (CELL_SIZE - glyph[0].length) / 2;
        int offsetY = cellOffset(row) + (CELL_SIZE - glyph.length) / 2;
        for (int y = 0; y < glyph.length; y++) {
            for (int x = 0; x < glyph[y].length; x++) {
                if (glyph[y][x] == 1) {
                    canvas.setPixel(offsetX + x, offsetY + y, color);
                }
            }
        }
    }

    private int cellOffset(int cell) {
        int thickBefore = cell / 3;
        int thinBefore = cell - thickBefore;
        return MARGIN + cell * CELL_SIZE + thinBefore * THIN + thickBefore * THICK;
    }

    private int lineOffset(int boundary) {
        if (boundary == 0) {
            return MARGIN;
        }
        return cellOffset(boundary - 1) + CELL_SIZE;
    }

    private boolean isThick(int boundary) {
        return boundary % 3 == 0;
    }

    private void drawVerticalLine(MapCanvas canvas, int x, byte color, int thickness) {
        x = clamp(x);
        for (int t = 0; t < thickness; t++) {
            int px = clamp(x + t);
            for (int y = 0; y < 128; y++) {
                canvas.setPixel(px, y, color);
            }
        }
    }

    private void drawHorizontalLine(MapCanvas canvas, int y, byte color, int thickness) {
        y = clamp(y);
        for (int t = 0; t < thickness; t++) {
            int py = clamp(y + t);
            for (int x = 0; x < 128; x++) {
                canvas.setPixel(x, py, color);
            }
        }
    }

    private int clamp(int coordinate) {
        if (coordinate < 0) {
            return 0;
        }
        if (coordinate >= 128) {
            return 127;
        }
        return coordinate;
    }
}
