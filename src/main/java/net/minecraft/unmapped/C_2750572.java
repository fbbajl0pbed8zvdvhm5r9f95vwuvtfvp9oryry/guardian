package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class C_2750572 extends OptionSliderWidget {
    private final SoundCategory f_1075468;

    public C_2750572(Minecraft minecraft, int i, int j, SoundCategory soundCategory, int k) {
        super(minecraft.options, i, j, k, 20, minecraft.options.getSoundCategoryVolume(soundCategory));
        this.f_1075468 = soundCategory;
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        String string = (float)this.value == this.getYImage(false) ? I18n.translate("options.off") : (int)((float)this.value * 100.0F) + "%";
        this.setMessage(I18n.translate("soundCategory." + this.f_1075468.getName()) + ": " + string);
    }

    @Override
    protected void applyValue() {
        this.options.setSoundCategoryVolume(this.f_1075468, (float)this.value);
        this.options.save();
    }
}

