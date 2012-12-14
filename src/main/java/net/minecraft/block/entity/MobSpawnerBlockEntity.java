package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.Box;

public class MobSpawnerBlockEntity extends BlockEntity {
    public int field_549 = -1;
    private String field_552;
    private NbtCompound field_23089 = null;
    public double field_550;
    public double field_551 = 0.0;
    private int field_554 = 200;
    private int field_555 = 800;
    private int field_556 = 4;
    @Environment(EnvType.CLIENT)
    private Entity field_23090;
    private int field_5028 = 6;
    private int field_5029 = 16;
    private int field_5030 = 4;

    public MobSpawnerBlockEntity() {
        this.field_552 = "Pig";
        this.field_549 = 20;
    }

    @Environment(EnvType.CLIENT)
    public String method_526() {
        return this.field_552;
    }

    public void method_527(String var1) {
        this.field_552 = var1;
    }

    public boolean method_529() {
        return this.world.getClosestPlayer(this.x + 0.5, this.y + 0.5, this.z + 0.5, this.field_5029) != null;
    }

    @Override
    public void method_545() {
        if (this.method_529()) {
            if (this.world.isClient) {
                double var1 = this.x + this.world.random.nextFloat();
                double var3 = this.y + this.world.random.nextFloat();
                double var5 = this.z + this.world.random.nextFloat();
                this.world.spawnParticle("smoke", var1, var3, var5, 0.0, 0.0, 0.0);
                this.world.spawnParticle("flame", var1, var3, var5, 0.0, 0.0, 0.0);
                if (this.field_549 > 0) {
                    this.field_549--;
                }

                this.field_551 = this.field_550;
                this.field_550 = (this.field_550 + 1000.0F / (this.field_549 + 200.0F)) % 360.0;
            } else {
                if (this.field_549 == -1) {
                    this.method_531();
                }

                if (this.field_549 > 0) {
                    this.field_549--;
                    return;
                }

                for (int var11 = 0; var11 < this.field_556; var11++) {
                    Entity var2 = EntityType.createInstanceFromName(this.field_552, this.world);
                    if (var2 == null) {
                        return;
                    }

                    int var12 = this.world
                        .getEntitiesInBox(
                            var2.getClass(),
                            Box.getLocalPool()
                                .getOrCreate(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1)
                                .expand(this.field_5030 * 2, 4.0, this.field_5030 * 2)
                        )
                        .size();
                    if (var12 >= this.field_5028) {
                        this.method_531();
                        return;
                    }

                    if (var2 != null) {
                        double var4 = this.x + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.field_5030;
                        double var6 = this.y + this.world.random.nextInt(3) - 1;
                        double var8 = this.z + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.field_5030;
                        MobEntity var10 = var2 instanceof MobEntity ? (MobEntity)var2 : null;
                        var2.refreshPositionAndAngles(var4, var6, var8, this.world.random.nextFloat() * 360.0F, 0.0F);
                        if (var10 == null || var10.canSpawn()) {
                            this.method_528(var2);
                            this.world.spawnEntity(var2);
                            this.world.dispatchEvent(2004, this.x, this.y, this.z, 0);
                            if (var10 != null) {
                                var10.playSpawnEffects();
                            }

                            this.method_531();
                        }
                    }
                }
            }

            super.method_545();
        }
    }

    public void method_528(Entity var1) {
        if (this.field_23089 != null) {
            NbtCompound var2 = new NbtCompound();
            var1.saveToNbt(var2);

            for (NbtElement var4 : this.field_23089.values()) {
                var2.put(var4.getName(), var4.copy());
            }

            var1.fromNbt(var2);
        } else if (var1 instanceof MobEntity && var1.world != null) {
            ((MobEntity)var1).method_4475();
        }
    }

    private void method_531() {
        if (this.field_555 <= this.field_554) {
            this.field_549 = this.field_554;
        } else {
            this.field_549 = this.field_554 + this.world.random.nextInt(this.field_555 - this.field_554);
        }

        this.world.method_3654(this.x, this.y, this.z, this.getBlock().id, 1, 0);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_552 = var1.getString("EntityId");
        this.field_549 = var1.getShort("Delay");
        if (var1.contains("SpawnData")) {
            this.field_23089 = var1.getCompound("SpawnData");
        } else {
            this.field_23089 = null;
        }

        if (var1.contains("MinSpawnDelay")) {
            this.field_554 = var1.getShort("MinSpawnDelay");
            this.field_555 = var1.getShort("MaxSpawnDelay");
            this.field_556 = var1.getShort("SpawnCount");
        }

        if (var1.contains("MaxNearbyEntities")) {
            this.field_5028 = var1.getShort("MaxNearbyEntities");
            this.field_5029 = var1.getShort("RequiredPlayerRange");
        }

        if (var1.contains("SpawnRange")) {
            this.field_5030 = var1.getShort("SpawnRange");
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putString("EntityId", this.field_552);
        var1.putShort("Delay", (short)this.field_549);
        var1.putShort("MinSpawnDelay", (short)this.field_554);
        var1.putShort("MaxSpawnDelay", (short)this.field_555);
        var1.putShort("SpawnCount", (short)this.field_556);
        var1.putShort("MaxNearbyEntities", (short)this.field_5028);
        var1.putShort("RequiredPlayerRange", (short)this.field_5029);
        var1.putShort("SpawnRange", (short)this.field_5030);
        if (this.field_23089 != null) {
            var1.put("SpawnData", this.field_23089);
        }
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 1, var1);
    }

    @Environment(EnvType.CLIENT)
    public Entity method_530() {
        if (this.field_23090 == null) {
            Entity var1 = EntityType.createInstanceFromName(this.method_526(), null);
            this.method_528(var1);
            this.field_23090 = var1;
        }

        return this.field_23090;
    }

    @Override
    public void method_540(int var1, int var2) {
        if (var1 == 1 && this.world.isClient) {
            this.field_549 = this.field_554;
        }
    }
}

