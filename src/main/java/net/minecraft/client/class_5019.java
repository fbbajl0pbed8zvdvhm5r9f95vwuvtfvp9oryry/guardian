package net.minecraft.client;

import java.util.ArrayList;
import java.util.Collections;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5047;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class class_5019 extends Screen {
    private final int field_22651 = 666;
    private final int field_22652 = 667;
    private final Screen field_22653;
    private final class_5020 field_22654;
    private volatile String field_22655 = "";
    private volatile boolean field_22656;
    private volatile String field_22657;
    private volatile boolean field_22658;
    private int field_22659;
    private class_5020 field_22660;
    private int field_22661 = 212;
    public static final String[] field_22650 = new String[]{
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ _ _ ▃ ▄ ▅ ▆ ▇ █",
        "_ _ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇",
        "_ _ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆",
        "_ _ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅",
        "_ ▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄",
        "▃ ▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "█ ▇ ▆ ▅ ▄ ▃ _ _ _ _ _",
        "▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _ _",
        "▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _ _",
        "▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _ _",
        "▄ ▅ ▆ ▇ █ ▇ ▆ ▅ ▄ ▃ _"
    };

    public class_5019(MinecraftClient var1, Screen var2, class_5020 var3) {
        super.field_22537 = Collections.synchronizedList(new ArrayList());
        this.field_22534 = var1;
        this.field_22653 = var2;
        this.field_22660 = var3;
        var3.method_22050(this);
        this.field_22654 = var3;
    }

    public void method_22044() {
        class_5047.field_22791.submit(this.field_22654);
    }

    @Override
    public void method_21936() {
        super.method_21936();
        this.field_22659++;
        this.field_22660.method_22048();
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == 1) {
            this.method_22047();
        }
    }

    @Override
    public void method_21947() {
        this.field_22660.method_22055();
        this.field_22537
            .add(
                new ButtonWidget(
                    666, this.field_22535 / 2 - this.field_22661 / 2, this.field_22536 / 2 + 50, this.field_22661, 20, I18n.translate("gui.cancel")
                )
            );
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 666 || var1.id == 667) {
            this.method_22047();
        }

        this.field_22660.method_22049(var1);
    }

    private void method_22047() {
        this.field_22658 = true;
        this.field_22534.setScreen(this.field_22653);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, this.field_22655, this.field_22535 / 2, this.field_22536 / 2 - 50, 16777215);
        this.method_21881(this.field_22540, "", this.field_22535 / 2, this.field_22536 / 2 - 10, 16777215);
        if (!this.field_22656) {
            this.method_21881(this.field_22540, field_22650[this.field_22659 % field_22650.length], this.field_22535 / 2, this.field_22536 / 2 + 15, 8421504);
        }

        if (this.field_22656) {
            this.method_21881(this.field_22540, this.field_22657, this.field_22535 / 2, this.field_22536 / 2 + 15, 16711680);
        }

        super.method_21925(var1, var2, var3);
    }

    public void method_22042(String var1) {
        this.field_22656 = true;
        this.field_22657 = var1;
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(667, this.field_22535 / 2 - this.field_22661 / 2, this.field_22536 / 4 + 120 + 12, I18n.translate("gui.back")));
    }

    public MinecraftClient method_22045() {
        return this.field_22534;
    }

    public void method_22043(String var1) {
        this.field_22655 = var1;
    }

    public boolean method_22046() {
        return this.field_22658;
    }
}

