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

    public static Identifier getDefaultSkin(UUID uUID) {
        return isAlexDefault(uUID) ? ALEX_SKIN : STEVE_SKIN;
    }

    public static String getDefaultModelType(UUID uUID) {
        return isAlexDefault(uUID) ? "slim" : "default";
    }

    private static boolean isAlexDefault(UUID uUID) {
        return (uUID.hashCode() & 1) == 1;
    }
}

