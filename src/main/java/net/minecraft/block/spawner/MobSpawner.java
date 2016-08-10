package net.minecraft.block.spawner;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.text.StringUtils;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;

public abstract class MobSpawner {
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
        Identifier identifier = new Identifier(string);
        return !StringUtils.isStringEmpty(string) && org.apache.commons.lang3.StringUtils.equals(string, identifier.toString()) ? identifier : null;
    }

    public void setEntityId(@Nullable Identifier identifier) {
        if (identifier != null) {
            this.spawnEntry.getProperties().putString("id", identifier.toString());
        }
    }

    private boolean isNearPlayer() {
        BlockPos blockPos = this.getPos();
        return this.getWorld().isPlayerWithinRange(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (!this.isNearPlayer()) {
            this.lastRotation = this.rotation;
        } else {
            BlockPos blockPos = this.getPos();
            if (this.getWorld().isClient) {
                double d = blockPos.getX() + this.getWorld().random.nextFloat();
                double e = blockPos.getY() + this.getWorld().random.nextFloat();
                double f = blockPos.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().addParticle(ParticleType.SMOKE_NORMAL, d, e, f, 0.0, 0.0, 0.0);
                this.getWorld().addParticle(ParticleType.FLAME, d, e, f, 0.0, 0.0, 0.0);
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
                    NbtList nbtList = nbtCompound.getList("Pos", 6);
                    World world = this.getWorld();
                    int j = nbtList.size();
                    double g = j >= 1
                        ? nbtList.getDouble(0)
                        : blockPos.getX() + (world.random.nextDouble() - world.random.nextDouble()) * this.spawnRange + 0.5;
                    double h = j >= 2 ? nbtList.getDouble(1) : blockPos.getY() + world.random.nextInt(3) - 1;
                    double k = j >= 3
                        ? nbtList.getDouble(2)
                        : blockPos.getZ() + (world.random.nextDouble() - world.random.nextDouble()) * this.spawnRange + 0.5;
                    Entity entity = AnvilChunkStorage.loadEntity(nbtCompound, world, g, h, k, false);
                    if (entity == null) {
                        return;
                    }

                    int l = world.getEntitiesOfType(
                            entity.getClass(),
                            new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1)
                                .expand(this.spawnRange)
                        )
                        .size();
                    if (l >= this.maxNearbyEntities) {
                        this.delay();
                        return;
                    }

                    MobEntity mobEntity = entity instanceof MobEntity ? (MobEntity)entity : null;
                    entity.setPositionAndAngles(entity.x, entity.y, entity.z, world.random.nextFloat() * 360.0F, 0.0F);
                    if (mobEntity == null || mobEntity.canSpawn() && mobEntity.isUnobstructed()) {
                        if (this.spawnEntry.getProperties().getSize() == 1 && this.spawnEntry.getProperties().contains("id", 8) && entity instanceof MobEntity) {
                            ((MobEntity)entity).initialize(world.getLocalDifficulty(new BlockPos(entity)), null);
                        }

                        AnvilChunkStorage.addEntityWithPassengers(entity, world);
                        world.doEvent(2004, blockPos, 0);
                        if (mobEntity != null) {
                            mobEntity.animateSpawn();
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

        NbtCompound nbtCompound2 = nbtCompound.getCompound("SpawnData");
        if (!nbtCompound2.contains("id", 8)) {
            nbtCompound2.putString("id", "Pig");
        }

        this.setSpawnEntry(new MobSpawnerEntry(1, nbtCompound2));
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
            nbtList.addElement(this.spawnEntry.toNbt());
        } else {
            for (MobSpawnerEntry mobSpawnerEntry : this.spawnPotentials) {
                nbtList.addElement(mobSpawnerEntry.toNbt());
            }
        }

        nbtCompound.put("SpawnPotentials", nbtList);
        return nbtCompound;
    }

    @Environment(EnvType.CLIENT)
    public Entity getDisplayEntity() {
        if (this.displayEntity == null) {
            this.displayEntity = AnvilChunkStorage.loadEntity(this.spawnEntry.getProperties(), this.getWorld(), false);
            if (this.spawnEntry.getProperties().getSize() == 1 && this.spawnEntry.getProperties().contains("id", 8) && this.displayEntity instanceof MobEntity) {
                ((MobEntity)this.displayEntity).initialize(this.getWorld().getLocalDifficulty(new BlockPos(this.displayEntity)), null);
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

