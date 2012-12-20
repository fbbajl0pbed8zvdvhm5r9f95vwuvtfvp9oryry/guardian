package net.minecraft.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.collection.class_1310;
import net.minecraft.util.math.Box;

public class MobSpawnerBlockEntity extends BlockEntity {
    public int field_549 = -1;
    private String field_552;
    private List field_5026 = null;
    private class_1310 field_5027 = null;
    public double field_550;
    public double field_551 = 0.0;
    private int field_554 = 200;
    private int field_555 = 800;
    private int field_556 = 4;
    private Entity field_557;
    private int field_5028 = 6;
    private int field_5029 = 16;
    private int field_5030 = 4;

    public MobSpawnerBlockEntity() {
        this.field_552 = "Pig";
        this.field_549 = 20;
    }

    public String method_526() {
        return this.field_5027 == null ? this.field_552 : this.field_5027.type;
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

                boolean var12 = false;

                for (int var2 = 0; var2 < this.field_556; var2++) {
                    Entity var13 = EntityType.createInstanceFromName(this.method_526(), this.world);
                    if (var13 == null) {
                        return;
                    }

                    int var4 = this.world
                        .getEntitiesInBox(
                            var13.getClass(),
                            Box.getLocalPool()
                                .getOrCreate(this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1)
                                .expand(this.field_5030 * 2, 4.0, this.field_5030 * 2)
                        )
                        .size();
                    if (var4 >= this.field_5028) {
                        this.method_531();
                        return;
                    }

                    if (var13 != null) {
                        double var14 = this.x + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.field_5030;
                        double var7 = this.y + this.world.random.nextInt(3) - 1;
                        double var9 = this.z + (this.world.random.nextDouble() - this.world.random.nextDouble()) * this.field_5030;
                        MobEntity var11 = var13 instanceof MobEntity ? (MobEntity)var13 : null;
                        var13.refreshPositionAndAngles(var14, var7, var9, this.world.random.nextFloat() * 360.0F, 0.0F);
                        if (var11 == null || var11.canSpawn()) {
                            this.method_528(var13);
                            this.world.spawnEntity(var13);
                            this.world.dispatchEvent(2004, this.x, this.y, this.z, 0);
                            if (var11 != null) {
                                var11.playSpawnEffects();
                            }

                            var12 = true;
                        }
                    }
                }

                if (var12) {
                    this.method_531();
                }
            }

            super.method_545();
        }
    }

    public void method_528(Entity var1) {
        if (this.field_5027 != null) {
            NbtCompound var2 = new NbtCompound();
            var1.saveToNbt(var2);

            for (NbtElement var4 : this.field_5027.nbtCompound.values()) {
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

        if (this.field_5026 != null && this.field_5026.size() > 0) {
            this.field_5027 = (class_1310)Weighting.getRandom(this.world.random, this.field_5026);
            this.world.method_3709(this.x, this.y, this.z);
        }

        this.world.method_3654(this.x, this.y, this.z, this.getBlock().id, 1, 0);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_552 = var1.getString("EntityId");
        this.field_549 = var1.getShort("Delay");
        if (var1.contains("SpawnPotentials")) {
            this.field_5026 = new ArrayList();
            NbtList var2 = var1.getList("SpawnPotentials");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.field_5026.add(new class_1310(this, (NbtCompound)var2.getItem(var3)));
            }
        } else {
            this.field_5026 = null;
        }

        if (var1.contains("SpawnData")) {
            this.field_5027 = new class_1310(this, var1.getCompound("SpawnData"), this.field_552);
        } else {
            this.field_5027 = null;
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

        if (this.world != null && this.world.isClient) {
            this.field_557 = null;
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putString("EntityId", this.method_526());
        var1.putShort("Delay", (short)this.field_549);
        var1.putShort("MinSpawnDelay", (short)this.field_554);
        var1.putShort("MaxSpawnDelay", (short)this.field_555);
        var1.putShort("SpawnCount", (short)this.field_556);
        var1.putShort("MaxNearbyEntities", (short)this.field_5028);
        var1.putShort("RequiredPlayerRange", (short)this.field_5029);
        var1.putShort("SpawnRange", (short)this.field_5030);
        if (this.field_5027 != null) {
            var1.put("SpawnData", (NbtCompound)this.field_5027.nbtCompound.copy());
        }

        if (this.field_5027 != null || this.field_5026 != null && this.field_5026.size() > 0) {
            NbtList var2 = new NbtList();
            if (this.field_5026 != null && this.field_5026.size() > 0) {
                for (class_1310 var4 : this.field_5026) {
                    var2.addItem(var4.toTag());
                }
            } else {
                var2.addItem(this.field_5027.toTag());
            }

            var1.put("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Entity method_530() {
        if (this.field_557 == null) {
            Entity var1 = EntityType.createInstanceFromName(this.method_526(), null);
            this.method_528(var1);
            this.field_557 = var1;
        }

        return this.field_557;
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        var1.remove("SpawnPotentials");
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 1, var1);
    }

    @Override
    public void method_540(int var1, int var2) {
        if (var1 == 1 && this.world.isClient) {
            this.field_549 = this.field_554;
        }
    }
}

