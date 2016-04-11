package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class AddPlayerS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private double x;
    private double y;
    private double z;
    private byte yaw;
    private byte pitch;
    private SyncedData syncedData;
    private List<SyncedData.Entry<?>> dataEntries;

    public AddPlayerS2CPacket() {
    }

    public AddPlayerS2CPacket(PlayerEntity playerEntity) {
        this.id = playerEntity.getNetworkId();
        this.uuid = playerEntity.getGameProfile().getId();
        this.x = playerEntity.x;
        this.y = playerEntity.y;
        this.z = playerEntity.z;
        this.yaw = (byte)(playerEntity.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(playerEntity.pitch * 256.0F / 360.0F);
        this.syncedData = playerEntity.getSyncedData();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.x = packetByteBuf.readDouble();
        this.y = packetByteBuf.readDouble();
        this.z = packetByteBuf.readDouble();
        this.yaw = packetByteBuf.readByte();
        this.pitch = packetByteBuf.readByte();
        this.dataEntries = SyncedData.read(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeDouble(this.x);
        packetByteBuf.writeDouble(this.y);
        packetByteBuf.writeDouble(this.z);
        packetByteBuf.writeByte(this.yaw);
        packetByteBuf.writeByte(this.pitch);
        this.syncedData.write(packetByteBuf);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddPlayer(this);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public List<SyncedData.Entry<?>> getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public UUID getUuid() {
        return this.uuid;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public byte getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public byte getPitch() {
        return this.pitch;
    }
}

