package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Lists;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;

public class CommandSuggestionsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private Suggestions suggestions;

    public CommandSuggestionsS2CPacket() {
    }

    public CommandSuggestionsS2CPacket(int i, Suggestions suggestions) {
        this.id = i;
        this.suggestions = suggestions;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        int i = packetByteBuf.readVarInt();
        int j = packetByteBuf.readVarInt();
        StringRange stringRange = StringRange.between(i, i + j);
        int k = packetByteBuf.readVarInt();
        List<Suggestion> list = Lists.newArrayListWithCapacity(k);

        for (int l = 0; l < k; l++) {
            String string = packetByteBuf.readString(32767);
            Text text = packetByteBuf.readBoolean() ? packetByteBuf.readText() : null;
            list.add(new Suggestion(stringRange, string, text));
        }

        this.suggestions = new Suggestions(stringRange, list);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeVarInt(this.suggestions.getRange().getStart());
        packetByteBuf.writeVarInt(this.suggestions.getRange().getLength());
        packetByteBuf.writeVarInt(this.suggestions.getList().size());

        for (Suggestion suggestion : this.suggestions.getList()) {
            packetByteBuf.writeString(suggestion.getText());
            packetByteBuf.writeBoolean(suggestion.getTooltip() != null);
            if (suggestion.getTooltip() != null) {
                packetByteBuf.writeText(TextUtils.fromMessage(suggestion.getTooltip()));
            }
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
    public Suggestions getSuggestions() {
        return this.suggestions;
    }
}

