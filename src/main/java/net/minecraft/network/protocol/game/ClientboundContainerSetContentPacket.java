package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.ItemStack;

public class ClientboundContainerSetContentPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private List<ItemStack> items;

    public ClientboundContainerSetContentPacket() {
    }

    public ClientboundContainerSetContentPacket(int i, NonNullList<ItemStack> nonNullList) {
        this.containerId = i;
        this.items = NonNullList.withSize(nonNullList.size(), ItemStack.EMPTY);

        for(int j = 0; j < this.items.size(); ++j) {
            this.items.set(j, ((ItemStack)nonNullList.get(j)).copy());
        }

    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readUnsignedByte();
        int i = friendlyByteBuf.readShort();
        this.items = NonNullList.withSize(i, ItemStack.EMPTY);

        for(int j = 0; j < i; ++j) {
            this.items.set(j, friendlyByteBuf.readItem());
        }

    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeByte(this.containerId);
        friendlyByteBuf.writeShort(this.items.size());
        Iterator var2 = this.items.iterator();

        while(var2.hasNext()) {
            ItemStack itemStack = (ItemStack)var2.next();
            friendlyByteBuf.writeItem(itemStack);
        }

    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleContainerContent(this);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Environment(EnvType.CLIENT)
    public List<ItemStack> getItems() {
        return this.items;
    }
}

