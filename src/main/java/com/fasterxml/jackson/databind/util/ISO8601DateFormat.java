package com.fasterxml.jackson.databind.util;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ISO8601DateFormat extends DateFormat {
    private static final long serialVersionUID = 1L;
    private static Calendar CALENDAR = new GregorianCalendar();
    private static NumberFormat NUMBER_FORMAT = new DecimalFormat();

    public ISO8601DateFormat() {
        this.numberFormat = NUMBER_FORMAT;
        this.calendar = CALENDAR;
    }

    @Override
    public StringBuffer format(Date var1, StringBuffer var2, FieldPosition var3) {
        String var4 = ISO8601Utils.format(var1);
        var2.append(var4);
        return var2;
    }

    @Override
    public Date parse(String var1, ParsePosition var2) {
        var2.setIndex(var1.length());
        return ISO8601Utils.parse(var1);
    }

    @Override
    public Object clone() {
        return this;
    }
}

