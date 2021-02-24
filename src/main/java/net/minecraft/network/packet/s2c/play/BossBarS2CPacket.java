package net.minecraft.network.packet.s2c.play;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2629$class_5880;
import net.minecraft.class_2629$class_5881;
import net.minecraft.class_2629$class_5882;
import net.minecraft.class_2629$class_5883;
import net.minecraft.class_2629$class_5884;
import net.minecraft.class_2629$class_5885;
import net.minecraft.class_2629$class_5886;
import net.minecraft.class_2629$class_5887;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ClientPlayPacketListener;

public class BossBarS2CPacket implements Packet<ClientPlayPacketListener> {
    private final UUID uuid;
    private final class_2629$class_5882 type;
    private static final class_2629$class_5882 field_29099 = new class_2629$class_5882() {
        @Override
        public class_2629$class_5883 method_34105() {
            return class_2629$class_5883.field_29108;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
            lvt2.method_34099(uUID);
        }

        @Override
        public void method_34107(PacketByteBuf packetByteBuf) {
        }
    };

    private BossBarS2CPacket(UUID uUID, class_2629$class_5882 lvt2) {
        this.uuid = uUID;
        this.type = lvt2;
    }

    public BossBarS2CPacket(PacketByteBuf packetByteBuf) {
        this.uuid = packetByteBuf.readUuid();
        class_2629$class_5883 enum_ = packetByteBuf.readEnumConstant(class_2629$class_5883.class);
        this.type = (class_2629$class_5882)class_2629$class_5883.method_34109(enum_).apply(packetByteBuf);
    }

    public static BossBarS2CPacket method_34089(BossBar bossBar) {
        return new BossBarS2CPacket(bossBar.getUuid(), new class_2629$class_5880(bossBar));
    }

    public static BossBarS2CPacket method_34090(UUID uUID) {
        return new BossBarS2CPacket(uUID, field_29099);
    }

    public static BossBarS2CPacket method_34094(BossBar bossBar) {
        return new BossBarS2CPacket(bossBar.getUuid(), new class_2629$class_5885(bossBar.getPercent()));
    }

    public static BossBarS2CPacket method_34096(BossBar bossBar) {
        return new BossBarS2CPacket(bossBar.getUuid(), new class_2629$class_5884(bossBar.getName()));
    }

    public static BossBarS2CPacket method_34097(BossBar bossBar) {
        return new BossBarS2CPacket(bossBar.getUuid(), new class_2629$class_5887(bossBar.getColor(), bossBar.getOverlay()));
    }

    public static BossBarS2CPacket method_34098(BossBar bossBar) {
        return new BossBarS2CPacket(
            bossBar.getUuid(), new class_2629$class_5886(bossBar.shouldDarkenSky(), bossBar.hasDragonMusic(), bossBar.shouldThickenFog())
        );
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeUuid(this.uuid);
        buf.writeEnumConstant(this.type.method_34105());
        this.type.method_34107(buf);
    }

    private static int method_34095(boolean bl, boolean bl2, boolean bl3) {
        int i = 0;
        if (bl) {
            i |= 1;
        }

        if (bl2) {
            i |= 2;
        }

        if (bl3) {
            i |= 4;
        }

        return i;
    }

    public void apply(ClientPlayPacketListener clientPlayPacketListener) {
        clientPlayPacketListener.onBossBar(this);
    }

    @Environment(EnvType.CLIENT)
    public void method_34091(class_2629$class_5881 lvt1) {
        this.type.method_34106(this.uuid, lvt1);
    }
}

