package net.minecraft.client.util;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultSkinHelper {
    private static final Identifier STEVE_SKIN = new Identifier("textures/entity/steve.png");
    private static final Identifier ALEX_SKIN = new Identifier("textures/entity/alex.png");

    public static Identifier getTexture() {
        return STEVE_SKIN;
    }

    public static Identifier getTexture(UUID var0) {
        return shouldUseSlimModel(var0) ? ALEX_SKIN : STEVE_SKIN;
    }

    public static String getModel(UUID var0) {
        return shouldUseSlimModel(var0) ? "slim" : "default";
    }

    private static boolean shouldUseSlimModel(UUID var0) {
        return (var0.hashCode() & 1) == 1;
    }
}

