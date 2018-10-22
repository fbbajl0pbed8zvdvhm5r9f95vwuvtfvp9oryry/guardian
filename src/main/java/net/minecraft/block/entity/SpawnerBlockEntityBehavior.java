package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4342;
import net.minecraft.class_4374;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ThreadedAnvilChunkStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class SpawnerBlockEntityBehavior {
    private static final Logger field_17485 = LogManager.getLogger();
    private int spawnDelay = 20;
    private final List<SpawnerBlockEntityBehaviorEntry> spawnPotentials = Lists.newArrayList();
    private SpawnerBlockEntityBehaviorEntry entry = new SpawnerBlockEntityBehaviorEntry();
    private double mobAngleNext;
    private double mobAngle;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity renderedEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    @Nullable
    private Identifier getSpawnedEntityIdentifier() {
        String string = this.entry.getCompoundTag().getString("id");

        try {
            return ChatUtil.isEmpty(string) ? null : new Identifier(string);
        } catch (class_4374 runtimeException) {
            BlockPos blockPos = this.getPos();
            field_17485.warn(
                "Invalid entity id '{}' at spawner {}:[{},{},{}]",
                string,
                this.getWorld().dimension.method_11789(),
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ()
            );
            return null;
        }
    }

    public void method_16278(EntityType<?> entityType) {
        this.entry.getCompoundTag().putString("id", Registry.ENTITY_TYPE.getId(entityType).toString());
    }

    private boolean isPlayerInRange() {
        BlockPos blockPos = this.getPos();
        return this.getWorld().method_16331(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (!this.isPlayerInRange()) {
            this.mobAngle = this.mobAngleNext;
        } else {
            BlockPos blockPos = this.getPos();
            if (this.getWorld().isClient) {
                double d = blockPos.getX() + this.getWorld().random.nextFloat();
                double e = blockPos.getY() + this.getWorld().random.nextFloat();
                double f = blockPos.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().method_16343(class_4342.field_21363, d, e, f, 0.0, 0.0, 0.0);
                this.getWorld().method_16343(class_4342.field_21399, d, e, f, 0.0, 0.0, 0.0);
                if (this.spawnDelay > 0) {
                    this.spawnDelay--;
                }

                this.mobAngle = this.mobAngleNext;
                this.mobAngleNext = (this.mobAngleNext + 1000.0F / (this.spawnDelay + 200.0F)) % 360.0;
            } else {
                if (this.spawnDelay == -1) {
                    this.updateSpawns();
                }

                if (this.spawnDelay > 0) {
                    this.spawnDelay--;
                    return;
                }

                boolean bl = false;

                for (int i = 0; i < this.spawnCount; i++) {
                    NbtCompound nbtCompound = this.entry.getCompoundTag();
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
                    Entity entity = ThreadedAnvilChunkStorage.method_11782(nbtCompound, world, g, h, k, false);
                    if (entity == null) {
                        this.updateSpawns();
                        return;
                    }

                    int l = world.getEntitiesInBox(
                            entity.getClass(),
                            new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1)
                                .expand(this.spawnRange)
                        )
                        .size();
                    if (l >= this.maxNearbyEntities) {
                        this.updateSpawns();
                        return;
                    }

                    MobEntity mobEntity = entity instanceof MobEntity ? (MobEntity)entity : null;
                    entity.refreshPositionAndAngles(entity.x, entity.y, entity.z, world.random.nextFloat() * 360.0F, 0.0F);
                    if (mobEntity == null || mobEntity.method_15652(world, true) && mobEntity.hasNoSpawnCollisions()) {
                        if (this.entry.getCompoundTag().getSize() == 1 && this.entry.getCompoundTag().contains("id", 8) && entity instanceof MobEntity) {
                            ((MobEntity)entity).initialize(world.method_8482(new BlockPos(entity)), null, null);
                        }

                        ThreadedAnvilChunkStorage.method_11785(entity, world);
                        world.syncGlobalEvent(2004, blockPos, 0);
                        if (mobEntity != null) {
                            mobEntity.playSpawnEffects();
                        }

                        bl = true;
                    }
                }

                if (bl) {
                    this.updateSpawns();
                }
            }
        }
    }

    private void updateSpawns() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (!this.spawnPotentials.isEmpty()) {
            this.setSpawnData(Weighting.getRandom(this.getWorld().random, this.spawnPotentials));
        }

        this.sendStatus(1);
    }

    public void deserialize(NbtCompound nbt) {
        this.spawnDelay = nbt.getShort("Delay");
        this.spawnPotentials.clear();
        if (nbt.contains("SpawnPotentials", 9)) {
            NbtList nbtList = nbt.getList("SpawnPotentials", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                this.spawnPotentials.add(new SpawnerBlockEntityBehaviorEntry(nbtList.getCompound(i)));
            }
        }

        if (nbt.contains("SpawnData", 10)) {
            this.setSpawnData(new SpawnerBlockEntityBehaviorEntry(1, nbt.getCompound("SpawnData")));
        } else if (!this.spawnPotentials.isEmpty()) {
            this.setSpawnData(Weighting.getRandom(this.getWorld().random, this.spawnPotentials));
        }

        if (nbt.contains("MinSpawnDelay", 99)) {
            this.minSpawnDelay = nbt.getShort("MinSpawnDelay");
            this.maxSpawnDelay = nbt.getShort("MaxSpawnDelay");
            this.spawnCount = nbt.getShort("SpawnCount");
        }

        if (nbt.contains("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = nbt.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = nbt.getShort("RequiredPlayerRange");
        }

        if (nbt.contains("SpawnRange", 99)) {
            this.spawnRange = nbt.getShort("SpawnRange");
        }

        if (this.getWorld() != null) {
            this.renderedEntity = null;
        }
    }

    public NbtCompound toTag(NbtCompound tag) {
        Identifier identifier = this.getSpawnedEntityIdentifier();
        if (identifier == null) {
            return tag;
        }

        tag.putShort("Delay", (short)this.spawnDelay);
        tag.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        tag.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        tag.putShort("SpawnCount", (short)this.spawnCount);
        tag.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        tag.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        tag.putShort("SpawnRange", (short)this.spawnRange);
        tag.put("SpawnData", this.entry.getCompoundTag().copy());
        NbtList nbtList = new NbtList();
        if (this.spawnPotentials.isEmpty()) {
            nbtList.add(this.entry.toCompoundTag());
        } else {
            for (SpawnerBlockEntityBehaviorEntry spawnerBlockEntityBehaviorEntry : this.spawnPotentials) {
                nbtList.add(spawnerBlockEntityBehaviorEntry.toCompoundTag());
            }
        }

        tag.put("SpawnPotentials", nbtList);
        return tag;
    }

    @Environment(EnvType.CLIENT)
    public Entity method_11473() {
        if (this.renderedEntity == null) {
            this.renderedEntity = ThreadedAnvilChunkStorage.method_11784(this.entry.getCompoundTag(), this.getWorld(), false);
            if (this.entry.getCompoundTag().getSize() == 1 && this.entry.getCompoundTag().contains("id", 8) && this.renderedEntity instanceof MobEntity) {
                ((MobEntity)this.renderedEntity).initialize(this.getWorld().method_8482(new BlockPos(this.renderedEntity)), null, null);
            }
        }

        return this.renderedEntity;
    }

    public boolean handleStatus(int status) {
        if (status == 1 && this.getWorld().isClient) {
            this.spawnDelay = this.minSpawnDelay;
            return true;
        } else {
            return false;
        }
    }

    public void setSpawnData(SpawnerBlockEntityBehaviorEntry data) {
        this.entry = data;
    }

    public abstract void sendStatus(int status);

    public abstract World getWorld();

    public abstract BlockPos getPos();

    @Environment(EnvType.CLIENT)
    public double method_8463() {
        return this.mobAngleNext;
    }

    @Environment(EnvType.CLIENT)
    public double method_8464() {
        return this.mobAngle;
    }
}

