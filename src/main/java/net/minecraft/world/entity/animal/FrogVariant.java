package net.minecraft.world.entity.animal;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public record FrogVariant(ResourceLocation texture) {
    public static final FrogVariant TEMPERATE = register("temperate", "textures/entity/frog/temperate_frog.png");
    public static final FrogVariant WARM = register("warm", "textures/entity/frog/warm_frog.png");
    public static final FrogVariant COLD = register("cold", "textures/entity/frog/cold_frog.png");

    public FrogVariant(ResourceLocation resourceLocation) {
        this.texture = resourceLocation;
    }

    private static FrogVariant register(String string, String string2) {
        return (FrogVariant)Registry.register(BuiltInRegistries.FROG_VARIANT, (String)string, new FrogVariant(new ResourceLocation(string2)));
    }

    public ResourceLocation texture() {
        return this.texture;
    }
}

