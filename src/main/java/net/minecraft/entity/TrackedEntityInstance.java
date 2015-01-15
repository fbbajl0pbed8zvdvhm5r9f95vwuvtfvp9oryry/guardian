package net.minecraft.entity;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.attribute.EntityAttributeContainer;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BedSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.MobSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateEntityNbtS2CPacket;
import net.minecraft.network.packet.s2c.play.class_2028;
import net.minecraft.network.packet.s2c.play.class_2029;
import net.minecraft.network.packet.s2c.play.class_2030;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrackedEntityInstance {
    private static final Logger LOGGER = LogManager.getLogger();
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
    public int field_2871;
    private double x;
    private double y;
    private double z;
    private boolean field_2877;
    private boolean trackVelocity;
    private int field_2879;
    private Entity field_2880;
    private boolean field_5303;
    private boolean onGround;
    public boolean field_2872;
    public Set players = Sets.newHashSet();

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
        this.onGround = var1.onGround;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof TrackedEntityInstance ? ((TrackedEntityInstance)var1).trackedEntity.getEntityId() == this.trackedEntity.getEntityId() : false;
    }

    @Override
    public int hashCode() {
        return this.trackedEntity.getEntityId();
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

        if (this.field_2880 != this.trackedEntity.vehicle || this.trackedEntity.vehicle != null && this.field_2871 % 60 == 0) {
            this.field_2880 = this.trackedEntity.vehicle;
            this.method_2179(new EntityAttachS2CPacket(0, this.trackedEntity, this.trackedEntity.vehicle));
        }

        if (this.trackedEntity instanceof ItemFrameEntity && this.field_2871 % 10 == 0) {
            ItemFrameEntity var2 = (ItemFrameEntity)this.trackedEntity;
            ItemStack var3 = var2.getHeldItemStack();
            if (var3 != null && var3.getItem() instanceof FilledMapItem) {
                MapState var4 = Items.FILLED_MAP.getMapState(var3, this.trackedEntity.world);

                for (PlayerEntity var6 : var1) {
                    ServerPlayerEntity var7 = (ServerPlayerEntity)var6;
                    var4.update(var7, var3);
                    Packet var8 = Items.FILLED_MAP.createSyncPacket(var3, this.trackedEntity.world, var7);
                    if (var8 != null) {
                        var7.networkHandler.sendPacket(var8);
                    }
                }
            }

            this.method_6068();
        }

        if (this.field_2871 % this.tracingFrequency == 0 || this.trackedEntity.velocityDirty || this.trackedEntity.getDataTracker().isDirty()) {
            if (this.trackedEntity.vehicle == null) {
                this.field_2879++;
                int var24 = MathHelper.floor(this.trackedEntity.x * 32.0);
                int var27 = MathHelper.floor(this.trackedEntity.y * 32.0);
                int var29 = MathHelper.floor(this.trackedEntity.z * 32.0);
                int var30 = MathHelper.floor(this.trackedEntity.yaw * 256.0F / 360.0F);
                int var31 = MathHelper.floor(this.trackedEntity.pitch * 256.0F / 360.0F);
                int var32 = var24 - this.serializedX;
                int var33 = var27 - this.serializedY;
                int var9 = var29 - this.serializedZ;
                Packet var10 = null;
                boolean var11 = Math.abs(var32) >= 4 || Math.abs(var33) >= 4 || Math.abs(var9) >= 4 || this.field_2871 % 60 == 0;
                boolean var12 = Math.abs(var30 - this.serializedYaw) >= 4 || Math.abs(var31 - this.serializedPitch) >= 4;
                if (this.field_2871 > 0 || this.trackedEntity instanceof AbstractArrowEntity) {
                    if (var32 >= -128
                        && var32 < 128
                        && var33 >= -128
                        && var33 < 128
                        && var9 >= -128
                        && var9 < 128
                        && this.field_2879 <= 400
                        && !this.field_5303
                        && this.onGround == this.trackedEntity.onGround) {
                        if ((!var11 || !var12) && !(this.trackedEntity instanceof AbstractArrowEntity)) {
                            if (var11) {
                                var10 = new class_2028(this.trackedEntity.getEntityId(), (byte)var32, (byte)var33, (byte)var9, this.trackedEntity.onGround);
                            } else if (var12) {
                                var10 = new class_2030(this.trackedEntity.getEntityId(), (byte)var30, (byte)var31, this.trackedEntity.onGround);
                            }
                        } else {
                            var10 = new class_2029(
                                this.trackedEntity.getEntityId(), (byte)var32, (byte)var33, (byte)var9, (byte)var30, (byte)var31, this.trackedEntity.onGround
                            );
                        }
                    } else {
                        this.onGround = this.trackedEntity.onGround;
                        this.field_2879 = 0;
                        var10 = new EntityPositionS2CPacket(
                            this.trackedEntity.getEntityId(), var24, var27, var29, (byte)var30, (byte)var31, this.trackedEntity.onGround
                        );
                    }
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
                        this.method_2179(new EntityVelocityUpdateS2CPacket(this.trackedEntity.getEntityId(), this.velocityX, this.velocityY, this.velocityZ));
                    }
                }

                if (var10 != null) {
                    this.method_2179(var10);
                }

                this.method_6068();
                if (var11) {
                    this.serializedX = var24;
                    this.serializedY = var27;
                    this.serializedZ = var29;
                }

                if (var12) {
                    this.serializedYaw = var30;
                    this.serializedPitch = var31;
                }

                this.field_5303 = false;
            } else {
                int var23 = MathHelper.floor(this.trackedEntity.yaw * 256.0F / 360.0F);
                int var26 = MathHelper.floor(this.trackedEntity.pitch * 256.0F / 360.0F);
                boolean var28 = Math.abs(var23 - this.serializedYaw) >= 4 || Math.abs(var26 - this.serializedPitch) >= 4;
                if (var28) {
                    this.method_2179(new class_2030(this.trackedEntity.getEntityId(), (byte)var23, (byte)var26, this.trackedEntity.onGround));
                    this.serializedYaw = var23;
                    this.serializedPitch = var26;
                }

                this.serializedX = MathHelper.floor(this.trackedEntity.x * 32.0);
                this.serializedY = MathHelper.floor(this.trackedEntity.y * 32.0);
                this.serializedZ = MathHelper.floor(this.trackedEntity.z * 32.0);
                this.method_6068();
                this.field_5303 = true;
            }

            int var25 = MathHelper.floor(this.trackedEntity.getHeadRotation() * 256.0F / 360.0F);
            if (Math.abs(var25 - this.headRotationYaw) >= 4) {
                this.method_2179(new EntitySetHeadYawS2CPacket(this.trackedEntity, (byte)var25));
                this.headRotationYaw = var25;
            }

            this.trackedEntity.velocityDirty = false;
        }

        this.field_2871++;
        if (this.trackedEntity.velocityModified) {
            this.method_2183(new EntityVelocityUpdateS2CPacket(this.trackedEntity));
            this.trackedEntity.velocityModified = false;
        }
    }

    private void method_6068() {
        DataTracker var1 = this.trackedEntity.getDataTracker();
        if (var1.isDirty()) {
            this.method_2183(new EntityTrackerUpdateS2CPacket(this.trackedEntity.getEntityId(), var1, false));
        }

        if (this.trackedEntity instanceof LivingEntity) {
            EntityAttributeContainer var2 = (EntityAttributeContainer)((LivingEntity)this.trackedEntity).getAttributeContainer();
            Set var3 = var2.getTrackedAttributes();
            if (!var3.isEmpty()) {
                this.method_2183(new EntityAttributesS2CPacket(this.trackedEntity.getEntityId(), var3));
            }

            var3.clear();
        }
    }

    public void method_2179(Packet var1) {
        for (ServerPlayerEntity var3 : this.players) {
            var3.networkHandler.sendPacket(var1);
        }
    }

    public void method_2183(Packet var1) {
        this.method_2179(var1);
        if (this.trackedEntity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.trackedEntity).networkHandler.sendPacket(var1);
        }
    }

    public void method_2178() {
        for (ServerPlayerEntity var2 : this.players) {
            var2.stopTracking(this.trackedEntity);
        }
    }

    public void method_2180(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            var1.stopTracking(this.trackedEntity);
            this.players.remove(var1);
        }
    }

    public void method_2184(ServerPlayerEntity var1) {
        if (var1 != this.trackedEntity) {
            if (this.method_10770(var1)) {
                if (!this.players.contains(var1) && (this.method_2187(var1) || this.trackedEntity.teleporting)) {
                    this.players.add(var1);
                    Packet var2 = this.method_2182();
                    var1.networkHandler.sendPacket(var2);
                    if (!this.trackedEntity.getDataTracker().isEmpty()) {
                        var1.networkHandler
                            .sendPacket(new EntityTrackerUpdateS2CPacket(this.trackedEntity.getEntityId(), this.trackedEntity.getDataTracker(), true));
                    }

                    NbtCompound var3 = this.trackedEntity.method_10948();
                    if (var3 != null) {
                        var1.networkHandler.sendPacket(new UpdateEntityNbtS2CPacket(this.trackedEntity.getEntityId(), var3));
                    }

                    if (this.trackedEntity instanceof LivingEntity) {
                        EntityAttributeContainer var4 = (EntityAttributeContainer)((LivingEntity)this.trackedEntity).getAttributeContainer();
                        Collection var5 = var4.buildTrackedAttributesCollection();
                        if (!var5.isEmpty()) {
                            var1.networkHandler.sendPacket(new EntityAttributesS2CPacket(this.trackedEntity.getEntityId(), var5));
                        }
                    }

                    this.velocityX = this.trackedEntity.velocityX;
                    this.velocityY = this.trackedEntity.velocityY;
                    this.velocityZ = this.trackedEntity.velocityZ;
                    if (this.trackVelocity && !(var2 instanceof MobSpawnS2CPacket)) {
                        var1.networkHandler
                            .sendPacket(
                                new EntityVelocityUpdateS2CPacket(
                                    this.trackedEntity.getEntityId(), this.trackedEntity.velocityX, this.trackedEntity.velocityY, this.trackedEntity.velocityZ
                                )
                            );
                    }

                    if (this.trackedEntity.vehicle != null) {
                        var1.networkHandler.sendPacket(new EntityAttachS2CPacket(0, this.trackedEntity, this.trackedEntity.vehicle));
                    }

                    if (this.trackedEntity instanceof MobEntity && ((MobEntity)this.trackedEntity).getLeashOwner() != null) {
                        var1.networkHandler.sendPacket(new EntityAttachS2CPacket(1, this.trackedEntity, ((MobEntity)this.trackedEntity).getLeashOwner()));
                    }

                    if (this.trackedEntity instanceof LivingEntity) {
                        for (int var7 = 0; var7 < 5; var7++) {
                            ItemStack var10 = ((LivingEntity)this.trackedEntity).getMainSlot(var7);
                            if (var10 != null) {
                                var1.networkHandler.sendPacket(new EntityEquipmentUpdateS2CPacket(this.trackedEntity.getEntityId(), var7, var10));
                            }
                        }
                    }

                    if (this.trackedEntity instanceof PlayerEntity) {
                        PlayerEntity var8 = (PlayerEntity)this.trackedEntity;
                        if (var8.isSleeping()) {
                            var1.networkHandler.sendPacket(new BedSleepS2CPacket(var8, new BlockPos(this.trackedEntity)));
                        }
                    }

                    if (this.trackedEntity instanceof LivingEntity) {
                        LivingEntity var9 = (LivingEntity)this.trackedEntity;

                        for (StatusEffectInstance var6 : var9.getStatusEffectInstances()) {
                            var1.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.trackedEntity.getEntityId(), var6));
                        }
                    }
                }
            } else if (this.players.contains(var1)) {
                this.players.remove(var1);
                var1.stopTracking(this.trackedEntity);
            }
        }
    }

    public boolean method_10770(ServerPlayerEntity var1) {
        double var2 = var1.x - this.serializedX / 32;
        double var4 = var1.z - this.serializedZ / 32;
        return var2 >= -this.trackingDistance
            && var2 <= this.trackingDistance
            && var4 >= -this.trackingDistance
            && var4 <= this.trackingDistance
            && this.trackedEntity.isSpectatedBy(var1);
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
            LOGGER.warn("Fetching addPacket for removed entity");
        }

        if (this.trackedEntity instanceof ItemEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 2, 1);
        }

        if (this.trackedEntity instanceof ServerPlayerEntity) {
            return new PlayerSpawnS2CPacket((PlayerEntity)this.trackedEntity);
        }

        if (this.trackedEntity instanceof AbstractMinecartEntity) {
            AbstractMinecartEntity var9 = (AbstractMinecartEntity)this.trackedEntity;
            return new EntitySpawnS2CPacket(this.trackedEntity, 10, var9.method_11169().method_11172());
        }

        if (this.trackedEntity instanceof BoatEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 1);
        }

        if (this.trackedEntity instanceof EntityCategoryProvider) {
            this.headRotationYaw = MathHelper.floor(this.trackedEntity.getHeadRotation() * 256.0F / 360.0F);
            return new MobSpawnS2CPacket((LivingEntity)this.trackedEntity);
        }

        if (this.trackedEntity instanceof FishingBobberEntity) {
            PlayerEntity var8 = ((FishingBobberEntity)this.trackedEntity).thrower;
            return new EntitySpawnS2CPacket(this.trackedEntity, 90, var8 != null ? var8.getEntityId() : this.trackedEntity.getEntityId());
        }

        if (this.trackedEntity instanceof AbstractArrowEntity) {
            Entity var7 = ((AbstractArrowEntity)this.trackedEntity).owner;
            return new EntitySpawnS2CPacket(this.trackedEntity, 60, var7 != null ? var7.getEntityId() : this.trackedEntity.getEntityId());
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

        if (this.trackedEntity instanceof FireworkRocketEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 76);
        }

        if (this.trackedEntity instanceof ExplosiveProjectileEntity) {
            ExplosiveProjectileEntity var6 = (ExplosiveProjectileEntity)this.trackedEntity;
            EntitySpawnS2CPacket var11 = null;
            byte var14 = 63;
            if (this.trackedEntity instanceof SmallFireballEntity) {
                var14 = 64;
            } else if (this.trackedEntity instanceof WitherSkullEntity) {
                var14 = 66;
            }

            if (var6.target != null) {
                var11 = new EntitySpawnS2CPacket(this.trackedEntity, var14, ((ExplosiveProjectileEntity)this.trackedEntity).target.getEntityId());
            } else {
                var11 = new EntitySpawnS2CPacket(this.trackedEntity, var14, 0);
            }

            var11.setVelocityX((int)(var6.powerX * 8000.0));
            var11.setVelocityY((int)(var6.powerY * 8000.0));
            var11.setVelocityZ((int)(var6.powerZ * 8000.0));
            return var11;
        } else if (this.trackedEntity instanceof EggEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 62);
        } else if (this.trackedEntity instanceof TntEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 50);
        } else if (this.trackedEntity instanceof EndCrystalEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 51);
        } else if (this.trackedEntity instanceof FallingBlockEntity) {
            FallingBlockEntity var5 = (FallingBlockEntity)this.trackedEntity;
            return new EntitySpawnS2CPacket(this.trackedEntity, 70, Block.getByBlockState(var5.getBlockState()));
        } else if (this.trackedEntity instanceof ArmorStandEntity) {
            return new EntitySpawnS2CPacket(this.trackedEntity, 78);
        } else if (this.trackedEntity instanceof PaintingEntity) {
            return new PaintingSpawnS2CPacket((PaintingEntity)this.trackedEntity);
        } else if (this.trackedEntity instanceof ItemFrameEntity) {
            ItemFrameEntity var4 = (ItemFrameEntity)this.trackedEntity;
            EntitySpawnS2CPacket var10 = new EntitySpawnS2CPacket(this.trackedEntity, 71, var4.direction.getHorizontal());
            BlockPos var13 = var4.getTilePos();
            var10.setX(MathHelper.floor(var13.getX() * 32));
            var10.setY(MathHelper.floor(var13.getY() * 32));
            var10.setZ(MathHelper.floor(var13.getZ() * 32));
            return var10;
        } else if (this.trackedEntity instanceof LeashKnotEntity) {
            LeashKnotEntity var1 = (LeashKnotEntity)this.trackedEntity;
            EntitySpawnS2CPacket var2 = new EntitySpawnS2CPacket(this.trackedEntity, 77);
            BlockPos var3 = var1.getTilePos();
            var2.setX(MathHelper.floor(var3.getX() * 32));
            var2.setY(MathHelper.floor(var3.getY() * 32));
            var2.setZ(MathHelper.floor(var3.getZ() * 32));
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
            var1.stopTracking(this.trackedEntity);
        }
    }
}

