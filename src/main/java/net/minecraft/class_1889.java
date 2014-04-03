package net.minecraft;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1889 implements Runnable {
    class_1889(class_1888 var1, Map var2) {
        this.field_8131 = var1;
        this.field_8130 = var2;
    }

    @Override
    public void run() {
        if (this.field_8130.containsKey(Type.SKIN)) {
            this.field_8131.field_8129.method_7045((MinecraftProfileTexture)this.field_8130.get(Type.SKIN), Type.SKIN, this.field_8131.field_8128);
        }

        if (this.field_8130.containsKey(Type.CAPE)) {
            this.field_8131.field_8129.method_7045((MinecraftProfileTexture)this.field_8130.get(Type.CAPE), Type.CAPE, this.field_8131.field_8128);
        }
    }
}

