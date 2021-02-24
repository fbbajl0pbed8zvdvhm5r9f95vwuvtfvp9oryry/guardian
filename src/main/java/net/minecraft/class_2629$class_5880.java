package net.minecraft;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.BossBarS2CPacket;
import net.minecraft.text.Text;

class class_2629$class_5880 implements class_2629$class_5882 {
    private final Text field_29100;
    private final float field_29101;
    private final BossBar.Color field_29102;
    private final BossBar.Style field_29103;
    private final boolean field_29104;
    private final boolean field_29105;
    private final boolean field_29106;

    private class_2629$class_5880(BossBar bossBar) {
        this.field_29100 = bossBar.getName();
        this.field_29101 = bossBar.getPercent();
        this.field_29102 = bossBar.getColor();
        this.field_29103 = bossBar.getOverlay();
        this.field_29104 = bossBar.shouldDarkenSky();
        this.field_29105 = bossBar.hasDragonMusic();
        this.field_29106 = bossBar.shouldThickenFog();
    }

    private class_2629$class_5880(PacketByteBuf packetByteBuf) {
        this.field_29100 = packetByteBuf.readText();
        this.field_29101 = packetByteBuf.readFloat();
        this.field_29102 = packetByteBuf.readEnumConstant(BossBar.Color.class);
        this.field_29103 = packetByteBuf.readEnumConstant(BossBar.Style.class);
        int i = packetByteBuf.readUnsignedByte();
        this.field_29104 = (i & 1) > 0;
        this.field_29105 = (i & 2) > 0;
        this.field_29106 = (i & 4) > 0;
    }

    @Override
    public class_2629$class_5883 method_34105() {
        return class_2629$class_5883.field_29107;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
        lvt2.method_34103(uUID, this.field_29100, this.field_29101, this.field_29102, this.field_29103, this.field_29104, this.field_29105, this.field_29106);
    }

    @Override
    public void method_34107(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeText(this.field_29100);
        packetByteBuf.writeFloat(this.field_29101);
        packetByteBuf.writeEnumConstant(this.field_29102);
        packetByteBuf.writeEnumConstant(this.field_29103);
        packetByteBuf.writeByte(BossBarS2CPacket.method_34092(this.field_29104, this.field_29105, this.field_29106));
    }
}

