package net.minecraft.server;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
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
        this.lastX = EntityMoveS2CPacket.m_84703404(entity.x);
        this.lastY = EntityMoveS2CPacket.m_84703404(entity.y);
        this.lastZ = EntityMoveS2CPacket.m_84703404(entity.z);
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

                this.lastX = EntityMoveS2CPacket.m_84703404(this.entity.x);
                this.lastY = EntityMoveS2CPacket.m_84703404(this.entity.y);
                this.lastZ = EntityMoveS2CPacket.m_84703404(this.entity.z);
                this.sendDataAndAttributes();
                this.riding = true;
            } else {
                this.ticksWithoutVehicle++;
                long l = EntityMoveS2CPacket.m_84703404(this.entity.x);
                long m = EntityMoveS2CPacket.m_84703404(this.entity.y);
                long n = EntityMoveS2CPacket.m_84703404(this.entity.z);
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
                    if (this.entity.removed) {
                        LOGGER.warn("Fetching addPacket for removed entity");
                    }

                    Packet<?> packet = this.entity.m_00781305();
                    this.lastHeadYaw = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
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
        return serverPlayerEntity.getServerWorld().getChunkSource().m_38987274(serverPlayerEntity, this.entity.chunkX, this.entity.chunkZ);
    }

    public void updatePlayers(List<PlayerEntity> list) {
        for (int i = 0; i < list.size(); i++) {
            this.updatePlayer((ServerPlayerEntity)list.get(i));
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

