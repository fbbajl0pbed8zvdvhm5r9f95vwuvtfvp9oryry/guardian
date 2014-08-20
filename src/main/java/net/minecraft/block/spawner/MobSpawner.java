package net.minecraft.block.spawner;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public abstract class MobSpawner {
    private int delay = 20;
    private String type = "Pig";
    private final List spawnPotentials = Lists.newArrayList();
    private MobSpawner__Entry nextEntry;
    private double rotation;
    private double lastRotation;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    private Entity displayEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    private String getType() {
        if (this.getNextEntry() == null) {
            if (this.type.equals("Minecart")) {
                this.type = "MinecartRideable";
            }

            return this.type;
        } else {
            return MobSpawner__Entry.m_82369578(this.getNextEntry());
        }
    }

    public void setType(String var1) {
        this.type = var1;
    }

    private boolean isNearPlayer() {
        BlockPos var1 = this.getPos();
        return this.getWorld().isPlayerWithinRange(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (this.isNearPlayer()) {
            BlockPos var1 = this.getPos();
            if (this.getWorld().isClient) {
                double var2 = var1.getX() + this.getWorld().random.nextFloat();
                double var4 = var1.getY() + this.getWorld().random.nextFloat();
                double var6 = var1.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().addParticle(ParticleType.SMOKE_NORMAL, var2, var4, var6, 0.0, 0.0, 0.0);
                this.getWorld().addParticle(ParticleType.FLAME, var2, var4, var6, 0.0, 0.0, 0.0);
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

                boolean var13 = false;

                for (int var3 = 0; var3 < this.spawnCount; var3++) {
                    Entity var14 = Entities.createSilently(this.getType(), this.getWorld());
                    if (var14 == null) {
                        return;
                    }

                    int var5 = this.getWorld()
                        .getEntitiesOfType(
                            var14.getClass(),
                            new Box(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1, var1.getY() + 1, var1.getZ() + 1)
                                .grown(this.spawnRange, this.spawnRange, this.spawnRange)
                        )
                        .size();
                    if (var5 >= this.maxNearbyEntities) {
                        this.delay();
                        return;
                    }

                    double var15 = var1.getX() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    double var8 = var1.getY() + this.getWorld().random.nextInt(3) - 1;
                    double var10 = var1.getZ() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    MobEntity var12 = var14 instanceof MobEntity ? (MobEntity)var14 : null;
                    var14.setPositionAndAngles(var15, var8, var10, this.getWorld().random.nextFloat() * 360.0F, 0.0F);
                    if (var12 == null || var12.canSpawn() && var12.isUnobstructed()) {
                        this.prepareEntityForSpawning(var14, true);
                        this.getWorld().doEvent(2004, var1, 0);
                        if (var12 != null) {
                            var12.animateSpawn();
                        }

                        var13 = true;
                    }
                }

                if (var13) {
                    this.delay();
                }
            }
        }
    }

    private Entity prepareEntityForSpawning(Entity var1, boolean var2) {
        if (this.getNextEntry() != null) {
            NbtCompound var3 = new NbtCompound();
            var1.writeNbtIfNotMount(var3);

            for (String var5 : MobSpawner__Entry.m_58044313(this.getNextEntry()).getKeys()) {
                NbtElement var6 = MobSpawner__Entry.m_58044313(this.getNextEntry()).get(var5);
                var3.put(var5, var6.copy());
            }

            var1.readNbt(var3);
            if (var1.world != null && var2) {
                var1.world.addEntity(var1);
            }

            Entity var11 = var1;

            while (var3.contains("Riding", 10)) {
                NbtCompound var12 = var3.getCompound("Riding");
                Entity var13 = Entities.createSilently(var12.getString("id"), var1.world);
                if (var13 != null) {
                    NbtCompound var7 = new NbtCompound();
                    var13.writeNbtIfNotMount(var7);

                    for (String var9 : var12.getKeys()) {
                        NbtElement var10 = var12.get(var9);
                        var7.put(var9, var10.copy());
                    }

                    var13.readNbt(var7);
                    var13.setPositionAndAngles(var11.x, var11.y, var11.z, var11.yaw, var11.pitch);
                    if (var1.world != null && var2) {
                        var1.world.addEntity(var13);
                    }

                    var11.startRiding(var13);
                }

                var11 = var13;
                var3 = var12;
            }
        } else if (var1 instanceof LivingEntity && var1.world != null && var2) {
            ((MobEntity)var1).initialize(var1.world.getLocalDifficulty(new BlockPos(var1)), null);
            var1.world.addEntity(var1);
        }

        return var1;
    }

    private void delay() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.delay = this.minSpawnDelay;
        } else {
            this.delay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (this.spawnPotentials.size() > 0) {
            this.setNextEntry((MobSpawner__Entry)WeightedPicker.pick(this.getWorld().random, this.spawnPotentials));
        }

        this.broacastEvent(1);
    }

    public void readNbt(NbtCompound var1) {
        this.type = var1.getString("EntityId");
        this.delay = var1.getShort("Delay");
        this.spawnPotentials.clear();
        if (var1.contains("SpawnPotentials", 9)) {
            NbtList var2 = var1.getList("SpawnPotentials", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.spawnPotentials.add(new MobSpawner__Entry(this, var2.getCompound(var3)));
            }
        }

        if (var1.contains("SpawnData", 10)) {
            this.setNextEntry(new MobSpawner__Entry(this, var1.getCompound("SpawnData"), this.type));
        } else {
            this.setNextEntry(null);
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
            this.displayEntity = null;
        }
    }

    public void writeNbt(NbtCompound var1) {
        var1.putString("EntityId", this.getType());
        var1.putShort("Delay", (short)this.delay);
        var1.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
        var1.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
        var1.putShort("SpawnCount", (short)this.spawnCount);
        var1.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        var1.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        var1.putShort("SpawnRange", (short)this.spawnRange);
        if (this.getNextEntry() != null) {
            var1.put("SpawnData", MobSpawner__Entry.m_58044313(this.getNextEntry()).copy());
        }

        if (this.getNextEntry() != null || this.spawnPotentials.size() > 0) {
            NbtList var2 = new NbtList();
            if (this.spawnPotentials.size() > 0) {
                for (MobSpawner__Entry var4 : this.spawnPotentials) {
                    var2.addElement(var4.toNbt());
                }
            } else {
                var2.addElement(this.getNextEntry().toNbt());
            }

            var1.put("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity getDisplayEntity(World var1) {
        if (this.displayEntity == null) {
            Entity var2 = Entities.createSilently(this.getType(), var1);
            if (var2 != null) {
                var2 = this.prepareEntityForSpawning(var2, false);
                this.displayEntity = var2;
            }
        }

        return this.displayEntity;
    }

    public boolean doEvent(int var1) {
        if (var1 == 1 && this.getWorld().isClient) {
            this.delay = this.minSpawnDelay;
            return true;
        } else {
            return false;
        }
    }

    private MobSpawner__Entry getNextEntry() {
        return this.nextEntry;
    }

    public void setNextEntry(MobSpawner__Entry var1) {
        this.nextEntry = var1;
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

