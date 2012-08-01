package net.minecraft.client;

import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public class class_784 extends Handler {
    private int[] field_2768 = new int[1024];
    private int field_2769 = 0;
    Formatter field_2767 = new class_785(this);
    private JTextArea field_2770;

    public class_784(JTextArea var1) {
        this.setFormatter(this.field_2767);
        this.field_2770 = var1;
    }

    @Override
    public void close() {
    }

    @Override
    public void flush() {
    }

    @Override
    public void publish(LogRecord var1) {
        int var2 = this.field_2770.getDocument().getLength();
        this.field_2770.append(this.field_2767.format(var1));
        this.field_2770.setCaretPosition(this.field_2770.getDocument().getLength());
        int var3 = this.field_2770.getDocument().getLength() - var2;
        if (this.field_2768[this.field_2769] != 0) {
            this.field_2770.replaceRange("", 0, this.field_2768[this.field_2769]);
        }

        this.field_2768[this.field_2769] = var3;
        this.field_2769 = (this.field_2769 + 1) % 1024;
    }
}

