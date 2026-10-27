package ikar.android.content;

/**
 * Offline network facade. Remote HTTP is disabled; callers receive empty local
 * responses and never open a socket.
 */
public final class IkarHttpClient {

    protected static String lastRequestUrl;

    protected static int lastResponseCode;

    protected static String lastErrorMessage;

    private IkarHttpClient() {
    }

    public static int getLastResponseCode() {
        return lastResponseCode;
    }

    public static byte[] fetchFirstResponseBody(String url, byte[] postBody, boolean parseStatusHeader) {
        return executeOfflineRequest(url)[0];
    }

    public static String getNetworkErrorMessage() {
        return lastErrorMessage;
    }

    private static byte[][] executeOfflineRequest(String requestUrl) {
        lastRequestUrl = requestUrl;
        lastResponseCode = -1;
        lastErrorMessage = "Network access is disabled.";
        return new byte[][]{new byte[0]};
    }

    public static String getLastRequestUrl() {
        return lastRequestUrl;
    }
}
