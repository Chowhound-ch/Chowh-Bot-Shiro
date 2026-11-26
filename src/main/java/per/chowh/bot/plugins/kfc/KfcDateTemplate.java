package per.chowh.bot.plugins.kfc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

final class KfcDateTemplate {
    private static final String PLACEHOLDER = "YYYY年MM月DD日";
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(?<![0-9])(?:[0-9]{4}年)?(?:0?[1-9]|1[0-2])月(?:0?[1-9]|[12][0-9]|3[01])日");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    private KfcDateTemplate() {
    }

    static String normalize(String text) {
        return DATE_PATTERN.matcher(text).replaceAll(PLACEHOLDER);
    }

    static String render(String text, LocalDate today) {
        // DayOfWeek 按 ISO 周调整：周一至周日均取同一周的周四。
        String thursday = today.with(DayOfWeek.THURSDAY).format(DATE_FORMAT);
        return text.replace(PLACEHOLDER, thursday);
    }
}
