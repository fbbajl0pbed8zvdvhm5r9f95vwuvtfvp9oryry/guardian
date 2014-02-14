package net.minecraft.client.resource.skin;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class SkinManager__8974155 implements Runnable {
    SkinManager__8974155(SkinManager var1, GameProfile var2, boolean var3, SkinManager__SkinTextureCallback var4) {
        this.f_3144091 = var1;
        this.f_1936746 = var2;
        this.f_6632001 = var3;
        this.f_2330547 = var4;
    }

    @Override
    public void run() {
        Map var1 = SkinManager.m_5208288(this.f_3144091).getTextures(this.f_1936746, this.f_6632001);
        if (var1.isEmpty()) {
            GameProfile var2 = SkinManager.m_5208288(this.f_3144091).fillProfileProperties(this.f_1936746);
            var1.putAll(SkinManager.m_5208288(this.f_3144091).getTextures(var2, false));
        }

        Minecraft.getInstance().execute(new SkinManager__56792324__0060781(this, var1));
    }
}

