package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import org.apache.commons.lang3.ArrayUtils;

public class CommandSuggestionsS2CPacket extends Packet {
    private String[] suggestions;

    public CommandSuggestionsS2CPacket() {
    }

    public CommandSuggestionsS2CPacket(String[] var1) {
        this.suggestions = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.suggestions = new String[var1.readVarInt()];

        for (int var2 = 0; var2 < this.suggestions.length; var2++) {
            this.suggestions[var2] = var1.readString(32767);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.suggestions.length);

        for (String var5 : this.suggestions) {
            var1.method_7423(var5);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onCommandSuggestions(this);
    }

    @Environment(EnvType.CLIENT)
    public String[] getSuggestions() {
        return this.suggestions;
    }

    @Override
    public String dataToString() {
        return String.format("candidates='%s'", ArrayUtils.toString(this.suggestions));
    }
}

