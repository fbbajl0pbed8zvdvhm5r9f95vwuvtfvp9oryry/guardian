package net.minecraft.client.resource.skin;

import com.google.common.cache.CacheLoader;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class SkinManager__7735257 extends CacheLoader {
    SkinManager__7735257(SkinManager var1) {
        this.f_3145149 = var1;
    }

    public Map load(GameProfile var1) {
        return Minecraft.getInstance().getSessionService().getTextures(var1, false);
    }
}

