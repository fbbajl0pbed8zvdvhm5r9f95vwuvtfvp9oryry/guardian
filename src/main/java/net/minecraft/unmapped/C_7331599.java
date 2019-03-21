package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.sound.SoundEvents;

@Environment(EnvType.CLIENT)
public class C_7331599 extends C_0818095 {
    private final boolean f_7333806;
    private final boolean f_4489925;

    public C_7331599(int i, int j, boolean bl, C_0818095.C_6298894 c_6298894, boolean bl2) {
        super(i, j, 23, 13, "", c_6298894);
        this.f_7333806 = bl;
        this.f_4489925 = bl2;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().getTextureManager().bind(C_0729582.f_5276970);
        int k = 0;
        int l = 192;
        if (this.isHovered()) {
            k += 23;
        }

        if (!this.f_7333806) {
            l += 13;
        }

        this.blit(this.x, this.y, k, l, 23, 13);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if (this.f_4489925) {
            soundManager.play(SimpleSoundInstance.of(SoundEvents.f_7289514, 1.0F));
        }
    }
}

