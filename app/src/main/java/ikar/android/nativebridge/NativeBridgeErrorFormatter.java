package ikar.android.nativebridge;

/** android.i.i} / {@code C0110i}. */
public final class NativeBridgeErrorFormatter {

    protected static NativeBridgeErrorListener errorListener;

    public static String formatMessage(String message) {
        return formatMessageWithCause(message, null);
    }

    public static String formatMessageWithCause(String message, Throwable cause) {
        String formatted = formatMessageWithCauseInternal(message, cause);
        if (errorListener != null) {
            NativeBridgeErrorListener listener = errorListener;
        }
        return formatted;
    }

    private static String shortenThrowableClassName(Throwable cause) {
        if (cause == null) {
            return "";
        }
        Class<?> causeClass = cause.getClass();
        String className = causeClass.getName();
        try {
            int lastDotIndex = className.lastIndexOf(46);
            if (lastDotIndex != -1) {
                className = className.substring(lastDotIndex + 1);
            }
            if (className.endsWith("Exception")) {
                className = className.substring(0, className.length() - 9);
            }
            return className.endsWith("Error") ? className.substring(0, className.length() - 5) : className;
        } catch (Exception e) {
            return causeClass.getName();
        }
    }

    public static String formatErrorCode(String errorCode) {
        return formatMessageWithCause(errorCode, null);
    }

    private static String formatMessageWithCauseInternal(String message, Throwable cause) {
        String formatted;
        if (cause != null) {
            formatted = shortenThrowableClassName(cause);
            if (message != null) {
                formatted = formatted + ":" + message;
            }
        } else {
            formatted = message;
        }
        return formatted != null ? formatted : "";
    }
}
