package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CommandSuggestionsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private Collection<String> suggestions;

    public CommandSuggestionsS2CPacket() {
    }

    public CommandSuggestionsS2CPacket(int i, Collection<String> collection) {
        this.id = i;
        this.suggestions = collection;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        int i = packetByteBuf.readVarInt();
        this.suggestions = new ArrayList<>(i);

        for (int j = 0; j < i; j++) {
            this.suggestions.add(packetByteBuf.readString(32767));
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeVarInt(this.suggestions.size());

        for (String string : this.suggestions) {
            packetByteBuf.writeString(string);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCommandSuggestions(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public Collection<String> getSuggestions() {
        return this.suggestions;
    }
}

