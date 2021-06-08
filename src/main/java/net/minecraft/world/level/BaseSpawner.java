package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringUtil;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.phys.AABB;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BaseSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int EVENT_SPAWN = 1;
    private static WeightedRandomList<SpawnData> EMPTY_POTENTIALS = WeightedRandomList.create();
    private int spawnDelay = 20;
    private WeightedRandomList<SpawnData> spawnPotentials = EMPTY_POTENTIALS;
    private SpawnData nextSpawnData = new SpawnData();
    private double spin;
    private double oSpin;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    /**
     * Cached instance of the entity to render inside the spawner.
     */
    @Nullable
    private Entity displayEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;
    private final Random random = new Random();

    @Nullable
    private ResourceLocation getEntityId(@Nullable Level level, BlockPos pos) {
        String string = this.nextSpawnData.getTag().getString("id");

        try {
            return StringUtil.isNullOrEmpty(string) ? null : new ResourceLocation(string);
        } catch (ResourceLocationException resourceLocationException) {
            LOGGER.warn(
                "Invalid entity id '{}' at spawner {}:[{},{},{}]",
                string,
                level != null ? level.dimension().location() : "<null>",
                pos.getX(),
                pos.getY(),
                pos.getZ()
            );
            return null;
        }
    }

    public void setEntityId(EntityType<?> type) {
        this.nextSpawnData.getTag().putString("id", Registry.ENTITY_TYPE.getKey(type).toString());
    }

    private boolean isNearPlayer(Level level, BlockPos pos) {
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void clientTick(Level level, BlockPos pos) {
        if (!this.isNearPlayer(level, pos)) {
            this.oSpin = this.spin;
        } else {
            double d = pos.getX() + level.random.nextDouble();
            double e = pos.getY() + level.random.nextDouble();
            double f = pos.getZ() + level.random.nextDouble();
            level.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, d, e, f, 0.0, 0.0, 0.0);
            if (this.spawnDelay > 0) {
                this.spawnDelay--;
            }

            this.oSpin = this.spin;
            this.spin = (this.spin + 1000.0F / (this.spawnDelay + 200.0F)) % 360.0;
        }
    }

    public void serverTick(ServerLevel serverLevel, BlockPos pos) {
        if (this.isNearPlayer(serverLevel, pos)) {
            if (this.spawnDelay == -1) {
                this.delay(serverLevel, pos);
            }

            if (this.spawnDelay > 0) {
                this.spawnDelay--;
            } else {
                boolean bl = false;

                for (int i = 0; i < this.spawnCount; i++) {
                    CompoundTag compoundTag = this.nextSpawnData.getTag();
                    Optional<EntityType<?>> optional = EntityType.by(compoundTag);
                    if (!optional.isPresent()) {
                        this.delay(serverLevel, pos);
                        return;
                    }

                    ListTag listTag = compoundTag.getList("Pos", 6);
                    int j = listTag.size();
                    double d = j >= 1
                        ? listTag.getDouble(0)
                        : pos.getX() + (serverLevel.random.nextDouble() - serverLevel.random.nextDouble()) * this.spawnRange + 0.5;
                    double e = j >= 2 ? listTag.getDouble(1) : pos.getY() + serverLevel.random.nextInt(3) - 1;
                    double f = j >= 3
                        ? listTag.getDouble(2)
                        : pos.getZ() + (serverLevel.random.nextDouble() - serverLevel.random.nextDouble()) * this.spawnRange + 0.5;
                    if (serverLevel.noCollision(optional.get().getAABB(d, e, f))
                        && SpawnPlacements.checkSpawnRules(optional.get(), serverLevel, MobSpawnType.SPAWNER, new BlockPos(d, e, f), serverLevel.getRandom())) {
                        Entity entity = EntityType.loadEntityRecursive(compoundTag, serverLevel, entityx -> {
                            entityx.moveTo(d, e, f, entityx.getYRot(), entityx.getXRot());
                            return entityx;
                        });
                        if (entity == null) {
                            this.delay(serverLevel, pos);
                            return;
                        }

                        int k = serverLevel.getEntitiesOfClass(
                                entity.getClass(),
                                new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(this.spawnRange)
                            )
                            .size();
                        if (k >= this.maxNearbyEntities) {
                            this.delay(serverLevel, pos);
                            return;
                        }

                        entity.moveTo(entity.getX(), entity.getY(), entity.getZ(), serverLevel.random.nextFloat() * 360.0F, 0.0F);
                        if (entity instanceof Mob mob) {
                            if (!mob.checkSpawnRules(serverLevel, MobSpawnType.SPAWNER) || !mob.checkSpawnObstruction(serverLevel)) {
                                continue;
                            }

                            if (this.nextSpawnData.getTag().size() == 1 && this.nextSpawnData.getTag().contains("id", 8)) {
                                ((Mob)entity)
                                    .finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWNER, null, null);
                            }
                        }

                        if (!serverLevel.tryAddFreshEntityWithPassengers(entity)) {
                            this.delay(serverLevel, pos);
                            return;
                        }

                        serverLevel.levelEvent(2004, pos, 0);
                        if (entity instanceof Mob) {
                            ((Mob)entity).spawnAnim();
                        }

                        bl = true;
                    }
                }

                if (bl) {
                    this.delay(serverLevel, pos);
                }
            }
        }
    }

    private void delay(Level level, BlockPos pos) {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + this.random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        this.spawnPotentials.getRandom(this.random).ifPresent(spawnData -> this.setNextSpawnData(level, pos, spawnData));
        this.broadcastEvent(level, pos, 1);
    }

    public void load(@Nullable Level level, BlockPos pos, CompoundTag tag) {
        this.spawnDelay = tag.getShort("Delay");
        List<SpawnData> list = Lists.newArrayList();
        if (tag.contains("SpawnPotentials", 9)) {
            ListTag listTag = tag.getList("SpawnPotentials", 10);

            for (int i = 0; i < listTag.size(); i++) {
                list.add(new SpawnData(listTag.getCompound(i)));
            }
        }

        this.spawnPotentials = WeightedRandomList.create(list);
        if (tag.contains("SpawnData", 10)) {
            this.setNextSpawnData(level, pos, new SpawnData(1, tag.getCompound("SpawnData")));
        } else if (!list.isEmpty()) {
            this.spawnPotentials.getRandom(this.random).ifPresent(spawnData -> this.setNextSpawnData(level, pos, spawnData));
        }

        if (tag.contains("MinSpawnDelay", 99)) {
            this.minSpawnDelay = tag.getShort("MinSpawnDelay");
            this.maxSpawnDelay = tag.getShort("MaxSpawnDelay");
            this.spawnCount = tag.getShort("SpawnCount");
        }

        if (tag.contains("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = tag.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = tag.getShort("RequiredPlayerRange");
        }

        if (tag.contains("SpawnRange", 99)) {
            this.spawnRange = tag.getShort("SpawnRange");
        }

        this.displayEntity = null;
    }

    public CompoundTag save(@Nullable Level level, BlockPos pos, CompoundTag tag) {
        ResourceLocation resourceLocation = this.getEntityId(level, pos);
        if (resourceLocation == null) {
            return tag;
        }

        tag.putShort("Delay", (short)this.spawnDelay);
        tag.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        tag.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        tag.putShort("SpawnCount", (short)this.spawnCount);
        tag.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        tag.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        tag.putShort("SpawnRange", (short)this.spawnRange);
        tag.put("SpawnData", this.nextSpawnData.getTag().copy());
        ListTag listTag = new ListTag();
        if (this.spawnPotentials.isEmpty()) {
            listTag.add(this.nextSpawnData.save());
        } else {
            for (SpawnData spawnData : this.spawnPotentials.unwrap()) {
                listTag.add(spawnData.save());
            }
        }

        tag.put("SpawnPotentials", listTag);
        return tag;
    }

    @Nullable
    public Entity getOrCreateDisplayEntity(Level level) {
        if (this.displayEntity == null) {
            this.displayEntity = EntityType.loadEntityRecursive(this.nextSpawnData.getTag(), level, Function.identity());
            if (this.nextSpawnData.getTag().size() == 1 && this.nextSpawnData.getTag().contains("id", 8) && this.displayEntity instanceof Mob) {
            }
        }

        return this.displayEntity;
    }

    public boolean onEventTriggered(Level level, int i) {
        if (i == 1) {
            if (level.isClientSide) {
                this.spawnDelay = this.minSpawnDelay;
            }

            return true;
        } else {
            return false;
        }
    }

    public void setNextSpawnData(@Nullable Level level, BlockPos pos, SpawnData nextSpawnData) {
        this.nextSpawnData = nextSpawnData;
    }

    public abstract void broadcastEvent(Level level, BlockPos pos, int i);

    public double getSpin() {
        return this.spin;
    }

    public double getoSpin() {
        return this.oSpin;
    }
}

