package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;

public class SculkCatalystBlockEntity extends BlockEntity implements GameEventListener {
    private final BlockPositionSource blockPosSource;
    private final SculkSpreader sculkSpreader;

    public SculkCatalystBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.SCULK_CATALYST, blockPos, blockState);
        this.blockPosSource = new BlockPositionSource(this.worldPosition);
        this.sculkSpreader = SculkSpreader.createLevelSpreader();
    }

    public boolean handleEventsImmediately() {
        return true;
    }

    public PositionSource getListenerSource() {
        return this.blockPosSource;
    }

    public int getListenerRadius() {
        return 8;
    }

    public boolean handleGameEvent(ServerLevel serverLevel, GameEvent.Message message) {
        if (this.isRemoved()) {
            return false;
        } else {
            GameEvent.Context context = message.context();
            if (message.gameEvent() == GameEvent.ENTITY_DIE) {
                Entity var5 = context.sourceEntity();
                if (var5 instanceof LivingEntity) {
                    LivingEntity livingEntity = (LivingEntity)var5;
                    if (!livingEntity.wasExperienceConsumed()) {
                        int i = livingEntity.getExperienceReward();
                        if (livingEntity.shouldDropExperience() && i > 0) {
                            this.sculkSpreader.addCursors(new BlockPos(message.source().relative(Direction.UP, 0.5)), i);
                            LivingEntity livingEntity2 = livingEntity.getLastHurtByMob();
                            if (livingEntity2 instanceof ServerPlayer) {
                                ServerPlayer serverPlayer = (ServerPlayer)livingEntity2;
                                DamageSource damageSource = livingEntity.getLastDamageSource() == null ? DamageSource.playerAttack(serverPlayer) : livingEntity.getLastDamageSource();
                                CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(serverPlayer, context.sourceEntity(), damageSource);
                            }
                        }

                        livingEntity.skipDropExperience();
                        SculkCatalystBlock.bloom(serverLevel, this.worldPosition, this.getBlockState(), serverLevel.getRandom());
                    }

                    return true;
                }
            }

            return false;
        }
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, SculkCatalystBlockEntity sculkCatalystBlockEntity) {
        sculkCatalystBlockEntity.sculkSpreader.updateCursors(level, blockPos, level.getRandom(), true);
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.sculkSpreader.load(compoundTag);
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        this.sculkSpreader.save(compoundTag);
        super.saveAdditional(compoundTag);
    }

    @VisibleForTesting
    public SculkSpreader getSculkSpreader() {
        return this.sculkSpreader;
    }
}

