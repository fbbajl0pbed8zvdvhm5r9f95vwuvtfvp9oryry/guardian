package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.PositionSourceType;

public class VibrationPath {
    public static final Codec<VibrationPath> CODEC = RecordCodecBuilder.create(
        codec -> codec.group(
                BlockPos.CODEC.fieldOf("origin").forGetter(path -> path.origin),
                PositionSource.CODEC.fieldOf("destination").forGetter(path -> path.destination),
                Codec.INT.fieldOf("arrival_in_ticks").forGetter(path -> path.arrivalInTicks)
            )
            .apply(codec, VibrationPath::new)
    );
    private final BlockPos origin;
    private final PositionSource destination;
    private final int arrivalInTicks;

    public VibrationPath(BlockPos origin, PositionSource destination, int arrivalInTicks) {
        this.origin = origin;
        this.destination = destination;
        this.arrivalInTicks = arrivalInTicks;
    }

    public int getArrivalInTicks() {
        return this.arrivalInTicks;
    }

    public BlockPos getOrigin() {
        return this.origin;
    }

    public PositionSource getDestination() {
        return this.destination;
    }

    public static VibrationPath read(FriendlyByteBuf buffer) {
        BlockPos blockPos = buffer.readBlockPos();
        PositionSource positionSource = PositionSourceType.fromNetwork(buffer);
        int i = buffer.readVarInt();
        return new VibrationPath(blockPos, positionSource, i);
    }

    public static void write(FriendlyByteBuf buffer, VibrationPath path) {
        buffer.writeBlockPos(path.origin);
        PositionSourceType.toNetwork(path.destination, buffer);
        buffer.writeVarInt(path.arrivalInTicks);
    }
}

