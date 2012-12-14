package net.minecraft.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_5114;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapState;
import net.minecraft.network.Packet;
import net.minecraft.network.class_642;
import net.minecraft.network.class_692;
import net.minecraft.network.class_693;
import net.minecraft.network.class_694;
import net.minecraft.network.packet.s2c.class_665;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityChangeHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.util.math.MathHelper;

public class TrackedEntityInstance {
    public Entity trackedEntity;
    public int trackingDistance;
    public int tracingFrequency;
    public int serializedX;
    public int serializedY;
    public int serializedZ;
    public int serializedYaw;
    public int serializedPitch;
    public int headRotationYaw;
    public double velocityX;
    public double velocityY;
    public double velocityZ;
    public int field_2871 = 0;
    private double x;
    private double y;
    private double z;
    private boolean field_2877 = false;
    private boolean trackVelocity;
    private int field_2879 = 0;
    private Entity field_2880;
    private boolean field_5303 = false;
    public boolean field_2872 = false;
    public Set players = new HashSet();

    public TrackedEntityInstance(Entity var1, int var2, int var3, boolean var4) {
        this.trackedEntity = var1;
        this.trackingDistance = var2;
        this.tracingFrequency = var3;
        this.trackVelocity = var4;
        this.serializedX = MathHelper.floor(var1.x * 32.0);
        this.serializedY = MathHelper.floor(var1.y * 32.0);
        this.serializedZ = MathHelper.floor(var1.z * 32.0);
        this.serializedYaw = MathHelper.floor(var1.yaw * 256.0F / 360.0F);
        this.serializedPitch = MathHelper.floor(var1.pitch * 256.0F / 360.0F);
        this.headRotationYaw = MathHelper.floor(var1.getHeadRotation() * 256.0F / 360.0F);
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof TrackedEntityInstance ? ((TrackedEntityInstance)var1).trackedEntity.id == this.trackedEntity.id : false;
    }

    @Override
    public int hashCode() {
        return this.trackedEntity.id;
    }

