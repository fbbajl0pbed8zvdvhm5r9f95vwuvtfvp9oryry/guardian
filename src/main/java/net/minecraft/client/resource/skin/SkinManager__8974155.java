package net.minecraft.client.resource.skin;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import java.util.HashMap;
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
        HashMap var1 = Maps.newHashMap();

        try {
            var1.putAll(SkinManager.m_5208288(this.f_3144091).getTextures(this.f_1936746, this.f_6632001));
        } catch (InsecureTextureException var3) {
        }

        if (var1.isEmpty() && this.f_1936746.getId().equals(Minecraft.getInstance().getSession().getProfile().getId())) {
            this.f_1936746.getProperties().clear();
            this.f_1936746.getProperties().putAll(Minecraft.getInstance().getProfileProperties());
            var1.putAll(SkinManager.m_5208288(this.f_3144091).getTextures(this.f_1936746, false));
        }

        Minecraft.getInstance().execute(new SkinManager__56792324__0060781(this, var1));
    }
}

