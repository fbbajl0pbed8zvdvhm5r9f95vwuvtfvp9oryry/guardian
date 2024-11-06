package net.minecraft.block.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CreakingHeartBlock;
import net.minecraft.block.MultifaceBlock;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LargeEntitySpawnHelper;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreakingEntity;
import net.minecraft.entity.mob.TransientCreakingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.TrailParticleEffect;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.apache.commons.lang3.mutable.Mutable;
import org.apache.commons.lang3.mutable.MutableObject;

public class CreakingHeartBlockEntity extends BlockEntity {
    private static final int field_54776 = 32;
    public static final int field_54775 = 32;
    private static final int field_54777 = 34;
    private static final int field_54778 = 16;
    private static final int field_54779 = 8;
    private static final int field_54780 = 5;
    private static final int field_54781 = 20;
    private static final int field_54782 = 100;
    private static final int field_54783 = 10;
    private static final int field_54784 = 10;
    private static final int field_54785 = 50;
    private static final int field_55085 = 2;
    private static final int field_55086 = 64;
    @Nullable
    private TransientCreakingEntity creakingPuppet;
    private int creakingUpdateTimer;
    private int trailParticlesSpawnTimer;
    @Nullable
    private Vec3d lastCreakingPuppetPos;
    private int comparatorOutput;

