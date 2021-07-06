package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.sounds.SoundSource;

@Environment(EnvType.CLIENT)
public class VolumeSlider extends AbstractOptionSliderButton {
    private final SoundSource source;

    public VolumeSlider(Minecraft minecraft, int x, int y, SoundSource source, int width) {
        super(minecraft.options, x, y, width, 20, minecraft.options.getSoundSourceVolume(source));
        this.source = source;
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        Component component = (float)this.value == this.getYImage(false) ? CommonComponents.OPTION_OFF : new TextComponent((int)(this.value * 100.0) + "%");
        this.setMessage(new TranslatableComponent("soundCategory." + this.source.getName()).append(": ").append(component));
    }

    @Override
    protected void applyValue() {
        this.options.setSoundCategoryVolume(this.source, (float)this.value);
        this.options.save();
    }
}

