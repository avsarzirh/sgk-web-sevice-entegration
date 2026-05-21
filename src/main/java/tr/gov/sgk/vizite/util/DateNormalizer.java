package tr.gov.sgk.vizite.util;

import java.util.regex.Pattern;

public class DateNormalizer {

    private static final Pattern DD_MM_YYYY_DOTS = Pattern.compile("^\\d{2}\\.\\d{2}\\.\\d{4}$");
    private static final Pattern YYYY_MM_DD_HYPHENS = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern DD_MM_YYYY_HYPHENS = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");

    public static String normalize(String dateStr) {
        if (dateStr == null) {
            return null;
        }
        dateStr = dateStr.trim();
        if (dateStr.contains(" ")) {
            dateStr = dateStr.split(" ")[0];
        }
        if (DD_MM_YYYY_DOTS.matcher(dateStr).matches()) {
            return dateStr;
        }
        if (YYYY_MM_DD_HYPHENS.matcher(dateStr).matches()) {
            String[] parts = dateStr.split("-");
            return parts[2] + "." + parts[1] + "." + parts[0];
        }
        if (DD_MM_YYYY_HYPHENS.matcher(dateStr).matches()) {
            return dateStr.replace('-', '.');
        }
        return dateStr; // fallback
    }
}
