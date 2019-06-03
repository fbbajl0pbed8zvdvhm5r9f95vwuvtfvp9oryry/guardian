package net.minecraft.block.spawner;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.IdentifierException;
import net.minecraft.text.StringUtils;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MobSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private int delay = 20;
    private final List<MobSpawnerEntry> spawnPotentials = Lists.newArrayList();
    private MobSpawnerEntry spawnEntry = new MobSpawnerEntry();
    private double rotation;
    private double lastRotation;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity displayEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    @Nullable
    private Identifier getEntityId() {
        String string = this.spawnEntry.getProperties().getString("id");

        try {
            return StringUtils.isStringEmpty(string) ? null : new Identifier(string);
        } catch (IdentifierException identifierException) {
            BlockPos blockPos = this.getPos();
            LOGGER.warn(
                "Invalid entity id '{}' at spawner {}:[{},{},{}]",
                string,
                this.getWorld().dimension.getType(),
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ()
            );
            return null;
        }
    }

    public void setEntityId(EntityType<?> entityType) {
        this.spawnEntry.getProperties().putString("id", Registry.ENTITY_TYPE.getKey(entityType).toString());
    }

    private boolean isNearPlayer() {
        BlockPos blockPos = this.getPos();
        return this.getWorld().m_33281895(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (!this.isNearPlayer()) {
            this.lastRotation = this.rotation;
        } else {
            World world = this.getWorld();
            BlockPos blockPos = this.getPos();
            if (world.isClient) {
                double d = blockPos.getX() + world.random.nextFloat();
                double e = blockPos.getY() + world.random.nextFloat();
                double f = blockPos.getZ() + world.random.nextFloat();
                world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
                world.addParticle(ParticleTypes.FLAME, d, e, f, 0.0, 0.0, 0.0);
                if (this.delay > 0) {
                    this.delay--;
                }

                this.lastRotation = this.rotation;
                this.rotation = (this.rotation + 1000.0F / (this.delay + 200.0F)) % 360.0;
            } else {
                if (this.delay == -1) {
                    this.delay();
                }

                if (this.delay > 0) {
                    this.delay--;
                    return;
                }

                boolean bl = false;

                for (int i = 0; i < this.spawnCount; i++) {
                    NbtCompound nbtCompound = this.spawnEntry.getProperties();
                    Optional<EntityType<?>> optional = EntityType.m_87085783(nbtCompound);
                    if (!optional.isPresent()) {
                        this.delay();
                        return;
                    }

                    NbtList nbtList = nbtCompound.getList("Pos", 6);
                    int j = nbtList.size();
                    double g = j >= 1
                        ? nbtList.getDouble(0)
                        : blockPos.getX() + (world.random.nextDouble() - world.random.nextDouble()) * this.spawnRange + 0.5;
                    double h = j >= 2 ? nbtList.getDouble(1) : blockPos.getY() + world.random.nextInt(3) - 1;
                    double k = j >= 3
                        ? nbtList.getDouble(2)
                        : blockPos.getZ() + (world.random.nextDouble() - world.random.nextDouble()) * this.spawnRange + 0.5;
                    if (world.m_66858147(optional.get().m_03147621(g, h, k))
                        && SpawnPlacement.m_09795678(optional.get(), world.getWorld(), C_31453009.SPAWNER, new BlockPos(g, h, k), world.getRandom())) {
                        Entity entity = EntityType.m_55077533(nbtCompound, world, entityx -> {
                            entityx.setPositionAndAngles(g, h, k, entityx.yaw, entityx.pitch);
                            return entityx;
                        });
                        if (entity == null) {
                            this.delay();
                            return;
                        }

                        int l = world.m_64906942(
                                entity.getClass(),
                                new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1)
                                    .expand(this.spawnRange)
                            )
                            .size();
                        if (l >= this.maxNearbyEntities) {
                            this.delay();
                            return;
                        }

                        entity.setPositionAndAngles(entity.x, entity.y, entity.z, world.random.nextFloat() * 360.0F, 0.0F);
                        if (entity instanceof MobEntity) {
                            MobEntity mobEntity = (MobEntity)entity;
                            if (!mobEntity.canSpawn(world, C_31453009.SPAWNER) || !mobEntity.isUnobstructed(world)) {
                                continue;
                            }

                            if (this.spawnEntry.getProperties().getSize() == 1 && this.spawnEntry.getProperties().contains("id", 8)) {
                                ((MobEntity)entity).initialize(world, world.getLocalDifficulty(new BlockPos(entity)), C_31453009.SPAWNER, null, null);
                            }
                        }

                        this.m_06302001(entity);
                        world.m_19194712(2004, blockPos, 0);
                        if (entity instanceof MobEntity) {
                            ((MobEntity)entity).animateSpawn();
                        }

                        bl = true;
                    }
                }

                if (bl) {
                    this.delay();
                }
            }
        }
    }

    private void m_06302001(Entity entity) {
        if (this.getWorld().addEntity(entity)) {
            for (Entity entity2 : entity.getPassengers()) {
                this.m_06302001(entity2);
            }
        }
    }

    private void delay() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.delay = this.minSpawnDelay;
        } else {
            this.delay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (!this.spawnPotentials.isEmpty()) {
            this.setSpawnEntry(WeightedPicker.pick(this.getWorld().random, this.spawnPotentials));
        }

        this.broacastEvent(1);
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.delay = nbtCompound.getShort("Delay");
        this.spawnPotentials.clear();
        if (nbtCompound.contains("SpawnPotentials", 9)) {
            NbtList nbtList = nbtCompound.getList("SpawnPotentials", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                this.spawnPotentials.add(new MobSpawnerEntry(nbtList.getCompound(i)));
            }
        }

        if (nbtCompound.contains("SpawnData", 10)) {
            this.setSpawnEntry(new MobSpawnerEntry(1, nbtCompound.getCompound("SpawnData")));
        } else if (!this.spawnPotentials.isEmpty()) {
            this.setSpawnEntry(WeightedPicker.pick(this.getWorld().random, this.spawnPotentials));
        }

        if (nbtCompound.contains("MinSpawnDelay", 99)) {
            this.minSpawnDelay = nbtCompound.getShort("MinSpawnDelay");
            this.maxSpawnDelay = nbtCompound.getShort("MaxSpawnDelay");
            this.spawnCount = nbtCompound.getShort("SpawnCount");
        }

        if (nbtCompound.contains("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = nbtCompound.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = nbtCompound.getShort("RequiredPlayerRange");
        }

        if (nbtCompound.contains("SpawnRange", 99)) {
            this.spawnRange = nbtCompound.getShort("SpawnRange");
        }

        if (this.getWorld() != null) {
            this.displayEntity = null;
        }
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        Identifier identifier = this.getEntityId();
        if (identifier == null) {
            return nbtCompound;
        }

        nbtCompound.putShort("Delay", (short)this.delay);
        nbtCompound.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        nbtCompound.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        nbtCompound.putShort("SpawnCount", (short)this.spawnCount);
        nbtCompound.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        nbtCompound.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        nbtCompound.putShort("SpawnRange", (short)this.spawnRange);
        nbtCompound.put("SpawnData", this.spawnEntry.getProperties().copy());
        NbtList nbtList = new NbtList();
        if (this.spawnPotentials.isEmpty()) {
            nbtList.add(this.spawnEntry.toNbt());
        } else {
            for (MobSpawnerEntry mobSpawnerEntry : this.spawnPotentials) {
                nbtList.add(mobSpawnerEntry.toNbt());
            }
        }

        nbtCompound.put("SpawnPotentials", nbtList);
        return nbtCompound;
    }

    @Environment(EnvType.CLIENT)
    public Entity getDisplayEntity() {
        if (this.displayEntity == null) {
            this.displayEntity = EntityType.m_55077533(this.spawnEntry.getProperties(), this.getWorld(), Function.identity());
            if (this.spawnEntry.getProperties().getSize() == 1 && this.spawnEntry.getProperties().contains("id", 8) && this.displayEntity instanceof MobEntity) {
                ((MobEntity)this.displayEntity)
                    .initialize(this.getWorld(), this.getWorld().getLocalDifficulty(new BlockPos(this.displayEntity)), C_31453009.SPAWNER, null, null);
            }
        }

        return this.displayEntity;
    }

    public boolean doEvent(int i) {
        if (i == 1 && this.getWorld().isClient) {
            this.delay = this.minSpawnDelay;
            return true;
        } else {
            return false;
        }
    }

    public void setSpawnEntry(MobSpawnerEntry mobSpawnerEntry) {
        this.spawnEntry = mobSpawnerEntry;
    }

    public abstract void broacastEvent(int i);

    public abstract World getWorld();

    public abstract BlockPos getPos();

    @Environment(EnvType.CLIENT)
    public double getRotation() {
        return this.rotation;
    }

    @Environment(EnvType.CLIENT)
    public double getLastRotation() {
        return this.lastRotation;
    }
}

