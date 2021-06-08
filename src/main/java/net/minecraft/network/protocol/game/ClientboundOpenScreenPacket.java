package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.inventory.MenuType;

public class ClientboundOpenScreenPacket implements Packet<ClientGamePacketListener> {
    private final int containerId;
    private final int type;
    private final Component title;

    public ClientboundOpenScreenPacket(int containerId, MenuType<?> menuType, Component title) {
        this.containerId = containerId;
        this.type = Registry.MENU.getId(menuType);
        this.title = title;
    }

    public ClientboundOpenScreenPacket(FriendlyByteBuf buffer) {
        this.containerId = buffer.readVarInt();
        this.type = buffer.readVarInt();
        this.title = buffer.readComponent();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public int getContainerId() {
        return this.containerId;
    }

    @Nullable
    public MenuType<?> getType() {
        return Registry.MENU.byId(this.type);
    }

    public Component getTitle() {
        return this.title;
    }
}

