package ikar.android.util;

import java.util.Locale;
import java.util.Vector;
import ikar.android.boot.IkarBootConfig;

/**
 * UI string localization: {@code softkey.txt}, {@code text.txt} (tab-separated keys),
 * Keys from {@code text.txt} / {@code softkey.txt} (length-indexed)
 */
public final class UiStringTable {

    protected static int localeIndex = -1;

    protected static final String[] localeFolders = {"Japanese.lproj", "English.lproj"};

    protected static String[][] softkeyTable;

    protected static String[][][] uiTextByLength;

    public static String lookupSoftkey(String key) {
        if (softkeyTable == null) {
            return key;
        }
        for (int i = 0; i < softkeyTable.length; i++) {
            if (key.equals(softkeyTable[i][0])) {
                return softkeyTable[i][1];
            }
        }
        return key;
    }

    public static String expandUiString(String raw, boolean expandTabs) {
        String normalized = IkarStringUtil.replaceAllLiteral(raw, "\\", "¥");
        if (normalized.indexOf(8) != -1) {
            return IkarStringUtil.replaceAllLiteral(normalized, "\b", "");
        }
        if (uiTextByLength == null) {
            return normalized;
        }
        if (!normalized.contains("\t")) {
            String resolved = resolveLocalizedString(normalized);
            if (resolved != normalized) {
                return resolved;
            }
            String withBreaks = IkarStringUtil.replaceAllLiteral(normalized, "\n", "<br>");
            String resolvedBreaks = resolveLocalizedString(withBreaks);
            return resolvedBreaks != withBreaks ? resolvedBreaks : normalized;
        }
        if (!expandTabs) {
            return IkarStringUtil.replaceAllLiteral(
                    resolveLocalizedString(IkarStringUtil.replaceAllLiteral(normalized, "\t", "\\t")), "\\t", "\t");
        }
        String[] parts = IkarStringUtil.splitString(normalized, "\t", true);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i != 0) {
                out.append('\t');
            }
            out.append(resolveLocalizedString(parts[i]));
        }
        return out.toString();
    }

    public static void loadSoftkeyTable(String[][] rows) {
        softkeyTable = rows;
        if (rows == null) {
            return;
        }
        for (int i = 0; i < softkeyTable.length; i++) {
            softkeyTable[i][0] = IkarStringUtil.replaceAllLiteral(softkeyTable[i][0], "\\", "¥");
            softkeyTable[i][1] = IkarStringUtil.replaceAllLiteral(softkeyTable[i][1], "\\", "¥");
        }
    }

    public static boolean isJapaneseLocale() {
        return getLocaleIndex() == 0;
    }

    public static void ensureEnglishLocale() {
        localeIndex = 1;
    }

    public static String getLocaleFolderName() {
        return localeFolders[getLocaleIndex()];
    }

    public static String formatUiString(String raw) {
        return expandUiString(raw, true);
    }

    public static void loadUiTextTable(String[][] rows) {
        uiTextByLength = null;
        if (rows == null) {
            return;
        }
        int maxKeyLen = 0;
        for (int i = 0; i < rows.length; i++) {
            if (maxKeyLen < rows[i][0].length()) {
                maxKeyLen = rows[i][0].length();
            }
        }
        Vector[] buckets = new Vector[maxKeyLen + 1];
        for (int i = 0; i < rows.length; i++) {
            int keyLen = rows[i][0].length();
            if (buckets[keyLen] == null) {
                buckets[keyLen] = new Vector();
            }
            buckets[keyLen].add(rows[i]);
            if (!isJapaneseLocale()) {
                rows[i][0] = IkarStringUtil.replaceAllLiteral(rows[i][0], "\\", "¥");
                rows[i][1] = IkarStringUtil.replaceAllLiteral(rows[i][1], "\\", "¥");
            }
        }
        uiTextByLength = new String[buckets.length][][];
        for (int len = 0; len < uiTextByLength.length; len++) {
            if (buckets[len] != null) {
                uiTextByLength[len] = new String[buckets[len].size()][];
                for (int j = 0; j < uiTextByLength[len].length; j++) {
                    uiTextByLength[len][j] = (String[]) buckets[len].elementAt(j);
                }
            }
        }
    }

    private static int getLocaleIndex() {
        if (localeIndex != -1) {
            return localeIndex;
        }
        if (IkarBootConfig.forcedLocaleIndex == -1) {
            Locale locale = Locale.getDefault();
            localeIndex =
                    (Locale.JAPAN.equals(locale) || Locale.JAPANESE.equals(locale)) ? 0 : 1;
        } else {
            localeIndex = IkarBootConfig.forcedLocaleIndex;
        }
        return localeIndex;
    }

    private static String resolveLocalizedString(String key) {
        int length = key.length();
        if (uiTextByLength.length <= length || uiTextByLength[length] == null) {
            return key;
        }
        for (int i = 0; i < uiTextByLength[length].length; i++) {
            if (key.equals(uiTextByLength[length][i][0])) {
                return uiTextByLength[length][i][1];
            }
        }
        return lookupSoftkey(key);
    }
}
