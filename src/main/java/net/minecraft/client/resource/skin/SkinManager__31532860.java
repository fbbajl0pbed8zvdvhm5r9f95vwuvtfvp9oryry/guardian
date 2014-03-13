package net.minecraft.client.resource.skin;

import com.google.common.cache.CacheLoader;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class SkinManager__31532860 extends CacheLoader {
    SkinManager__31532860(SkinManager var1) {
        this.f_47151438 = var1;
    }

    public Map load(GameProfile var1) {
        return Minecraft.getInstance().getSessionService().getTextures(var1, false);
    }
}

