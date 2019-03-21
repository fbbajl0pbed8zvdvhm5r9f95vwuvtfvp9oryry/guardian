package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.sound.SoundEvents;

@Environment(EnvType.CLIENT)
public class C_62213745 extends C_01559903 {
    private final boolean f_53639415;
    private final boolean f_96753523;

    public C_62213745(int i, int j, boolean bl, C_01559903.C_55920227 c_55920227, boolean bl2) {
        super(i, j, 23, 13, "", c_55920227);
        this.f_53639415 = bl;
        this.f_96753523 = bl2;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().getTextureManager().bind(C_41700772.f_23010677);
        int k = 0;
        int l = 192;
        if (this.isHovered()) {
            k += 23;
        }

        if (!this.f_53639415) {
            l += 13;
        }

        this.drawTexture(this.x, this.y, k, l, 23, 13);
    }

    @Override
    public void playClickSound(SoundManager soundManager) {
        if (this.f_96753523) {
            soundManager.play(SimpleSoundInstance.of(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
        }
    }
}

