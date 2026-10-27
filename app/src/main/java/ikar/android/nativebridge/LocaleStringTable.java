package ikar.android.nativebridge;

import java.util.Locale;
import java.util.Vector;
import ikar.android.util.IkarStringUtil;
import ikar.android.boot.IkarBootConfig;

/**
 * Locale string tables for native-bridge UI (JP/EN {@code .lproj} bundles).
 * Dex duplicate of {@link ikar.android.util.UiStringTable} in {@code nativebridge}.
 */
public final class LocaleStringTable {

    protected static int cachedLocaleIndex = -1;

    protected static final String[] LOCALE_BUNDLE_FOLDERS = {"Japanese.lproj", "English.lproj"};

    protected static String[][] simpleStringPairs;

    protected static String[][][] lengthIndexedStringPairs;

    public static String lookupSimpleString(String key) {
        if (simpleStringPairs == null) {
            return key;
        }
        for (int pairIndex = 0; pairIndex < simpleStringPairs.length; pairIndex++) {
            if (key.equals(simpleStringPairs[pairIndex][0])) {
                return simpleStringPairs[pairIndex][1];
            }
        }
        return key;
    }

    public static void installSimpleStringPairs(String[][] pairs) {
        simpleStringPairs = pairs;
        if (pairs == null) {
            return;
        }
        for (int pairIndex = 0; pairIndex < simpleStringPairs.length; pairIndex++) {
            simpleStringPairs[pairIndex][0] = IkarStringUtil.replaceAllLiteral(simpleStringPairs[pairIndex][0], "\\", "¥");
            simpleStringPairs[pairIndex][1] = IkarStringUtil.replaceAllLiteral(simpleStringPairs[pairIndex][1], "\\", "¥");
        }
    }

    public static boolean isJapaneseLocale() {
        return resolveLocaleIndex() == 0;
    }

    public static String expandUiString(String text) {
        String normalized = IkarStringUtil.replaceAllLiteral(text, "\\", "¥");
        if (normalized.indexOf(8) != -1) {
            return IkarStringUtil.replaceAllLiteral(normalized, "\b", "");
        }
        if (lengthIndexedStringPairs == null) {
            return normalized;
        }
        if (!normalized.contains("\t")) {
            String localized = lookupLengthIndexedString(normalized);
            if (localized != normalized) {
                return localized;
            }
            String withBreaks = IkarStringUtil.replaceAllLiteral(normalized, "\n", "<br>");
            String localizedWithBreaks = lookupLengthIndexedString(withBreaks);
            return localizedWithBreaks != withBreaks ? localizedWithBreaks : normalized;
        }
        String[] tabParts = IkarStringUtil.splitAndTrim(normalized, "\t");
        String expanded = "";
        int tabPartIndex = 0;
        while (tabPartIndex < tabParts.length) {
            if (tabPartIndex != 0) {
                expanded = expanded + "\t";
            }
            expanded = expanded + lookupLengthIndexedString(tabParts[tabPartIndex]);
            tabPartIndex++;
        }
        return expanded;
    }

    public static void installLengthIndexedStringPairs(String[][] pairs) {
        lengthIndexedStringPairs = null;
        if (pairs == null) {
            return;
        }
        int maxKeyLength = 0;
        for (int rowIndex = 0; rowIndex < pairs.length; rowIndex++) {
            if (maxKeyLength < pairs[rowIndex][0].length()) {
                maxKeyLength = pairs[rowIndex][0].length();
            }
        }
        Vector[] pairsByKeyLength = new Vector[maxKeyLength + 1];
        for (int rowIndex = 0; rowIndex < pairs.length; rowIndex++) {
            int keyLength = pairs[rowIndex][0].length();
            if (pairsByKeyLength[keyLength] == null) {
                pairsByKeyLength[keyLength] = new Vector();
            }
            pairsByKeyLength[keyLength].add(pairs[rowIndex]);
            if (!isJapaneseLocale()) {
                pairs[rowIndex][0] = IkarStringUtil.replaceAllLiteral(pairs[rowIndex][0], "\\", "¥");
                pairs[rowIndex][1] = IkarStringUtil.replaceAllLiteral(pairs[rowIndex][1], "\\", "¥");
            }
        }
        lengthIndexedStringPairs = new String[pairsByKeyLength.length][][];
        for (int lengthIndex = 0; lengthIndex < lengthIndexedStringPairs.length; lengthIndex++) {
            if (pairsByKeyLength[lengthIndex] != null) {
                lengthIndexedStringPairs[lengthIndex] = new String[pairsByKeyLength[lengthIndex].size()][];
                for (int pairIndex = 0; pairIndex < lengthIndexedStringPairs[lengthIndex].length; pairIndex++) {
                    lengthIndexedStringPairs[lengthIndex][pairIndex] = (String[]) pairsByKeyLength[lengthIndex].elementAt(pairIndex);
                }
            }
        }
    }

    public static boolean isEnglishLocale() {
        return resolveLocaleIndex() == 1;
    }

    public static String getLocaleBundleFolder() {
        return LOCALE_BUNDLE_FOLDERS[resolveLocaleIndex()];
    }

    private static String lookupLengthIndexedString(String key) {
        int keyLength = key.length();
        if (lengthIndexedStringPairs.length <= keyLength || lengthIndexedStringPairs[keyLength] == null) {
            return key;
        }
        for (int pairIndex = 0; pairIndex < lengthIndexedStringPairs[keyLength].length; pairIndex++) {
            if (key.equals(lengthIndexedStringPairs[keyLength][pairIndex][0])) {
                return lengthIndexedStringPairs[keyLength][pairIndex][1];
            }
        }
        return key;
    }

    private static int resolveLocaleIndex() {
        if (cachedLocaleIndex != -1) {
            return cachedLocaleIndex;
        }
        if (IkarBootConfig.forcedLocaleIndex == -1) {
            Locale locale = Locale.getDefault();
            cachedLocaleIndex = (Locale.JAPAN.equals(locale) || Locale.JAPANESE.equals(locale)) ? 0 : 1;
        } else {
            cachedLocaleIndex = IkarBootConfig.forcedLocaleIndex;
        }
        return cachedLocaleIndex;
    }
}
