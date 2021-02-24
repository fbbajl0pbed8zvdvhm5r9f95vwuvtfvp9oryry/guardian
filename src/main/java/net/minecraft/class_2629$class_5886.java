package net.minecraft;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.BossBarS2CPacket;

class class_2629$class_5886 implements class_2629$class_5882 {
    private final boolean field_29117;
    private final boolean field_29118;
    private final boolean field_29119;

    private class_2629$class_5886(boolean bl, boolean bl2, boolean bl3) {
        this.field_29117 = bl;
        this.field_29118 = bl2;
        this.field_29119 = bl3;
    }

    private class_2629$class_5886(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readUnsignedByte();
        this.field_29117 = (i & 1) > 0;
        this.field_29118 = (i & 2) > 0;
        this.field_29119 = (i & 4) > 0;
    }

    @Override
    public class_2629$class_5883 method_34105() {
        return class_2629$class_5883.field_29112;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
        lvt2.method_34104(uUID, this.field_29117, this.field_29118, this.field_29119);
    }

    @Override
    public void method_34107(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeByte(BossBarS2CPacket.method_34092(this.field_29117, this.field_29118, this.field_29119));
    }
}

