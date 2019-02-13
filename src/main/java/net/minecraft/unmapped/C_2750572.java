package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class C_2750572 extends OptionSliderWidget {
    private final SoundCategory f_1075468;

    public C_2750572(Minecraft minecraft, int i, int j, int k, SoundCategory soundCategory, int l) {
        super(i, j, k, l, 20, minecraft, minecraft.options.getSoundCategoryVolume(soundCategory));
        this.f_1075468 = soundCategory;
        this.update();
    }

    @Override
    protected void update() {
        String string = (float)this.value == this.getYImage(false) ? I18n.translate("options.off") : (int)((float)this.value * 100.0F) + "%";
        this.setMessage(I18n.translate("soundCategory." + this.f_1075468.getName()) + ": " + string);
    }

    @Override
    protected void m_8748433() {
        GameOptions gameOptions = this.f_1826988.options;
        gameOptions.setSoundCategoryVolume(this.f_1075468, (float)this.value);
        gameOptions.save();
    }
}

