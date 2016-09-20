package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int targetId;
    private PlayerInteractEntityC2SPacket.Action action;
    private Vec3d offset;
    private InteractionHand hand;

    public PlayerInteractEntityC2SPacket() {
    }

    public PlayerInteractEntityC2SPacket(Entity entity) {
        this.targetId = entity.getNetworkId();
        this.action = PlayerInteractEntityC2SPacket.Action.ATTACK;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity entity, InteractionHand interactionHand) {
        this.targetId = entity.getNetworkId();
        this.action = PlayerInteractEntityC2SPacket.Action.INTERACT;
        this.hand = interactionHand;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity entity, InteractionHand interactionHand, Vec3d vec3d) {
        this.targetId = entity.getNetworkId();
        this.action = PlayerInteractEntityC2SPacket.Action.INTERACT_AT;
        this.hand = interactionHand;
        this.offset = vec3d;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.targetId = packetByteBuf.readVarInt();
        this.action = packetByteBuf.readEnum(PlayerInteractEntityC2SPacket.Action.class);
        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            this.offset = new Vec3d(packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat());
        }

        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT || this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            this.hand = packetByteBuf.readEnum(InteractionHand.class);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.targetId);
        packetByteBuf.writeEnum(this.action);
        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            packetByteBuf.writeFloat((float)this.offset.x);
            packetByteBuf.writeFloat((float)this.offset.y);
            packetByteBuf.writeFloat((float)this.offset.z);
        }

        if (this.action == PlayerInteractEntityC2SPacket.Action.INTERACT || this.action == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
            packetByteBuf.writeEnum(this.hand);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleInteractEntity(this);
    }

    @Nullable
    public Entity getInteractTarget(World world) {
        return world.getEntity(this.targetId);
    }

    public PlayerInteractEntityC2SPacket.Action getAction() {
        return this.action;
    }

    public InteractionHand getHand() {
        return this.hand;
    }

    public Vec3d getOffset() {
        return this.offset;
    }

    public enum Action {
        INTERACT,
        ATTACK,
        INTERACT_AT;
    }
}

