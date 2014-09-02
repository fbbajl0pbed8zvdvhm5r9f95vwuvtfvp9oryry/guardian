package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public abstract class SpawnerBlockEntityBehavior {
    private int spawnDelay = 20;
    private String entityId = "Pig";
    private final List spawnPotentials = Lists.newArrayList();
    private SpawnerBlockEntityBehaviorEntry field_6216;
    private double mobAngleNext;
    private double mobAngle;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity renderedEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    private String getEntityId() {
        if (this.method_5484() == null) {
            if (this.entityId.equals("Minecart")) {
                this.entityId = "MinecartRideable";
            }

            return this.entityId;
        } else {
            return SpawnerBlockEntityBehaviorEntry.method_8465(this.method_5484());
        }
    }

    public void setEntityId(String var1) {
        this.entityId = var1;
    }

    private boolean isPlayerInRange() {
        BlockPos var1 = this.getPos();
        return this.getWorld().isPlayerInRange(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (this.isPlayerInRange()) {
            BlockPos var1 = this.getPos();
            if (this.getWorld().isClient) {
                double var2 = var1.getX() + this.getWorld().random.nextFloat();
                double var4 = var1.getY() + this.getWorld().random.nextFloat();
                double var6 = var1.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().addParticle(ParticleType.SMOKE, var2, var4, var6, 0.0, 0.0, 0.0);
                this.getWorld().addParticle(ParticleType.FIRE, var2, var4, var6, 0.0, 0.0, 0.0);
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

                boolean var13 = false;

                for (int var3 = 0; var3 < this.spawnCount; var3++) {
                    Entity var14 = EntityType.createInstanceFromName(this.getEntityId(), this.getWorld());
                    if (var14 == null) {
                        return;
                    }

                    int var5 = this.getWorld()
                        .getEntitiesInBox(
                            var14.getClass(),
                            new Box(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1, var1.getY() + 1, var1.getZ() + 1)
                                .expand(this.spawnRange, this.spawnRange, this.spawnRange)
                        )
                        .size();
                    if (var5 >= this.maxNearbyEntities) {
                        this.updateSpawns();
                        return;
                    }

                    double var15 = var1.getX() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    double var8 = var1.getY() + this.getWorld().random.nextInt(3) - 1;
                    double var10 = var1.getZ() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    MobEntity var12 = var14 instanceof MobEntity ? (MobEntity)var14 : null;
                    var14.refreshPositionAndAngles(var15, var8, var10, this.getWorld().random.nextFloat() * 360.0F, 0.0F);
                    if (var12 == null || var12.canSpawn() && var12.hasNoSpawnCollisions()) {
                        this.spawnEntity(var14, true);
                        this.getWorld().syncGlobalEvent(2004, var1, 0);
                        if (var12 != null) {
                            var12.playSpawnEffects();
                        }

                        var13 = true;
                    }
                }

                if (var13) {
                    this.updateSpawns();
                }
            }
        }
    }

    private Entity spawnEntity(Entity var1, boolean var2) {
        if (this.method_5484() != null) {
            NbtCompound var3 = new NbtCompound();
            var1.saveToNbt(var3);

            for (String var5 : SpawnerBlockEntityBehaviorEntry.method_8466(this.method_5484()).getKeys()) {
                NbtElement var6 = SpawnerBlockEntityBehaviorEntry.method_8466(this.method_5484()).get(var5);
                var3.put(var5, var6.copy());
            }

            var1.fromNbt(var3);
            if (var1.world != null && var2) {
                var1.world.spawnEntity(var1);
            }

            Entity var11 = var1;

            while (var3.contains("Riding", 10)) {
                NbtCompound var12 = var3.getCompound("Riding");
                Entity var13 = EntityType.createInstanceFromName(var12.getString("id"), var1.world);
                if (var13 != null) {
                    NbtCompound var7 = new NbtCompound();
                    var13.saveToNbt(var7);

                    for (String var9 : var12.getKeys()) {
                        NbtElement var10 = var12.get(var9);
                        var7.put(var9, var10.copy());
                    }

                    var13.fromNbt(var7);
                    var13.refreshPositionAndAngles(var11.x, var11.y, var11.z, var11.yaw, var11.pitch);
                    if (var1.world != null && var2) {
                        var1.world.spawnEntity(var13);
                    }

                    var11.startRiding(var13);
                }

                var11 = var13;
                var3 = var12;
            }
        } else if (var1 instanceof LivingEntity && var1.world != null && var2) {
            ((MobEntity)var1).initialize(var1.world.getLocalDifficulty(new BlockPos(var1)), null);
            var1.world.spawnEntity(var1);
        }

        return var1;
    }

    private void updateSpawns() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (this.spawnPotentials.size() > 0) {
            this.setSpawnData((SpawnerBlockEntityBehaviorEntry)Weighting.method_10887(this.getWorld().random, this.spawnPotentials));
        }

        this.sendStatus(1);
    }

    public void deserialize(NbtCompound var1) {
        this.entityId = var1.getString("EntityId");
        this.spawnDelay = var1.getShort("Delay");
        this.spawnPotentials.clear();
        if (var1.contains("SpawnPotentials", 9)) {
            NbtList var2 = var1.getList("SpawnPotentials", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.spawnPotentials.add(new SpawnerBlockEntityBehaviorEntry(this, var2.getCompound(var3)));
            }
        }

        if (var1.contains("SpawnData", 10)) {
            this.setSpawnData(new SpawnerBlockEntityBehaviorEntry(this, var1.getCompound("SpawnData"), this.entityId));
        } else {
            this.setSpawnData(null);
        }

        if (var1.contains("MinSpawnDelay", 99)) {
            this.minSpawnDelay = var1.getShort("MinSpawnDelay");
            this.maxSpawnDelay = var1.getShort("MaxSpawnDelay");
            this.spawnCount = var1.getShort("SpawnCount");
        }

        if (var1.contains("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = var1.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = var1.getShort("RequiredPlayerRange");
        }

        if (var1.contains("SpawnRange", 99)) {
            this.spawnRange = var1.getShort("SpawnRange");
        }

        if (this.getWorld() != null) {
            this.renderedEntity = null;
        }
    }

    public void serialize(NbtCompound var1) {
        var1.putString("EntityId", this.getEntityId());
        var1.putShort("Delay", (short)this.spawnDelay);
        var1.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        var1.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        var1.putShort("SpawnCount", (short)this.spawnCount);
        var1.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        var1.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        var1.putShort("SpawnRange", (short)this.spawnRange);
        if (this.method_5484() != null) {
            var1.put("SpawnData", SpawnerBlockEntityBehaviorEntry.method_8466(this.method_5484()).copy());
        }

        if (this.method_5484() != null || this.spawnPotentials.size() > 0) {
            NbtList var2 = new NbtList();
            if (this.spawnPotentials.size() > 0) {
                for (SpawnerBlockEntityBehaviorEntry var4 : this.spawnPotentials) {
                    var2.add(var4.toCompoundTag());
                }
            } else {
                var2.add(this.method_5484().toCompoundTag());
            }

            var1.put("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity getRenderedEntity(World var1) {
        if (this.renderedEntity == null) {
            Entity var2 = EntityType.createInstanceFromName(this.getEntityId(), var1);
            if (var2 != null) {
                var2 = this.spawnEntity(var2, false);
                this.renderedEntity = var2;
            }
        }

        return this.renderedEntity;
    }

    public boolean handleStatus(int var1) {
        if (var1 == 1 && this.getWorld().isClient) {
            this.spawnDelay = this.minSpawnDelay;
            return true;
        } else {
            return false;
        }
    }

    private SpawnerBlockEntityBehaviorEntry method_5484() {
        return this.field_6216;
    }

    public void setSpawnData(SpawnerBlockEntityBehaviorEntry var1) {
        this.field_6216 = var1;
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

