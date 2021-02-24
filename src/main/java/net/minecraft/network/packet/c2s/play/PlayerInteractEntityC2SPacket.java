package net.minecraft.network.packet.c2s.play;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2824$class_5906;
import net.minecraft.class_2824$class_5907;
import net.minecraft.class_2824$class_5908;
import net.minecraft.class_2824$class_5909;
import net.minecraft.class_2824$class_5910;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class PlayerInteractEntityC2SPacket implements Packet<ServerPlayPacketListener> {
    private final int entityId;
    private final class_2824$class_5906 type;
    private final boolean playerSneaking;
    private static final class_2824$class_5906 field_29170 = new class_2824$class_5906() {
        @Override
        public class_2824$class_5907 method_34211() {
            return class_2824$class_5907.field_29172;
        }

        @Override
        public void method_34213(class_2824$class_5908 lvt1) {
            lvt1.method_34218();
        }

        @Override
        public void method_34212(PacketByteBuf packetByteBuf) {
        }
    };

    @Environment(EnvType.CLIENT)
    private PlayerInteractEntityC2SPacket(int i, boolean bl, class_2824$class_5906 lvt3) {
        this.entityId = i;
        this.type = lvt3;
        this.playerSneaking = bl;
    }

    @Environment(EnvType.CLIENT)
    public static PlayerInteractEntityC2SPacket method_34206(Entity entity, boolean bl) {
        return new PlayerInteractEntityC2SPacket(entity.getId(), bl, field_29170);
    }

    @Environment(EnvType.CLIENT)
    public static PlayerInteractEntityC2SPacket method_34207(Entity entity, boolean bl, Hand hand) {
        return new PlayerInteractEntityC2SPacket(entity.getId(), bl, new class_2824$class_5909(hand));
    }

    @Environment(EnvType.CLIENT)
    public static PlayerInteractEntityC2SPacket method_34208(Entity entity, boolean bl, Hand hand, Vec3d vec3d) {
        return new PlayerInteractEntityC2SPacket(entity.getId(), bl, new class_2824$class_5910(hand, vec3d));
    }

    public PlayerInteractEntityC2SPacket(PacketByteBuf packetByteBuf) {
        this.entityId = packetByteBuf.readVarInt();
        class_2824$class_5907 enum_ = packetByteBuf.readEnumConstant(class_2824$class_5907.class);
        this.type = (class_2824$class_5906)class_2824$class_5907.method_34215(enum_).apply(packetByteBuf);
        this.playerSneaking = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeEnumConstant(this.type.method_34211());
        this.type.method_34212(buf);
        buf.writeBoolean(this.playerSneaking);
    }

    public void apply(ServerPlayPacketListener serverPlayPacketListener) {
        serverPlayPacketListener.onPlayerInteractEntity(this);
    }

    @Nullable
    public Entity getEntity(ServerWorld serverWorld) {
        return serverWorld.method_31424(this.entityId);
    }

    public boolean isPlayerSneaking() {
        return this.playerSneaking;
    }

    public void method_34209(class_2824$class_5908 lvt1) {
        this.type.method_34213(lvt1);
    }
}

