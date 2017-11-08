package net.minecraft.network.packet.s2c.play;

import com.mojang.brigadier.tree.RootCommandNode;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CommandsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private RootCommandNode<SuggestionProvider> root;

    public CommandsS2CPacket() {
    }

    public CommandsS2CPacket(RootCommandNode<SuggestionProvider> rootCommandNode) {
        this.root = rootCommandNode;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.root = new RootCommandNode<>();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCommands(this);
    }

    @Environment(EnvType.CLIENT)
    public RootCommandNode<SuggestionProvider> getRoot() {
        return this.root;
    }
}

