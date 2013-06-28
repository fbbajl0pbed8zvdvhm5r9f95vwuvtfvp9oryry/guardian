package net.minecraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public abstract class SpawnerBlockEntityBehavior {
    public int spawnDelay = 20;
    private String entityId = "Pig";
    private List spawnPotentials;
    private SpawnerBlockEntityBehaviorEntry field_6216;
    public double mobAngleNext;
    public double mobAngle;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity renderedEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    public String getEntityId() {
        if (this.method_5484() == null) {
            if (this.entityId.equals("Minecart")) {
                this.entityId = "MinecartRideable";
            }

            return this.entityId;
        } else {
            return this.method_5484().field_6225;
        }
    }

    public void setEntityId(String var1) {
        this.entityId = var1;
    }

    public boolean isPlayerInRange() {
        return this.getWorld().getClosestPlayer(this.getX() + 0.5, this.getY() + 0.5, this.getZ() + 0.5, this.requiredPlayerRange) != null;
    }

    public void tick() {
        if (this.isPlayerInRange()) {
            if (this.getWorld().isClient) {
                double var1 = this.getX() + this.getWorld().random.nextFloat();
                double var3 = this.getY() + this.getWorld().random.nextFloat();
                double var5 = this.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().spawnParticle("smoke", var1, var3, var5, 0.0, 0.0, 0.0);
                this.getWorld().spawnParticle("flame", var1, var3, var5, 0.0, 0.0, 0.0);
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

                boolean var12 = false;

                for (int var2 = 0; var2 < this.spawnCount; var2++) {
                    Entity var13 = EntityType.createInstanceFromName(this.getEntityId(), this.getWorld());
                    if (var13 == null) {
                        return;
                    }

                    int var4 = this.getWorld()
                        .getEntitiesInBox(
                            var13.getClass(),
                            Box.getLocalPool()
                                .getOrCreate(this.getX(), this.getY(), this.getZ(), this.getX() + 1, this.getY() + 1, this.getZ() + 1)
                                .expand(this.spawnRange * 2, 4.0, this.spawnRange * 2)
                        )
                        .size();
                    if (var4 >= this.maxNearbyEntities) {
                        this.updateSpawns();
                        return;
                    }

                    double var14 = this.getX() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange;
                    double var7 = this.getY() + this.getWorld().random.nextInt(3) - 1;
                    double var9 = this.getZ() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange;
                    MobEntity var11 = var13 instanceof MobEntity ? (MobEntity)var13 : null;
                    var13.refreshPositionAndAngles(var14, var7, var9, this.getWorld().random.nextFloat() * 360.0F, 0.0F);
                    if (var11 == null || var11.canSpawn()) {
                        this.method_5473(var13);
                        this.getWorld().dispatchEvent(2004, this.getX(), this.getY(), this.getZ(), 0);
                        if (var11 != null) {
                            var11.playSpawnEffects();
                        }

                        var12 = true;
                    }
                }

                if (var12) {
                    this.updateSpawns();
                }
            }
        }
    }

    public Entity method_5473(Entity var1) {
        if (this.method_5484() != null) {
            NbtCompound var2 = new NbtCompound();
            var1.saveToNbt(var2);

            for (NbtElement var4 : this.method_5484().field_6224.values()) {
                var2.put(var4.getName(), var4.copy());
            }

            var1.fromNbt(var2);
            if (var1.world != null) {
                var1.world.spawnEntity(var1);
            }

            Entity var9 = var1;

            while (var2.contains("Riding")) {
                NbtCompound var10 = var2.getCompound("Riding");
                Entity var5 = EntityType.createInstanceFromName(var10.getString("id"), var1.world);
                if (var5 != null) {
                    NbtCompound var6 = new NbtCompound();
                    var5.saveToNbt(var6);

                    for (NbtElement var8 : var10.values()) {
                        var6.put(var8.getName(), var8.copy());
                    }

                    var5.fromNbt(var6);
                    var5.refreshPositionAndAngles(var9.x, var9.y, var9.z, var9.yaw, var9.pitch);
                    if (var1.world != null) {
                        var1.world.spawnEntity(var5);
                    }

                    var9.startRiding(var5);
                }

                var9 = var5;
                var2 = var10;
            }
        } else if (var1 instanceof LivingEntity && var1.world != null) {
            ((MobEntity)var1).method_6156(null);
            this.getWorld().spawnEntity(var1);
        }

        return var1;
    }

    private void updateSpawns() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
            this.setSpawnData((SpawnerBlockEntityBehaviorEntry)Weighting.getRandom(this.getWorld().random, this.spawnPotentials));
        }

        this.sendStatus(1);
    }

    public void deserialize(NbtCompound var1) {
        this.entityId = var1.getString("EntityId");
        this.spawnDelay = var1.getShort("Delay");
        if (var1.contains("SpawnPotentials")) {
            this.spawnPotentials = new ArrayList();
            NbtList var2 = var1.getList("SpawnPotentials");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.spawnPotentials.add(new SpawnerBlockEntityBehaviorEntry(this, (NbtCompound)var2.getItem(var3)));
            }
        } else {
            this.spawnPotentials = null;
        }

        if (var1.contains("SpawnData")) {
            this.setSpawnData(new SpawnerBlockEntityBehaviorEntry(this, var1.getCompound("SpawnData"), this.entityId));
        } else {
            this.setSpawnData(null);
        }

        if (var1.contains("MinSpawnDelay")) {
            this.minSpawnDelay = var1.getShort("MinSpawnDelay");
            this.maxSpawnDelay = var1.getShort("MaxSpawnDelay");
            this.spawnCount = var1.getShort("SpawnCount");
        }

        if (var1.contains("MaxNearbyEntities")) {
            this.maxNearbyEntities = var1.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = var1.getShort("RequiredPlayerRange");
        }

        if (var1.contains("SpawnRange")) {
            this.spawnRange = var1.getShort("SpawnRange");
        }

        if (this.getWorld() != null && this.getWorld().isClient) {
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
            var1.put("SpawnData", (NbtCompound)this.method_5484().field_6224.copy());
        }

        if (this.method_5484() != null || this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
            NbtList var2 = new NbtList();
            if (this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
                for (SpawnerBlockEntityBehaviorEntry var4 : this.spawnPotentials) {
                    var2.addItem(var4.toCompoundTag());
                }
            } else {
                var2.addItem(this.method_5484().toCompoundTag());
            }

            var1.put("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity method_5483() {
        if (this.renderedEntity == null) {
            Entity var1 = EntityType.createInstanceFromName(this.getEntityId(), null);
            var1 = this.method_5473(var1);
            this.renderedEntity = var1;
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

    public SpawnerBlockEntityBehaviorEntry method_5484() {
        return this.field_6216;
    }

    public void setSpawnData(SpawnerBlockEntityBehaviorEntry var1) {
        this.field_6216 = var1;
    }

    public abstract void sendStatus(int status);

    public abstract World getWorld();

    public abstract int getX();

    public abstract int getY();

    public abstract int getZ();
}

