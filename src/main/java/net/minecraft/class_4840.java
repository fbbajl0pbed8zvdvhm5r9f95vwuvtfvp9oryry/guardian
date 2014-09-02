package net.minecraft;

import com.google.common.cache.CacheLoader;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.PlayerSkinProvider;

@Environment(EnvType.CLIENT)
class class_4840 extends CacheLoader {
    class_4840(PlayerSkinProvider var1) {
        this.field_8120 = var1;
    }

    public Map load(GameProfile var1) {
        return MinecraftClient.getInstance().getSessionService().getTextures(var1, false);
    }
}

