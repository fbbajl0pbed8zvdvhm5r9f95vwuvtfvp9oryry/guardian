package net.minecraft.world.level.block.entity.trialspawner;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class TrialSpawner {
    public static final int DETECT_PLAYER_SPAWN_BUFFER = 40;
    private static final int MAX_MOB_TRACKING_DISTANCE = 47;
    private static final int MAX_MOB_TRACKING_DISTANCE_SQR = Mth.square(47);
    private static final float SPAWNING_AMBIENT_SOUND_CHANCE = 0.02F;
    private final TrialSpawnerConfig config;
    private final TrialSpawnerData data;
    private final TrialSpawner.StateAccessor stateAccessor;
    private PlayerDetector playerDetector;
    private boolean overridePeacefulAndMobSpawnRule;

    public Codec<TrialSpawner> codec() {
        return RecordCodecBuilder.create(
            instance -> instance.group(
                    TrialSpawnerConfig.MAP_CODEC.forGetter(TrialSpawner::getConfig), TrialSpawnerData.MAP_CODEC.forGetter(TrialSpawner::getData)
                )
                .apply(
                    instance,
                    (trialSpawnerConfig, trialSpawnerData) -> new TrialSpawner(trialSpawnerConfig, trialSpawnerData, this.stateAccessor, this.playerDetector)
                )
        );
    }

    public TrialSpawner(TrialSpawner.StateAccessor stateAccessor, PlayerDetector playerDetector) {
        this(TrialSpawnerConfig.DEFAULT, new TrialSpawnerData(), stateAccessor, playerDetector);
    }

    public TrialSpawner(TrialSpawnerConfig config, TrialSpawnerData data, TrialSpawner.StateAccessor stateAccessor, PlayerDetector playerDetector) {
        this.config = config;
        this.data = data;
        this.data.setSpawnPotentialsFromConfig(config);
        this.stateAccessor = stateAccessor;
        this.playerDetector = playerDetector;
    }

    public TrialSpawnerConfig getConfig() {
        return this.config;
    }

    public TrialSpawnerData getData() {
        return this.data;
    }

    public TrialSpawnerState getState() {
        return this.stateAccessor.getState();
    }

    public void setState(Level level, TrialSpawnerState state) {
        this.stateAccessor.setState(level, state);
    }

    public void markUpdated() {
        this.stateAccessor.markUpdated();
    }

    public PlayerDetector getPlayerDetector() {
        return this.playerDetector;
    }

    public boolean canSpawnInLevel(Level level) {
        if (this.overridePeacefulAndMobSpawnRule) {
            return true;
        } else {
            return level.getDifficulty() == Difficulty.PEACEFUL ? false : level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
        }
    }

    public Optional<UUID> spawnMob(ServerLevel level, BlockPos pos) {
        RandomSource randomSource = level.getRandom();
        SpawnData spawnData = this.data.getOrCreateNextSpawnData(this, level.getRandom());
        CompoundTag compoundTag = spawnData.entityToSpawn();
        ListTag listTag = compoundTag.getList("Pos", 6);
        Optional<EntityType<?>> optional = EntityType.by(compoundTag);
        if (optional.isEmpty()) {
            return Optional.empty();
        }

        int i = listTag.size();
        double d = i >= 1 ? listTag.getDouble(0) : pos.getX() + (randomSource.nextDouble() - randomSource.nextDouble()) * this.config.spawnRange() + 0.5;
        double e = i >= 2 ? listTag.getDouble(1) : pos.getY() + randomSource.nextInt(3) - 1;
        double f = i >= 3 ? listTag.getDouble(2) : pos.getZ() + (randomSource.nextDouble() - randomSource.nextDouble()) * this.config.spawnRange() + 0.5;
        if (!level.noCollision(optional.get().getAABB(d, e, f))) {
            return Optional.empty();
        }

        Vec3 vec3 = new Vec3(d, e, f);
        if (!inLineOfSight(level, pos.getCenter(), vec3)) {
            return Optional.empty();
        }

        BlockPos blockPos = BlockPos.containing(vec3);
        if (!SpawnPlacements.checkSpawnRules(optional.get(), level, MobSpawnType.TRIAL_SPAWNER, blockPos, level.getRandom())) {
            return Optional.empty();
        }

        Entity entity = EntityType.loadEntityRecursive(compoundTag, level, entityx -> {
            entityx.moveTo(d, e, f, randomSource.nextFloat() * 360.0F, 0.0F);
            return entityx;
        });
        if (entity == null) {
            return Optional.empty();
        }

        if (entity instanceof Mob mob) {
            if (!mob.checkSpawnObstruction(level)) {
                return Optional.empty();
            }

            if (spawnData.getEntityToSpawn().size() == 1 && spawnData.getEntityToSpawn().contains("id", 8)) {
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIAL_SPAWNER, null, null);
                mob.setPersistenceRequired();
            }
        }

        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            return Optional.empty();
        }

        level.levelEvent(3011, pos, 0);
        level.levelEvent(3012, blockPos, 0);
        level.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);
        return Optional.of(entity.getUUID());
    }

    public void ejectReward(ServerLevel level, BlockPos pos, ResourceLocation lootTable) {
        LootTable lootTable2 = level.getServer().getLootData().getLootTable(lootTable);
        LootParams lootParams = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        ObjectArrayList<ItemStack> objectArrayList = lootTable2.getRandomItems(lootParams);
        if (!objectArrayList.isEmpty()) {
            for (ItemStack itemStack : objectArrayList) {
                DefaultDispenseItemBehavior.spawnItem(level, itemStack, 2, Direction.UP, Vec3.atBottomCenterOf(pos).relative(Direction.UP, 1.2));
            }

            level.levelEvent(3014, pos, 0);
        }
    }

    public void tickClient(Level level, BlockPos pos) {
        if (!this.canSpawnInLevel(level)) {
            this.data.oSpin = this.data.spin;
        } else {
            TrialSpawnerState trialSpawnerState = this.getState();
            trialSpawnerState.emitParticles(level, pos);
            if (trialSpawnerState.hasSpinningMob()) {
                double d = Math.max(0L, this.data.nextMobSpawnsAt - level.getGameTime());
                this.data.oSpin = this.data.spin;
                this.data.spin = (this.data.spin + trialSpawnerState.spinningMobSpeed() / (d + 200.0)) % 360.0;
            }

            if (trialSpawnerState.isCapableOfSpawning()) {
                RandomSource randomSource = level.getRandom();
                if (randomSource.nextFloat() <= 0.02F) {
                    level.playLocalSound(
                        pos,
                        SoundEvents.TRIAL_SPAWNER_AMBIENT,
                        SoundSource.BLOCKS,
                        randomSource.nextFloat() * 0.25F + 0.75F,
                        randomSource.nextFloat() + 0.5F,
                        false
                    );
                }
            }
        }
    }

    public void tickServer(ServerLevel level, BlockPos pos) {
        TrialSpawnerState trialSpawnerState = this.getState();
        if (!this.canSpawnInLevel(level)) {
            if (trialSpawnerState.isCapableOfSpawning()) {
                this.data.reset();
                this.setState(level, TrialSpawnerState.INACTIVE);
            }
        } else {
            if (this.data.currentMobs.removeIf(uUID -> shouldMobBeUntracked(level, pos, uUID))) {
                this.data.nextMobSpawnsAt = level.getGameTime() + this.config.ticksBetweenSpawn();
            }

            TrialSpawnerState trialSpawnerState2 = trialSpawnerState.tickAndGetNext(pos, this, level);
            if (trialSpawnerState2 != trialSpawnerState) {
                this.setState(level, trialSpawnerState2);
            }
        }
    }

    private static boolean shouldMobBeUntracked(ServerLevel level, BlockPos pos, UUID uuid) {
        Entity entity = level.getEntity(uuid);
        return entity == null
            || !entity.isAlive()
            || !entity.level().dimension().equals(level.dimension())
            || entity.blockPosition().distSqr(pos) > MAX_MOB_TRACKING_DISTANCE_SQR;
    }

    private static boolean inLineOfSight(Level level, Vec3 spawnerPos, Vec3 mobPos) {
        BlockHitResult blockHitResult = level.clip(
            new ClipContext(mobPos, spawnerPos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())
        );
        return blockHitResult.getBlockPos().equals(BlockPos.containing(spawnerPos)) || blockHitResult.getType() == HitResult.Type.MISS;
    }

    public static void addSpawnParticles(Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 20; i++) {
            double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            double e = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            double f = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            level.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    public static void addDetectPlayerParticles(Level level, BlockPos pos, RandomSource random, int data) {
        for (int i = 0; i < 30 + Math.min(data, 10) * 5; i++) {
            double d = (2.0F * random.nextFloat() - 1.0F) * 0.65;
            double e = (2.0F * random.nextFloat() - 1.0F) * 0.65;
            double f = pos.getX() + 0.5 + d;
            double g = pos.getY() + 0.1 + random.nextFloat() * 0.8;
            double h = pos.getZ() + 0.5 + e;
            level.addParticle(ParticleTypes.TRIAL_SPAWNER_DETECTION, f, g, h, 0.0, 0.0, 0.0);
        }
    }

    public static void addEjectItemParticles(Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 20; i++) {
            double d = pos.getX() + 0.4 + random.nextDouble() * 0.2;
            double e = pos.getY() + 0.4 + random.nextDouble() * 0.2;
            double f = pos.getZ() + 0.4 + random.nextDouble() * 0.2;
            double g = random.nextGaussian() * 0.02;
            double h = random.nextGaussian() * 0.02;
            double j = random.nextGaussian() * 0.02;
            level.addParticle(ParticleTypes.SMALL_FLAME, d, e, f, g, h, j * 0.25);
            level.addParticle(ParticleTypes.SMOKE, d, e, f, g, h, j);
        }
    }

    @Deprecated(forRemoval = true)
    @VisibleForTesting
    public void setPlayerDetector(PlayerDetector playerDetector) {
        this.playerDetector = playerDetector;
    }

    @Deprecated(forRemoval = true)
    @VisibleForTesting
    public void overridePeacefulAndMobSpawnRule() {
        this.overridePeacefulAndMobSpawnRule = true;
    }

    public interface StateAccessor {
        void setState(Level level, TrialSpawnerState state);

        TrialSpawnerState getState();

        void markUpdated();
    }
}

