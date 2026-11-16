/**
 * the colours for the console version (libraryMenu).
 * each colour is an ANSI code, the text after it changes colour and RESET changes it back,
 * used like flair.BOLD_PINK + "text" + flair.RESET
 *
 * CEN 3024 - Software Development 1
 * November 16, 2026
 *
 * @author Francine Williams
 */
public class flair {
    /** changes the text back to the normal colour */
    public static final String RESET = "\u001B[0m";

    // main
    /** red */
    public static final String RED = "\u001B[31m";
    /** green */
    public static final String GREEN = "\u001B[32m";
    /** yellow */
    public static final String YELLOW = "\u001B[33m";
    /** blue */
    public static final String BLUE = "\u001B[34m";
    /** purple */
    public static final String PURPLE = "\u001B[35m";
    /** cyan */
    public static final String CYAN = "\u001B[36m";
    /** white */
    public static final String WHITE = "\u001B[37m";

    // extra
    /** Vibrant Neon Pink */
    public static final String PINK = "\u001B[38;5;205m";     // Vibrant Neon Pink
    /** Bright Bookish Orange */
    public static final String ORANGE = "\u001B[38;5;208m";   // Bright Bookish Orange

    // warnings / headers
    /** bold cyan, used for the menu numbers */
    public static final String BOLD_CYAN = "\u001B[1;36m";
    /** bold pink, used for headers */
    public static final String BOLD_PINK = "\u001B[1;38;5;205m";
    /** bold green */
    public static final String BOLD_GREEN = "\u001B[1;32m";
    /** bold red, used for warnings */
    public static final String BOLD_RED = "\u001B[1;31m";
}

