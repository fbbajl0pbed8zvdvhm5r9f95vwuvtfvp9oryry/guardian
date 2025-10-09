package net.minecraft.server.permissions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

public class PermissionTypes {
    public static MapCodec<? extends Permission> bootstrap(Registry<MapCodec<? extends Permission>> registry) {
        Registry.register(registry, ResourceLocation.withDefaultNamespace("atom"), Permission.Atom.MAP_CODEC);
        return Registry.register(registry, ResourceLocation.withDefaultNamespace("command_level"), Permission.HasCommandLevel.MAP_CODEC);
    }
}

