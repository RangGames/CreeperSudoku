package wiki.creeper.creeperSudoku.ui.map;

import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import wiki.creeper.creeperSudoku.game.session.Session;

public class SudokuMapRenderer extends MapRenderer {

    private static final int CELL_SIZE = 12;
    private static final int MARGIN = 5;
    private static final int THIN = 1;
    private static final int THICK = 2;

    private final Session session;

    public SudokuMapRenderer(Session session) {
        super(true);
        this.session = session;
    }

    @Override
    public void render(MapView mapView, MapCanvas canvas, Player player) {
        drawBackground(canvas);
        drawGrid(canvas);
        drawCells(canvas, player);
    }

    public void markDirty() {
        // retained for compatibility; full redraw occurs each render call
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
        int size = session.boardState().size();
        for (int i = 0; i <= size; i++) {
            byte color = isThick(i) ? thickColor : thinColor;
            int thickness = isThick(i) ? THICK : THIN;
            drawVerticalLine(canvas, lineOffset(i), color, thickness);
            drawHorizontalLine(canvas, lineOffset(i), color, thickness);
        }
    }

    private void drawCells(MapCanvas canvas, Player player) {
        var board = session.boardState();
        Integer selection = session.selection(player.getUniqueId()).orElse(null);
        byte givenColor = MapPalette.matchColor(200, 200, 200);
        byte entryColor = MapPalette.matchColor(220, 230, 255);
        byte highlightColor = MapPalette.matchColor(255, 240, 180);
        for (int row = 0; row < board.size(); row++) {
            for (int col = 0; col < board.size(); col++) {
                int index = board.index(row, col);
                int value = board.getValue(index);
                boolean given = board.isGiven(index);
                boolean highlighted = selection != null && selection == index;
                byte baseColor = highlighted ? highlightColor : (given ? givenColor : entryColor);
                fillCell(canvas, row, col, baseColor);
                if (value > 0) {
                    drawDigit(canvas, row, col, value, given);
                } else {
                    drawNotes(canvas, row, col, board.notes(index));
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

    private void drawNotes(MapCanvas canvas, int row, int col, boolean[] notes) {
        if (notes == null) {
            return;
        }
        byte color = MapPalette.matchColor(80, 80, 80);
        int startX = cellOffset(col) + 2;
        int startY = cellOffset(row) + 2;
        for (int value = 1; value < notes.length; value++) {
            if (!notes[value]) {
                continue;
            }
            int noteRow = (value - 1) / 3;
            int noteCol = (value - 1) % 3;
            int x = startX + noteCol * 4;
            int y = startY + noteRow * 4;
            stampPixel(canvas, x, y, color);
        }
    }

    private void stampPixel(MapCanvas canvas, int x, int y, byte color) {
        canvas.setPixel(clamp(x), clamp(y), color);
        canvas.setPixel(clamp(x + 1), clamp(y), color);
        canvas.setPixel(clamp(x), clamp(y + 1), color);
        canvas.setPixel(clamp(x + 1), clamp(y + 1), color);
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
