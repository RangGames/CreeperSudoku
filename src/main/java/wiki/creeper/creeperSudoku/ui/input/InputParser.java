package wiki.creeper.creeperSudoku.ui.input;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InputParser {

    private static final Pattern DEFAULT_PATTERN = Pattern.compile("^\\s*([A-Ia-i])\\s*([1-9])\\s*[-= ]\\s*([0-9])\\s*$");

    public Optional<ParseResult> parse(String message) {
        if (message == null) {
            return Optional.empty();
        }
        Matcher matcher = DEFAULT_PATTERN.matcher(message);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        int column = Character.toUpperCase(matcher.group(1).charAt(0)) - 'A';
        int row = matcher.group(2).charAt(0) - '1';
        int value = matcher.group(3).charAt(0) - '0';
        return Optional.of(new ParseResult(row, column, value));
    }

    public record ParseResult(int row, int column, int value) {
        public int toIndex(int boardSize) {
            return row * boardSize + column;
        }
    }
}
