package net.minecraft.world.tick;

import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.tick.ScheduledTick;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;

public class ProtoTickList<T> implements TickList<T> {
    protected final Predicate<T> filter;
    protected final Function<T, Identifier> typeToKey;
    protected final Function<Identifier, T> keyToType;
    private final ChunkPos pos;
    private final ShortList[] scheduledTicks = new ShortList[16];

    public ProtoTickList(Predicate<T> predicate, Function<T, Identifier> function, Function<Identifier, T> function2, ChunkPos chunkPos) {
        this(predicate, function, function2, chunkPos, new NbtList());
    }

    public ProtoTickList(Predicate<T> predicate, Function<T, Identifier> function, Function<Identifier, T> function2, ChunkPos chunkPos, NbtList nbtList) {
        this.filter = predicate;
        this.typeToKey = function;
        this.keyToType = function2;
        this.pos = chunkPos;

        for (int i = 0; i < nbtList.size(); i++) {
            NbtList nbtList2 = nbtList.getList(i);

            for (int j = 0; j < nbtList2.size(); j++) {
                ChunkAccess.getOrAddShortList(this.scheduledTicks, i).add(nbtList2.getShort(j));
            }
        }
    }

    public NbtList toNbt() {
        return AnvilChunkStorage.writeShortListToNbt(this.scheduledTicks);
    }

    public void copyInto(TickList<T> tickList, Function<BlockPos, T> function) {
        for (int i = 0; i < this.scheduledTicks.length; i++) {
            if (this.scheduledTicks[i] != null) {
                for (Short short_ : this.scheduledTicks[i]) {
                    BlockPos blockPos = ProtoChunk.unpackBlockPos(short_, i, this.pos);
                    tickList.scheduleTick(blockPos, function.apply(blockPos), 0);
                }

                this.scheduledTicks[i].clear();
            }
        }
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void scheduleTick(BlockPos blockPos, T object, int i, TickPriority tickPriority) {
        ChunkAccess.getOrAddShortList(this.scheduledTicks, blockPos.getY() >> 4).add(ProtoChunk.packBlockPos(blockPos));
    }

    @Override
    public boolean willTickThisTick(BlockPos blockPos, T object) {
        return false;
    }

    @Override
    public void m_27960277(Stream<ScheduledTick<T>> stream) {
        stream.forEach(scheduledTick -> this.scheduleTick(scheduledTick.pos, scheduledTick.getType(), 0, scheduledTick.priority));
    }
}

