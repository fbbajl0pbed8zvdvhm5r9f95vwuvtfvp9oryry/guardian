package net.minecraft.client;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class class_785 extends Formatter {
    class_785(class_784 var1) {
        this.field_2771 = var1;
    }

    @Override
    public String format(LogRecord var1) {
        StringBuilder var2 = new StringBuilder();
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

