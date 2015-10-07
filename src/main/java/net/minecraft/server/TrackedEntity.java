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
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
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
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.potion.Potion;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrackedEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private Entity entity;
    private int trackingRange;
    private int viewDistance;
    private int updateInterval;
    private int lastX;
    private int lastY;
    private int lastZ;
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
    private boolean syncVelocity;
    private int ticksWithoutVehicle;
    private List<Entity> passengers = Collections.emptyList();
    private boolean riding;
    private boolean onGround;
    public boolean moved;
    private Set<ServerPlayerEntity> players = Sets.newHashSet();

    public TrackedEntity(Entity entity, int i, int j, int k, boolean bl) {
        this.entity = entity;
        this.trackingRange = i;
        this.viewDistance = j;
        this.updateInterval = k;
        this.syncVelocity = bl;
        this.lastX = MathHelper.floor(entity.x * 32.0);
        this.lastY = MathHelper.floor(entity.y * 32.0);
        this.lastZ = MathHelper.floor(entity.z * 32.0);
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
        if (!list2.equals(this.passengers) || this.entity.hasPassengers() && this.ticks % 100 == 0) {
            this.passengers = list2;
            this.sendPacket(new EntityPassengersS2CPacket(this.entity));
        }

        if (this.entity instanceof ItemFrameEntity && this.ticks % 10 == 0) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.entity;
            ItemStack itemStack = itemFrameEntity.getDisplayItem();
            if (itemStack != null && itemStack.getItem() instanceof FilledMapItem) {
                SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, this.entity.world);

                for (PlayerEntity playerEntity : list) {
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)playerEntity;
                    savedMapData.tickHolder(serverPlayerEntity, itemStack);
                    Packet packet = Items.FILLED_MAP.getUpdatePacket(itemStack, this.entity.world, serverPlayerEntity);
                    if (packet != null) {
                        serverPlayerEntity.networkHandler.sendPacket(packet);
                    }
                }
            }

            this.sendDataAndAttributes();
        }

        if (this.ticks % this.updateInterval == 0 || this.entity.velocityDirty || this.entity.getSyncedData().isDirty()) {
            if (!this.entity.isRiding()) {
                this.ticksWithoutVehicle++;
                int i = MathHelper.floor(this.entity.x * 32.0);
                int j = MathHelper.floor(this.entity.y * 32.0);
                int k = MathHelper.floor(this.entity.z * 32.0);
                int l = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int m = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                int n = i - this.lastX;
                int o = j - this.lastY;
                int p = k - this.lastZ;
                Packet packet2 = null;
                boolean bl = Math.abs(n) >= 4 || Math.abs(o) >= 4 || Math.abs(p) >= 4 || this.ticks % 60 == 0;
                boolean bl2 = Math.abs(l - this.lastYaw) >= 4 || Math.abs(m - this.lastPitch) >= 4;
                if (this.ticks > 0 || this.entity instanceof AbstractArrowEntity) {
                    if (n >= -128
                        && n < 128
                        && o >= -128
                        && o < 128
                        && p >= -128
                        && p < 128
                        && this.ticksWithoutVehicle <= 400
                        && !this.riding
                        && this.onGround == this.entity.onGround) {
                        if ((!bl || !bl2) && !(this.entity instanceof AbstractArrowEntity)) {
                            if (bl) {
                                packet2 = new EntityMoveS2CPacket.Position(this.entity.getNetworkId(), (byte)n, (byte)o, (byte)p, this.entity.onGround);
                            } else if (bl2) {
                                packet2 = new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)l, (byte)m, this.entity.onGround);
                            }
                        } else {
                            packet2 = new EntityMoveS2CPacket.PositionAndAngles(
                                this.entity.getNetworkId(), (byte)n, (byte)o, (byte)p, (byte)l, (byte)m, this.entity.onGround
                            );
                        }
                    } else {
                        this.onGround = this.entity.onGround;
                        this.ticksWithoutVehicle = 0;
                        this.onEntityTeleported();
                        packet2 = new EntityTeleportS2CPacket(this.entity.getNetworkId(), i, j, k, (byte)l, (byte)m, this.entity.onGround);
                    }
                }

                boolean bl3 = this.syncVelocity;
                if (this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isFallFlying()) {
                    bl3 = true;
                }

                if (bl3) {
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
                if (bl) {
                    this.lastX = i;
                    this.lastY = j;
                    this.lastZ = k;
                }

                if (bl2) {
                    this.lastYaw = l;
                    this.lastPitch = m;
                }

                this.riding = false;
            } else {
                int q = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int r = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                boolean bl4 = Math.abs(q - this.lastYaw) >= 4 || Math.abs(r - this.lastPitch) >= 4;
                if (bl4) {
                    this.sendPacket(new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)q, (byte)r, this.entity.onGround));
                    this.lastYaw = q;
                    this.lastPitch = r;
                }

                this.lastX = MathHelper.floor(this.entity.x * 32.0);
                this.lastY = MathHelper.floor(this.entity.y * 32.0);
                this.lastZ = MathHelper.floor(this.entity.z * 32.0);
                this.sendDataAndAttributes();
                this.riding = true;
            }

            int s = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            if (Math.abs(s - this.lastHeadYaw) >= 4) {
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

    public void sendPacket(Packet packet) {
        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            serverPlayerEntity.networkHandler.sendPacket(packet);
        }
    }

    public void sendPacketToAll(Packet packet) {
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
                    Packet packet = this.createAddEntityPacket();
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

                    if (this.entity instanceof MobEntity && ((MobEntity)this.entity).getLeashHolder() != null) {
                        serverPlayerEntity.networkHandler.sendPacket(new AttachEntityS2CPacket(this.entity, ((MobEntity)this.entity).getLeashHolder()));
                    }

                    if (this.entity instanceof LivingEntity) {
                        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                            ItemStack itemStack = ((LivingEntity)this.entity).getEquipment(equipmentSlot);
                            if (itemStack != null) {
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
        double d = serverPlayerEntity.x - this.lastX / 32;
        double e = serverPlayerEntity.z - this.lastZ / 32;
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
            MinecartEntity minecartEntity = (MinecartEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 10, minecartEntity.getMinecartType().getIndex());
        }

        if (this.entity instanceof BoatEntity) {
            return new AddEntityS2CPacket(this.entity, 1);
        }

        if (this.entity instanceof SpawnableEntity) {
            this.lastHeadYaw = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            return new AddMobS2CPacket((LivingEntity)this.entity);
        }

        if (this.entity instanceof FishingBobberEntity) {
            Entity entity = ((FishingBobberEntity)this.entity).thrower;
            return new AddEntityS2CPacket(this.entity, 90, entity != null ? entity.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof SpectralArrowEntity) {
            Entity entity2 = ((SpectralArrowEntity)this.entity).shooter;
            return new AddEntityS2CPacket(this.entity, 91, entity2 != null ? entity2.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof ArrowEntity) {
            Entity entity3 = ((ArrowEntity)this.entity).shooter;
            return new AddEntityS2CPacket(this.entity, 92, entity3 != null ? entity3.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof AbstractArrowEntity) {
            Entity entity4 = ((AbstractArrowEntity)this.entity).shooter;
            return new AddEntityS2CPacket(this.entity, 60, entity4 != null ? entity4.getNetworkId() : this.entity.getNetworkId());
        }

        if (this.entity instanceof SnowballEntity) {
            return new AddEntityS2CPacket(this.entity, 61);
        }

        if (this.entity instanceof PotionEntity) {
            return new AddEntityS2CPacket(this.entity, 73, Potion.getId(PotionItem.getPotion(((PotionEntity)this.entity).getStatusEffect())));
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
            AddEntityS2CPacket addEntityS2CPacket = null;
            int i = 63;
            if (this.entity instanceof SmallFireballEntity) {
                i = 64;
            } else if (this.entity instanceof DragonFireballEntity) {
                i = 93;
            } else if (this.entity instanceof WitherSkullEntity) {
                i = 66;
            }

            if (projectileEntity.shooter != null) {
                addEntityS2CPacket = new AddEntityS2CPacket(this.entity, i, ((ProjectileEntity)this.entity).shooter.getNetworkId());
            } else {
                addEntityS2CPacket = new AddEntityS2CPacket(this.entity, i, 0);
            }

            addEntityS2CPacket.setVelocityX((int)(projectileEntity.accelerationX * 8000.0));
            addEntityS2CPacket.setVelocityY((int)(projectileEntity.accelerationY * 8000.0));
            addEntityS2CPacket.setVelocityZ((int)(projectileEntity.accelerationZ * 8000.0));
            return addEntityS2CPacket;
        } else if (this.entity instanceof ShulkerBulletEntity) {
            AddEntityS2CPacket addEntityS2CPacket2 = new AddEntityS2CPacket(this.entity, 67, 0);
            addEntityS2CPacket2.setVelocityX((int)(this.entity.velocityX * 8000.0));
            addEntityS2CPacket2.setVelocityY((int)(this.entity.velocityY * 8000.0));
            addEntityS2CPacket2.setVelocityZ((int)(this.entity.velocityZ * 8000.0));
            return addEntityS2CPacket2;
        } else if (this.entity instanceof EggEntity) {
            return new AddEntityS2CPacket(this.entity, 62);
        } else if (this.entity instanceof PrimedTntEntity) {
            return new AddEntityS2CPacket(this.entity, 50);
        } else if (this.entity instanceof EnderCrystalEntity) {
            return new AddEntityS2CPacket(this.entity, 51);
        } else if (this.entity instanceof FallingBlockEntity) {
            FallingBlockEntity fallingBlockEntity = (FallingBlockEntity)this.entity;
            return new AddEntityS2CPacket(this.entity, 70, Block.serialize(fallingBlockEntity.getBlock()));
        } else if (this.entity instanceof ArmorStandEntity) {
            return new AddEntityS2CPacket(this.entity, 78);
        } else if (this.entity instanceof PaintingEntity) {
            return new AddPaintingS2CPacket((PaintingEntity)this.entity);
        } else if (this.entity instanceof ItemFrameEntity) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.entity;
            AddEntityS2CPacket addEntityS2CPacket3 = new AddEntityS2CPacket(this.entity, 71, itemFrameEntity.dir.getIdHorizontal());
            BlockPos blockPos = itemFrameEntity.getBlockPos();
            addEntityS2CPacket3.setX(MathHelper.floor(blockPos.getX() * 32));
            addEntityS2CPacket3.setY(MathHelper.floor(blockPos.getY() * 32));
            addEntityS2CPacket3.setZ(MathHelper.floor(blockPos.getZ() * 32));
            return addEntityS2CPacket3;
        } else if (this.entity instanceof LeadKnotEntity) {
            LeadKnotEntity leadKnotEntity = (LeadKnotEntity)this.entity;
            AddEntityS2CPacket addEntityS2CPacket4 = new AddEntityS2CPacket(this.entity, 77);
            BlockPos blockPos2 = leadKnotEntity.getBlockPos();
            addEntityS2CPacket4.setX(MathHelper.floor(blockPos2.getX() * 32));
            addEntityS2CPacket4.setY(MathHelper.floor(blockPos2.getY() * 32));
            addEntityS2CPacket4.setZ(MathHelper.floor(blockPos2.getZ() * 32));
            return addEntityS2CPacket4;
        } else if (this.entity instanceof ExperienceOrbEntity) {
            return new AddExperienceOrbS2CPacket((ExperienceOrbEntity)this.entity);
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

