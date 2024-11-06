package net.minecraft.world.level.block.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.creaking.CreakingTransient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

public class CreakingHeartBlockEntity extends BlockEntity {
    private static final int PLAYER_DETECTION_RANGE = 32;
    public static final int CREAKING_ROAMING_RADIUS = 32;
    private static final int DISTANCE_CREAKING_TOO_FAR = 34;
    private static final int SPAWN_RANGE_XZ = 16;
    private static final int SPAWN_RANGE_Y = 8;
    private static final int ATTEMPTS_PER_SPAWN = 5;
    private static final int UPDATE_TICKS = 20;
    private static final int HURT_CALL_TOTAL_TICKS = 100;
    private static final int NUMBER_OF_HURT_CALLS = 10;
    private static final int HURT_CALL_INTERVAL = 10;
    private static final int HURT_CALL_PARTICLE_TICKS = 50;
    private static final int MAX_DEPTH = 2;
    private static final int MAX_COUNT = 64;
    @Nullable
    private CreakingTransient creaking;
    private int ticker;
    private int emitter;
    @Nullable
    private Vec3 emitterTarget;
    private int outputSignal;

    public CreakingHeartBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.CREAKING_HEART, blockPos, blockState);
    }

    public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, CreakingHeartBlockEntity creakingHeartBlockEntity) {
        int i = creakingHeartBlockEntity.computeAnalogOutputSignal();
        if (creakingHeartBlockEntity.outputSignal != i) {
            creakingHeartBlockEntity.outputSignal = i;
            level.updateNeighbourForOutputSignal(blockPos, Blocks.CREAKING_HEART);
        }

        if (creakingHeartBlockEntity.emitter > 0) {
            if (creakingHeartBlockEntity.emitter > 50) {
                creakingHeartBlockEntity.emitParticles((ServerLevel)level, 1, true);
                creakingHeartBlockEntity.emitParticles((ServerLevel)level, 1, false);
            }

            if (creakingHeartBlockEntity.emitter % 10 == 0 && level instanceof ServerLevel serverLevel && creakingHeartBlockEntity.emitterTarget != null) {
                if (creakingHeartBlockEntity.creaking != null) {
                    creakingHeartBlockEntity.emitterTarget = creakingHeartBlockEntity.creaking.getBoundingBox().getCenter();
                }

                Vec3 vec3 = Vec3.atCenterOf(blockPos);
                float f = 0.2F + 0.8F * (100 - creakingHeartBlockEntity.emitter) / 100.0F;
                Vec3 vec32 = vec3.subtract(creakingHeartBlockEntity.emitterTarget).scale(f).add(creakingHeartBlockEntity.emitterTarget);
                BlockPos blockPos2 = BlockPos.containing(vec32);
                float g = creakingHeartBlockEntity.emitter / 2.0F / 100.0F + 0.5F;
                serverLevel.playSound((Player)null, blockPos2, SoundEvents.CREAKING_HEART_HURT, SoundSource.BLOCKS, g, 1.0F);
            }

            creakingHeartBlockEntity.emitter--;
        }

        if (creakingHeartBlockEntity.ticker-- < 0) {
            creakingHeartBlockEntity.ticker = 20;
            if (creakingHeartBlockEntity.creaking != null) {
                if (CreakingHeartBlock.isNaturalNight(level)
                    && !(creakingHeartBlockEntity.distanceToCreaking() > 34.0)
                    && !creakingHeartBlockEntity.creaking.playerIsStuckInYou()) {
                    if (creakingHeartBlockEntity.creaking.isRemoved()) {
                        creakingHeartBlockEntity.creaking = null;
                    }

                    if (!CreakingHeartBlock.hasRequiredLogs(blockState, level, blockPos) && creakingHeartBlockEntity.creaking == null) {
                        level.setBlock(blockPos, blockState.setValue(CreakingHeartBlock.ACTIVE, false), 3);
                    }
                } else {
                    creakingHeartBlockEntity.removeProtector(null);
                }
            } else if (!CreakingHeartBlock.hasRequiredLogs(blockState, level, blockPos)) {
                level.setBlock(blockPos, blockState.setValue(CreakingHeartBlock.ACTIVE, false), 3);
            } else if (blockState.getValue(CreakingHeartBlock.ACTIVE)) {
                if (CreakingHeartBlock.isNaturalNight(level)) {
                    if (level.getDifficulty() != Difficulty.PEACEFUL) {
                        if (!(level instanceof ServerLevel serverLevel2 && !serverLevel2.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))) {
                            Player player = level.getNearestPlayer(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 32.0, false);
                            if (player != null) {
                                creakingHeartBlockEntity.creaking = spawnProtector((ServerLevel)level, creakingHeartBlockEntity);
                                if (creakingHeartBlockEntity.creaking != null) {
                                    creakingHeartBlockEntity.creaking.makeSound(SoundEvents.CREAKING_SPAWN);
                                    level.playSound(
                                        (Player)null, creakingHeartBlockEntity.getBlockPos(), SoundEvents.CREAKING_HEART_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F
                                    );
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private double distanceToCreaking() {
        return this.creaking == null ? 0.0 : Math.sqrt(this.creaking.distanceToSqr(Vec3.atBottomCenterOf(this.getBlockPos())));
    }

    @Nullable
    private static CreakingTransient spawnProtector(ServerLevel serverLevel, CreakingHeartBlockEntity creakingHeartBlockEntity) {
        BlockPos blockPos = creakingHeartBlockEntity.getBlockPos();
        Optional<CreakingTransient> optional = SpawnUtil.trySpawnMob(
            EntityType.CREAKING_TRANSIENT, EntitySpawnReason.SPAWNER, serverLevel, blockPos, 5, 16, 8, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER_NO_LEAVES, true
        );
        if (optional.isEmpty()) {
            return null;
        }

        CreakingTransient creakingTransient = optional.get();
        serverLevel.gameEvent(creakingTransient, GameEvent.ENTITY_PLACE, creakingTransient.position());
        serverLevel.broadcastEntityEvent(creakingTransient, (byte)60);
        creakingTransient.bindToCreakingHeart(blockPos);
        return creakingTransient;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public void creakingHurt() {
        if (this.creaking != null) {
            if (this.level instanceof ServerLevel serverLevel) {
                if (this.emitter <= 0) {
                    this.emitParticles(serverLevel, 20, false);
                    int i = this.level.getRandom().nextIntBetweenInclusive(2, 3);

                    for (int j = 0; j < i; j++) {
                        this.spreadResin().ifPresent(blockPos -> {
                            this.level.playSound((Player)null, blockPos, SoundEvents.RESIN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                            this.level.gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(this.level.getBlockState(blockPos)));
                        });
                    }

                    this.emitter = 100;
                    this.emitterTarget = this.creaking.getBoundingBox().getCenter();
                }
            }
        }
    }

    private Optional<BlockPos> spreadResin() {
        BlockPos blockPos = this.worldPosition;
        Mutable<BlockPos> mutable = new MutableObject<>(null);
        BlockPos.breadthFirstTraversal(this.worldPosition, 2, 64, (blockPosx, consumer) -> {
            for (Direction direction : Util.shuffledCopy(Direction.values(), this.level.random)) {
                BlockPos blockPos2 = blockPosx.relative(direction);
                BlockState blockState = this.level.getBlockState(blockPos2);
                if (blockState.is(BlockTags.PALE_OAK_LOGS)) {
                    consumer.accept(blockPos2);
                }
            }
        }, blockPosx -> {
            if (!this.level.getBlockState(blockPosx).is(BlockTags.PALE_OAK_LOGS)) {
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }

            for (Direction direction : Util.shuffledCopy(Direction.values(), this.level.random)) {
                BlockPos blockPos2 = blockPosx.relative(direction);
                BlockState blockState = this.level.getBlockState(blockPos2);
                Direction direction2 = direction.getOpposite();
                if (blockState.isAir()) {
                    blockState = Blocks.RESIN_CLUMP.defaultBlockState();
                }

                if (blockState.is(Blocks.RESIN_CLUMP) && !MultifaceBlock.hasFace(blockState, direction2)) {
                    this.level.setBlock(blockPos2, blockState.setValue(MultifaceBlock.getFaceProperty(direction2), true), 3);
                    mutable.setValue(blockPos2);
                    return BlockPos.TraversalNodeStatus.STOP;
                }
            }

            return BlockPos.TraversalNodeStatus.ACCEPT;
        });
        return Optional.ofNullable(mutable.getValue());
    }

    private void emitParticles(ServerLevel serverLevel, int i, boolean bl) {
        if (this.creaking != null) {
            int j = bl ? 16545810 : 6250335;
            RandomSource randomSource = serverLevel.random;

            for (double d = 0.0; d < i; d++) {
                Vec3 vec3 = this.creaking
                    .getBoundingBox()
                    .getMinPosition()
                    .add(
                        randomSource.nextDouble() * this.creaking.getBoundingBox().getXsize(),
                        randomSource.nextDouble() * this.creaking.getBoundingBox().getYsize(),
                        randomSource.nextDouble() * this.creaking.getBoundingBox().getZsize()
                    );
                Vec3 vec32 = Vec3.atLowerCornerOf(this.getBlockPos()).add(randomSource.nextDouble(), randomSource.nextDouble(), randomSource.nextDouble());
                if (bl) {
                    Vec3 vec33 = vec3;
                    vec3 = vec32;
                    vec32 = vec33;
                }

                TrailParticleOption trailParticleOption = new TrailParticleOption(vec32, j, randomSource.nextInt(40) + 10);
                serverLevel.sendParticles(trailParticleOption, true, true, vec3.x, vec3.y, vec3.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    public void removeProtector(@Nullable DamageSource damageSource) {
        if (this.creaking != null) {
            if (damageSource == null) {
                this.creaking.tearDown();
            } else {
                this.creaking.creakingDeathEffects(damageSource);
                this.creaking.setTearingDown();
                this.creaking.setHealth(0.0F);
            }

            this.creaking = null;
        }
    }

    public boolean isProtector(Creaking creaking) {
        return this.creaking == creaking;
    }

    public int getAnalogOutputSignal() {
        return this.outputSignal;
    }

    public int computeAnalogOutputSignal() {
        if (this.creaking == null) {
            return 0;
        }

        double d = this.distanceToCreaking();
        double e = Math.clamp(d, 0.0, 32.0) / 32.0;
        return 15 - (int)Math.floor(e * 15.0);
    }
}

