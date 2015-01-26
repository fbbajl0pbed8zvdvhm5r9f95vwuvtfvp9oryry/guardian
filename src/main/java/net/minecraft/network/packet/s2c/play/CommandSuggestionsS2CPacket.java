package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CommandSuggestionsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String[] suggestions;

    public CommandSuggestionsS2CPacket() {
    }

    public CommandSuggestionsS2CPacket(String[] strings) {
        this.suggestions = strings;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.suggestions = new String[packetByteBuf.readVarInt()];

        for (int i = 0; i < this.suggestions.length; i++) {
            this.suggestions[i] = packetByteBuf.readString(32767);
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.suggestions.length);

        for (String string : this.suggestions) {
            packetByteBuf.writeString(string);
        }
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCommandSuggestions(this);
    }

    @Environment(EnvType.CLIENT)
    public String[] getSuggestions() {
        return this.suggestions;
    }
}

