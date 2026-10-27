package ikar.android.util;

import java.io.InputStream;

public final class IkarStringUtil {

    public static String padToByteWidth(String text, int targetByteWidth, char padChar) {
        String paddingPrefix = "";
        int padCharByteLength = String.valueOf(padChar).getBytes().length;
        for (int padIndex = 0; padIndex < targetByteWidth - text.getBytes().length; padIndex += padCharByteLength) {
            paddingPrefix = paddingPrefix + padChar;
        }
        return paddingPrefix + text;
    }

    public static String formatIndexedPlaceholders(String template, String tabSeparatedValues) {
        String[] valueParts = splitString(tabSeparatedValues, "\t", false);
        for (int partIndex = 0; partIndex < valueParts.length; partIndex++) {
            template = replaceAllLiteral(template, "<" + partIndex + ">", UiStringTable.expandUiString(valueParts[partIndex], false));
        }
        return template;
    }

    public static String replaceAllLiteral(String text, String searchLiteral, String replacement) {
        while (true) {
            int matchIndex = text.indexOf(searchLiteral);
            if (matchIndex == -1) {
                return text;
            }
            text = text.substring(0, matchIndex) + replacement + text.substring(matchIndex + searchLiteral.length());
        }
    }

    public static String decodeBytesAutoCharset(byte[] bytes) {
        String detectedCharset = detectCharset(bytes);
        if (detectedCharset != null) {
            try {
                return new String(bytes, detectedCharset);
            } catch (Exception e) {
            }
        }
        return new String(bytes);
    }

    public static String[] splitString(String input, String delimiter, boolean trimParts) {
        int delimiterIndex;
        String segmentText;
        if (input == null || input.length() == 0) {
            return new String[0];
        }
        ObjectList partList = new ObjectList();
        String unusedPrefix = "";
        int scanIndex = 0;
        do {
            delimiterIndex = input.indexOf(delimiter, scanIndex);
            if (delimiterIndex == -1) {
                segmentText = unusedPrefix + input.substring(scanIndex);
            } else {
                segmentText = unusedPrefix + input.substring(scanIndex, delimiterIndex);
                scanIndex = delimiter.length() + delimiterIndex;
            }
            if (trimParts) {
                segmentText = segmentText.trim();
            }
            partList.add(segmentText);
            unusedPrefix = "";
        } while (delimiterIndex != -1);
        String[] parts = new String[partList.size];
        for (int partIndex = 0; partIndex < parts.length; partIndex++) {
            parts[partIndex] = (String) partList.items[partIndex];
        }
        return parts;
    }

    public static String[] readArchiveLines(JarInflater jarInflater, String entryName) {
        try (InputStream entryStream = jarInflater.openEntryStream(entryName)) {
            if (entryStream == null) {
                return null;
            }
            return splitString(new String(BinaryStreamUtil.readAllBytes(entryStream)), "\n", false);
        } catch (java.io.IOException ioError) {
            throw new RuntimeException(ioError);
        }
    }

