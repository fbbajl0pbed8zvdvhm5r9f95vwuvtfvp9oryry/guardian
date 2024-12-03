package net.minecraft.client.resources.model;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public record ModelResourceLocation(ResourceLocation id, String variant) {
    public ModelResourceLocation {
        variant = lowercaseVariant(variant);
    }

    private static String lowercaseVariant(String variant) {
        return variant.toLowerCase(Locale.ROOT);
    }

    public String getVariant() {
        return this.variant;
    }

    @Override
    public String toString() {
        return this.id + "#" + this.variant;
    }
}