    public CreakingHeartBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.CREAKING_HEART, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, CreakingHeartBlockEntity blockEntity) {
        int i = blockEntity.calcComparatorOutput();
        if (blockEntity.comparatorOutput != i) {
            blockEntity.comparatorOutput = i;
            world.updateComparators(pos, Blocks.CREAKING_HEART);
        }

        if (blockEntity.trailParticlesSpawnTimer > 0) {
            if (blockEntity.trailParticlesSpawnTimer > 50) {
                blockEntity.spawnTrailParticles((ServerWorld)world, 1, true);
                blockEntity.spawnTrailParticles((ServerWorld)world, 1, false);
            }

            if (blockEntity.trailParticlesSpawnTimer % 10 == 0 && world instanceof ServerWorld serverWorld && blockEntity.lastCreakingPuppetPos != null) {
                if (blockEntity.creakingPuppet != null) {
                    blockEntity.lastCreakingPuppetPos = blockEntity.creakingPuppet.getBoundingBox().getCenter();
                }

                Vec3d vec3d = Vec3d.ofCenter(pos);
                float f = 0.2F + 0.8F * (100 - blockEntity.trailParticlesSpawnTimer) / 100.0F;
                Vec3d vec3d2 = vec3d.subtract(blockEntity.lastCreakingPuppetPos).multiply(f).add(blockEntity.lastCreakingPuppetPos);
                BlockPos blockPos = BlockPos.ofFloored(vec3d2);
                float g = blockEntity.trailParticlesSpawnTimer / 2.0F / 100.0F + 0.5F;
                serverWorld.playSound((PlayerEntity)null, blockPos, SoundEvents.BLOCK_CREAKING_HEART_HURT, SoundCategory.BLOCKS, g, 1.0F);
            }

            blockEntity.trailParticlesSpawnTimer--;
        }

        if (blockEntity.creakingUpdateTimer-- < 0) {
            blockEntity.creakingUpdateTimer = 20;
            if (blockEntity.creakingPuppet != null) {
                if (CreakingHeartBlock.isNightAndNatural(world)
                    && !(blockEntity.getDistanceToPuppet() > 34.0)
                    && !blockEntity.creakingPuppet.checkPlayerIntersection()) {
                    if (blockEntity.creakingPuppet.isRemoved()) {
                        blockEntity.creakingPuppet = null;
                    }

                    if (!CreakingHeartBlock.shouldBeEnabled(state, world, pos) && blockEntity.creakingPuppet == null) {
                        world.setBlockState(pos, state.with(CreakingHeartBlock.ACTIVE, false), Block.NOTIFY_ALL);
                    }
                } else {
                    blockEntity.killPuppet(null);
                }
            } else if (!CreakingHeartBlock.shouldBeEnabled(state, world, pos)) {
                world.setBlockState(pos, state.with(CreakingHeartBlock.ACTIVE, false), Block.NOTIFY_ALL);
            } else if (state.get(CreakingHeartBlock.ACTIVE)) {
                if (CreakingHeartBlock.isNightAndNatural(world)) {
                    if (world.getDifficulty() != Difficulty.PEACEFUL) {
                        if (!(world instanceof ServerWorld serverWorld2 && !serverWorld2.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING))) {
                            PlayerEntity playerEntity = world.getClosestPlayer(pos.getX(), pos.getY(), pos.getZ(), 32.0, false);
                            if (playerEntity != null) {
                                blockEntity.creakingPuppet = spawnCreakingPuppet((ServerWorld)world, blockEntity);
                                if (blockEntity.creakingPuppet != null) {
                                    blockEntity.creakingPuppet.playSound(SoundEvents.ENTITY_CREAKING_SPAWN);
                                    world.playSound(
                                        (PlayerEntity)null, blockEntity.getPos(), SoundEvents.BLOCK_CREAKING_HEART_SPAWN, SoundCategory.BLOCKS, 1.0F, 1.0F
                                    );
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private double getDistanceToPuppet() {
        return this.creakingPuppet == null ? 0.0 : Math.sqrt(this.creakingPuppet.squaredDistanceTo(Vec3d.ofBottomCenter(this.getPos())));
    }

    @Nullable
    private static TransientCreakingEntity spawnCreakingPuppet(ServerWorld world, CreakingHeartBlockEntity blockEntity) {
        BlockPos blockPos = blockEntity.getPos();
        Optional<TransientCreakingEntity> optional = LargeEntitySpawnHelper.trySpawnAt(
            EntityType.CREAKING_TRANSIENT, SpawnReason.SPAWNER, world, blockPos, 5, 16, 8, LargeEntitySpawnHelper.Requirements.CREAKING, true
        );
        if (optional.isEmpty()) {
            return null;
        }

        TransientCreakingEntity transientCreakingEntity = optional.get();
        world.emitGameEvent(transientCreakingEntity, GameEvent.ENTITY_PLACE, transientCreakingEntity.getPos());
        world.sendEntityStatus(transientCreakingEntity, EntityStatuses.ADD_DEATH_PARTICLES);
        transientCreakingEntity.setHeartPos(blockPos);
        return transientCreakingEntity;
    }

    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return this.createComponentlessNbt(registries);
    }

    public void onPuppetDamage() {
        if (this.creakingPuppet != null) {
            if (this.world instanceof ServerWorld serverWorld) {
                if (this.trailParticlesSpawnTimer <= 0) {
                    this.spawnTrailParticles(serverWorld, 20, false);
                    int i = this.world.getRandom().nextBetween(2, 3);

                    for (int j = 0; j < i; j++) {
                        this.findResinGenerationPos().ifPresent(blockPos -> {
                            this.world.playSound((PlayerEntity)null, blockPos, SoundEvents.BLOCK_RESIN_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                            this.world.emitGameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Emitter.of(this.world.getBlockState(blockPos)));
                        });
                    }

                    this.trailParticlesSpawnTimer = 100;
                    this.lastCreakingPuppetPos = this.creakingPuppet.getBoundingBox().getCenter();
                }
            }
        }
    }

    private Optional<BlockPos> findResinGenerationPos() {
        BlockPos blockPos = this.pos;
        Mutable<BlockPos> mutable = new MutableObject<>(null);
        BlockPos.iterateRecursively(this.pos, 2, 64, (pos, consumer) -> {
            for (Direction direction : Util.copyShuffled(Direction.values(), this.world.random)) {
                BlockPos blockPosx = pos.offset(direction);
                BlockState blockState = this.world.getBlockState(blockPosx);
                if (blockState.isIn(BlockTags.PALE_OAK_LOGS)) {
                    consumer.accept(blockPosx);
                }
            }
        }, pos -> {
            if (!this.world.getBlockState(pos).isIn(BlockTags.PALE_OAK_LOGS)) {
                return BlockPos.IterationState.ACCEPT;
            }

            for (Direction direction : Util.copyShuffled(Direction.values(), this.world.random)) {
                BlockPos blockPosx = pos.offset(direction);
                BlockState blockState = this.world.getBlockState(blockPosx);
                Direction direction2 = direction.getOpposite();
                if (blockState.isAir()) {
                    blockState = Blocks.RESIN_CLUMP.getDefaultState();
                }

                if (blockState.isOf(Blocks.RESIN_CLUMP) && !MultifaceBlock.hasDirection(blockState, direction2)) {
                    this.world.setBlockState(blockPosx, blockState.with(MultifaceBlock.getProperty(direction2), true), Block.NOTIFY_ALL);
                    mutable.setValue(blockPosx);
                    return BlockPos.IterationState.STOP;
                }
            }

            return BlockPos.IterationState.ACCEPT;
        });
        return Optional.ofNullable(mutable.getValue());
    }

    private void spawnTrailParticles(ServerWorld world, int count, boolean towardsPuppet) {
        if (this.creakingPuppet != null) {
            int i = towardsPuppet ? 16545810 : 6250335;
            Random random = world.random;

            for (double d = 0.0; d < count; d++) {
                Vec3d vec3d = this.creakingPuppet
                    .getBoundingBox()
                    .getMinPos()
                    .add(
                        random.nextDouble() * this.creakingPuppet.getBoundingBox().getLengthX(),
                        random.nextDouble() * this.creakingPuppet.getBoundingBox().getLengthY(),
                        random.nextDouble() * this.creakingPuppet.getBoundingBox().getLengthZ()
                    );
                Vec3d vec3d2 = Vec3d.of(this.getPos()).add(random.nextDouble(), random.nextDouble(), random.nextDouble());
                if (towardsPuppet) {
                    Vec3d vec3d3 = vec3d;
                    vec3d = vec3d2;
                    vec3d2 = vec3d3;
                }

                TrailParticleEffect trailParticleEffect = new TrailParticleEffect(vec3d2, i, random.nextInt(40) + 10);
                world.spawnParticles(trailParticleEffect, true, true, vec3d.x, vec3d.y, vec3d.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    public void killPuppet(@Nullable DamageSource damageSource) {
        if (this.creakingPuppet != null) {
            if (damageSource == null) {
                this.creakingPuppet.crumbleAndDie();
            } else {
                this.creakingPuppet.onHeartBroken(damageSource);
                this.creakingPuppet.setCrumbling();
                this.creakingPuppet.setHealth(0.0F);
            }

            this.creakingPuppet = null;
        }
    }

    public boolean isPuppet(CreakingEntity creaking) {
        return this.creakingPuppet == creaking;
    }

    public int getComparatorOutput() {
        return this.comparatorOutput;
    }

    public int calcComparatorOutput() {
        if (this.creakingPuppet == null) {
            return 0;
        }

        double d = this.getDistanceToPuppet();
        double e = Math.clamp(d, 0.0, 32.0) / 32.0;
        return 15 - (int)Math.floor(e * 15.0);
    }
}

