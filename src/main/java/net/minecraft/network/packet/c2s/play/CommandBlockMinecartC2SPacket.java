package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.World;

public class CommandBlockMinecartC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int id;
    private String input;
    private boolean trackOutput;

    public CommandBlockMinecartC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CommandBlockMinecartC2SPacket(int i, String string, boolean bl) {
        this.id = i;
        this.input = string;
        this.trackOutput = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.input = packetByteBuf.readString(32767);
        this.trackOutput = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeString(this.input);
        packetByteBuf.writeBoolean(this.trackOutput);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCommandBlockMinecart(this);
    }

    @Nullable
    public CommandExecutor getExecutor(World world) {
        Entity entity = world.getEntity(this.id);
        return entity instanceof CommandBlockMinecartEntity ? ((CommandBlockMinecartEntity)entity).getCommandExecutor() : null;
    }

    public String getInput() {
        return this.input;
    }

    public boolean getTrackOutput() {
        return this.trackOutput;
    }
}

