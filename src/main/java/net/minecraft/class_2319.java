package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.options.SkinOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.PlayerModelPart;

@Environment(EnvType.CLIENT)
class class_2319 extends ButtonWidget {
    private final PlayerModelPart field_10467;

    private class_2319(SkinOptionsScreen var1, int var2, int var3, int var4, int var5, int var6, PlayerModelPart var7) {
        super(var2, var3, var4, var5, var6, SkinOptionsScreen.method_9590(var1, var7));
        this.field_10466 = var1;
        this.field_10467 = var7;
    }
}

