package net.minecraft.world.level.mines;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public class CustomIcons {
    public static Set<ResourceLocation> ICONS = new HashSet<>();

    public static ResourceLocation register(String string) {
        ResourceLocation resourceLocation = ResourceLocation.withDefaultNamespace(string);
        ICONS.add(resourceLocation);
        return resourceLocation;
    }
}

