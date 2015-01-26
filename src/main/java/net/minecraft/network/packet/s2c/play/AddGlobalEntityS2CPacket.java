package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddGlobalEntityS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int x;
    private int y;
    private int z;
    private int type;

    public AddGlobalEntityS2CPacket() {
    }

    public AddGlobalEntityS2CPacket(Entity entity) {
        this.id = entity.getNetworkId();
        this.x = MathHelper.floor(entity.x * 32.0);
        this.y = MathHelper.floor(entity.y * 32.0);
        this.z = MathHelper.floor(entity.z * 32.0);
        if (entity instanceof LightningBoltEntity) {
            this.type = 1;
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.type = packetByteBuf.readByte();
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(this.type);
        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddGlobalEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }
}

