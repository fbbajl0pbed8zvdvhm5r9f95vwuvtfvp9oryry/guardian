package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class C_22278918 extends OptionSliderWidget {
    private final SoundCategory f_66036733;

    public C_22278918(Minecraft minecraft, int i, int j, SoundCategory soundCategory, int k) {
        super(minecraft.options, i, j, k, 20, minecraft.options.getSoundCategoryVolume(soundCategory));
        this.f_66036733 = soundCategory;
        this.update();
    }

    @Override
    protected void update() {
        String string = (float)this.value == this.getYImage(false) ? I18n.translate("options.off") : (int)((float)this.value * 100.0F) + "%";
        this.setMessage(I18n.translate("soundCategory." + this.f_66036733.getName()) + ": " + string);
    }

    @Override
    protected void m_10325391() {
        this.options.setSoundCategoryVolume(this.f_66036733, (float)this.value);
        this.options.save();
    }
}

