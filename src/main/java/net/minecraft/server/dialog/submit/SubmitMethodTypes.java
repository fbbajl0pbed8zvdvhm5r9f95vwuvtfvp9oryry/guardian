package net.minecraft.server.dialog.submit;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class SubmitMethodTypes {
    public static MapCodec<? extends SubmitMethod> bootstrap(Registry<MapCodec<? extends SubmitMethod>> registry) {
        Registry.register(registry, ResourceLocation.withDefaultNamespace("command_template"), CommandTemplate.MAP_CODEC);
        Registry.register(registry, ResourceLocation.withDefaultNamespace("custom_template"), CustomTemplate.MAP_CODEC);
        return Registry.register(registry, ResourceLocation.withDefaultNamespace("custom_form"), CustomForm.MAP_CODEC);
    }
}

