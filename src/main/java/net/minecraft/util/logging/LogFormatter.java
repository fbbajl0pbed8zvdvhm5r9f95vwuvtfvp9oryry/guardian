package net.minecraft.util.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

class LogFormatter extends Formatter {
    private SimpleDateFormat dateFormat;

    private LogFormatter(LogManagerImpl var1) {
        this.field_6093 = var1;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    @Override
    public String format(LogRecord var1) {
        StringBuilder var2 = new StringBuilder();
        var2.append(this.dateFormat.format(var1.getMillis()));
        if (LogManagerImpl.method_5326(this.field_6093) != null) {
            var2.append(LogManagerImpl.method_5326(this.field_6093));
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

