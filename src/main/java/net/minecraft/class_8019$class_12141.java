package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.widget.NarratedMultilineTextWidget;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class class_8019$class_12141 {
    private final Text field_63508;
    private final TextRenderer field_63509;
    private final int field_63510;
    private int field_63511 = -1;
    private boolean field_63512 = true;
    private NarratedMultilineTextWidget.BackgroundRendering field_63513 = NarratedMultilineTextWidget.BackgroundRendering.ALWAYS;

    class_8019$class_12141(Text text, TextRenderer textRenderer) {
        this(text, textRenderer, 4);
    }

    class_8019$class_12141(Text text, TextRenderer textRenderer, int i) {
        this.field_63508 = text;
        this.field_63509 = textRenderer;
        this.field_63510 = i;
    }

    public class_8019$class_12141 method_75360(int i) {
        this.field_63511 = i;
        return this;
    }

    public class_8019$class_12141 method_75363(int i) {
        this.field_63511 = i + this.field_63510 * 2;
        return this;
    }

    public class_8019$class_12141 method_75362(boolean bl) {
        this.field_63512 = bl;
        return this;
    }

    public class_8019$class_12141 method_75361(NarratedMultilineTextWidget.BackgroundRendering backgroundRendering) {
        this.field_63513 = backgroundRendering;
        return this;
    }

    public NarratedMultilineTextWidget method_75359() {
        return new NarratedMultilineTextWidget(this.field_63508, this.field_63509, this.field_63510, this.field_63511, this.field_63513, this.field_63512);
    }
}

