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
import net.minecraft.world.phys.Vec3;

public class SculkCatalystBlockEntity extends BlockEntity implements GameEventListener {
    private final BlockPositionSource blockPosSource = new BlockPositionSource(this.worldPosition);
    private final SculkSpreader sculkSpreader = SculkSpreader.createLevelSpreader();

    public SculkCatalystBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityType.SCULK_CATALYST, pos, blockState);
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
    public GameEventListener.DeliveryMode getDeliveryMode() {
        return GameEventListener.DeliveryMode.BY_DISTANCE;
    }

    @Override
    public boolean handleGameEvent(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 pos) {
        if (gameEvent == GameEvent.ENTITY_DIE && context.sourceEntity() instanceof LivingEntity livingEntity) {
            if (!livingEntity.wasExperienceConsumed()) {
                int i = livingEntity.getExperienceReward();
                if (livingEntity.shouldDropExperience() && i > 0) {
                    this.sculkSpreader.addCursors(BlockPos.containing(pos.relative(Direction.UP, 0.5)), i);
                    this.tryAwardItSpreadsAdvancement(livingEntity);
                }

                livingEntity.skipDropExperience();
                SculkCatalystBlock.bloom(level, this.worldPosition, this.getBlockState(), level.getRandom());
            }

            return true;
        } else {
            return false;
        }
    }

    private void tryAwardItSpreadsAdvancement(LivingEntity entity) {
        if (entity.getLastHurtByMob() instanceof ServerPlayer serverPlayer) {
            DamageSource damageSource = entity.getLastDamageSource() == null
                ? this.level.damageSources().playerAttack(serverPlayer)
                : entity.getLastDamageSource();
            CriteriaTriggers.KILL_MOB_NEAR_SCULK_CATALYST.trigger(serverPlayer, entity, damageSource);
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

