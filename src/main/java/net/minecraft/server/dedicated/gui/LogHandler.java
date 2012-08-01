package net.minecraft.server.dedicated.gui;

import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public class LogHandler extends Handler {
    private int[] logDeltas = new int[1024];
    private int logDeltaIndex = 0;
    Formatter formatter = new LogHandler__42279890(this);
    private JTextArea textArea;

    public LogHandler(JTextArea var1) {
        this.setFormatter(this.formatter);
        this.textArea = var1;
    }

    @Override
    public void close() {
    }

    @Override
    public void flush() {
    }

    @Override
    public void publish(LogRecord var1) {
        int var2 = this.textArea.getDocument().getLength();
        this.textArea.append(this.formatter.format(var1));
        this.textArea.setCaretPosition(this.textArea.getDocument().getLength());
        int var3 = this.textArea.getDocument().getLength() - var2;
        if (this.logDeltas[this.logDeltaIndex] != 0) {
            this.textArea.replaceRange("", 0, this.logDeltas[this.logDeltaIndex]);
        }

        this.logDeltas[this.logDeltaIndex] = var3;
        this.logDeltaIndex = (this.logDeltaIndex + 1) % 1024;
    }
}

