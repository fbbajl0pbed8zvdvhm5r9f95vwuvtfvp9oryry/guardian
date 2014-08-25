package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.skin.SkinManager__SkinTextureCallback;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class PlayerInfo__71417623 implements SkinManager__SkinTextureCallback {
    PlayerInfo__71417623(PlayerInfo var1) {
        this.f_77611974 = var1;
    }

    @Override
    public void textureAvailable(Type var1, Identifier var2, MinecraftProfileTexture var3) {
        switch (var1) {
            case SKIN:
                PlayerInfo.m_35808321(this.f_77611974, var2);
                PlayerInfo.m_08324090(this.f_77611974, var3.getMetadata("model"));
                if (PlayerInfo.m_66438496(this.f_77611974) == null) {
                    PlayerInfo.m_08324090(this.f_77611974, "default");
                }
                break;
            case CAPE:
                PlayerInfo.m_98806377(this.f_77611974, var2);
        }
    }
}

