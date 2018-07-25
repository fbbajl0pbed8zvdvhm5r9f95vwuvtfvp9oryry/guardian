package net.minecraft.server;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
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
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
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
    private final Entity entity;
    private final int trackingRange;
    private int viewDistance;
    private final int updateInterval;
    private long lastX;
    private long lastY;
    private long lastZ;
    private int lastYaw;
    private int lastPitch;
    private int lastHeadYaw;
    private double velocityX;
    private double velocityY;
    private double velocityZ;
    public int ticks;
    private double x;
    private double y;
    private double z;
    private boolean initialized;
    private final boolean syncVelocity;
    private int ticksWithoutVehicle;
    private List<Entity> passengers = Collections.emptyList();
    private boolean riding;
    private boolean onGround;
    public boolean moved;
    private final Set<ServerPlayerEntity> players = Sets.newHashSet();

    public TrackedEntity(Entity entity, int i, int j, int k, boolean bl) {
        this.entity = entity;
        this.trackingRange = i;
        this.viewDistance = j;
        this.updateInterval = k;
        this.syncVelocity = bl;
        this.lastX = EntityMap.packCoordinate(entity.x);
        this.lastY = EntityMap.packCoordinate(entity.y);
        this.lastZ = EntityMap.packCoordinate(entity.z);
        this.lastYaw = MathHelper.floor(entity.yaw * 256.0F / 360.0F);
        this.lastPitch = MathHelper.floor(entity.pitch * 256.0F / 360.0F);
        this.lastHeadYaw = MathHelper.floor(entity.getHeadYaw() * 256.0F / 360.0F);
        this.onGround = entity.onGround;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof TrackedEntity ? ((TrackedEntity)object).entity.getNetworkId() == this.entity.getNetworkId() : false;
    }

    @Override
    public int hashCode() {
        return this.entity.getNetworkId();
    }

    public void tick(List<PlayerEntity> list) {
        this.moved = false;
        if (!this.initialized || this.entity.squaredDistanceTo(this.x, this.y, this.z) > 16.0) {
            this.x = this.entity.x;
            this.y = this.entity.y;
            this.z = this.entity.z;
            this.initialized = true;
            this.moved = true;
            this.updatePlayers(list);
        }

        List<Entity> list2 = this.entity.getPassengers();
        if (!list2.equals(this.passengers)) {
            this.passengers = list2;
            this.sendPacket(new EntityPassengersS2CPacket(this.entity));
        }

        if (this.entity instanceof ItemFrameEntity && this.ticks % 10 == 0) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.entity;
            ItemStack itemStack = itemFrameEntity.getDisplayItem();
            if (itemStack.getItem() instanceof FilledMapItem) {
                SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, this.entity.world);

                for (PlayerEntity playerEntity : list) {
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)playerEntity;
                    savedMapData.tickHolder(serverPlayerEntity, itemStack);
                    Packet<?> packet = ((FilledMapItem)itemStack.getItem()).getUpdatePacket(itemStack, this.entity.world, serverPlayerEntity);
                    if (packet != null) {
                        serverPlayerEntity.networkHandler.sendPacket(packet);
                    }
                }
            }

            this.sendDataAndAttributes();
        }

        if (this.ticks % this.updateInterval == 0 || this.entity.velocityDirty || this.entity.getSyncedData().isDirty()) {
            if (this.entity.isRiding()) {
                int i = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int j = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                boolean bl = Math.abs(i - this.lastYaw) >= 1 || Math.abs(j - this.lastPitch) >= 1;
                if (bl) {
                    this.sendPacket(new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)i, (byte)j, this.entity.onGround));
                    this.lastYaw = i;
                    this.lastPitch = j;
                }

                this.lastX = EntityMap.packCoordinate(this.entity.x);
                this.lastY = EntityMap.packCoordinate(this.entity.y);
                this.lastZ = EntityMap.packCoordinate(this.entity.z);
                this.sendDataAndAttributes();
                this.riding = true;
            } else {
                this.ticksWithoutVehicle++;
                long l = EntityMap.packCoordinate(this.entity.x);
                long m = EntityMap.packCoordinate(this.entity.y);
                long n = EntityMap.packCoordinate(this.entity.z);
                int k = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int o = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                long p = l - this.lastX;
                long q = m - this.lastY;
                long r = n - this.lastZ;
                Packet<?> packet2 = null;
                boolean bl2 = p * p + q * q + r * r >= 128L || this.ticks % 60 == 0;
                boolean bl3 = Math.abs(k - this.lastYaw) >= 1 || Math.abs(o - this.lastPitch) >= 1;
                if (this.ticks > 0 || this.entity instanceof AbstractArrowEntity) {
                    if (p >= -32768L
                        && p < 32768L
                        && q >= -32768L
                        && q < 32768L
                        && r >= -32768L
                        && r < 32768L
                        && this.ticksWithoutVehicle <= 400
                        && !this.riding
                        && this.onGround == this.entity.onGround) {
                        if ((!bl2 || !bl3) && !(this.entity instanceof AbstractArrowEntity)) {
                            if (bl2) {
                                packet2 = new EntityMoveS2CPacket.Position(this.entity.getNetworkId(), p, q, r, this.entity.onGround);
                            } else if (bl3) {
                                packet2 = new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)k, (byte)o, this.entity.onGround);
                            }
                        } else {
                            packet2 = new EntityMoveS2CPacket.PositionAndAngles(this.entity.getNetworkId(), p, q, r, (byte)k, (byte)o, this.entity.onGround);
                        }
                    } else {
                        this.onGround = this.entity.onGround;
                        this.ticksWithoutVehicle = 0;
                        this.onEntityTeleported();
                        packet2 = new EntityTeleportS2CPacket(this.entity);
                    }
                }

                boolean bl4 = this.syncVelocity || this.entity.velocityDirty;
                if (this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isFallFlying()) {
                    bl4 = true;
                }

                if (bl4 && this.ticks > 0) {
                    double d = this.entity.velocityX - this.velocityX;
                    double e = this.entity.velocityY - this.velocityY;
                    double f = this.entity.velocityZ - this.velocityZ;
                    double g = 0.02;
                    double h = d * d + e * e + f * f;
                    if (h > 4.0E-4 || h > 0.0 && this.entity.velocityX == 0.0 && this.entity.velocityY == 0.0 && this.entity.velocityZ == 0.0) {
                        this.velocityX = this.entity.velocityX;
                        this.velocityY = this.entity.velocityY;
                        this.velocityZ = this.entity.velocityZ;
                        this.sendPacket(new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.velocityX, this.velocityY, this.velocityZ));
                    }
                }

                if (packet2 != null) {
                    this.sendPacket(packet2);
                }

                this.sendDataAndAttributes();
                if (bl2) {
                    this.lastX = l;
                    this.lastY = m;
                    this.lastZ = n;
                }

                if (bl3) {
                    this.lastYaw = k;
                    this.lastPitch = o;
                }

                this.riding = false;
            }

            int s = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            if (Math.abs(s - this.lastHeadYaw) >= 1) {
                this.sendPacket(new EntityHeadAnglesS2CPacket(this.entity, (byte)s));
                this.lastHeadYaw = s;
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
        SyncedData syncedData = this.entity.getSyncedData();
        if (syncedData.isDirty()) {
            this.sendPacketToAll(new EntityDataS2CPacket(this.entity.getNetworkId(), syncedData, false));
        }

        if (this.entity instanceof LivingEntity) {
            EntityAttributeContainer entityAttributeContainer = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
            Set<EntityAttributeInstance> set = entityAttributeContainer.getTracked();
            if (!set.isEmpty()) {
                this.sendPacketToAll(new EntityAttributesS2CPacket(this.entity.getNetworkId(), set));
            }

            set.clear();
        }
    }

    public void sendPacket(Packet<?> packet) {
        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            serverPlayerEntity.networkHandler.sendPacket(packet);
        }
    }

    public void sendPacketToAll(Packet<?> packet) {
        this.sendPacket(packet);
        if (this.entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.entity).networkHandler.sendPacket(packet);
        }
    }

    public void onRemoved() {
        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            this.entity.stopTrackedBy(serverPlayerEntity);
            serverPlayerEntity.sendRemoveEntity(this.entity);
        }
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.contains(serverPlayerEntity)) {
            this.entity.stopTrackedBy(serverPlayerEntity);
            serverPlayerEntity.sendRemoveEntity(this.entity);
            this.players.remove(serverPlayerEntity);
        }
    }

    public void updatePlayer(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity != this.entity) {
            if (this.broadcastTo(serverPlayerEntity)) {
                if (!this.players.contains(serverPlayerEntity) && (this.isInViewOfPlayer(serverPlayerEntity) || this.entity.teleporting)) {
                    this.players.add(serverPlayerEntity);
                    Packet<?> packet = this.createAddEntityPacket();
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                    if (!this.entity.getSyncedData().isEmpty()) {
                        serverPlayerEntity.networkHandler.sendPacket(new EntityDataS2CPacket(this.entity.getNetworkId(), this.entity.getSyncedData(), true));
                    }

                    boolean bl = this.syncVelocity;
                    if (this.entity instanceof LivingEntity) {
                        EntityAttributeContainer entityAttributeContainer = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
                        Collection<EntityAttributeInstance> collection = entityAttributeContainer.getTrackable();
                        if (!collection.isEmpty()) {
                            serverPlayerEntity.networkHandler.sendPacket(new EntityAttributesS2CPacket(this.entity.getNetworkId(), collection));
                        }

                        if (((LivingEntity)this.entity).isFallFlying()) {
                            bl = true;
                        }
                    }

                    this.velocityX = this.entity.velocityX;
                    this.velocityY = this.entity.velocityY;
                    this.velocityZ = this.entity.velocityZ;
                    if (bl && !(packet instanceof AddMobS2CPacket)) {
                        serverPlayerEntity.networkHandler
                            .sendPacket(
                                new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.entity.velocityX, this.entity.velocityY, this.entity.velocityZ)
                            );
                    }

                    if (this.entity instanceof LivingEntity) {
                        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                            ItemStack itemStack = ((LivingEntity)this.entity).getEquipment(equipmentSlot);
                            if (!itemStack.isEmpty()) {
                                serverPlayerEntity.networkHandler
                                    .sendPacket(new EntityEquipmentS2CPacket(this.entity.getNetworkId(), equipmentSlot, itemStack));
                            }
                        }
                    }

                    if (this.entity instanceof PlayerEntity) {
                        PlayerEntity playerEntity = (PlayerEntity)this.entity;
                        if (playerEntity.isSleeping()) {
                            serverPlayerEntity.networkHandler.sendPacket(new PlayerSleepS2CPacket(playerEntity, new BlockPos(this.entity)));
                        }
                    }

                    if (this.entity instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity)this.entity;

                        for (StatusEffectInstance statusEffectInstance : livingEntity.getStatusEffects()) {
                            serverPlayerEntity.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.entity.getNetworkId(), statusEffectInstance));
                        }
                    }

                    if (!this.entity.getPassengers().isEmpty()) {
                        serverPlayerEntity.networkHandler.sendPacket(new EntityPassengersS2CPacket(this.entity));
                    }

                    if (this.entity.isRiding()) {
                        serverPlayerEntity.networkHandler.sendPacket(new EntityPassengersS2CPacket(this.entity.getMount()));
                    }

                    this.entity.startTrackedBy(serverPlayerEntity);
                    serverPlayerEntity.cancelRemoveEntity(this.entity);
                }
            } else if (this.players.contains(serverPlayerEntity)) {
                this.players.remove(serverPlayerEntity);
                this.entity.stopTrackedBy(serverPlayerEntity);
                serverPlayerEntity.sendRemoveEntity(this.entity);
            }
        }
    }

    public boolean broadcastTo(ServerPlayerEntity serverPlayerEntity) {
        double d = serverPlayerEntity.x - this.lastX / 4096.0;
        double e = serverPlayerEntity.z - this.lastZ / 4096.0;
        int i = Math.min(this.trackingRange, this.viewDistance);
        return d >= -i && d <= i && e >= -i && e <= i && this.entity.broadcastTo(serverPlayerEntity);
    }

    private boolean isInViewOfPlayer(ServerPlayerEntity serverPlayerEntity) {
        return serverPlayerEntity.getServerWorld().getChunkMap().isChunkWithinView(serverPlayerEntity, this.entity.chunkX, this.entity.chunkZ);
    }

    public void updatePlayers(List<PlayerEntity> list) {
        for (int i = 0; i < list.size(); i++) {
            this.updatePlayer((ServerPlayerEntity)list.get(i));
        }
    }

    private Packet<?> createAddEntityPacket() {
        if (this.entity.removed) {
            LOGGER.warn("Fetching addPacket for removed entity");
        }

        if (this.entity instanceof ServerPlayerEntity) {
            return new AddPlayerS2CPacket((PlayerEntity)this.entity);
        }

        if (this.entity instanceof SpawnableEntity) {
            this.lastHeadYaw = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            return new AddMobS2CPacket((LivingEntity)this.entity);
        }

        if (this.entity instanceof PaintingEntity) {
            return new AddPaintingS2CPacket((PaintingEntity)this.entity);
        }

        if (this.entity instanceof ItemEntity) {
            return new AddEntityS2CPacket(this.entity, 2, 1);
        }

        if (this.entity instanceof MinecartEntity) {
            MinecartEntity minecartEntity = (MinecartEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 10, minecartEntity.getMinecartType().getIndex());
        }

        if (this.entity instanceof BoatEntity) {
            return new AddEntityS2CPacket(this.entity, 1);
        }

        if (this.entity instanceof ExperienceOrbEntity) {
            return new AddExperienceOrbS2CPacket((ExperienceOrbEntity)this.entity);
        }

        if (this.entity instanceof FishingBobberEntity) {
            Entity entity = ((FishingBobberEntity)this.entity).getOwner();
            return new AddEntityS2CPacket(this.entity, 90, entity == null ? this.entity.getNetworkId() : entity.getNetworkId());
        }

        if (this.entity instanceof SpectralArrowEntity) {
            Entity entity2 = ((SpectralArrowEntity)this.entity).getEntity();
            return new AddEntityS2CPacket(this.entity, 91, 1 + (entity2 == null ? this.entity.getNetworkId() : entity2.getNetworkId()));
        }

        if (this.entity instanceof ArrowEntity) {
            Entity entity3 = ((AbstractArrowEntity)this.entity).getEntity();
            return new AddEntityS2CPacket(this.entity, 60, 1 + (entity3 == null ? this.entity.getNetworkId() : entity3.getNetworkId()));
        }

        if (this.entity instanceof SnowballEntity) {
            return new AddEntityS2CPacket(this.entity, 61);
        }

        if (this.entity instanceof TridentEntity) {
            Entity entity4 = ((AbstractArrowEntity)this.entity).getEntity();
            return new AddEntityS2CPacket(this.entity, 94, 1 + (entity4 == null ? this.entity.getNetworkId() : entity4.getNetworkId()));
        }

        if (this.entity instanceof LlamaSpitEntity) {
            return new AddEntityS2CPacket(this.entity, 68);
        }

        if (this.entity instanceof PotionEntity) {
            return new AddEntityS2CPacket(this.entity, 73);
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
            ProjectileEntity projectileEntity = (ProjectileEntity)this.entity;
            int i = 63;
            if (this.entity instanceof SmallFireballEntity) {
                i = 64;
            } else if (this.entity instanceof DragonFireballEntity) {
                i = 93;
            } else if (this.entity instanceof WitherSkullEntity) {
                i = 66;
            }

            AddEntityS2CPacket addEntityS2CPacket;
            if (projectileEntity.shooter == null) {
                addEntityS2CPacket = new AddEntityS2CPacket(this.entity, i, 0);
            } else {
                addEntityS2CPacket = new AddEntityS2CPacket(this.entity, i, ((ProjectileEntity)this.entity).shooter.getNetworkId());
            }

            addEntityS2CPacket.setVelocityX((int)(projectileEntity.accelerationX * 8000.0));
            addEntityS2CPacket.setVelocityY((int)(projectileEntity.accelerationY * 8000.0));
            addEntityS2CPacket.setVelocityZ((int)(projectileEntity.accelerationZ * 8000.0));
            return addEntityS2CPacket;
        } else if (this.entity instanceof ShulkerBulletEntity) {
            AddEntityS2CPacket addEntityS2CPacket3 = new AddEntityS2CPacket(this.entity, 67, 0);
            addEntityS2CPacket3.setVelocityX((int)(this.entity.velocityX * 8000.0));
            addEntityS2CPacket3.setVelocityY((int)(this.entity.velocityY * 8000.0));
            addEntityS2CPacket3.setVelocityZ((int)(this.entity.velocityZ * 8000.0));
            return addEntityS2CPacket3;
        } else if (this.entity instanceof EggEntity) {
            return new AddEntityS2CPacket(this.entity, 62);
        } else if (this.entity instanceof EvokerFangsEntity) {
            return new AddEntityS2CPacket(this.entity, 79);
        } else if (this.entity instanceof PrimedTntEntity) {
            return new AddEntityS2CPacket(this.entity, 50);
        } else if (this.entity instanceof EnderCrystalEntity) {
            return new AddEntityS2CPacket(this.entity, 51);
        } else if (this.entity instanceof FallingBlockEntity) {
            FallingBlockEntity fallingBlockEntity = (FallingBlockEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 70, Block.serialize(fallingBlockEntity.getBlock()));
        } else if (this.entity instanceof ArmorStandEntity) {
            return new AddEntityS2CPacket(this.entity, 78);
        } else if (this.entity instanceof ItemFrameEntity) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 71, itemFrameEntity.dir.getId(), itemFrameEntity.getBlockPos());
        } else if (this.entity instanceof LeadKnotEntity) {
            LeadKnotEntity leadKnotEntity = (LeadKnotEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 77, 0, leadKnotEntity.getBlockPos());
        } else if (this.entity instanceof AreaEffectCloudEntity) {
            return new AddEntityS2CPacket(this.entity, 3);
        } else {
            throw new IllegalArgumentException("Don't know how to add " + this.entity.getClass() + "!");
        }
    }

    public void onPlayerRespawn(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.contains(serverPlayerEntity)) {
            this.players.remove(serverPlayerEntity);
            this.entity.stopTrackedBy(serverPlayerEntity);
            serverPlayerEntity.sendRemoveEntity(this.entity);
        }
    }

    public Entity getEntity() {
        return this.entity;
    }

    public void setViewDistance(int i) {
        this.viewDistance = i;
    }

    public void onEntityTeleported() {
        this.initialized = false;
    }
}

