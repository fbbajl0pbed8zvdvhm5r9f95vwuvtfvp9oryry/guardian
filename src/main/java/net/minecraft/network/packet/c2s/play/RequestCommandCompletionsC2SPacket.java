package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.StringUtils;

public class RequestCommandCompletionsC2SPacket implements Packet {
    private String partialCommand;
    private BlockPos lookingAt;

    public RequestCommandCompletionsC2SPacket() {
    }

    public RequestCommandCompletionsC2SPacket(String var1) {
        this(var1, null);
    }

    public RequestCommandCompletionsC2SPacket(String var1, BlockPos var2) {
        this.partialCommand = var1;
        this.lookingAt = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.partialCommand = var1.readString(32767);
        boolean var2 = var1.readBoolean();
        if (var2) {
            this.lookingAt = var1.readBlockPos();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(StringUtils.substring(this.partialCommand, 0, 32767));
        boolean var2 = this.lookingAt != null;
        var1.writeBoolean(var2);
        if (var2) {
            var1.writeBlockPos(this.lookingAt);
        }
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onRequestCommandCompletions(this);
    }

    public String getPartialCommand() {
        return this.partialCommand;
    }

    public BlockPos getLookingAt() {
        return this.lookingAt;
    }
}

