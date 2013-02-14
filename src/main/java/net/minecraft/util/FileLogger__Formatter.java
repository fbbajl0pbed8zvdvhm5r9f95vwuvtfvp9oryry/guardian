package net.minecraft.util;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

class FileLogger__Formatter extends Formatter {
    private SimpleDateFormat dateFormat;

    private FileLogger__Formatter(FileLogger var1) {
        this.f_97386842 = var1;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    @Override
    public String format(LogRecord var1) {
        StringBuilder var2 = new StringBuilder();
        var2.append(this.dateFormat.format(var1.getMillis()));
        if (FileLogger.m_46397148(this.f_97386842) != null) {
            var2.append(FileLogger.m_46397148(this.f_97386842));
        }

        var2.append(" [").append(var1.getLevel().getName()).append("] ");
        var2.append(this.formatMessage(var1));
        var2.append('\n');
        Throwable var3 = var1.getThrown();
        if (var3 != null) {
            StringWriter var4 = new StringWriter();
            var3.printStackTrace(new PrintWriter(var4));
            var2.append(var4.toString());
        }

        return var2.toString();
    }
}

