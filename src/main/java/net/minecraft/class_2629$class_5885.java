package net.minecraft;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;

class class_2629$class_5885 implements class_2629$class_5882 {
    private final float field_29116;

    private class_2629$class_5885(float f) {
        this.field_29116 = f;
    }

    private class_2629$class_5885(PacketByteBuf packetByteBuf) {
        this.field_29116 = packetByteBuf.readFloat();
    }

    @Override
    public class_2629$class_5883 method_34105() {
        return class_2629$class_5883.field_29109;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
        lvt2.method_34100(uUID, this.field_29116);
    }

    @Override
    public void method_34107(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeFloat(this.field_29116);
    }
}