    public void method_2181(List var1) {
        this.field_2872 = false;
        if (!this.field_2877 || this.trackedEntity.squaredDistanceTo(this.x, this.y, this.z) > 16.0) {
            this.x = this.trackedEntity.x;
            this.y = this.trackedEntity.y;
            this.z = this.trackedEntity.z;
            this.field_2877 = true;
            this.field_2872 = true;
            this.method_2185(var1);
        }

        if (this.field_2880 != this.trackedEntity.vehicle) {
            this.field_2880 = this.trackedEntity.vehicle;
            this.method_2179(new EntityAttachS2CPacket(this.trackedEntity, this.trackedEntity.vehicle));
        }

        if (this.trackedEntity instanceof ItemFrameEntity && this.field_2871 % 10 == 0) {
            ItemFrameEntity var25 = (ItemFrameEntity)this.trackedEntity;
            ItemStack var27 = var25.getHeldItemStack();
            if (var27 != null && var27.getItem() instanceof FilledMapItem) {
                MapState var29 = Item.MAP.getMapState(var27, this.trackedEntity.world);

                for (PlayerEntity var33 : var1) {
                    ServerPlayerEntity var34 = (ServerPlayerEntity)var33;
                    var29.update(var34, var27);
                    if (var34.field_2823.method_2202() <= 5) {
                        Packet var35 = Item.MAP.createSyncPacket(var27, this.trackedEntity.world, var34);
                        if (var35 != null) {
                            var34.field_2823.sendPacket(var35);
                        }
                    }
                }
            }

            DataTracker var30 = this.trackedEntity.getDataTracker();
            if (var30.isDirty()) {
                this.method_2183(new EntityTrackerUpdateS2CPacket(this.trackedEntity.id, var30, false));
            }
        } else if (this.field_2871++ % this.tracingFrequency == 0 || this.trackedEntity.velocityDirty) {
            if (this.trackedEntity.vehicle == null) {
                this.field_2879++;
                int var23 = this.trackedEntity.field_3232.method_2565(this.trackedEntity.x);
                int var26 = MathHelper.floor(this.trackedEntity.y * 32.0);
                int var28 = this.trackedEntity.field_3232.method_2565(this.trackedEntity.z);
                int var31 = MathHelper.floor(this.trackedEntity.yaw * 256.0F / 360.0F);
                int var6 = MathHelper.floor(this.trackedEntity.pitch * 256.0F / 360.0F);
                int var7 = var23 - this.serializedX;
                int var8 = var26 - this.serializedY;
                int var9 = var28 - this.serializedZ;
                Packet var10 = null;
                boolean var11 = Math.abs(var7) >= 4 || Math.abs(var8) >= 4 || Math.abs(var9) >= 4 || this.field_2871 % 60 == 0;
                boolean var12 = Math.abs(var31 - this.serializedYaw) >= 4 || Math.abs(var6 - this.serializedPitch) >= 4;
                if (var7 < -128 || var7 >= 128 || var8 < -128 || var8 >= 128 || var9 < -128 || var9 >= 128 || this.field_2879 > 400 || this.field_5303) {
                    this.field_2879 = 0;
                    var10 = new EntityPositionChangeS2CPacket(this.trackedEntity.id, var23, var26, var28, (byte)var31, (byte)var6);
                } else if (var11 && var12) {
                    var10 = new class_693(this.trackedEntity.id, (byte)var7, (byte)var8, (byte)var9, (byte)var31, (byte)var6);
                } else if (var11) {
                    var10 = new class_692(this.trackedEntity.id, (byte)var7, (byte)var8, (byte)var9);
                } else if (var12) {
                    var10 = new class_694(this.trackedEntity.id, (byte)var31, (byte)var6);
                }

                if (this.trackVelocity) {
                    double var13 = this.trackedEntity.velocityX - this.velocityX;
                    double var15 = this.trackedEntity.velocityY - this.velocityY;
                    double var17 = this.trackedEntity.velocityZ - this.velocityZ;
                    double var19 = 0.02;
                    double var21 = var13 * var13 + var15 * var15 + var17 * var17;
                    if (var21 > var19 * var19
                        || var21 > 0.0 && this.trackedEntity.velocityX == 0.0 && this.trackedEntity.velocityY == 0.0 && this.trackedEntity.velocityZ == 0.0) {
                        this.velocityX = this.trackedEntity.velocityX;
                        this.velocityY = this.trackedEntity.velocityY;
                        this.velocityZ = this.trackedEntity.velocityZ;
                        this.method_2179(new EntityVelocityChangeS2CPacket(this.trackedEntity.id, this.velocityX, this.velocityY, this.velocityZ));
                    }
                }

                if (var10 != null) {
                    this.method_2179(var10);
                }

                DataTracker var36 = this.trackedEntity.getDataTracker();
                if (var36.isDirty()) {
                    this.method_2183(new EntityTrackerUpdateS2CPacket(this.trackedEntity.id, var36, false));
                }

                if (var11) {
                    this.serializedX = var23;
                    this.serializedY = var26;
                    this.serializedZ = var28;
                }

                if (var12) {
                    this.serializedYaw = var31;
                    this.serializedPitch = var6;
                }

                this.field_5303 = false;
            } else {
                int var2 = MathHelper.floor(this.trackedEntity.yaw * 256.0F / 360.0F);
                int var3 = MathHelper.floor(this.trackedEntity.pitch * 256.0F / 360.0F);
                boolean var4 = Math.abs(var2 - this.serializedYaw) >= 4 || Math.abs(var3 - this.serializedPitch) >= 4;
                if (var4) {
                    this.method_2179(new class_694(this.trackedEntity.id, (byte)var2, (byte)var3));
                    this.serializedYaw = var2;
                    this.serializedPitch = var3;
                }

                this.serializedX = this.trackedEntity.field_3232.method_2565(this.trackedEntity.x);
                this.serializedY = MathHelper.floor(this.trackedEntity.y * 32.0);
                this.serializedZ = this.trackedEntity.field_3232.method_2565(this.trackedEntity.z);
                DataTracker var5 = this.trackedEntity.getDataTracker();
                if (var5.isDirty()) {
                    this.method_2183(new EntityTrackerUpdateS2CPacket(this.trackedEntity.id, var5, false));
                }

                this.field_5303 = true;
            }

            int var24 = MathHelper.floor(this.trackedEntity.getHeadRotation() * 256.0F / 360.0F);
            if (Math.abs(var24 - this.headRotationYaw) >= 4) {
                this.method_2179(new EntityChangeHeadYawS2CPacket(this.trackedEntity.id, (byte)var24));
                this.headRotationYaw = var24;
            }

            this.trackedEntity.velocityDirty = false;
        }

        if (this.trackedEntity.velocityModified) {
            this.method_2183(new EntityVelocityChangeS2CPacket(this.trackedEntity));
            this.trackedEntity.velocityModified = false;
        }
    }

    public void method_2179(Packet var1) {
        for (ServerPlayerEntity var3 : this.players) {
            var3.field_2823.sendPacket(var1);
        }
    }

