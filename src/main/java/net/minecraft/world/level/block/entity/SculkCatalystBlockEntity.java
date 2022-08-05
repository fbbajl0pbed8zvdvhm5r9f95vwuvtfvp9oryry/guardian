package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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
    private final BlockPositionSource blockPosSource = new BlockPositionSource(this.worldPosition);
    private final SculkSpreader sculkSpreader = SculkSpreader.createLevelSpreader();

    public SculkCatalystBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SCULK_CATALYST, pos, blockState);
    }

    @Override
    public boolean handleEventsImmediately() {
        return true;
    }

    /**
     * Gets the position of the listener itself.
     */
    @Override
    public PositionSource getListenerSource() {
        return this.blockPosSource;
    }

    /**
     * Gets the listening radius of the listener. Events within this radius will notify the listener when broadcasted.
     */
    @Override
    public int getListenerRadius() {
        return 8;
    }

    @Override
    public boolean handleGameEvent(ServerLevel level, GameEvent.Message eventMessage) {
        if (this.isRemoved()) {
            return false;
        }

        GameEvent.Context context = eventMessage.context();
        if (eventMessage.gameEvent() == GameEvent.ENTITY_DIE && context.sourceEntity() instanceof LivingEntity livingEntity) {
            if (!livingEntity.wasExperienceConsumed()) {
                int i = livingEntity.getExperienceReward();
                if (livingEntity.shouldDropExperience() && i > 0) {
                    this.sculkSpreader.addCursors(new BlockPos(eventMessage.source().relative(Direction.UP, 0.5)), i);
                    if (livingEntity.getLastHurtByMob() instanceof ServerPlayer serverPlayer) {
                        DamageSource damageSource = livingEntity.getLastDamageSource() == null
                            ? DamageSource.playerAttack(serverPlayer)
                            : livingEntity.getLastDamageSource();
                        CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(serverPlayer, context.sourceEntity(), damageSource);
                    }
                }

                livingEntity.skipDropExperience();
                SculkCatalystBlock.bloom(level, this.worldPosition, this.getBlockState(), level.getRandom());
            }

            return true;
        } else {
            return false;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SculkCatalystBlockEntity sculkCatalyst) {
        sculkCatalyst.sculkSpreader.updateCursors(level, pos, level.getRandom(), true);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.sculkSpreader.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        this.sculkSpreader.save(tag);
        super.saveAdditional(tag);
    }

    @VisibleForTesting
    public SculkSpreader getSculkSpreader() {
        return this.sculkSpreader;
    }
}

