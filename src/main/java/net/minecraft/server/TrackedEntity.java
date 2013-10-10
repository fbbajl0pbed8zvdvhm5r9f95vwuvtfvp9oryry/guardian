package net.minecraft.server;

import java.util.Collection;
import java.util.HashSet;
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
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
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
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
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
    public boolean moved;
    public Set players = new HashSet();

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
            ItemFrameEntity var25 = (ItemFrameEntity)this.entity;
            ItemStack var27 = var25.getDisplayItem();
            if (var27 != null && var27.getItem() instanceof FilledMapItem) {
                SavedMapData var29 = Items.FILLED_MAP.getSavedMapData(var27, this.entity.world);

                for (PlayerEntity var31 : var1) {
                    ServerPlayerEntity var32 = (ServerPlayerEntity)var31;
                    var29.tickHolder(var32, var27);
                    Packet var33 = Items.FILLED_MAP.getUpdatePacket(var27, this.entity.world, var32);
                    if (var33 != null) {
                        var32.networkHandler.sendPacket(var33);
                    }
                }
            }

            this.sendDataAndAttributes();
        } else if (this.ticks % this.updateInterval == 0 || this.entity.velocityDirty || this.entity.getSyncedData().isDirty()) {
            if (this.entity.vehicle == null) {
                this.ticksWithoutVehicle++;
                int var23 = this.entity.size.roundCoordinate(this.entity.x);
                int var26 = MathHelper.floor(this.entity.y * 32.0);
                int var28 = this.entity.size.roundCoordinate(this.entity.z);
                int var5 = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int var6 = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                int var7 = var23 - this.lastX;
                int var8 = var26 - this.lastY;
                int var9 = var28 - this.lastZ;
                Packet var10 = null;
                boolean var11 = Math.abs(var7) >= 4 || Math.abs(var8) >= 4 || Math.abs(var9) >= 4 || this.ticks % 60 == 0;
                boolean var12 = Math.abs(var5 - this.lastYaw) >= 4 || Math.abs(var6 - this.lastPitch) >= 4;
                if (this.ticks > 0 || this.entity instanceof ArrowEntity) {
                    if (var7 < -128 || var7 >= 128 || var8 < -128 || var8 >= 128 || var9 < -128 || var9 >= 128 || this.ticksWithoutVehicle > 400 || this.riding
                        )
                     {
                        this.ticksWithoutVehicle = 0;
                        var10 = new EntityTeleportS2CPacket(this.entity.getNetworkId(), var23, var26, var28, (byte)var5, (byte)var6);
                    } else if (var11 && var12) {
                        var10 = new EntityMoveS2CPacket__PositionAndAngles(
                            this.entity.getNetworkId(), (byte)var7, (byte)var8, (byte)var9, (byte)var5, (byte)var6
                        );
                    } else if (var11) {
                        var10 = new EntityMoveS2CPacket__Position(this.entity.getNetworkId(), (byte)var7, (byte)var8, (byte)var9);
                    } else if (var12) {
                        var10 = new EntityMoveS2CPacket__Angles(this.entity.getNetworkId(), (byte)var5, (byte)var6);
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
                    this.lastX = var23;
                    this.lastY = var26;
                    this.lastZ = var28;
                }

                if (var12) {
                    this.lastYaw = var5;
                    this.lastPitch = var6;
                }

                this.riding = false;
            } else {
                int var2 = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int var3 = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                boolean var4 = Math.abs(var2 - this.lastYaw) >= 4 || Math.abs(var3 - this.lastPitch) >= 4;
                if (var4) {
                    this.sendPacket(new EntityMoveS2CPacket__Angles(this.entity.getNetworkId(), (byte)var2, (byte)var3));
                    this.lastYaw = var2;
                    this.lastPitch = var3;
                }

                this.lastX = this.entity.size.roundCoordinate(this.entity.x);
                this.lastY = MathHelper.floor(this.entity.y * 32.0);
                this.lastZ = this.entity.size.roundCoordinate(this.entity.z);
                this.sendDataAndAttributes();
                this.riding = true;
            }

            int var24 = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            if (Math.abs(var24 - this.lastHeadYaw) >= 4) {
                this.sendPacket(new EntityHeadAnglesS2CPacket(this.entity.getNetworkId(), (byte)var24));
                this.lastHeadYaw = var24;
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
            var2.removedEntities.add(this.entity.getNetworkId());
        }
    }

    public void removePlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            var1.removedEntities.add(this.entity.getNetworkId());
            this.players.remove(var1);
        }
    }

    public void updatePlayer(ServerPlayerEntity var1) {
        if (var1 != this.entity) {
            double var2 = var1.x - this.lastX / 32;
            double var4 = var1.z - this.lastZ / 32;
            if (var2 >= -this.trackingRange && var2 <= this.trackingRange && var4 >= -this.trackingRange && var4 <= this.trackingRange) {
                if (!this.players.contains(var1) && (this.isInViewOfPlayer(var1) || this.entity.teleporting)) {
                    this.players.add(var1);
                    Packet var6 = this.createAddEntityPacket();
                    var1.networkHandler.sendPacket(var6);
                    if (!this.entity.getSyncedData().isEmpty()) {
                        var1.networkHandler.sendPacket(new EntityDataS2CPacket(this.entity.getNetworkId(), this.entity.getSyncedData(), true));
                    }

                    if (this.entity instanceof LivingEntity) {
                        EntityAttributeContainer var7 = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
                        Collection var8 = var7.getTrackable();
                        if (!var8.isEmpty()) {
                            var1.networkHandler.sendPacket(new EntityAttributesS2CPacket(this.entity.getNetworkId(), var8));
                        }
                    }

                    this.velocityX = this.entity.velocityX;
                    this.velocityY = this.entity.velocityY;
                    this.velocityZ = this.entity.velocityZ;
                    if (this.syncVelocity && !(var6 instanceof AddMobS2CPacket)) {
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
                        for (int var10 = 0; var10 < 5; var10++) {
                            ItemStack var13 = ((LivingEntity)this.entity).getEquipment(var10);
                            if (var13 != null) {
                                var1.networkHandler.sendPacket(new EntityEquipmentS2CPacket(this.entity.getNetworkId(), var10, var13));
                            }
                        }
                    }

                    if (this.entity instanceof PlayerEntity) {
                        PlayerEntity var11 = (PlayerEntity)this.entity;
                        if (var11.isSleeping()) {
                            var1.networkHandler
                                .sendPacket(
                                    new PlayerSleepS2CPacket(
                                        this.entity, 0, MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z)
                                    )
                                );
                        }
                    }

                    if (this.entity instanceof LivingEntity) {
                        LivingEntity var12 = (LivingEntity)this.entity;

                        for (StatusEffectInstance var9 : var12.getStatusEffects()) {
                            var1.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.entity.getNetworkId(), var9));
                        }
                    }
                }
            } else if (this.players.contains(var1)) {
                this.players.remove(var1);
                var1.removedEntities.add(this.entity.getNetworkId());
            }
        }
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
            return new AddEntityS2CPacket(this.entity, 10, var9.getMinecartType());
        }

        if (this.entity instanceof BoatEntity) {
            return new AddEntityS2CPacket(this.entity, 1);
        }

        if (this.entity instanceof SpawnableEntity || this.entity instanceof EnderDragonEntity) {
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
            byte var3 = 63;
            if (this.entity instanceof SmallFireballEntity) {
                var3 = 64;
            } else if (this.entity instanceof WitherSkullEntity) {
                var3 = 66;
            }

            if (var6.shooter != null) {
                var11 = new AddEntityS2CPacket(this.entity, var3, ((ProjectileEntity)this.entity).shooter.getNetworkId());
            } else {
                var11 = new AddEntityS2CPacket(this.entity, var3, 0);
            }

            var11.velocityX = (int)(var6.accelerationX * 8000.0);
            var11.velocityY = (int)(var6.accelerationY * 8000.0);
            var11.velocityZ = (int)(var6.accelerationZ * 8000.0);
            return var11;
        } else if (this.entity instanceof EggEntity) {
            return new AddEntityS2CPacket(this.entity, 62);
        } else if (this.entity instanceof PrimedTntEntity) {
            return new AddEntityS2CPacket(this.entity, 50);
        } else if (this.entity instanceof EnderCrystalEntity) {
            return new AddEntityS2CPacket(this.entity, 51);
        } else if (this.entity instanceof FallingBlockEntity) {
            FallingBlockEntity var5 = (FallingBlockEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 70, Block.getId(var5.getBlock()) | var5.metadata << 16);
        } else if (this.entity instanceof PaintingEntity) {
            return new AddPaintingS2CPacket((PaintingEntity)this.entity);
        } else if (this.entity instanceof ItemFrameEntity) {
            ItemFrameEntity var4 = (ItemFrameEntity)this.entity;
            AddEntityS2CPacket var10 = new AddEntityS2CPacket(this.entity, 71, var4.dir);
            var10.x = MathHelper.floor(var4.blockX * 32);
            var10.y = MathHelper.floor(var4.blockY * 32);
            var10.z = MathHelper.floor(var4.blockZ * 32);
            return var10;
        } else if (this.entity instanceof LeadKnotEntity) {
            LeadKnotEntity var1 = (LeadKnotEntity)this.entity;
            AddEntityS2CPacket var2 = new AddEntityS2CPacket(this.entity, 77);
            var2.x = MathHelper.floor(var1.blockX * 32);
            var2.y = MathHelper.floor(var1.blockY * 32);
            var2.z = MathHelper.floor(var1.blockZ * 32);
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
            var1.removedEntities.add(this.entity.getNetworkId());
        }
    }
}

