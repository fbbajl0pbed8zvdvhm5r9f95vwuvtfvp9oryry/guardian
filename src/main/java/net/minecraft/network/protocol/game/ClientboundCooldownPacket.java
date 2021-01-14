package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.Item;

public class ClientboundCooldownPacket implements Packet<ClientGamePacketListener> {
    private Item item;
    private int duration;

    public ClientboundCooldownPacket() {
    }

    public ClientboundCooldownPacket(Item item, int duration) {
        this.item = item;
        this.duration = duration;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.item = Item.byId(friendlyByteBuf.readVarInt());
        this.duration = friendlyByteBuf.readVarInt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(Item.getId(this.item));
        buffer.writeVarInt(this.duration);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleItemCooldown(this);
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public int getDuration() {
        return this.duration;
    }
}

