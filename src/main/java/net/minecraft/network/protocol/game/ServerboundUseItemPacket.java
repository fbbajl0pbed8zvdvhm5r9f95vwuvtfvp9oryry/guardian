package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.InteractionHand;

public class ServerboundUseItemPacket implements Packet<ServerGamePacketListener> {
    private InteractionHand hand;

    public ServerboundUseItemPacket() {
    }

    public ServerboundUseItemPacket(InteractionHand interactionHand) {
        this.hand = interactionHand;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.hand = (InteractionHand)friendlyByteBuf.readEnum(InteractionHand.class);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeEnum(this.hand);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleUseItem(this);
    }

    public InteractionHand getHand() {
        return this.hand;
    }
}

