package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class SeenAdvancementsC2SPacket implements Packet<ServerPlayPacketHandler> {
    private SeenAdvancementsC2SPacket.Action action;
    private Identifier tab;

    public SeenAdvancementsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SeenAdvancementsC2SPacket(SeenAdvancementsC2SPacket.Action action, @Nullable Identifier identifier) {
        this.action = action;
        this.tab = identifier;
    }

    @Environment(EnvType.CLIENT)
    public static SeenAdvancementsC2SPacket openedTab(Advancement advancement) {
        return new SeenAdvancementsC2SPacket(SeenAdvancementsC2SPacket.Action.OPENED_TAB, advancement.getId());
    }

    @Environment(EnvType.CLIENT)
    public static SeenAdvancementsC2SPacket closedScreen() {
        return new SeenAdvancementsC2SPacket(SeenAdvancementsC2SPacket.Action.CLOSED_SCREEN, null);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.action = packetByteBuf.readEnum(SeenAdvancementsC2SPacket.Action.class);
        if (this.action == SeenAdvancementsC2SPacket.Action.OPENED_TAB) {
            this.tab = packetByteBuf.readIdentifier();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.action);
        if (this.action == SeenAdvancementsC2SPacket.Action.OPENED_TAB) {
            packetByteBuf.writeIdentifier(this.tab);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleSeenAdvancements(this);
    }

    public SeenAdvancementsC2SPacket.Action getAction() {
        return this.action;
    }

    public Identifier getTab() {
        return this.tab;
    }

    public enum Action {
        OPENED_TAB,
        CLOSED_SCREEN;
    }
}

