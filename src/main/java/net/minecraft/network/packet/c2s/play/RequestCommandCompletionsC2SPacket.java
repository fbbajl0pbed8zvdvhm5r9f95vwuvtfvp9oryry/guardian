package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import org.apache.commons.lang3.StringUtils;

public class RequestCommandCompletionsC2SPacket extends Packet {
    private String partialCommand;

    public RequestCommandCompletionsC2SPacket() {
    }

    public RequestCommandCompletionsC2SPacket(String var1) {
        this.partialCommand = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.partialCommand = var1.readString(32767);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(StringUtils.substring(this.partialCommand, 0, 32767));
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onRequestCommandCompletions(this);
    }

    public String getPartialCommand() {
        return this.partialCommand;
    }

    @Override
    public String dataToString() {
        return String.format("message='%s'", this.partialCommand);
    }
}

