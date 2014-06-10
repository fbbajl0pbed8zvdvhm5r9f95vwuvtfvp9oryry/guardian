package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SoundsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1816 extends ButtonWidget {
    private final SoundCategory field_7780;
    private final String field_7781;
    public float field_7777;
    public boolean field_7778;

    public class_1816(SoundsScreen var1, int var2, int var3, int var4, SoundCategory var5, boolean var6) {
        super(var2, var3, var4, var6 ? 310 : 150, 20, "");
        this.field_7779 = var1;
        this.field_7777 = 1.0F;
        this.field_7780 = var5;
        this.field_7781 = I18n.translate("soundCategory." + var5.getName());
        this.message = this.field_7781 + ": " + var1.getVolume(var5);
        this.field_7777 = SoundsScreen.method_6756(var1).getSoundVolume(var5);
    }

    @Override
    public int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void mouseDragged(MinecraftClient var1, int var2, int var3) {
        if (this.visible) {
            if (this.field_7778) {
                this.field_7777 = (float)(var2 - (this.x + 4)) / (this.width - 8);
                if (this.field_7777 < 0.0F) {
                    this.field_7777 = 0.0F;
                }

                if (this.field_7777 > 1.0F) {
                    this.field_7777 = 1.0F;
                }

                var1.options.setSoundVolume(this.field_7780, this.field_7777);
                var1.options.save();
                this.message = this.field_7781 + ": " + this.field_7779.getVolume(this.field_7780);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.field_7777 * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.field_7777 * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean isMouseOver(MinecraftClient var1, int var2, int var3) {
        if (super.isMouseOver(var1, var2, var3)) {
            this.field_7777 = (float)(var2 - (this.x + 4)) / (this.width - 8);
            if (this.field_7777 < 0.0F) {
                this.field_7777 = 0.0F;
            }

            if (this.field_7777 > 1.0F) {
                this.field_7777 = 1.0F;
            }

            var1.options.setSoundVolume(this.field_7780, this.field_7777);
            var1.options.save();
            this.message = this.field_7781 + ": " + this.field_7779.getVolume(this.field_7780);
            this.field_7778 = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void playDownSound(SoundManager var1) {
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        if (this.field_7778) {
            if (this.field_7780 == SoundCategory.MASTER) {
                float var10000 = 1.0F;
            } else {
                SoundsScreen.method_6756(this.field_7779).getSoundVolume(this.field_7780);
            }

            this.field_7779.client.getSoundManager().play(PositionedSoundInstance.master(new Identifier("gui.button.press"), 1.0F));
        }

        this.field_7778 = false;
    }
}

