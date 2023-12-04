package net.minecraft.network.protocol.game;

import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandSuggestionsPacket implements Packet<ClientGamePacketListener> {
    private final int id;
    private final Suggestions suggestions;

    public ClientboundCommandSuggestionsPacket(int id, Suggestions suggestions) {
        this.id = id;
        this.suggestions = suggestions;
    }

    public ClientboundCommandSuggestionsPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        int i = buffer.readVarInt();
        int j = buffer.readVarInt();
        StringRange stringRange = StringRange.between(i, i + j);
        List<Suggestion> list = buffer.readList(friendlyByteBuf -> {
            String string = friendlyByteBuf.readUtf();
            Component component = friendlyByteBuf.readNullable(FriendlyByteBuf::readComponentTrusted);
            return new Suggestion(stringRange, string, component);
        });
        this.suggestions = new Suggestions(stringRange, list);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeVarInt(this.suggestions.getRange().getStart());
        buffer.writeVarInt(this.suggestions.getRange().getLength());
        buffer.writeCollection(
            this.suggestions.getList(),
            (friendlyByteBuf, suggestion) -> {
                friendlyByteBuf.writeUtf(suggestion.getText());
                friendlyByteBuf.writeNullable(
                    suggestion.getTooltip(), (friendlyByteBufx, message) -> friendlyByteBufx.writeComponent(ComponentUtils.fromMessage(message))
                );
            }
        );
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleCommandSuggestions(this);
    }

    public int getId() {
        return this.id;
    }

    public Suggestions getSuggestions() {
        return this.suggestions;
    }
}

