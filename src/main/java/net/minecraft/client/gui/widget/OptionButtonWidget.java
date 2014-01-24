package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions__Option;

@Environment(EnvType.CLIENT)
public class OptionButtonWidget extends ButtonWidget {
    private final GameOptions__Option option;

    public OptionButtonWidget(int var1, int var2, int var3, String var4) {
        this(var1, var2, var3, null, var4);
    }

    public OptionButtonWidget(int var1, int var2, int var3, int var4, int var5, String var6) {
        super(var1, var2, var3, var4, var5, var6);
        this.option = null;
    }

    public OptionButtonWidget(int var1, int var2, int var3, GameOptions__Option var4, String var5) {
        super(var1, var2, var3, 150, 20, var5);
        this.option = var4;
    }

    public GameOptions__Option getOption() {
        return this.option;
    }
}

