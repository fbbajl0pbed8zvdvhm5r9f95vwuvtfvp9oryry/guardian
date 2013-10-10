package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import org.apache.commons.lang3.StringUtils;

public class CommandSuggestionsS2CPacket extends Packet {
    private String suggestions;

    public CommandSuggestionsS2CPacket() {
    }

    public CommandSuggestionsS2CPacket(String var1) {
        this.suggestions = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.suggestions = var1.readString(32767);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(StringUtils.substring(this.suggestions, 0, 32767));
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleCommandSuggestions(this);
    }

    @Environment(EnvType.CLIENT)
    public String getSuggestions() {
        return this.suggestions;
    }

    @Override
    public String asString() {
        return String.format("message='%s'", this.suggestions);
    }
}

