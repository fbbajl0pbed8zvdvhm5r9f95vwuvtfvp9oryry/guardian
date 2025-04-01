package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public record LodestoneTracker(Optional<GlobalPos> target, boolean tracked, boolean exits) {
    public static final Codec<LodestoneTracker> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                GlobalPos.CODEC.optionalFieldOf("target").forGetter(LodestoneTracker::target),
                Codec.BOOL.optionalFieldOf("tracked", true).forGetter(LodestoneTracker::tracked),
                Codec.BOOL.optionalFieldOf("exits", true).forGetter(LodestoneTracker::exits)
            )
            .apply(instance, LodestoneTracker::new)
    );
    public static final StreamCodec<ByteBuf, LodestoneTracker> STREAM_CODEC = StreamCodec.composite(
        GlobalPos.STREAM_CODEC.apply(ByteBufCodecs::optional),
        LodestoneTracker::target,
        ByteBufCodecs.BOOL,
        LodestoneTracker::tracked,
        ByteBufCodecs.BOOL,
        LodestoneTracker::exits,
        LodestoneTracker::new
    );

    public LodestoneTracker tick(BlockPos blockPos, ServerLevel serverLevel) {
        if (this.tracked && !this.target.isEmpty()) {
            if (this.target.get().dimension() != serverLevel.dimension()) {
                return this;
            }

            BlockPos blockPos2 = this.target.get().pos();
            if (this.exits) {
                if (serverLevel.getRandom().nextInt(10) != 0) {
                    return this;
                }

                LodestoneTracker lodestoneTracker = getExitTracker(blockPos, serverLevel);
                if (lodestoneTracker != null) {
                    return lodestoneTracker;
                }
            } else if (!serverLevel.isInWorldBounds(blockPos2) || !serverLevel.getPoiManager().existsAtPosition(PoiTypes.LODESTONE, blockPos2)) {
                return new LodestoneTracker(Optional.empty(), true, this.exits);
            }

            return this;
        } else {
            return this;
        }
    }

    @Nullable
    public static LodestoneTracker getExitTracker(BlockPos blockPos, ServerLevel serverLevel) {
        BlockPos blockPos2 = serverLevel.findNearestMapStructure(StructureTags.EYE_OF_ENDER_LOCATED, blockPos, 100, false);
        return blockPos2 != null ? new LodestoneTracker(Optional.of(GlobalPos.of(serverLevel.dimension(), blockPos2)), true, true) : null;
    }
}

