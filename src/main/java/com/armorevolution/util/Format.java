package com.armorevolution.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class Format {
    private Format() {}

    /** 1200 -> "1,200", 0.5 -> "0.5", 2.0 -> "2". */
    public static String number(double value) {
        return new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }
}
