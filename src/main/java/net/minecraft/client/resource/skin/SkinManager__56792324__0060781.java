package net.minecraft.client.resource.skin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class SkinManager__56792324__0060781 implements Runnable {
    SkinManager__56792324__0060781(SkinManager__8974155 var1, Map var2) {
        this.f_3553952 = var1;
        this.f_6780218 = var2;
    }

    @Override
    public void run() {
        if (this.f_6780218.containsKey(Type.SKIN)) {
            this.f_3553952.f_3144091.register((MinecraftProfileTexture)this.f_6780218.get(Type.SKIN), Type.SKIN, this.f_3553952.f_2330547);
        }

        if (this.f_6780218.containsKey(Type.CAPE)) {
            this.f_3553952.f_3144091.register((MinecraftProfileTexture)this.f_6780218.get(Type.CAPE), Type.CAPE, this.f_3553952.f_2330547);
        }
    }
}

