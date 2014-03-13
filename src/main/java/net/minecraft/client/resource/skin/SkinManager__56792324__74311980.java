package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__56792324__74311980 implements Runnable {
    SkinManager__56792324__74311980(SkinManager__56792324 var1, Map var2) {
        this.f_78074433 = var1;
        this.f_53125569 = var2;
    }

    @Override
    public void run() {
        if (this.f_53125569.containsKey(Type.SKIN)) {
            this.f_78074433.f_72147832.register((MinecraftProfileTexture)this.f_53125569.get(Type.SKIN), Type.SKIN, this.f_78074433.f_66234286);
        }

        if (this.f_53125569.containsKey(Type.CAPE)) {
            this.f_78074433.f_72147832.register((MinecraftProfileTexture)this.f_53125569.get(Type.CAPE), Type.CAPE, this.f_78074433.f_66234286);
        }
    }
}

