package net.minecraft.client;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.c2s.play.QueryBlockEntityNbtC2SPacket;
import net.minecraft.network.packet.c2s.play.QueryEntityNbtC2SPacket;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class DebugQueryHandler {
    private final ClientPlayNetworkHandler networkHandler;
    private int transactionId = -1;
    @Nullable
    private Consumer<NbtCompound> callback;

    public DebugQueryHandler(ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.networkHandler = clientPlayNetworkHandler;
    }

    public boolean handleResponse(int i, @Nullable NbtCompound nbtCompound) {
        if (this.transactionId == i && this.callback != null) {
            this.callback.accept(nbtCompound);
            this.callback = null;
            return true;
        } else {
            return false;
        }
    }

    private int startTransaction(Consumer<NbtCompound> consumer) {
        this.callback = consumer;
        return ++this.transactionId;
    }

    public void queryEntityNbt(int i, Consumer<NbtCompound> consumer) {
        int j = this.startTransaction(consumer);
        this.networkHandler.sendPacket(new QueryEntityNbtC2SPacket(j, i));
    }

    public void queryBlockEntityNbt(BlockPos blockPos, Consumer<NbtCompound> consumer) {
        int i = this.startTransaction(consumer);
        this.networkHandler.sendPacket(new QueryBlockEntityNbtC2SPacket(i, blockPos));
    }
}

