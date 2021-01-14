package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ServerboundInteractPacket implements Packet<ServerGamePacketListener> {
    private int entityId;
    private ServerboundInteractPacket.Action action;
    private Vec3 location;
    private InteractionHand hand;
    private boolean usingSecondaryAction;

    public ServerboundInteractPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundInteractPacket(Entity entity, boolean bl) {
        this.entityId = entity.getId();
        this.action = ServerboundInteractPacket.Action.ATTACK;
        this.usingSecondaryAction = bl;
    }

    @Environment(EnvType.CLIENT)
    public ServerboundInteractPacket(Entity entity, InteractionHand interactionHand, boolean bl) {
        this.entityId = entity.getId();
        this.action = ServerboundInteractPacket.Action.INTERACT;
        this.hand = interactionHand;
        this.usingSecondaryAction = bl;
    }

    @Environment(EnvType.CLIENT)
    public ServerboundInteractPacket(Entity entity, InteractionHand interactionHand, Vec3 vec3, boolean bl) {
        this.entityId = entity.getId();
        this.action = ServerboundInteractPacket.Action.INTERACT_AT;
        this.hand = interactionHand;
        this.location = vec3;
        this.usingSecondaryAction = bl;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.entityId = friendlyByteBuf.readVarInt();
        this.action = friendlyByteBuf.readEnum(ServerboundInteractPacket.Action.class);
        if (this.action == ServerboundInteractPacket.Action.INTERACT_AT) {
            this.location = new Vec3(friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat(), friendlyByteBuf.readFloat());
        }

        if (this.action == ServerboundInteractPacket.Action.INTERACT || this.action == ServerboundInteractPacket.Action.INTERACT_AT) {
            this.hand = friendlyByteBuf.readEnum(InteractionHand.class);
        }

        this.usingSecondaryAction = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.entityId);
        buffer.writeEnum(this.action);
        if (this.action == ServerboundInteractPacket.Action.INTERACT_AT) {
            buffer.writeFloat((float)this.location.x);
            buffer.writeFloat((float)this.location.y);
            buffer.writeFloat((float)this.location.z);
        }

        if (this.action == ServerboundInteractPacket.Action.INTERACT || this.action == ServerboundInteractPacket.Action.INTERACT_AT) {
            buffer.writeEnum(this.hand);
        }

        buffer.writeBoolean(this.usingSecondaryAction);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleInteract(this);
    }

    @Nullable
    public Entity getTarget(Level level) {
        return level.getEntity(this.entityId);
    }

    public ServerboundInteractPacket.Action getAction() {
        return this.action;
    }

    @Nullable
    public InteractionHand getHand() {
        return this.hand;
    }

    public Vec3 getLocation() {
        return this.location;
    }

    public boolean isUsingSecondaryAction() {
        return this.usingSecondaryAction;
    }

    public enum Action {
        INTERACT,
        ATTACK,
        INTERACT_AT;
    }
}

