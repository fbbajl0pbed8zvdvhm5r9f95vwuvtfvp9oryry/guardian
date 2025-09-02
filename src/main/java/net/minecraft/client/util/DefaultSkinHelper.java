package net.minecraft.client.util;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultSkinHelper {
    private static final SkinTextures[] SKINS = new SkinTextures[]{
        createSkinTextures("textures/entity/player/slim/alex.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/ari.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/efe.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/kai.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/makena.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/noor.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/steve.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/sunny.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/slim/zuri.png", PlayerSkinType.SLIM),
        createSkinTextures("textures/entity/player/wide/alex.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/ari.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/efe.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/kai.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/makena.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/noor.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/steve.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/sunny.png", PlayerSkinType.WIDE),
        createSkinTextures("textures/entity/player/wide/zuri.png", PlayerSkinType.WIDE)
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

    private static SkinTextures createSkinTextures(String texture, PlayerSkinType type) {
        return new SkinTextures(Identifier.ofVanilla(texture), null, null, null, type, true);
    }
}

