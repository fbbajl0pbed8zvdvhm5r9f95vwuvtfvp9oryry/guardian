package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class class_1488 extends Screen {
    private final int field_5791 = 666;
    private final Screen field_5792;
    private final Thread field_5793;
    private volatile String field_5794 = "";
    private volatile boolean field_5795;
    private volatile String field_5796;
    private volatile boolean field_5797;
    private int field_5798;
    private class_1489 field_5799;
    public static final String[] field_5790 = new String[]{
        "‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ",
        "_ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ",
        "_ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ",
        "_ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ",
        "_ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá",
        "_ _ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà",
        "_ _ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá",
        "_ _ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ",
        "_ _ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ",
        "_ ‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ",
        "‚ñÉ ‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ",
        "‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _",
        "‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _",
        "‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _",
        "‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _",
        "‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _ _",
        "‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _ _",
        "‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _ _",
        "‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _ _",
        "‚ñÑ ‚ñÖ ‚ñÜ ‚ñá ‚ñà ‚ñá ‚ñÜ ‚ñÖ ‚ñÑ ‚ñÉ _"
    };

    public class_1488(MinecraftClient var1, Screen var2, class_1489 var3) {
        super.buttons = Collections.synchronizedList(new ArrayList());
        this.client = var1;
        this.field_5792 = var2;
        this.field_5799 = var3;
        var3.method_4977(this);
        this.field_5793 = new Thread(var3);
    }

    public void method_4972() {
        this.field_5793.start();
    }

    @Override
    public void tick() {
        super.tick();
        this.field_5798++;
        this.field_5799.method_4975();
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.field_5799.method_4982();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 666) {
            this.field_5797 = true;
            this.client.setScreen(this.field_5792);
        }

        this.field_5799.method_4976(var1);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.field_5794, this.width / 2, this.height / 2 - 50, 16777215);
        this.drawCenteredString(this.textRenderer, "", this.width / 2, this.height / 2 - 10, 16777215);
        if (!this.field_5795) {
            this.drawCenteredString(this.textRenderer, field_5790[this.field_5798 % field_5790.length], this.width / 2, this.height / 2 + 15, 8421504);
        }

        if (this.field_5795) {
            this.drawCenteredString(this.textRenderer, this.field_5796, this.width / 2, this.height / 2 + 15, 16711680);
        }

        super.render(var1, var2, var3);
    }

    public void method_4970(String var1) {
        this.field_5795 = true;
        this.field_5796 = var1;
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(666, this.width / 2 - 100, this.height / 4 + 120 + 12, "Back"));
    }

    public MinecraftClient method_4973() {
        return this.client;
    }

    public void method_4971(String var1) {
        this.field_5794 = var1;
    }

    public boolean method_4974() {
        return this.field_5797;
    }
}

