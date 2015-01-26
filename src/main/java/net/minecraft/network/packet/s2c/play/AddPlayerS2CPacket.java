package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddPlayerS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private int x;
    private int y;
    private int z;
    private byte yaw;
    private byte pitch;
    private int itemInHand;
    private SyncedData syncedData;
    private List<SyncedData.Entry> dataEntries;

    public AddPlayerS2CPacket() {
    }

    public AddPlayerS2CPacket(PlayerEntity playerEntity) {
        this.id = playerEntity.getNetworkId();
        this.uuid = playerEntity.getGameProfile().getId();
        this.x = MathHelper.floor(playerEntity.x * 32.0);
        this.y = MathHelper.floor(playerEntity.y * 32.0);
        this.z = MathHelper.floor(playerEntity.z * 32.0);
        this.yaw = (byte)(playerEntity.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(playerEntity.pitch * 256.0F / 360.0F);
        ItemStack itemStack = playerEntity.inventory.getSelectedItem();
        this.itemInHand = itemStack == null ? 0 : Item.getId(itemStack.getItem());
        this.syncedData = playerEntity.getSyncedData();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
        this.yaw = packetByteBuf.readByte();
        this.pitch = packetByteBuf.readByte();
        this.itemInHand = packetByteBuf.readShort();
        this.dataEntries = SyncedData.read(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
        packetByteBuf.writeByte(this.yaw);
        packetByteBuf.writeByte(this.pitch);
        packetByteBuf.writeShort(this.itemInHand);
        this.syncedData.write(packetByteBuf);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddPlayer(this);
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData.Entry> getDataEntries() {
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
    public byte getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public byte getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public int getMainHandItem() {
        return this.itemInHand;
    }
}

