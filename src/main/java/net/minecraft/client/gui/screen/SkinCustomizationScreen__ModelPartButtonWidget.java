package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.model.PlayerModelPart;

@Environment(EnvType.CLIENT)
class SkinCustomizationScreen__ModelPartButtonWidget extends ButtonWidget {
    private final PlayerModelPart part;

    private SkinCustomizationScreen__ModelPartButtonWidget(SkinCustomizationScreen var1, int var2, int var3, int var4, int var5, int var6, PlayerModelPart var7) {
        super(var2, var3, var4, var5, var6, SkinCustomizationScreen.m_29811366(var1, var7));
        this.f_00888801 = var1;
        this.part = var7;
    }
}

