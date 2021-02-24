package net.minecraft;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

class class_2629$class_5884 implements class_2629$class_5882 {
    private final Text field_29115;

    private class_2629$class_5884(Text text) {
        this.field_29115 = text;
    }

    private class_2629$class_5884(PacketByteBuf packetByteBuf) {
        this.field_29115 = packetByteBuf.readText();
    }

    @Override
    public class_2629$class_5883 method_34105() {
        return class_2629$class_5883.field_29110;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
        lvt2.method_34102(uUID, this.field_29115);
    }

    @Override
    public void method_34107(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeText(this.field_29115);
    }
}

