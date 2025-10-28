package net.minecraft.client;

import com.mojang.serialization.Codec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public enum GraphicsPreset implements StringRepresentable {
    FAST("fast", "options.graphics.fast"),
    FANCY("fancy", "options.graphics.fancy"),
    FABULOUS("fabulous", "options.graphics.fabulous"),
    CUSTOM("custom", "options.graphics.custom");

    private final String serializedName;
    private final String key;
    public static final Codec<GraphicsPreset> CODEC = StringRepresentable.fromEnum(GraphicsPreset::values);

    GraphicsPreset(final String string, final String string2) {
        this.serializedName = string;
        this.key = string2;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public String getKey() {
        return this.key;
    }

    public void apply(Minecraft minecraft) {
        OptionsSubScreen optionsSubScreen = minecraft.screen instanceof OptionsSubScreen ? (OptionsSubScreen)minecraft.screen : null;
        switch (this) {
            case FAST:
                int i = 8;
                this.set(optionsSubScreen, minecraft.options.biomeBlendRadius(), 1);
                this.set(optionsSubScreen, minecraft.options.renderDistance(), 8);
                this.set(optionsSubScreen, minecraft.options.prioritizeChunkUpdates(), PrioritizeChunkUpdates.NONE);
                this.set(optionsSubScreen, minecraft.options.simulationDistance(), 6);
                this.set(optionsSubScreen, minecraft.options.ambientOcclusion(), false);
                this.set(optionsSubScreen, minecraft.options.cloudStatus(), CloudStatus.FAST);
                this.set(optionsSubScreen, minecraft.options.particles(), ParticleStatus.DECREASED);
                this.set(optionsSubScreen, minecraft.options.mipmapLevels(), 2);
                this.set(optionsSubScreen, minecraft.options.entityShadows(), false);
                this.set(optionsSubScreen, minecraft.options.entityDistanceScaling(), 0.75);
                this.set(optionsSubScreen, minecraft.options.menuBackgroundBlurriness(), 2);
                this.set(optionsSubScreen, minecraft.options.cloudRange(), 32);
                this.set(optionsSubScreen, minecraft.options.cutoutLeaves(), true);
                this.set(optionsSubScreen, minecraft.options.improvedTransparency(), false);
                this.set(optionsSubScreen, minecraft.options.weatherRadius(), 5);
                this.set(optionsSubScreen, minecraft.options.maxAnisotropyBit(), 0);
                break;
            case FANCY:
                int j = 16;
                this.set(optionsSubScreen, minecraft.options.biomeBlendRadius(), 2);
                this.set(optionsSubScreen, minecraft.options.renderDistance(), 16);
                this.set(optionsSubScreen, minecraft.options.prioritizeChunkUpdates(), PrioritizeChunkUpdates.PLAYER_AFFECTED);
                this.set(optionsSubScreen, minecraft.options.simulationDistance(), 12);
                this.set(optionsSubScreen, minecraft.options.ambientOcclusion(), true);
                this.set(optionsSubScreen, minecraft.options.cloudStatus(), CloudStatus.FANCY);
                this.set(optionsSubScreen, minecraft.options.particles(), ParticleStatus.ALL);
                this.set(optionsSubScreen, minecraft.options.mipmapLevels(), 4);
                this.set(optionsSubScreen, minecraft.options.entityShadows(), true);
                this.set(optionsSubScreen, minecraft.options.entityDistanceScaling(), 1.0);
                this.set(optionsSubScreen, minecraft.options.menuBackgroundBlurriness(), 5);
                this.set(optionsSubScreen, minecraft.options.cloudRange(), 64);
                this.set(optionsSubScreen, minecraft.options.cutoutLeaves(), true);
                this.set(optionsSubScreen, minecraft.options.improvedTransparency(), false);
                this.set(optionsSubScreen, minecraft.options.weatherRadius(), 10);
                this.set(optionsSubScreen, minecraft.options.maxAnisotropyBit(), 1);
                break;
            case FABULOUS:
                int k = 32;
                this.set(optionsSubScreen, minecraft.options.biomeBlendRadius(), 2);
                this.set(optionsSubScreen, minecraft.options.renderDistance(), 32);
                this.set(optionsSubScreen, minecraft.options.prioritizeChunkUpdates(), PrioritizeChunkUpdates.PLAYER_AFFECTED);
                this.set(optionsSubScreen, minecraft.options.simulationDistance(), 12);
                this.set(optionsSubScreen, minecraft.options.ambientOcclusion(), true);
                this.set(optionsSubScreen, minecraft.options.cloudStatus(), CloudStatus.FANCY);
                this.set(optionsSubScreen, minecraft.options.particles(), ParticleStatus.ALL);
                this.set(optionsSubScreen, minecraft.options.mipmapLevels(), 4);
                this.set(optionsSubScreen, minecraft.options.entityShadows(), true);
                this.set(optionsSubScreen, minecraft.options.entityDistanceScaling(), 1.25);
                this.set(optionsSubScreen, minecraft.options.menuBackgroundBlurriness(), 5);
                this.set(optionsSubScreen, minecraft.options.cloudRange(), 128);
                this.set(optionsSubScreen, minecraft.options.cutoutLeaves(), true);
                this.set(optionsSubScreen, minecraft.options.improvedTransparency(), true);
                this.set(optionsSubScreen, minecraft.options.weatherRadius(), 10);
                this.set(optionsSubScreen, minecraft.options.maxAnisotropyBit(), 2);
        }
    }

    <T> void set(@Nullable OptionsSubScreen optionsSubScreen, OptionInstance<T> optionInstance, T object) {
        if (optionInstance.get() != object) {
            optionInstance.set(object);
            if (optionsSubScreen != null) {
                optionsSubScreen.resetOption(optionInstance);
            }
        }
    }
}

