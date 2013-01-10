package net.minecraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.Box;

public class MobSpawnerBlockEntity extends BlockEntity {
    public int delay = -1;
    private String type;
    private List spawnPotentials = null;
    private MobSpawnerBlockEntity__Entry nextEntry = null;
    public double rotation;
    public double lastRotation = 0.0;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity displayEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    public MobSpawnerBlockEntity() {
        this.type = "Pig";
        this.delay = 20;
    }

    public String getType() {
        if (this.nextEntry == null) {
            if (this.type.equals("Minecart")) {
                this.type = "MinecartRideable";
            }

            return this.type;
        } else {
            return this.nextEntry.type;
        }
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

                boolean var12 = false;

                for (int var2 = 0; var2 < this.spawnCount; var2++) {
                    Entity var13 = Entities.createSilently(this.getType(), this.world);
                    if (var13 == null) {
                        return;
                    }

                    int var4 = this.world
                        .getEntitiesOfType(
                            var13.getClass(),
                            Box.getPool()
                                .create(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1)
                                .grown(this.spawnRange * 2, 4.0, this.spawnRange * 2)
                        )
                        .size();
                    if (var4 >= this.maxNearbyEntities) {
                        this.delay();
                        return;
                    }

                    if (var13 != null) {
                        double var15 = this.x + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.spawnRange;
                        double var7 = this.y + this.world.random.nextInt(3) - 1;
                        double var9 = this.z + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.spawnRange;
                        MobEntity var11 = var13 instanceof MobEntity ? (MobEntity)var13 : null;
                        var13.setPositionAndAngles(var15, var7, var9, this.world.random.nextFloat() * 360.0F, 0.0F);
                        if (var11 == null || var11.canSpawn()) {
                            var13 = this.prepareEntityForSpawning(var13);
                            this.world.addEntity(var13);
                            this.world.doEvent(2004, this.x, this.y, this.z, 0);
                            if (var11 != null) {
                                var11.animateSpawn();
                            }

                            var12 = true;
                        }
                    }
                }

                if (var12) {
                    this.delay();
                }
            }

            super.tick();
        }
    }

    public Entity prepareEntityForSpawning(Entity var1) {
        if (this.nextEntry != null) {
            NbtCompound var2 = new NbtCompound();
            var1.writeNbt(var2);

            for (NbtElement var4 : this.nextEntry.properties.getValues()) {
                var2.put(var4.getName(), var4.copy());
            }

            var1.readNbt(var2);
        } else if (var1 instanceof MobEntity && var1.world != null) {
            ((MobEntity)var1).setEntityVariety();
        }

        return var1;
    }

    private void delay() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.delay = this.minSpawnDelay;
        } else {
            this.delay = this.minSpawnDelay + this.world.random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
            this.nextEntry = (MobSpawnerBlockEntity__Entry)WeightedPicker.pick(this.world.random, this.spawnPotentials);
            this.world.notifyBlockChanged(this.x, this.y, this.z);
        }

        this.world.addBlockEvent(this.x, this.y, this.z, this.getBlock().id, 1, 0);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.type = var1.getString("EntityId");
        this.delay = var1.getShort("Delay");
        if (var1.contains("SpawnPotentials")) {
            this.spawnPotentials = new ArrayList();
            NbtList var2 = var1.getList("SpawnPotentials");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.spawnPotentials.add(new MobSpawnerBlockEntity__Entry(this, (NbtCompound)var2.get(var3)));
            }
        } else {
            this.spawnPotentials = null;
        }

        if (var1.contains("SpawnData")) {
            this.nextEntry = new MobSpawnerBlockEntity__Entry(this, var1.getCompound("SpawnData"), this.type);
        } else {
            this.nextEntry = null;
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

        if (this.world != null && this.world.isMultiplayer) {
            this.displayEntity = null;
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putString("EntityId", this.getType());
        var1.putShort("Delay", (short)this.delay);
        var1.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        var1.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        var1.putShort("SpawnCount", (short)this.spawnCount);
        var1.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        var1.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        var1.putShort("SpawnRange", (short)this.spawnRange);
        if (this.nextEntry != null) {
            var1.putCompound("SpawnData", (NbtCompound)this.nextEntry.properties.copy());
        }

        if (this.nextEntry != null || this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
            NbtList var2 = new NbtList();
            if (this.spawnPotentials != null && this.spawnPotentials.size() > 0) {
                for (MobSpawnerBlockEntity__Entry var4 : this.spawnPotentials) {
                    var2.addElement(var4.toNbt());
                }
            } else {
                var2.addElement(this.nextEntry.toNbt());
            }

            var1.put("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity getDisplayEntity() {
        if (this.displayEntity == null) {
            Entity var1 = Entities.createSilently(this.getType(), null);
            var1 = this.prepareEntityForSpawning(var1);
            this.displayEntity = var1;
        }

        return this.displayEntity;
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        var1.remove("SpawnPotentials");
        return new BlockEntityUpdatePacket(this.x, this.y, this.z, 1, var1);
    }

    @Override
    public void doEvent(int var1, int var2) {
        if (var1 == 1 && this.world.isMultiplayer) {
            this.delay = this.minSpawnDelay;
        }
    }
}

