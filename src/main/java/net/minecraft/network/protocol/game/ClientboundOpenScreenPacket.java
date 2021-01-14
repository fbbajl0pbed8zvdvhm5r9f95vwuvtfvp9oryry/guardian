package net.minecraft.network.protocol.game;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.inventory.MenuType;

public class ClientboundOpenScreenPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private int type;
    private Component title;

    public ClientboundOpenScreenPacket() {
    }

    public ClientboundOpenScreenPacket(int containerId, MenuType<?> menuType, Component title) {
        this.containerId = containerId;
        this.type = Registry.MENU.getId(menuType);
        this.title = title;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readVarInt();
        this.type = friendlyByteBuf.readVarInt();
        this.title = friendlyByteBuf.readComponent();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.containerId);
        buffer.writeVarInt(this.type);
        buffer.writeComponent(this.title);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleOpenScreen(this);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public MenuType<?> getType() {
        return Registry.MENU.byId(this.type);
    }

    @Environment(EnvType.CLIENT)
    public Component getTitle() {
        return this.title;
    }
}

