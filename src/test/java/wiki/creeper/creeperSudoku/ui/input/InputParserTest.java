package wiki.creeper.creeperSudoku.ui.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class InputParserTest {

    private final InputParser parser = new InputParser();

    @Test
    void parsesValidCoordinate() {
        Optional<InputParser.ParseResult> result = parser.parse("a3 - 7");
        assertTrue(result.isPresent());
        InputParser.ParseResult parseResult = result.orElseThrow();
        assertEquals(2, parseResult.row());
        assertEquals(0, parseResult.column());
        assertEquals(7, parseResult.value());
    }

    @Test
    void rejectsInvalidPattern() {
        assertTrue(parser.parse("invalid").isEmpty());
    }
}
