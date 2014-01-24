package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__0653298 extends MinecraftProfileTexture {
    SkinManager__0653298(SkinManager var1, String var2, GameProfile var3) {
        super(var2);
        this.f_3812852 = var1;
        this.f_2304949 = var3;
    }

    @Override
    public String getHash() {
        return "legacy-cape-" + this.f_2304949.getName();
    }
}