    private static String detectCharset(byte[] bytes) {
        boolean isAscii;
        String[] candidateCharsets = {"UTF-8", "Shift_JIS"};
        if (bytes.length == 0) {
            return candidateCharsets[0];
        }
        for (int charsetIndex = 0; charsetIndex < candidateCharsets.length; charsetIndex++) {
            try {
                String decoded = new String(bytes, candidateCharsets[charsetIndex]);
                if (decoded.length() != 0) {
                    boolean hasReplacementChar = false;
                    for (int charIndex = 0; charIndex < decoded.length(); charIndex++) {
                        if (decoded.charAt(charIndex) == 65533) {
                            hasReplacementChar = true;
                            break;
                        }
                    }
                    if (!hasReplacementChar) {
                        return candidateCharsets[charsetIndex];
                    }
                }
            } catch (Exception e) {
            }
        }
        int byteLength = bytes.length;
        boolean hasBinaryControlBytes = false;
        for (int byteIndex = 0; byteIndex < byteLength; byteIndex++) {
            int unsignedByte = bytes[byteIndex] & 255;
            if (unsignedByte <= 6 || unsignedByte == 127 || unsignedByte == 255) {
                if (unsignedByte == 0 && byteIndex < byteLength - 1 && (bytes[byteIndex + 1] & 255) <= 127) {
                    return "UTF-16";
                }
                hasBinaryControlBytes = true;
            }
        }
        if (hasBinaryControlBytes) {
            return null;
        }
        isAscii = true;
        for (byte rawByte : bytes) {
            int unsignedByte = rawByte & 255;
            if (unsignedByte == 27 || 128 <= unsignedByte) {
                isAscii = false;
                break;
            }
        }
        if (isAscii) {
            return "ASCII";
        }
        for (int escapeScanIndex = 0; escapeScanIndex < byteLength - 2; escapeScanIndex++) {
            int byte0 = bytes[escapeScanIndex] & 255;
            int byte1 = bytes[escapeScanIndex + 1] & 255;
            int byte2 = bytes[escapeScanIndex + 2] & 255;
            if (byte0 == 27) {
                if (byte1 == 36 && byte2 == 64) {
                    return "JIS";
                }
                if (byte1 == 36 && byte2 == 66) {
                    return "JIS";
                }
                if (byte1 == 40 && (byte2 == 66 || byte2 == 74)) {
                    return "JIS";
                }
                if (byte1 == 40 && byte2 == 73) {
                    return "JIS";
                }
                if (escapeScanIndex < byteLength - 3) {
                    int byte3 = bytes[escapeScanIndex + 3] & 255;
                    if (byte1 == 36 && byte2 == 40 && byte3 == 68) {
                        return "JIS";
                    }
                    if (escapeScanIndex < byteLength - 5 && byte1 == 38 && byte2 == 64 && byte3 == 27 && (bytes[escapeScanIndex + 4] & 255) == 36 && (bytes[escapeScanIndex + 5] & 255) == 66) {
                        return "JIS";
                    }
                }
            }
        }
        int shiftJisScore = 0;
        int shiftJisScanIndex = 0;
        while (shiftJisScanIndex < byteLength - 1) {
            int leadByte = bytes[shiftJisScanIndex] & 255;
            int trailByte = bytes[shiftJisScanIndex + 1] & 255;
            if (((129 <= leadByte && leadByte <= 159) || (224 <= leadByte && leadByte <= 252)) && ((64 <= trailByte && trailByte <= 126) || (128 <= trailByte && trailByte <= 252))) {
                shiftJisScore += 2;
                shiftJisScanIndex++;
            }
            shiftJisScanIndex++;
        }
        int utf8Score = 0;
        int utf8ScanIndex = 0;
        while (utf8ScanIndex < byteLength - 1) {
            int leadByte = bytes[utf8ScanIndex] & 255;
            int trailByte = bytes[utf8ScanIndex + 1] & 255;
            if (192 <= leadByte && leadByte <= 223 && 128 <= trailByte && trailByte <= 191) {
                utf8Score += 2;
                utf8ScanIndex++;
            } else if (utf8ScanIndex < byteLength - 2) {
                int byte2 = bytes[utf8ScanIndex + 2] & 255;
                if (224 <= leadByte && leadByte <= 239 && 128 <= trailByte && trailByte <= 191 && 128 <= byte2 && byte2 <= 191) {
                    utf8Score += 3;
                    utf8ScanIndex += 2;
                }
            }
            utf8ScanIndex++;
        }
        int[] charsetScores = {utf8Score * 10, shiftJisScore * 10};
        String[] rankedCharsets = new String[2];
        rankedCharsets[0] = "UTF-8";
        rankedCharsets[1] = "Shift_JIS";
        charsetScores[0] = charsetScores[0] + 1;
        for (int sortPass = 0; sortPass < charsetScores.length - 1; sortPass++) {
            for (int swapIndex = charsetScores.length - 1; swapIndex > sortPass; swapIndex--) {
                if (charsetScores[swapIndex - 1] < charsetScores[swapIndex]) {
                    int scoreSwap = charsetScores[swapIndex];
                    charsetScores[swapIndex] = charsetScores[swapIndex - 1];
                    charsetScores[swapIndex - 1] = scoreSwap;
                    String charsetSwap = rankedCharsets[swapIndex];
                    rankedCharsets[swapIndex] = rankedCharsets[swapIndex - 1];
                    rankedCharsets[swapIndex - 1] = charsetSwap;
                }
            }
        }
        for (int rankIndex = 0; rankIndex < rankedCharsets.length; rankIndex++) {
            try {
                String decoded = new String(bytes, rankedCharsets[rankIndex]);
                boolean hasReplacementChar = false;
                for (int charIndex = 0; charIndex < decoded.length(); charIndex++) {
                    if (decoded.charAt(charIndex) == 65533) {
                        hasReplacementChar = true;
                        break;
                    }
                }
                if (!hasReplacementChar) {
                    return rankedCharsets[rankIndex];
                }
            } catch (Exception e2) {
            }
        }
        return null;
    }

    public static String[] splitAndTrim(String input, String delimiter) {
        return splitString(input, delimiter, true);
    }
}
