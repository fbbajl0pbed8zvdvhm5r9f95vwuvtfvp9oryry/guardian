package net.minecraft.server;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket__Angles;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket__Position;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket__PositionAndAngles;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySyncS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrackedEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    public Entity entity;
    public int trackingRange;
    public int updateInterval;
    public int lastX;
    public int lastY;
    public int lastZ;
    public int lastYaw;
    public int lastPitch;
    public int lastHeadYaw;
    public double velocityX;
    public double velocityY;
    public double velocityZ;
    public int ticks;
    private double x;
    private double y;
    private double z;
    private boolean initialized;
    private boolean syncVelocity;
    private int ticksWithoutVehicle;
    private Entity vehicle;
    private boolean riding;
    private boolean onGround;
    public boolean moved;
    public Set players = Sets.newHashSet();

    public TrackedEntity(Entity var1, int var2, int var3, boolean var4) {
        this.entity = var1;
        this.trackingRange = var2;
        this.updateInterval = var3;
        this.syncVelocity = var4;
        this.lastX = MathHelper.floor(var1.x * 32.0);
        this.lastY = MathHelper.floor(var1.y * 32.0);
        this.lastZ = MathHelper.floor(var1.z * 32.0);
        this.lastYaw = MathHelper.floor(var1.yaw * 256.0F / 360.0F);
        this.lastPitch = MathHelper.floor(var1.pitch * 256.0F / 360.0F);
        this.lastHeadYaw = MathHelper.floor(var1.getHeadYaw() * 256.0F / 360.0F);
        this.onGround = var1.onGround;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof TrackedEntity ? ((TrackedEntity)var1).entity.getNetworkId() == this.entity.getNetworkId() : false;
    }

    @Override
    public int hashCode() {
        return this.entity.getNetworkId();
    }

    public void tick(List var1) {
        this.moved = false;
        if (!this.initialized || this.entity.squaredDistanceTo(this.x, this.y, this.z) > 16.0) {
            this.x = this.entity.x;
            this.y = this.entity.y;
            this.z = this.entity.z;
            this.initialized = true;
            this.moved = true;
            this.updatePlayers(var1);
        }

        if (this.vehicle != this.entity.vehicle || this.entity.vehicle != null && this.ticks % 60 == 0) {
            this.vehicle = this.entity.vehicle;
            this.sendPacket(new AttachEntityS2CPacket(0, this.entity, this.entity.vehicle));
        }

        if (this.entity instanceof ItemFrameEntity && this.ticks % 10 == 0) {
            ItemFrameEntity var2 = (ItemFrameEntity)this.entity;
            ItemStack var3 = var2.getDisplayItem();
            if (var3 != null && var3.getItem() instanceof FilledMapItem) {
                SavedMapData var4 = Items.FILLED_MAP.getSavedMapData(var3, this.entity.world);

                for (PlayerEntity var6 : var1) {
                    ServerPlayerEntity var7 = (ServerPlayerEntity)var6;
                    var4.tickHolder(var7, var3);
                    Packet var8 = Items.FILLED_MAP.getUpdatePacket(var3, this.entity.world, var7);
                    if (var8 != null) {
                        var7.networkHandler.sendPacket(var8);
                    }
                }
            }

            this.sendDataAndAttributes();
        }

        if (this.ticks % this.updateInterval == 0 || this.entity.velocityDirty || this.entity.getSyncedData().isDirty()) {
            if (this.entity.vehicle == null) {
                this.ticksWithoutVehicle++;
                int var24 = MathHelper.floor(this.entity.x * 32.0);
                int var27 = MathHelper.floor(this.entity.y * 32.0);
                int var29 = MathHelper.floor(this.entity.z * 32.0);
                int var30 = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int var31 = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                int var32 = var24 - this.lastX;
                int var33 = var27 - this.lastY;
                int var9 = var29 - this.lastZ;
                Packet var10 = null;
                boolean var11 = Math.abs(var32) >= 4 || Math.abs(var33) >= 4 || Math.abs(var9) >= 4 || this.ticks % 60 == 0;
                boolean var12 = Math.abs(var30 - this.lastYaw) >= 4 || Math.abs(var31 - this.lastPitch) >= 4;
                if (this.ticks > 0 || this.entity instanceof ArrowEntity) {
                    if (var32 >= -128
                        && var32 < 128
                        && var33 >= -128
                        && var33 < 128
                        && var9 >= -128
                        && var9 < 128
                        && this.ticksWithoutVehicle <= 400
                        && !this.riding
                        && this.onGround == this.entity.onGround) {
                        if ((!var11 || !var12) && !(this.entity instanceof ArrowEntity)) {
                            if (var11) {
                                var10 = new EntityMoveS2CPacket__Position(
                                    this.entity.getNetworkId(), (byte)var32, (byte)var33, (byte)var9, this.entity.onGround
                                );
                            } else if (var12) {
                                var10 = new EntityMoveS2CPacket__Angles(this.entity.getNetworkId(), (byte)var30, (byte)var31, this.entity.onGround);
                            }
                        } else {
                            var10 = new EntityMoveS2CPacket__PositionAndAngles(
                                this.entity.getNetworkId(), (byte)var32, (byte)var33, (byte)var9, (byte)var30, (byte)var31, this.entity.onGround
                            );
                        }
                    } else {
                        this.onGround = this.entity.onGround;
                        this.ticksWithoutVehicle = 0;
                        var10 = new EntityTeleportS2CPacket(this.entity.getNetworkId(), var24, var27, var29, (byte)var30, (byte)var31, this.entity.onGround);
                    }
                }

                if (this.syncVelocity) {
                    double var13 = this.entity.velocityX - this.velocityX;
                    double var15 = this.entity.velocityY - this.velocityY;
                    double var17 = this.entity.velocityZ - this.velocityZ;
                    double var19 = 0.02;
                    double var21 = var13 * var13 + var15 * var15 + var17 * var17;
                    if (var21 > var19 * var19 || var21 > 0.0 && this.entity.velocityX == 0.0 && this.entity.velocityY == 0.0 && this.entity.velocityZ == 0.0) {
                        this.velocityX = this.entity.velocityX;
                        this.velocityY = this.entity.velocityY;
                        this.velocityZ = this.entity.velocityZ;
                        this.sendPacket(new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.velocityX, this.velocityY, this.velocityZ));
                    }
                }

                if (var10 != null) {
                    this.sendPacket(var10);
                }

                this.sendDataAndAttributes();
                if (var11) {
                    this.lastX = var24;
                    this.lastY = var27;
                    this.lastZ = var29;
                }

                if (var12) {
                    this.lastYaw = var30;
                    this.lastPitch = var31;
                }

                this.riding = false;
            } else {
                int var23 = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int var26 = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                boolean var28 = Math.abs(var23 - this.lastYaw) >= 4 || Math.abs(var26 - this.lastPitch) >= 4;
                if (var28) {
                    this.sendPacket(new EntityMoveS2CPacket__Angles(this.entity.getNetworkId(), (byte)var23, (byte)var26, this.entity.onGround));
                    this.lastYaw = var23;
                    this.lastPitch = var26;
                }

                this.lastX = MathHelper.floor(this.entity.x * 32.0);
                this.lastY = MathHelper.floor(this.entity.y * 32.0);
                this.lastZ = MathHelper.floor(this.entity.z * 32.0);
                this.sendDataAndAttributes();
                this.riding = true;
            }

            int var25 = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            if (Math.abs(var25 - this.lastHeadYaw) >= 4) {
                this.sendPacket(new EntityHeadAnglesS2CPacket(this.entity, (byte)var25));
                this.lastHeadYaw = var25;
            }

            this.entity.velocityDirty = false;
        }

        this.ticks++;
        if (this.entity.damaged) {
            this.sendPacketToAll(new EntityVelocityS2CPacket(this.entity));
            this.entity.damaged = false;
        }
    }

    private void sendDataAndAttributes() {
        SyncedData var1 = this.entity.getSyncedData();
        if (var1.isDirty()) {
            this.sendPacketToAll(new EntityDataS2CPacket(this.entity.getNetworkId(), var1, false));
        }

        if (this.entity instanceof LivingEntity) {
            EntityAttributeContainer var2 = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
            Set var3 = var2.getTracked();
            if (!var3.isEmpty()) {
                this.sendPacketToAll(new EntityAttributesS2CPacket(this.entity.getNetworkId(), var3));
            }

            var3.clear();
        }
    }

    public void sendPacket(Packet var1) {
        for (ServerPlayerEntity var3 : this.players) {
            var3.networkHandler.sendPacket(var1);
        }
    }

    public void sendPacketToAll(Packet var1) {
        this.sendPacket(var1);
        if (this.entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.entity).networkHandler.sendPacket(var1);
        }
    }

    public void onRemoved() {
        for (ServerPlayerEntity var2 : this.players) {
            var2.sendRemoveEntity(this.entity);
        }
    }

    public void removePlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            var1.sendRemoveEntity(this.entity);
            this.players.remove(var1);
        }
    }

    public void updatePlayer(ServerPlayerEntity var1) {
        if (var1 != this.entity) {
            if (this.broadcastTo(var1)) {
                if (!this.players.contains(var1) && (this.isInViewOfPlayer(var1) || this.entity.teleporting)) {
                    this.players.add(var1);
                    Packet var2 = this.createAddEntityPacket();
                    var1.networkHandler.sendPacket(var2);
                    if (!this.entity.getSyncedData().isEmpty()) {
                        var1.networkHandler.sendPacket(new EntityDataS2CPacket(this.entity.getNetworkId(), this.entity.getSyncedData(), true));
                    }

                    NbtCompound var3 = this.entity.getSyncedNbt();
                    if (var3 != null) {
                        var1.networkHandler.sendPacket(new EntitySyncS2CPacket(this.entity.getNetworkId(), var3));
                    }

                    if (this.entity instanceof LivingEntity) {
                        EntityAttributeContainer var4 = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
                        Collection var5 = var4.getTrackable();
                        if (!var5.isEmpty()) {
                            var1.networkHandler.sendPacket(new EntityAttributesS2CPacket(this.entity.getNetworkId(), var5));
                        }
                    }

                    this.velocityX = this.entity.velocityX;
                    this.velocityY = this.entity.velocityY;
                    this.velocityZ = this.entity.velocityZ;
                    if (this.syncVelocity && !(var2 instanceof AddMobS2CPacket)) {
                        var1.networkHandler
                            .sendPacket(
                                new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.entity.velocityX, this.entity.velocityY, this.entity.velocityZ)
                            );
                    }

                    if (this.entity.vehicle != null) {
                        var1.networkHandler.sendPacket(new AttachEntityS2CPacket(0, this.entity, this.entity.vehicle));
                    }

                    if (this.entity instanceof MobEntity && ((MobEntity)this.entity).getLeashHolder() != null) {
                        var1.networkHandler.sendPacket(new AttachEntityS2CPacket(1, this.entity, ((MobEntity)this.entity).getLeashHolder()));
                    }

                    if (this.entity instanceof LivingEntity) {
                        for (int var7 = 0; var7 < 5; var7++) {
                            ItemStack var10 = ((LivingEntity)this.entity).getEquipment(var7);
                            if (var10 != null) {
                                var1.networkHandler.sendPacket(new EntityEquipmentS2CPacket(this.entity.getNetworkId(), var7, var10));
                            }
                        }
                    }

                    if (this.entity instanceof PlayerEntity) {
                        PlayerEntity var8 = (PlayerEntity)this.entity;
                        if (var8.isSleeping()) {
                            var1.networkHandler.sendPacket(new PlayerSleepS2CPacket(var8, new BlockPos(this.entity)));
                        }
                    }

                    if (this.entity instanceof LivingEntity) {
                        LivingEntity var9 = (LivingEntity)this.entity;

                        for (StatusEffectInstance var6 : var9.getStatusEffects()) {
                            var1.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.entity.getNetworkId(), var6));
                        }
                    }
                }
            } else if (this.players.contains(var1)) {
                this.players.remove(var1);
                var1.sendRemoveEntity(this.entity);
            }
        }
    }

    public boolean broadcastTo(ServerPlayerEntity var1) {
        double var2 = var1.x - this.lastX / 32;
        double var4 = var1.z - this.lastZ / 32;
        return var2 >= -this.trackingRange
            && var2 <= this.trackingRange
            && var4 >= -this.trackingRange
            && var4 <= this.trackingRange
            && this.entity.broadcastTo(var1);
    }

    private boolean isInViewOfPlayer(ServerPlayerEntity var1) {
        return var1.getServerWorld().getChunkMap().isChunkWithinView(var1, this.entity.chunkX, this.entity.chunkZ);
    }

    public void updatePlayers(List var1) {
        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.updatePlayer((ServerPlayerEntity)var1.get(var2));
        }
    }

    private Packet createAddEntityPacket() {
        if (this.entity.removed) {
            LOGGER.warn("Fetching addPacket for removed entity");
        }

        if (this.entity instanceof ItemEntity) {
            return new AddEntityS2CPacket(this.entity, 2, 1);
        }

        if (this.entity instanceof ServerPlayerEntity) {
            return new AddPlayerS2CPacket((PlayerEntity)this.entity);
        }

        if (this.entity instanceof MinecartEntity) {
            MinecartEntity var9 = (MinecartEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 10, var9.getMinecartType().getIndex());
        }

        if (this.entity instanceof BoatEntity) {
            return new AddEntityS2CPacket(this.entity, 1);
        }

        if (this.entity instanceof SpawnableEntity) {
            this.lastHeadYaw = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            return new AddMobS2CPacket((LivingEntity)this.entity);
        }

        if (this.entity instanceof FishingBobberEntity) {
            PlayerEntity var8 = ((FishingBobberEntity)this.entity).thrower;
            return new AddEntityS2CPacket(this.entity, 90, var8 != null ? var8.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof ArrowEntity) {
            Entity var7 = ((ArrowEntity)this.entity).shooter;
            return new AddEntityS2CPacket(this.entity, 60, var7 != null ? var7.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof SnowballEntity) {
            return new AddEntityS2CPacket(this.entity, 61);
        }

        if (this.entity instanceof PotionEntity) {
            return new AddEntityS2CPacket(this.entity, 73, ((PotionEntity)this.entity).getStatusEffect());
        }

        if (this.entity instanceof ExperienceBottleEntity) {
            return new AddEntityS2CPacket(this.entity, 75);
        }

        if (this.entity instanceof EnderPearlEntity) {
            return new AddEntityS2CPacket(this.entity, 65);
        }

        if (this.entity instanceof EnderEyeEntity) {
            return new AddEntityS2CPacket(this.entity, 72);
        }

        if (this.entity instanceof FireworksEntity) {
            return new AddEntityS2CPacket(this.entity, 76);
        }

        if (this.entity instanceof ProjectileEntity) {
            ProjectileEntity var6 = (ProjectileEntity)this.entity;
            AddEntityS2CPacket var11 = null;
            byte var14 = 63;
            if (this.entity instanceof SmallFireballEntity) {
                var14 = 64;
            } else if (this.entity instanceof WitherSkullEntity) {
                var14 = 66;
            }

            if (var6.shooter != null) {
                var11 = new AddEntityS2CPacket(this.entity, var14, ((ProjectileEntity)this.entity).shooter.getNetworkId());
            } else {
                var11 = new AddEntityS2CPacket(this.entity, var14, 0);
            }

            var11.setVelocityX((int)(var6.accelerationX * 8000.0));
            var11.setVelocityY((int)(var6.accelerationY * 8000.0));
            var11.setVelocityZ((int)(var6.accelerationZ * 8000.0));
            return var11;
        } else if (this.entity instanceof EggEntity) {
            return new AddEntityS2CPacket(this.entity, 62);
        } else if (this.entity instanceof PrimedTntEntity) {
            return new AddEntityS2CPacket(this.entity, 50);
        } else if (this.entity instanceof EnderCrystalEntity) {
            return new AddEntityS2CPacket(this.entity, 51);
        } else if (this.entity instanceof FallingBlockEntity) {
            FallingBlockEntity var5 = (FallingBlockEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 70, Block.serialize(var5.getBlock()));
        } else if (this.entity instanceof ArmorStandEntity) {
            return new AddEntityS2CPacket(this.entity, 78);
        } else if (this.entity instanceof PaintingEntity) {
            return new AddPaintingS2CPacket((PaintingEntity)this.entity);
        } else if (this.entity instanceof ItemFrameEntity) {
            ItemFrameEntity var4 = (ItemFrameEntity)this.entity;
            AddEntityS2CPacket var10 = new AddEntityS2CPacket(this.entity, 71, var4.dir.getIdHorizontal());
            BlockPos var13 = var4.getBlockPos();
            var10.setX(MathHelper.floor(var13.getX() * 32));
            var10.setY(MathHelper.floor(var13.getY() * 32));
            var10.setZ(MathHelper.floor(var13.getZ() * 32));
            return var10;
        } else if (this.entity instanceof LeadKnotEntity) {
            LeadKnotEntity var1 = (LeadKnotEntity)this.entity;
            AddEntityS2CPacket var2 = new AddEntityS2CPacket(this.entity, 77);
            BlockPos var3 = var1.getBlockPos();
            var2.setX(MathHelper.floor(var3.getX() * 32));
            var2.setY(MathHelper.floor(var3.getY() * 32));
            var2.setZ(MathHelper.floor(var3.getZ() * 32));
            return var2;
        } else if (this.entity instanceof ExperienceOrbEntity) {
            return new AddExperienceOrbS2CPacket((ExperienceOrbEntity)this.entity);
        } else {
            throw new IllegalArgumentException("Don't know how to add " + this.entity.getClass() + "!");
        }
    }

    public void onPlayerRespawn(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            this.players.remove(var1);
            var1.sendRemoveEntity(this.entity);
        }
    }
}

