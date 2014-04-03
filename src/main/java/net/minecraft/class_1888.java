package net.minecraft;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.PlayerSkinProvider;

@Environment(EnvType.CLIENT)
class class_1888 implements Runnable {
    class_1888(PlayerSkinProvider var1, GameProfile var2, boolean var3, class_1890 var4) {
        this.field_8129 = var1;
        this.field_8126 = var2;
        this.field_8127 = var3;
        this.field_8128 = var4;
    }

    @Override
    public void run() {
        Map var1 = PlayerSkinProvider.method_7041(this.field_8129).getTextures(this.field_8126, this.field_8127);
        if (var1.isEmpty()) {
            GameProfile var2 = PlayerSkinProvider.method_7041(this.field_8129).fillProfileProperties(this.field_8126);
            var1.putAll(PlayerSkinProvider.method_7041(this.field_8129).getTextures(var2, false));
        }

        MinecraftClient.getInstance().method_6635(new class_1889(this, var1));
    }
}

