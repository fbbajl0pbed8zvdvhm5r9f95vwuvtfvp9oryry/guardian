package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__9275032 extends MinecraftProfileTexture {
    SkinManager__9275032(SkinManager var1, String var2, GameProfile var3) {
        super(var2);
        this.f_7601515 = var1;
        this.f_1608120 = var3;
    }

    @Override
    public String getHash() {
        return "legacy-skin-" + this.f_1608120.getName();
    }
}

