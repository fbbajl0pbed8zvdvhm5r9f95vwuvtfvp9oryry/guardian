package net.minecraft;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_4765 implements class_1890 {
    class_4765(PlayerListEntry var1) {
        this.field_10607 = var1;
    }

    @Override
    public void method_7047(Type var1, Identifier var2, MinecraftProfileTexture var3) {
        switch (var1) {
            case SKIN:
                PlayerListEntry.method_9677(this.field_10607, var2);
                PlayerListEntry.method_9676(this.field_10607, var3.getMetadata("model"));
                if (PlayerListEntry.method_9675(this.field_10607) == null) {
                    PlayerListEntry.method_9676(this.field_10607, "default");
                }
                break;
            case CAPE:
                PlayerListEntry.method_9682(this.field_10607, var2);
        }
    }
}

