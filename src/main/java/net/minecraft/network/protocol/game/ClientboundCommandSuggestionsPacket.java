package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandSuggestionsPacket implements Packet<ClientGamePacketListener> {
    private int id;
    private Suggestions suggestions;

    public ClientboundCommandSuggestionsPacket() {
    }

    public ClientboundCommandSuggestionsPacket(int id, Suggestions suggestions) {
        this.id = id;
        this.suggestions = suggestions;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.id = friendlyByteBuf.readVarInt();
        int i = friendlyByteBuf.readVarInt();
        int j = friendlyByteBuf.readVarInt();
        StringRange stringRange = StringRange.between(i, i + j);
        int k = friendlyByteBuf.readVarInt();
        List<Suggestion> list = Lists.newArrayListWithCapacity(k);

        for (int l = 0; l < k; l++) {
            String string = friendlyByteBuf.readUtf(32767);
            Component component = friendlyByteBuf.readBoolean() ? friendlyByteBuf.readComponent() : null;
            list.add(new Suggestion(stringRange, string, component));
        }

        this.suggestions = new Suggestions(stringRange, list);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.id);
        buffer.writeVarInt(this.suggestions.getRange().getStart());
        buffer.writeVarInt(this.suggestions.getRange().getLength());
        buffer.writeVarInt(this.suggestions.getList().size());

        for (Suggestion suggestion : this.suggestions.getList()) {
            buffer.writeUtf(suggestion.getText());
            buffer.writeBoolean(suggestion.getTooltip() != null);
            if (suggestion.getTooltip() != null) {
                buffer.writeComponent(ComponentUtils.fromMessage(suggestion.getTooltip()));
            }
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleCommandSuggestions(this);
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

