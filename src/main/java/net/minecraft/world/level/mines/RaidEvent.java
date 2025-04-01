package net.minecraft.world.level.mines;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;

public class RaidEvent implements MineEvent {
    public static final MapCodec<RaidEvent> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(raidEvent -> raidEvent.position),
                MineEvent.Status.CODEC.fieldOf("win_status").forGetter(raidEvent -> raidEvent.winStatus)
            )
            .apply(instance, RaidEvent::new)
    );
    private BlockPos position;
    private MineEvent.Status winStatus;

    public RaidEvent(BlockPos blockPos, MineEvent.Status status) {
        this.position = blockPos;
        this.winStatus = status;
    }

    public RaidEvent() {
        this(BlockPos.ZERO, MineEvent.Status.ACTIVE);
    }

    @Override
    public void tick(ServerLevel serverLevel) {
        Raids raids = serverLevel.getRaids();
        Raid raid = raids.getNearbyRaid(this.position, 100000);
        if (raid != null) {
            this.position = raid.getCenter();
            if (raid.isOver()) {
                this.winStatus = raid.isVictory() ? MineEvent.Status.WON : MineEvent.Status.FAILED;
            }
        }
    }

    @Override
    public void end(ServerLevel serverLevel, boolean bl) {
    }

    @Override
    public BlockPos getPosition() {
        return this.position;
    }

    @Override
    public MineEvent.Status getStatus() {
        return this.winStatus;
    }

    @Override
    public MapCodec<RaidEvent> codec() {
        return CODEC;
    }
}

