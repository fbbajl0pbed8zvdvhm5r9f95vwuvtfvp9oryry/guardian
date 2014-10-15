package net.minecraft.client.resource.skin;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class SkinManager__56792324 implements Runnable {
    SkinManager__56792324(SkinManager var1, GameProfile var2, boolean var3, SkinManager__SkinTextureCallback var4) {
        this.f_72147832 = var1;
        this.f_00985821 = var2;
        this.f_43170858 = var3;
        this.f_66234286 = var4;
    }

    @Override
    public void run() {
        HashMap var1 = Maps.newHashMap();

        try {
            var1.putAll(SkinManager.m_45186814(this.f_72147832).getTextures(this.f_00985821, this.f_43170858));
        } catch (InsecureTextureException var3) {
        }

        if (var1.isEmpty() && this.f_00985821.getId().equals(Minecraft.getInstance().getSession().getProfile().getId())) {
            this.f_00985821.getProperties().clear();
            this.f_00985821.getProperties().putAll(Minecraft.getInstance().getProfileProperties());
            var1.putAll(SkinManager.m_45186814(this.f_72147832).getTextures(this.f_00985821, false));
        }

        Minecraft.getInstance().executeTask(new SkinManager__56792324__74311980(this, var1));
    }
}

