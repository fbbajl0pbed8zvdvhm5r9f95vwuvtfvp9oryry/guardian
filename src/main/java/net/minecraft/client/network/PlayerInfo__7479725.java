package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.skin.SkinManager__SkinTextureCallback;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class PlayerInfo__7479725 implements SkinManager__SkinTextureCallback {
    PlayerInfo__7479725(PlayerInfo var1) {
        this.f_5886838 = var1;
    }

    @Override
    public void textureAvailable(Type var1, Identifier var2, MinecraftProfileTexture var3) {
        switch (var1) {
            case SKIN:
                PlayerInfo.m_2172718(this.f_5886838, var2);
                PlayerInfo.m_0423064(this.f_5886838, var3.getMetadata("model"));
                if (PlayerInfo.m_1392214(this.f_5886838) == null) {
                    PlayerInfo.m_0423064(this.f_5886838, "default");
                }
                break;
            case CAPE:
                PlayerInfo.m_7239947(this.f_5886838, var2);
        }
    }
}