    public void method_2183(Packet var1) {
        this.method_2179(var1);
        if (this.trackedEntity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.trackedEntity).field_2823.sendPacket(var1);
        }
    }

    public void method_2178() {
        for (ServerPlayerEntity var2 : this.players) {
            var2.removedEntities.add(this.trackedEntity.id);
        }
    }

    public void method_2180(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            var1.removedEntities.add(this.trackedEntity.id);
            this.players.remove(var1);
        }
    }

    public void method_2184(ServerPlayerEntity var1) {
        if (var1 != this.trackedEntity) {
            double var2 = var1.x - this.serializedX / 32;
            double var4 = var1.z - this.serializedZ / 32;
            if (var2 >= -this.trackingDistance && var2 <= this.trackingDistance && var4 >= -this.trackingDistance && var4 <= this.trackingDistance) {
                if (!this.players.contains(var1) && this.method_2187(var1)) {
                    this.players.add(var1);
                    Packet var6 = this.method_2182();
                    var1.field_2823.sendPacket(var6);
                    if (this.trackedEntity instanceof ItemFrameEntity) {
                        var1.field_2823.sendPacket(new EntityTrackerUpdateS2CPacket(this.trackedEntity.id, this.trackedEntity.getDataTracker(), true));
                    }

                    this.velocityX = this.trackedEntity.velocityX;
                    this.velocityY = this.trackedEntity.velocityY;
                    this.velocityZ = this.trackedEntity.velocityZ;
                    if (this.trackVelocity && !(var6 instanceof class_642)) {
                        var1.field_2823
                            .sendPacket(
                                new EntityVelocityChangeS2CPacket(
                                    this.trackedEntity.id, this.trackedEntity.velocityX, this.trackedEntity.velocityY, this.trackedEntity.velocityZ
                                )
                            );
                    }

                    if (this.trackedEntity.vehicle != null) {
                        var1.field_2823.sendPacket(new EntityAttachS2CPacket(this.trackedEntity, this.trackedEntity.vehicle));
                    }

                    if (this.trackedEntity instanceof MobEntity) {
                        for (int var7 = 0; var7 < 5; var7++) {
                            ItemStack var8 = ((MobEntity)this.trackedEntity).method_4484(var7);
                            if (var8 != null) {
                                var1.field_2823.sendPacket(new EntityEquipmentUpdateS2CPacket(this.trackedEntity.id, var7, var8));
                            }
                        }
                    }

                    if (this.trackedEntity instanceof PlayerEntity) {
                        PlayerEntity var10 = (PlayerEntity)this.trackedEntity;
                        if (var10.method_2641()) {
                            var1.field_2823
                                .sendPacket(
                                    new class_665(
                                        this.trackedEntity,
                                        0,
                                        MathHelper.floor(this.trackedEntity.x),
                                        MathHelper.floor(this.trackedEntity.y),
                                        MathHelper.floor(this.trackedEntity.z)
                                    )
                                );
                        }
                    }

                    if (this.trackedEntity instanceof MobEntity) {
                        MobEntity var11 = (MobEntity)this.trackedEntity;

                        for (StatusEffectInstance var9 : var11.getEffects()) {
                            var1.field_2823.sendPacket(new EntityStatusEffectS2CPacket(this.trackedEntity.id, var9));
                        }
                    }
                }
            } else if (this.players.contains(var1)) {
                this.players.remove(var1);
                var1.removedEntities.add(this.trackedEntity.id);
            }
        }
    }

    private boolean method_2187(ServerPlayerEntity var1) {
        return var1.getServerWorld().getPlayerWorldManager().method_2110(var1, this.trackedEntity.chunkX, this.trackedEntity.chunkZ);
    }

    public void method_2185(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.method_2184((ServerPlayerEntity)var1.get(var2));
        }
    }

    private Packet method_2182() {
        if (this.trackedEntity.removed) {
            System.out.println("Fetching addPacket for removed entity");
        }

        if (this.trackedEntity instanceof ItemEntity) {
            ItemEntity var9 = (ItemEntity)this.trackedEntity;
            class_5114 var12 = new class_5114(var9);
            var9.x = var12.field_23078 / 32.0;
            var9.y = var12.field_23079 / 32.0;
            var9.z = var12.field_23080 / 32.0;
            return var12;
        }

        if (this.trackedEntity instanceof ServerPlayerEntity) {
            return new PlayerSpawnS2CPacket((PlayerEntity)this.trackedEntity);
        }

        if (this.trackedEntity instanceof AbstractMinecartEntity) {
            AbstractMinecartEntity var1 = (AbstractMinecartEntity)this.trackedEntity;
            if (var1.field_3897 == 0) {
                return new EntitySpawnS2CPacket(this.trackedEntity, 10);
            }

            if (var1.field_3897 == 1) {
                return new EntitySpawnS2CPacket(this.trackedEntity, 11);
            }

            if (var1.field_3897 == 2) {
                return new EntitySpawnS2CPacket(this.trackedEntity, 12);
            }
        }

        if (this.trackedEntity instanceof BoatEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 1);
        }

        if (this.trackedEntity instanceof EntityCategoryProvider || this.trackedEntity instanceof EnderDragonEntity) {
            this.headRotationYaw = MathHelper.floor(this.trackedEntity.getHeadRotation() * 256.0F / 360.0F);
            return new class_642((MobEntity)this.trackedEntity);
        }

        if (this.trackedEntity instanceof FishingBobberEntity) {
            PlayerEntity var8 = ((FishingBobberEntity)this.trackedEntity).thrower;
            return new EntitySpawnS2CPacket(this.trackedEntity, 90, var8 != null ? var8.id : this.trackedEntity.id);
        }

        if (this.trackedEntity instanceof AbstractArrowEntity) {
            Entity var7 = ((AbstractArrowEntity)this.trackedEntity).owner;
            return new EntitySpawnS2CPacket(this.trackedEntity, 60, var7 != null ? var7.id : this.trackedEntity.id);
        }

        if (this.trackedEntity instanceof SnowballEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 61);
        }

        if (this.trackedEntity instanceof PotionEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 73, ((PotionEntity)this.trackedEntity).method_3237());
        }

        if (this.trackedEntity instanceof ExperienceBottleEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 75);
        }

        if (this.trackedEntity instanceof EnderPearlEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 65);
        }

        if (this.trackedEntity instanceof EyeOfEnderEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 72);
        }

        if (this.trackedEntity instanceof ExplosiveProjectileEntity) {
            ExplosiveProjectileEntity var6 = (ExplosiveProjectileEntity)this.trackedEntity;
            EntitySpawnS2CPacket var10 = null;
            byte var3 = 63;
            if (this.trackedEntity instanceof SmallFireballEntity) {
                var3 = 64;
            } else if (this.trackedEntity instanceof WitherSkullEntity) {
                var3 = 66;
            }

            if (var6.field_4040 != null) {
                var10 = new EntitySpawnS2CPacket(this.trackedEntity, var3, ((ExplosiveProjectileEntity)this.trackedEntity).field_4040.id);
            } else {
                var10 = new EntitySpawnS2CPacket(this.trackedEntity, var3, 0);
            }

            var10.velocityX = (int)(var6.powerX * 8000.0);
            var10.velocityY = (int)(var6.powerY * 8000.0);
            var10.velocityZ = (int)(var6.powerZ * 8000.0);
            return var10;
        } else if (this.trackedEntity instanceof EggEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 62);
        } else if (this.trackedEntity instanceof TntEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 50);
        } else if (this.trackedEntity instanceof EndCrystalEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 51);
        } else if (this.trackedEntity instanceof FallingBlockEntity) {
            FallingBlockEntity var5 = (FallingBlockEntity)this.trackedEntity;
            return new EntitySpawnS2CPacket(this.trackedEntity, 70, var5.field_3888 | var5.field_3889 << 16);
        } else if (this.trackedEntity instanceof PaintingEntity) {
            return new PaintingSpawnS2CPacket((PaintingEntity)this.trackedEntity);
        } else if (this.trackedEntity instanceof ItemFrameEntity) {
            ItemFrameEntity var4 = (ItemFrameEntity)this.trackedEntity;
            EntitySpawnS2CPacket var2 = new EntitySpawnS2CPacket(this.trackedEntity, 71, var4.field_5328);
            var2.x = MathHelper.floor(var4.field_5329 * 32);
            var2.y = MathHelper.floor(var4.field_5330 * 32);
            var2.z = MathHelper.floor(var4.field_5331 * 32);
            return var2;
        } else if (this.trackedEntity instanceof ExperienceOrbEntity) {
            return new ExperienceOrbSpawnS2CPacket((ExperienceOrbEntity)this.trackedEntity);
        } else {
            throw new IllegalArgumentException("Don't know how to add " + this.trackedEntity.getClass() + "!");
        }
    }

    public void removeTrackingPlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            this.players.remove(var1);
            var1.removedEntities.add(this.trackedEntity.id);
        }
    }
}

