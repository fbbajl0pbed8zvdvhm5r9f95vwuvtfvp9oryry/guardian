package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.command.argument.ParticleArgument;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AreaEffectCloudEntity extends Entity {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DataAttribute<Float> RADIUS = SyncedData.registerSerializer(AreaEffectCloudEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> POTION = SyncedData.registerSerializer(AreaEffectCloudEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> WAITING = SyncedData.registerSerializer(AreaEffectCloudEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<ParticleOptions> PARTICLE_TYPE = SyncedData.registerSerializer(
        AreaEffectCloudEntity.class, DataSerializers.PARTICLE_OPTIONS_SERIALIZER
    );
    private Potion potion = Potions.EMPTY;
    private final List<StatusEffectInstance> effects = Lists.newArrayList();
    private final Map<Entity, Integer> affectedEntities = Maps.newHashMap();
    private int duration = 600;
    private int waitTime = 20;
    private int reapplicationDelay = 20;
    private boolean colored;
    private int durationOnUse;
    private float radiusOnUse;
    private float radiusPerTick;
    private LivingEntity owner;
    private UUID ownerUuid;

    public AreaEffectCloudEntity(EntityType<? extends AreaEffectCloudEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.immuneToFire = true;
        this.setRadius(3.0F);
    }

    public AreaEffectCloudEntity(World world, double d, double e, double f) {
        this(EntityType.AREA_EFFECT_CLOUD, world);
        this.setPosition(d, e, f);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(POTION, 0);
        this.getSyncedData().register(RADIUS, 0.5F);
        this.getSyncedData().register(WAITING, false);
        this.getSyncedData().register(PARTICLE_TYPE, ParticleTypes.ENTITY_EFFECT);
    }

    public void setRadius(float f) {
        if (!this.world.isClient) {
            this.getSyncedData().set(RADIUS, f);
        }
    }

    @Override
    public void m_84943753() {
        double d = this.x;
        double e = this.y;
        double f = this.z;
        super.m_84943753();
        this.setPosition(d, e, f);
    }

    public float getRadius() {
        return this.getSyncedData().get(RADIUS);
    }

    public void setPotion(Potion potion) {
        this.potion = potion;
        if (!this.colored) {
            this.updatePotionData();
        }
    }

    private void updatePotionData() {
        if (this.potion == Potions.EMPTY && this.effects.isEmpty()) {
            this.getSyncedData().set(POTION, 0);
        } else {
            this.getSyncedData().set(POTION, PotionUtils.getColor(PotionUtils.getPotionEffects(this.potion, this.effects)));
        }
    }

    public void addEffect(StatusEffectInstance statusEffectInstance) {
        this.effects.add(statusEffectInstance);
        if (!this.colored) {
            this.updatePotionData();
        }
    }

    public int getColor() {
        return this.getSyncedData().get(POTION);
    }

    public void setColor(int i) {
        this.colored = true;
        this.getSyncedData().set(POTION, i);
    }

    public ParticleOptions getParticleType() {
        return this.getSyncedData().get(PARTICLE_TYPE);
    }

    public void setParticleType(ParticleOptions particleOptions) {
        this.getSyncedData().set(PARTICLE_TYPE, particleOptions);
    }

    protected void setWaiting(boolean bl) {
        this.getSyncedData().set(WAITING, bl);
    }

    public boolean isWaiting() {
        return this.getSyncedData().get(WAITING);
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int i) {
        this.duration = i;
    }

    @Override
    public void tick() {
        super.tick();
        boolean bl = this.isWaiting();
        float f = this.getRadius();
        if (this.world.isClient) {
            ParticleOptions particleOptions = this.getParticleType();
            if (bl) {
                if (this.random.nextBoolean()) {
                    for (int i = 0; i < 2; i++) {
                        float g = this.random.nextFloat() * (float) (Math.PI * 2);
                        float h = MathHelper.sqrt(this.random.nextFloat()) * 0.2F;
                        float j = MathHelper.cos(g) * h;
                        float k = MathHelper.sin(g) * h;
                        if (particleOptions.getType() == ParticleTypes.ENTITY_EFFECT) {
                            int l = this.random.nextBoolean() ? 16777215 : this.getColor();
                            int m = l >> 16 & 0xFF;
                            int n = l >> 8 & 0xFF;
                            int o = l & 0xFF;
                            this.world.addGlobalParticle(particleOptions, this.x + j, this.y, this.z + k, m / 255.0F, n / 255.0F, o / 255.0F);
                        } else {
                            this.world.addGlobalParticle(particleOptions, this.x + j, this.y, this.z + k, 0.0, 0.0, 0.0);
                        }
                    }
                }
            } else {
                float p = (float) Math.PI * f * f;

                for (int q = 0; q < p; q++) {
                    float r = this.random.nextFloat() * (float) (Math.PI * 2);
                    float s = MathHelper.sqrt(this.random.nextFloat()) * f;
                    float t = MathHelper.cos(r) * s;
                    float u = MathHelper.sin(r) * s;
                    if (particleOptions.getType() == ParticleTypes.ENTITY_EFFECT) {
                        int v = this.getColor();
                        int w = v >> 16 & 0xFF;
                        int x = v >> 8 & 0xFF;
                        int y = v & 0xFF;
                        this.world.addGlobalParticle(particleOptions, this.x + t, this.y, this.z + u, w / 255.0F, x / 255.0F, y / 255.0F);
                    } else {
                        this.world
                            .addGlobalParticle(
                                particleOptions,
                                this.x + t,
                                this.y,
                                this.z + u,
                                (0.5 - this.random.nextDouble()) * 0.15,
                                0.01F,
                                (0.5 - this.random.nextDouble()) * 0.15
                            );
                    }
                }
            }
        } else {
            if (this.ticks >= this.waitTime + this.duration) {
                this.remove();
                return;
            }

            boolean bl2 = this.ticks < this.waitTime;
            if (bl != bl2) {
                this.setWaiting(bl2);
            }

            if (bl2) {
                return;
            }

            if (this.radiusPerTick != 0.0F) {
                f += this.radiusPerTick;
                if (f < 0.5F) {
                    this.remove();
                    return;
                }

                this.setRadius(f);
            }

            if (this.ticks % 5 == 0) {
                Iterator<Entry<Entity, Integer>> iterator = this.affectedEntities.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<Entity, Integer> entry = iterator.next();
                    if (this.ticks >= entry.getValue()) {
                        iterator.remove();
                    }
                }

                List<StatusEffectInstance> list = Lists.newArrayList();

                for (StatusEffectInstance statusEffectInstance : this.potion.getEffects()) {
                    list.add(
                        new StatusEffectInstance(
                            statusEffectInstance.getEffect(),
                            statusEffectInstance.getDuration() / 4,
                            statusEffectInstance.getAmplifier(),
                            statusEffectInstance.isAmbient(),
                            statusEffectInstance.hasParticles()
                        )
                    );
                }

                list.addAll(this.effects);
                if (list.isEmpty()) {
                    this.affectedEntities.clear();
                } else {
                    List<LivingEntity> list2 = this.world.m_64906942(LivingEntity.class, this.getShape());
                    if (!list2.isEmpty()) {
                        for (LivingEntity livingEntity : list2) {
                            if (!this.affectedEntities.containsKey(livingEntity) && livingEntity.isAffectedBySplashPotions()) {
                                double d = livingEntity.x - this.x;
                                double e = livingEntity.z - this.z;
                                double z = d * d + e * e;
                                if (z <= f * f) {
                                    this.affectedEntities.put(livingEntity, this.ticks + this.reapplicationDelay);

                                    for (StatusEffectInstance statusEffectInstance2 : list) {
                                        if (statusEffectInstance2.getEffect().isInstant()) {
                                            statusEffectInstance2.getEffect()
                                                .affectHealth(this, this.getOwner(), livingEntity, statusEffectInstance2.getAmplifier(), 0.5);
                                        } else {
                                            livingEntity.addStatusEffect(new StatusEffectInstance(statusEffectInstance2));
                                        }
                                    }

                                    if (this.radiusOnUse != 0.0F) {
                                        f += this.radiusOnUse;
                                        if (f < 0.5F) {
                                            this.remove();
                                            return;
                                        }

                                        this.setRadius(f);
                                    }

                                    if (this.durationOnUse != 0) {
                                        this.duration = this.duration + this.durationOnUse;
                                        if (this.duration <= 0) {
                                            this.remove();
                                            return;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void setRadiusOnUse(float f) {
        this.radiusOnUse = f;
    }

    public void setRadiusPerTick(float f) {
        this.radiusPerTick = f;
    }

    public void setWaitTime(int i) {
        this.waitTime = i;
    }

    public void setOwner(@Nullable LivingEntity livingEntity) {
        this.owner = livingEntity;
        this.ownerUuid = livingEntity == null ? null : livingEntity.getUuid();
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.owner == null && this.ownerUuid != null && this.world instanceof ServerWorld) {
            Entity entity = ((ServerWorld)this.world).getEntity(this.ownerUuid);
            if (entity instanceof LivingEntity) {
                this.owner = (LivingEntity)entity;
            }
        }

        return this.owner;
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        this.ticks = nbtCompound.getInt("Age");
        this.duration = nbtCompound.getInt("Duration");
        this.waitTime = nbtCompound.getInt("WaitTime");
        this.reapplicationDelay = nbtCompound.getInt("ReapplicationDelay");
        this.durationOnUse = nbtCompound.getInt("DurationOnUse");
        this.radiusOnUse = nbtCompound.getFloat("RadiusOnUse");
        this.radiusPerTick = nbtCompound.getFloat("RadiusPerTick");
        this.setRadius(nbtCompound.getFloat("Radius"));
        this.ownerUuid = nbtCompound.getUuid("OwnerUUID");
        if (nbtCompound.contains("Particle", 8)) {
            try {
                this.setParticleType(ParticleArgument.parseParticle(new StringReader(nbtCompound.getString("Particle"))));
            } catch (CommandSyntaxException commandSyntaxException) {
                LOGGER.warn("Couldn't load custom particle {}", nbtCompound.getString("Particle"), commandSyntaxException);
            }
        }

        if (nbtCompound.contains("Color", 99)) {
            this.setColor(nbtCompound.getInt("Color"));
        }

        if (nbtCompound.contains("Potion", 8)) {
            this.setPotion(PotionUtils.getPotion(nbtCompound));
        }

        if (nbtCompound.contains("Effects", 9)) {
            NbtList nbtList = nbtCompound.getList("Effects", 10);
            this.effects.clear();

            for (int i = 0; i < nbtList.size(); i++) {
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtList.getCompound(i));
                if (statusEffectInstance != null) {
                    this.addEffect(statusEffectInstance);
                }
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Age", this.ticks);
        nbtCompound.putInt("Duration", this.duration);
        nbtCompound.putInt("WaitTime", this.waitTime);
        nbtCompound.putInt("ReapplicationDelay", this.reapplicationDelay);
        nbtCompound.putInt("DurationOnUse", this.durationOnUse);
        nbtCompound.putFloat("RadiusOnUse", this.radiusOnUse);
        nbtCompound.putFloat("RadiusPerTick", this.radiusPerTick);
        nbtCompound.putFloat("Radius", this.getRadius());
        nbtCompound.putString("Particle", this.getParticleType().writeToString());
        if (this.ownerUuid != null) {
            nbtCompound.putUuid("OwnerUUID", this.ownerUuid);
        }

        if (this.colored) {
            nbtCompound.putInt("Color", this.getColor());
        }

        if (this.potion != Potions.EMPTY && this.potion != null) {
            nbtCompound.putString("Potion", Registry.POTION.getKey(this.potion).toString());
        }

        if (!this.effects.isEmpty()) {
            NbtList nbtList = new NbtList();

            for (StatusEffectInstance statusEffectInstance : this.effects) {
                nbtList.add(statusEffectInstance.toNbt(new NbtCompound()));
            }

            nbtCompound.put("Effects", nbtList);
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (RADIUS.equals(dataAttribute)) {
            this.m_84943753();
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior() {
        return PistonMoveBehavior.IGNORE;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this);
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        return C_40419101.m_68431019(this.getRadius() * 2.0F, 0.5F);
    }
}

