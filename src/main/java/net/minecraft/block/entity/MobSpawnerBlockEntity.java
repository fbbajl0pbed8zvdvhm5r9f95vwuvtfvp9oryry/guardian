package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.Box;

public class MobSpawnerBlockEntity extends BlockEntity {
    public int delay = -1;
    private String type;
    private NbtCompound spawnData = null;
    public double rotation;
    public double lastRotation = 0.0;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    @Environment(EnvType.CLIENT)
    private Entity displayEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    public MobSpawnerBlockEntity() {
        this.type = "Pig";
        this.delay = 20;
    }

    @Environment(EnvType.CLIENT)
    public String getType() {
        return this.type;
    }

    public void setType(String var1) {
        this.type = var1;
    }

    public boolean isNearPlayer() {
        return this.world.getNearestPlayer(this.x + 0.5, this.y + 0.5, this.z + 0.5, this.requiredPlayerRange) != null;
    }

    @Override
    public void tick() {
        if (this.isNearPlayer()) {
            if (this.world.isMultiplayer) {
                double var1 = this.x + this.world.random.nextFloat();
                double var3 = this.y + this.world.random.nextFloat();
                double var5 = this.z + this.world.random.nextFloat();
                this.world.addParticle("smoke", var1, var3, var5, 0.0, 0.0, 0.0);
                this.world.addParticle("flame", var1, var3, var5, 0.0, 0.0, 0.0);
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

                for (int var11 = 0; var11 < this.spawnCount; var11++) {
                    Entity var2 = Entities.createSilently(this.type, this.world);
                    if (var2 == null) {
                        return;
                    }

                    int var12 = this.world
                        .getEntitiesOfType(
                            var2.getClass(),
                            Box.getPool()
                                .create(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1)
                                .grown(this.spawnRange * 2, 4.0, this.spawnRange * 2)
                        )
                        .size();
                    if (var12 >= this.maxNearbyEntities) {
                        this.delay();
                        return;
                    }

                    if (var2 != null) {
                        double var4 = this.x + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.spawnRange;
                        double var6 = this.y + this.world.random.nextInt(3) - 1;
                        double var8 = this.z + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.spawnRange;
                        MobEntity var10 = var2 instanceof MobEntity ? (MobEntity)var2 : null;
                        var2.setPositionAndAngles(var4, var6, var8, this.world.random.nextFloat() * 360.0F, 0.0F);
                        if (var10 == null || var10.canSpawn()) {
                            this.prepareEntityForSpawning(var2);
                            this.world.addEntity(var2);
                            this.world.doEvent(2004, this.x, this.y, this.z, 0);
                            if (var10 != null) {
                                var10.animateSpawn();
                            }

                            this.delay();
                        }
                    }
                }
            }

            super.tick();
        }
    }

    public void prepareEntityForSpawning(Entity var1) {
        if (this.spawnData != null) {
            NbtCompound var2 = new NbtCompound();
            var1.writeNbt(var2);

            for (NbtElement var4 : this.spawnData.getValues()) {
                var2.put(var4.getName(), var4.copy());
            }

            var1.readNbt(var2);
        } else if (var1 instanceof MobEntity && var1.world != null) {
            ((MobEntity)var1).setEntityVariety();
        }
    }

    private void delay() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.delay = this.minSpawnDelay;
        } else {
            this.delay = this.minSpawnDelay + this.world.random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        this.world.addBlockEvent(this.x, this.y, this.z, this.getBlock().id, 1, 0);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.type = var1.getString("EntityId");
        this.delay = var1.getShort("Delay");
        if (var1.contains("SpawnData")) {
            this.spawnData = var1.getCompound("SpawnData");
        } else {
            this.spawnData = null;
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
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putString("EntityId", this.type);
        var1.putShort("Delay", (short)this.delay);
        var1.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        var1.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        var1.putShort("SpawnCount", (short)this.spawnCount);
        var1.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        var1.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        var1.putShort("SpawnRange", (short)this.spawnRange);
        if (this.spawnData != null) {
            var1.putCompound("SpawnData", this.spawnData);
        }
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdatePacket(this.x, this.y, this.z, 1, var1);
    }

    @Environment(EnvType.CLIENT)
    public Entity getDisplayEntity() {
        if (this.displayEntity == null) {
            Entity var1 = Entities.createSilently(this.getType(), null);
            this.prepareEntityForSpawning(var1);
            this.displayEntity = var1;
        }

        return this.displayEntity;
    }

    @Override
    public void doEvent(int var1, int var2) {
        if (var1 == 1 && this.world.isMultiplayer) {
            this.delay = this.minSpawnDelay;
        }
    }
}

