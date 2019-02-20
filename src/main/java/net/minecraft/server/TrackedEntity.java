package net.minecraft.server;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeContainer;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.effect.StatusEffectInstance;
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
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TrackedEntity {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld f_84636039;
    private final Entity entity;
    private final int updateInterval;
    private final boolean syncVelocity;
    private final Consumer<Packet<?>> f_75833972;
    private long lastX;
    private long lastY;
    private long lastZ;
    private int lastYaw;
    private int lastPitch;
    private int lastHeadYaw;
    private double velocityX;
    private double velocityY;
    private double velocityZ;
    private int ticks;
    private int ticksWithoutVehicle;
    private List<Entity> passengers = Collections.emptyList();
    private boolean riding;
    private boolean onGround;

    public TrackedEntity(ServerWorld serverWorld, Entity entity, int i, boolean bl, Consumer<Packet<?>> consumer) {
        this.f_84636039 = serverWorld;
        this.f_75833972 = consumer;
        this.entity = entity;
        this.updateInterval = i;
        this.syncVelocity = bl;
        this.m_20877542();
        this.lastYaw = MathHelper.floor(entity.yaw * 256.0F / 360.0F);
        this.lastPitch = MathHelper.floor(entity.pitch * 256.0F / 360.0F);
        this.lastHeadYaw = MathHelper.floor(entity.getHeadYaw() * 256.0F / 360.0F);
        this.onGround = entity.onGround;
    }

    public void m_79352055() {
        List<Entity> list = this.entity.getPassengers();
        if (!list.equals(this.passengers)) {
            this.passengers = list;
            this.f_75833972.accept(new EntityPassengersS2CPacket(this.entity));
        }

        if (this.entity instanceof ItemFrameEntity && this.ticks % 10 == 0) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.entity;
            ItemStack itemStack = itemFrameEntity.getDisplayItem();
            if (itemStack.getItem() instanceof FilledMapItem) {
                SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, this.f_84636039);

                for (ServerPlayerEntity serverPlayerEntity : this.f_84636039.m_82008136()) {
                    savedMapData.tickHolder(serverPlayerEntity, itemStack);
                    Packet<?> packet = ((FilledMapItem)itemStack.getItem()).getUpdatePacket(itemStack, this.f_84636039, serverPlayerEntity);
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
                    this.f_75833972.accept(new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)i, (byte)j, this.entity.onGround));
                    this.lastYaw = i;
                    this.lastPitch = j;
                }

                this.m_20877542();
                this.sendDataAndAttributes();
                this.riding = true;
            } else {
                this.ticksWithoutVehicle++;
                int k = MathHelper.floor(this.entity.yaw * 256.0F / 360.0F);
                int l = MathHelper.floor(this.entity.pitch * 256.0F / 360.0F);
                Vec3d vec3d = new Vec3d(this.entity.x, this.entity.y, this.entity.z)
                    .subtract(EntityMoveS2CPacket.m_71627173(this.lastX, this.lastY, this.lastZ));
                boolean bl2 = vec3d.squaredDistanceToOrigin() >= 7.6293945E-6F;
                Packet<?> packet2 = null;
                boolean bl3 = bl2 || this.ticks % 60 == 0;
                boolean bl4 = Math.abs(k - this.lastYaw) >= 1 || Math.abs(l - this.lastPitch) >= 1;
                if (this.ticks > 0 || this.entity instanceof AbstractArrowEntity) {
                    long m = EntityMoveS2CPacket.m_84703404(vec3d.x);
                    long n = EntityMoveS2CPacket.m_84703404(vec3d.y);
                    long o = EntityMoveS2CPacket.m_84703404(vec3d.z);
                    boolean bl5 = m < -32768L || m > 32767L || n < -32768L || n > 32767L || o < -32768L || o > 32767L;
                    if (!bl5 && this.ticksWithoutVehicle <= 400 && !this.riding && this.onGround == this.entity.onGround) {
                        if ((!bl3 || !bl4) && !(this.entity instanceof AbstractArrowEntity)) {
                            if (bl3) {
                                packet2 = new EntityMoveS2CPacket.Position(this.entity.getNetworkId(), (short)m, (short)n, (short)o, this.entity.onGround);
                            } else if (bl4) {
                                packet2 = new EntityMoveS2CPacket.Angles(this.entity.getNetworkId(), (byte)k, (byte)l, this.entity.onGround);
                            }
                        } else {
                            packet2 = new EntityMoveS2CPacket.PositionAndAngles(
                                this.entity.getNetworkId(), (short)m, (short)n, (short)o, (byte)k, (byte)l, this.entity.onGround
                            );
                        }
                    } else {
                        this.onGround = this.entity.onGround;
                        this.ticksWithoutVehicle = 0;
                        packet2 = new EntityTeleportS2CPacket(this.entity);
                    }
                }

                if ((this.syncVelocity || this.entity.velocityDirty || this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isFallFlying())
                    && this.ticks > 0) {
                    double d = this.entity.velocityX - this.velocityX;
                    double e = this.entity.velocityY - this.velocityY;
                    double f = this.entity.velocityZ - this.velocityZ;
                    double g = 0.02;
                    double h = d * d + e * e + f * f;
                    if (h > 4.0E-4 || h > 0.0 && this.entity.velocityX == 0.0 && this.entity.velocityY == 0.0 && this.entity.velocityZ == 0.0) {
                        this.velocityX = this.entity.velocityX;
                        this.velocityY = this.entity.velocityY;
                        this.velocityZ = this.entity.velocityZ;
                        this.f_75833972.accept(new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.velocityX, this.velocityY, this.velocityZ));
                    }
                }

                if (packet2 != null) {
                    this.f_75833972.accept(packet2);
                }

                this.sendDataAndAttributes();
                if (bl3) {
                    this.m_20877542();
                }

                if (bl4) {
                    this.lastYaw = k;
                    this.lastPitch = l;
                }

                this.riding = false;
            }

            int p = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
            if (Math.abs(p - this.lastHeadYaw) >= 1) {
                this.f_75833972.accept(new EntityHeadAnglesS2CPacket(this.entity, (byte)p));
                this.lastHeadYaw = p;
            }

            this.entity.velocityDirty = false;
        }

        this.ticks++;
        if (this.entity.damaged) {
            this.m_77123039(new EntityVelocityS2CPacket(this.entity));
            this.entity.damaged = false;
        }
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        this.entity.stopTrackedBy(serverPlayerEntity);
        serverPlayerEntity.sendRemoveEntity(this.entity);
    }

    public void m_04942039(ServerPlayerEntity serverPlayerEntity) {
        this.m_03613172(serverPlayerEntity.networkHandler::sendPacket);
        this.entity.startTrackedBy(serverPlayerEntity);
        serverPlayerEntity.cancelRemoveEntity(this.entity);
    }

    public void m_03613172(Consumer<Packet<?>> consumer) {
        if (this.entity.removed) {
            LOGGER.warn("Fetching addPacket for removed entity");
        }

        Packet<?> packet = this.entity.m_00781305();
        this.lastHeadYaw = MathHelper.floor(this.entity.getHeadYaw() * 256.0F / 360.0F);
        consumer.accept(packet);
        if (!this.entity.getSyncedData().isEmpty()) {
            consumer.accept(new EntityDataS2CPacket(this.entity.getNetworkId(), this.entity.getSyncedData(), true));
        }

        boolean bl = this.syncVelocity;
        if (this.entity instanceof LivingEntity) {
            EntityAttributeContainer entityAttributeContainer = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
            Collection<EntityAttributeInstance> collection = entityAttributeContainer.getTrackable();
            if (!collection.isEmpty()) {
                consumer.accept(new EntityAttributesS2CPacket(this.entity.getNetworkId(), collection));
            }

            if (((LivingEntity)this.entity).isFallFlying()) {
                bl = true;
            }
        }

        this.velocityX = this.entity.velocityX;
        this.velocityY = this.entity.velocityY;
        this.velocityZ = this.entity.velocityZ;
        if (bl && !(packet instanceof AddMobS2CPacket)) {
            consumer.accept(new EntityVelocityS2CPacket(this.entity.getNetworkId(), this.entity.velocityX, this.entity.velocityY, this.entity.velocityZ));
        }

        if (this.entity instanceof LivingEntity) {
            for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
                ItemStack itemStack = ((LivingEntity)this.entity).getEquipment(equipmentSlot);
                if (!itemStack.isEmpty()) {
                    consumer.accept(new EntityEquipmentS2CPacket(this.entity.getNetworkId(), equipmentSlot, itemStack));
                }
            }
        }

        if (this.entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)this.entity;

            for (StatusEffectInstance statusEffectInstance : livingEntity.getStatusEffects()) {
                consumer.accept(new EntityStatusEffectS2CPacket(this.entity.getNetworkId(), statusEffectInstance));
            }
        }

        if (!this.entity.getPassengers().isEmpty()) {
            consumer.accept(new EntityPassengersS2CPacket(this.entity));
        }

        if (this.entity.isRiding()) {
            consumer.accept(new EntityPassengersS2CPacket(this.entity.getMount()));
        }
    }

    private void sendDataAndAttributes() {
        SyncedData syncedData = this.entity.getSyncedData();
        if (syncedData.isDirty()) {
            this.m_77123039(new EntityDataS2CPacket(this.entity.getNetworkId(), syncedData, false));
        }

        if (this.entity instanceof LivingEntity) {
            EntityAttributeContainer entityAttributeContainer = (EntityAttributeContainer)((LivingEntity)this.entity).getAttributes();
            Set<EntityAttributeInstance> set = entityAttributeContainer.getTracked();
            if (!set.isEmpty()) {
                this.m_77123039(new EntityAttributesS2CPacket(this.entity.getNetworkId(), set));
            }

            set.clear();
        }
    }

    private void m_20877542() {
        this.lastX = EntityMoveS2CPacket.m_84703404(this.entity.x);
        this.lastY = EntityMoveS2CPacket.m_84703404(this.entity.y);
        this.lastZ = EntityMoveS2CPacket.m_84703404(this.entity.z);
    }

    public Vec3d m_71750910() {
        return EntityMoveS2CPacket.m_71627173(this.lastX, this.lastY, this.lastZ);
    }

    private void m_77123039(Packet<?> packet) {
        this.f_75833972.accept(packet);
        if (this.entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)this.entity).networkHandler.sendPacket(packet);
        }
    }
}

