package net.minecraft.client.util;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public record SkinTextures(
    Identifier texture, @Nullable String textureUrl, @Nullable Identifier capeTexture, @Nullable Identifier elytraTexture, PlayerSkinType model, boolean secure
) {
}

