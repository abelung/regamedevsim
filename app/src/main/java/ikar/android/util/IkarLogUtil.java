package ikar.android.util;

public final class IkarLogUtil {

    protected static IkarLogListener logListener;

    public static String formatMessage(String message) {
        return formatMessageWithThrowable(message, null);
    }

    public static String logError(String message, Throwable cause) {
        String formatted = formatMessageWithThrowable(message, cause);
        if (logListener != null) {
            IkarLogListener listener = logListener;
        }
        return formatted;
    }

    private static String shortenThrowableName(Throwable cause) {
        if (cause == null) {
            return "";
        }
        Class<?> causeClass = cause.getClass();
        String simpleName = causeClass.getName();
        try {
            int lastDot = simpleName.lastIndexOf(46);
            if (lastDot != -1) {
                simpleName = simpleName.substring(lastDot + 1);
            }
            if (simpleName.endsWith("Exception")) {
                simpleName = simpleName.substring(0, simpleName.length() - 9);
            }
            return simpleName.endsWith("Error") ? simpleName.substring(0, simpleName.length() - 5) : simpleName;
        } catch (Exception e) {
            return causeClass.getName();
        }
    }

    public static String logMessage(String message) {
        return logError(message, null);
    }

    private static String formatMessageWithThrowable(String message, Throwable cause) {
        String formatted;
        if (cause != null) {
            formatted = shortenThrowableName(cause);
            if (message != null) {
                formatted = formatted + ":" + message;
            }
        } else {
            formatted = message;
        }
        return formatted != null ? formatted : "";
    }
}
