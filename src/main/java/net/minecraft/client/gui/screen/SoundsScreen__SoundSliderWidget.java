package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class SoundsScreen__SoundSliderWidget extends ButtonWidget {
    private final SoundCategory soundCatergory;
    private final String widgetName;
    public float sliderButtonPos;
    public boolean dragging;

    public SoundsScreen__SoundSliderWidget(SoundsScreen var1, int var2, int var3, int var4, SoundCategory var5, boolean var6) {
        super(var2, var3, var4, var6 ? 310 : 150, 20, "");
        this.soundScreen = var1;
        this.sliderButtonPos = 1.0F;
        this.soundCatergory = var5;
        this.widgetName = I18n.translate("soundCategory." + var5.getName());
        this.message = this.widgetName + ": " + var1.getVolume(var5);
        this.sliderButtonPos = SoundsScreen.getOptions(var1).getSoundCategoryVolume(var5);
    }

    @Override
    protected int getYImage(boolean var1) {
        return 0;
    }

    @Override
    protected void renderBackground(Minecraft var1, int var2, int var3) {
        if (this.visible) {
            if (this.dragging) {
                this.sliderButtonPos = (float)(var2 - (this.x + 4)) / (this.width - 8);
                if (this.sliderButtonPos < 0.0F) {
                    this.sliderButtonPos = 0.0F;
                }

                if (this.sliderButtonPos > 1.0F) {
                    this.sliderButtonPos = 1.0F;
                }

                var1.options.setSoundCategoryVolume(this.soundCatergory, this.sliderButtonPos);
                var1.options.save();
                this.message = this.widgetName + ": " + this.soundScreen.getVolume(this.soundCatergory);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.sliderButtonPos * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.sliderButtonPos * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        if (super.mouseClicked(var1, var2, var3)) {
            this.sliderButtonPos = (float)(var2 - (this.x + 4)) / (this.width - 8);
            if (this.sliderButtonPos < 0.0F) {
                this.sliderButtonPos = 0.0F;
            }

            if (this.sliderButtonPos > 1.0F) {
                this.sliderButtonPos = 1.0F;
            }

            var1.options.setSoundCategoryVolume(this.soundCatergory, this.sliderButtonPos);
            var1.options.save();
            this.message = this.widgetName + ": " + this.soundScreen.getVolume(this.soundCatergory);
            this.dragging = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void playClickSound(SoundManager var1) {
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        if (this.dragging) {
            if (this.soundCatergory == SoundCategory.MASTER) {
                float var10000 = 1.0F;
            } else {
                SoundsScreen.getOptions(this.soundScreen).getSoundCategoryVolume(this.soundCatergory);
            }

            this.soundScreen.minecraft.getSoundManager().play(SimpleSoundInstance.of(new Identifier("gui.button.press"), 1.0F));
        }

        this.dragging = false;
    }
}

