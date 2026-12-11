package com.taskmanager.model;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Định dạng ngày giờ / tiền tệ kiểu Việt Nam để hiển thị trong JSP. */
public final class Fmt {

    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Fmt() {
    }

    public static String date(LocalDate d) {
        return d == null ? "" : d.format(D);
    }

    public static String dateTime(LocalDateTime d) {
        return d == null ? "" : d.format(DT);
    }

    public static String money(long v) {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(v) + " đ";
    }
}
