package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.InteractionHand;

public class ServerboundUseItemPacket implements Packet<ServerGamePacketListener> {
    private final InteractionHand hand;

    public ServerboundUseItemPacket(InteractionHand interactionHand) {
        this.hand = interactionHand;
    }

    public ServerboundUseItemPacket(FriendlyByteBuf friendlyByteBuf) {
        this.hand = (InteractionHand)friendlyByteBuf.readEnum(InteractionHand.class);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnum(this.hand);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleUseItem(this);
    }

    public InteractionHand getHand() {
        return this.hand;
    }
}

