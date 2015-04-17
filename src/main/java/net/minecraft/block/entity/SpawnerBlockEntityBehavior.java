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
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public abstract class SpawnerBlockEntityBehavior {
    private int spawnDelay = 20;
    private String entityId = "Pig";
    private final List<SpawnerBlockEntityBehavior.SpawnEntry> spawnPotentials = Lists.newArrayList();
    private SpawnerBlockEntityBehavior.SpawnEntry spawnEntry;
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
        if (this.setSpawnEntry() == null) {
            if (this.entityId != null && this.entityId.equals("Minecart")) {
                this.entityId = "MinecartRideable";
            }

            return this.entityId;
        } else {
            return this.setSpawnEntry().entityName;
        }
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    private boolean isPlayerInRange() {
        BlockPos blockPos = this.getPos();
        return this.getWorld().isPlayerInRange(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, this.requiredPlayerRange);
    }

    public void tick() {
        if (this.isPlayerInRange()) {
            BlockPos blockPos = this.getPos();
            if (this.getWorld().isClient) {
                double d = blockPos.getX() + this.getWorld().random.nextFloat();
                double e = blockPos.getY() + this.getWorld().random.nextFloat();
                double f = blockPos.getZ() + this.getWorld().random.nextFloat();
                this.getWorld().addParticle(ParticleType.SMOKE, d, e, f, 0.0, 0.0, 0.0);
                this.getWorld().addParticle(ParticleType.FIRE, d, e, f, 0.0, 0.0, 0.0);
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
                    Entity entity = EntityType.createInstanceFromName(this.getEntityId(), this.getWorld());
                    if (entity == null) {
                        return;
                    }

                    int j = this.getWorld()
                        .getEntitiesInBox(
                            entity.getClass(),
                            new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1)
                                .expand(this.spawnRange, this.spawnRange, this.spawnRange)
                        )
                        .size();
                    if (j >= this.maxNearbyEntities) {
                        this.updateSpawns();
                        return;
                    }

                    double g = blockPos.getX() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    double h = blockPos.getY() + this.getWorld().random.nextInt(3) - 1;
                    double k = blockPos.getZ() + (this.getWorld().random.nextDouble() - this.getWorld().random.nextDouble()) * this.spawnRange + 0.5;
                    MobEntity mobEntity = entity instanceof MobEntity ? (MobEntity)entity : null;
                    entity.refreshPositionAndAngles(g, h, k, this.getWorld().random.nextFloat() * 360.0F, 0.0F);
                    if (mobEntity == null || mobEntity.canSpawn() && mobEntity.hasNoSpawnCollisions()) {
                        this.spawnEntity(entity, true);
                        this.getWorld().syncGlobalEvent(2004, blockPos, 0);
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

    private Entity spawnEntity(Entity entity, boolean spawnEntity) {
        if (this.setSpawnEntry() != null) {
            NbtCompound nbtCompound = new NbtCompound();
            entity.saveToNbt(nbtCompound);

            for (String string : this.setSpawnEntry().properties.getKeys()) {
                NbtElement nbtElement = this.setSpawnEntry().properties.get(string);
                nbtCompound.put(string, nbtElement.copy());
            }

            entity.fromNbt(nbtCompound);
            if (entity.world != null && spawnEntity) {
                entity.world.spawnEntity(entity);
            }

            Entity entity2 = entity;

            while (nbtCompound.contains("Riding", 10)) {
                NbtCompound nbtCompound2 = nbtCompound.getCompound("Riding");
                Entity entity3 = EntityType.createInstanceFromName(nbtCompound2.getString("id"), entity.world);
                if (entity3 != null) {
                    NbtCompound nbtCompound3 = new NbtCompound();
                    entity3.saveToNbt(nbtCompound3);

                    for (String string2 : nbtCompound2.getKeys()) {
                        NbtElement nbtElement2 = nbtCompound2.get(string2);
                        nbtCompound3.put(string2, nbtElement2.copy());
                    }

                    entity3.fromNbt(nbtCompound3);
                    entity3.refreshPositionAndAngles(entity2.x, entity2.y, entity2.z, entity2.yaw, entity2.pitch);
                    if (entity.world != null && spawnEntity) {
                        entity.world.spawnEntity(entity3);
                    }

                    entity2.startRiding(entity3);
                }

                entity2 = entity3;
                nbtCompound = nbtCompound2;
            }
        } else if (entity instanceof LivingEntity && entity.world != null && spawnEntity) {
            if (entity instanceof MobEntity) {
                ((MobEntity)entity).initialize(entity.world.getLocalDifficulty(new BlockPos(entity)), null);
            }

            entity.world.spawnEntity(entity);
        }

        return entity;
    }

    private void updateSpawns() {
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + this.getWorld().random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        if (this.spawnPotentials.size() > 0) {
            this.setSpawnEntry(Weighting.rand(this.getWorld().random, this.spawnPotentials));
        }

        this.sendStatus(1);
    }

    public void deserialize(NbtCompound nbt) {
        this.entityId = nbt.getString("EntityId");
        this.spawnDelay = nbt.getShort("Delay");
        this.spawnPotentials.clear();
        if (nbt.contains("SpawnPotentials", 9)) {
            NbtList nbtList = nbt.getList("SpawnPotentials", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                this.spawnPotentials.add(new SpawnerBlockEntityBehavior.SpawnEntry(nbtList.getCompound(i)));
            }
        }

        if (nbt.contains("SpawnData", 10)) {
            this.setSpawnEntry(new SpawnerBlockEntityBehavior.SpawnEntry(nbt.getCompound("SpawnData"), this.entityId));
        } else {
            this.setSpawnEntry(null);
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

    public void serialize(NbtCompound nbt) {
        String string = this.getEntityId();
        if (!ChatUtil.isEmpty(string)) {
            nbt.putString("EntityId", string);
            nbt.putShort("Delay", (short)this.spawnDelay);
            nbt.putShort("MinSpawnDelay", (short)this.minSpawnDelay);
            nbt.putShort("MaxSpawnDelay", (short)this.maxSpawnDelay);
            nbt.putShort("SpawnCount", (short)this.spawnCount);
            nbt.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
            nbt.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
            nbt.putShort("SpawnRange", (short)this.spawnRange);
            if (this.setSpawnEntry() != null) {
                nbt.put("SpawnData", this.setSpawnEntry().properties.copy());
            }

            if (this.setSpawnEntry() != null || this.spawnPotentials.size() > 0) {
                NbtList nbtList = new NbtList();
                if (this.spawnPotentials.size() > 0) {
                    for (SpawnerBlockEntityBehavior.SpawnEntry spawnEntry : this.spawnPotentials) {
                        nbtList.add(spawnEntry.getNbt());
                    }
                } else {
                    nbtList.add(this.setSpawnEntry().getNbt());
                }

                nbt.put("SpawnPotentials", nbtList);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity getRenderedEntity(World world) {
        if (this.renderedEntity == null) {
            Entity entity = EntityType.createInstanceFromName(this.getEntityId(), world);
            if (entity != null) {
                entity = this.spawnEntity(entity, false);
                this.renderedEntity = entity;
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

    private SpawnerBlockEntityBehavior.SpawnEntry setSpawnEntry() {
        return this.spawnEntry;
    }

    public void setSpawnEntry(SpawnerBlockEntityBehavior.SpawnEntry spawnEntry) {
        this.spawnEntry = spawnEntry;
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

    public class SpawnEntry extends Weighting.Weight {
        private final NbtCompound properties;
        private final String entityName;

        public SpawnEntry(NbtCompound nbtCompound) {
            this(nbtCompound.getCompound("Properties"), nbtCompound.getString("Type"), nbtCompound.getInt("Weight"));
        }

        public SpawnEntry(NbtCompound nbtCompound, String string) {
            this(nbtCompound, string, 1);
        }

        private SpawnEntry(NbtCompound nbtCompound, String string, int i) {
            super(i);
            if (string.equals("Minecart")) {
                if (nbtCompound != null) {
                    string = AbstractMinecartEntity.Type.getById(nbtCompound.getInt("Type")).getName();
                } else {
                    string = "MinecartRideable";
                }
            }

            this.properties = nbtCompound;
            this.entityName = string;
        }

        public NbtCompound getNbt() {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.put("Properties", this.properties);
            nbtCompound.putString("Type", this.entityName);
            nbtCompound.putInt("Weight", this.weight);
            return nbtCompound;
        }
    }
}

