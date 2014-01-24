package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__63303335 extends MinecraftProfileTexture {
    SkinManager__63303335(SkinManager var1, String var2, GameProfile var3) {
        super(var2);
        this.f_01377578 = var1;
        this.f_53574228 = var3;
    }

    @Override
    public String getHash() {
        return "legacy-skin-" + this.f_53574228.getName();
    }
}

