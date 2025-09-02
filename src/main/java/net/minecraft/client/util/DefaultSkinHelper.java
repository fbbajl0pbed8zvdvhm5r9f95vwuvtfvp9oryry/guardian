package net.minecraft.client.util;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultSkinHelper {
    private static final SkinTextures[] SKINS = new SkinTextures[]{
        createSkinTextures("textures/entity/player/slim/alex.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/ari.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/efe.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/kai.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/makena.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/noor.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/steve.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/sunny.png", Model.SLIM),
        createSkinTextures("textures/entity/player/slim/zuri.png", Model.SLIM),
        createSkinTextures("textures/entity/player/wide/alex.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/ari.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/efe.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/kai.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/makena.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/noor.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/steve.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/sunny.png", Model.WIDE),
        createSkinTextures("textures/entity/player/wide/zuri.png", Model.WIDE)
    };

    public static Identifier getTexture() {
        return getSteve().texture();
    }

    public static SkinTextures getSteve() {
        return SKINS[6];
    }

    public static SkinTextures getSkinTextures(UUID uuid) {
        return SKINS[Math.floorMod(uuid.hashCode(), SKINS.length)];
    }

    public static SkinTextures getSkinTextures(GameProfile profile) {
        return getSkinTextures(profile.id());
    }

    private static SkinTextures createSkinTextures(String texture, Model model) {
        return new SkinTextures(Identifier.ofVanilla(texture), null, null, null, model, true);
    }
}

