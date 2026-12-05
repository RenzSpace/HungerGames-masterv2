package tk.shanebee.hg.util;

public final class Validate {

    private Validate() {
    }

    /**
     * Validate that an expression is true
     *
     * @param expression Expression to check
     * @param message    Message for the exception
     * @throws IllegalArgumentException if the expression is false
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) throw new IllegalArgumentException(message);
    }

    /**
     * Validate if a value is between a min and max value
     *
     * @param value Value to validate
     * @param min   Min value amount
     * @param max   Max value amount
     */
    public static void isBetween(int value, int min, int max) {
        isTrue(value >= min && value <= max, "Value must be between " + min + " and " + max);
    }

}
