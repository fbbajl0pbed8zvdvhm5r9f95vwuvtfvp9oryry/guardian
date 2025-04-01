package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.dimension.end.EndDragonFight;

public class EndDragonBattle implements MineEvent {
    public static final MapCodec<EndDragonBattle> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.BOOL.fieldOf("completed").forGetter(endDragonBattle -> endDragonBattle.completed),
                BlockPos.CODEC.fieldOf("pos").forGetter(endDragonBattle -> endDragonBattle.pos)
            )
            .apply(instance, EndDragonBattle::new)
    );
    private boolean completed;
    private BlockPos pos;

    public void complete() {
        this.completed = true;
    }

    public EndDragonBattle(boolean bl, BlockPos blockPos) {
        this.completed = bl;
        this.pos = blockPos;
    }

    public EndDragonBattle() {
        this(false, BlockPos.ZERO);
    }

    @Override
    public void tick(ServerLevel serverLevel) {
        if (!this.completed && serverLevel.dragonFight == null) {
            serverLevel.dragonFight = new EndDragonFight(
                serverLevel, serverLevel.getSeed(), new EndDragonFight.Data(false, true, true, false, Optional.empty(), Optional.empty())
            );
            this.pos = serverLevel.dragonFight.spawnExitPortal(false);
            List<EndCrystal> list = new ArrayList<>();

            for (Direction direction : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)) {
                BlockPos blockPos = this.pos.above().relative(direction, 3);
                EndCrystal endCrystal = new EndCrystal(serverLevel, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F);
                endCrystal.setShowBottom(false);
                endCrystal.setInvulnerable(true);
                serverLevel.addFreshEntity(endCrystal);
                list.add(endCrystal);
            }

            serverLevel.dragonFight.respawnDragon(list);
        } else if (!this.completed && serverLevel.dragonFight.portalLocation != null) {
            this.pos = serverLevel.dragonFight.portalLocation;
        }
    }

    @Override
    public void end(ServerLevel serverLevel, boolean bl) {
        UUID uUID = serverLevel.dragonFight != null ? serverLevel.dragonFight.getDragonUUID() : null;
        Entity entity = uUID != null ? serverLevel.getEntity(uUID) : null;
        if (entity != null) {
            entity.kill(serverLevel);
        }

        serverLevel.dragonFight = null;
    }

    @Override
    public BlockPos getPosition() {
        return this.pos;
    }

    @Override
    public MineEvent.Status getStatus() {
        return this.completed ? MineEvent.Status.WON : MineEvent.Status.ACTIVE;
    }

    @Override
    public MapCodec<EndDragonBattle> codec() {
        return CODEC;
    }
}

