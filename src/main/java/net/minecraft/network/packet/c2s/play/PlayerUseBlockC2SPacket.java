package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;

public class PlayerUseBlockC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockHitResult f_65176246;
    private InteractionHand hand;

    public PlayerUseBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerUseBlockC2SPacket(InteractionHand interactionHand, BlockHitResult blockHitResult) {
        this.hand = interactionHand;
        this.f_65176246 = blockHitResult;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.hand = packetByteBuf.readEnum(InteractionHand.class);
        this.f_65176246 = packetByteBuf.readBlockHitResult();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.hand);
        packetByteBuf.writeBlockHitResult(this.f_65176246);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerUseBlock(this);
    }

    public InteractionHand getHand() {
        return this.hand;
    }

    public BlockHitResult getFaceY() {
        return this.f_65176246;
    }
}

