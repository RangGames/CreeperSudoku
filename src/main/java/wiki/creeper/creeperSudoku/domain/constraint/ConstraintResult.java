package wiki.creeper.creeperSudoku.domain.constraint;

import java.util.List;

public record ConstraintResult(boolean success, List<Violation> violations) {

    public static ConstraintResult ok() {
        return new ConstraintResult(true, List.of());
    }

    public static ConstraintResult fail(List<Violation> violations) {
        return new ConstraintResult(false, List.copyOf(violations));
    }

    public static ConstraintResult fail(int index, String reason) {
        return new ConstraintResult(false, List.of(new Violation(index, reason)));
    }

    public record Violation(int index, String reason) {
    }
}
