package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__09029592 extends MinecraftProfileTexture {
    SkinManager__09029592(SkinManager var1, String var2, GameProfile var3) {
        super(var2);
        this.f_94328560 = var1;
        this.f_14834210 = var3;
    }

    @Override
    public String getHash() {
        return "legacy-cape-" + this.f_14834210.getName();
    }
}

