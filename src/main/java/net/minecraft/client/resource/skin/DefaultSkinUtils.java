package net.minecraft.client.resource.skin;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultSkinUtils {
    private static final Identifier STEVE_SKIN = new Identifier("textures/entity/steve.png");
    private static final Identifier ALEX_SKIN = new Identifier("textures/entity/alex.png");

    public static Identifier getDefaultSkin() {
        return STEVE_SKIN;
    }

    public static Identifier getDefaultSkin(UUID var0) {
        return isAlexDefault(var0) ? ALEX_SKIN : STEVE_SKIN;
    }

    public static String getDefaultModelType(UUID var0) {
        return isAlexDefault(var0) ? "slim" : "default";
    }

    private static boolean isAlexDefault(UUID var0) {
        return (var0.hashCode() & 1) == 1;
    }
}

