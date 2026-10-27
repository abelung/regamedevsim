package kui;

/**
 * Control-flow marker exception — caught silently in {@link org.rdgs.gamedev.Main} game loop.
 */
public final class IkarMarkedException extends Exception {
    public static int getMarkerCode() {
        return -1;
    }
}
