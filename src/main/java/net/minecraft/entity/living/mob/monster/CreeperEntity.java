package net.minecraft.entity.living.mob.monster;

import java.util.Collection;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.CreeperIgniteGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class CreeperEntity extends MonsterEntity {
    private static final DataAttribute<Integer> FUSE_SPEED = SyncedData.registerSerializer(CreeperEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> CHARGED = SyncedData.registerSerializer(CreeperEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> IGNITED = SyncedData.registerSerializer(CreeperEntity.class, DataSerializers.BOOLEAN);
    private int lastFuse;
    private int fuse;
    private int fuseTime = 30;
    private int explosionRadius = 3;
    private int mobHeadDropCount;

    public CreeperEntity(World world) {
        super(world);
        this.setSize(0.6F, 1.7F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new CreeperIgniteGoal(this));
        this.goalSelector.addGoal(3, new FleeEntityGoal<>(this, OcelotEntity.class, 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(2, new RevengeGoal(this, false));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    public int getSafeFallDistance() {
        return this.getAttackTarget() == null ? 3 : 3 + (int)(this.getHealth() - 1.0F);
    }

    @Override
    public void takeFallDamage(float f, float g) {
        super.takeFallDamage(f, g);
        this.fuse = (int)(this.fuse + f * 1.5F);
        if (this.fuse > this.fuseTime - 5) {
            this.fuse = this.fuseTime - 5;
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(FUSE_SPEED, -1);
        this.syncedData.register(CHARGED, false);
        this.syncedData.register(IGNITED, false);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, CreeperEntity.class);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.syncedData.get(CHARGED)) {
            nbtCompound.putBoolean("powered", true);
        }

        nbtCompound.putShort("Fuse", (short)this.fuseTime);
        nbtCompound.putByte("ExplosionRadius", (byte)this.explosionRadius);
        nbtCompound.putBoolean("ignited", this.getIgnited());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.syncedData.set(CHARGED, nbtCompound.getBoolean("powered"));
        if (nbtCompound.contains("Fuse", 99)) {
            this.fuseTime = nbtCompound.getShort("Fuse");
        }

        if (nbtCompound.contains("ExplosionRadius", 99)) {
            this.explosionRadius = nbtCompound.getByte("ExplosionRadius");
        }

        if (nbtCompound.getBoolean("ignited")) {
            this.setIgnited();
        }
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastFuse = this.fuse;
            if (this.getIgnited()) {
                this.setFuseDirection(1);
            }

            int i = this.getFuseDirection();
            if (i > 0 && this.fuse == 0) {
                this.playSound(SoundEvents.ENTITY_CREEPER_PRIMED, 1.0F, 0.5F);
            }

            this.fuse += i;
            if (this.fuse < 0) {
                this.fuse = 0;
            }

            if (this.fuse >= this.fuseTime) {
                this.fuse = this.fuseTime;
                this.explode();
            }
        }

        super.tick();
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_CREEPER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_CREEPER_DEATH;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.world.getGameRules().getBoolean("doMobLoot")) {
            if (damageSource.getAttacker() instanceof SkeletonEntity) {
                int i = Item.getId(Items.RECORD_13);
                int j = Item.getId(Items.RECORD_WAIT);
                int k = i + this.random.nextInt(j - i + 1);
                this.dropItem(Item.byId(k), 1);
            } else if (damageSource.getAttacker() instanceof CreeperEntity
                && damageSource.getAttacker() != this
                && ((CreeperEntity)damageSource.getAttacker()).isCharged()
                && ((CreeperEntity)damageSource.getAttacker()).shouldDropMobHead()) {
                ((CreeperEntity)damageSource.getAttacker()).addMobHeadDrop();
                this.dropItem(new ItemStack(Items.SKULL, 1, 4), 0.0F);
            }
        }
    }

    @Override
    public boolean tryDamage(Entity entity) {
        return true;
    }

    public boolean isCharged() {
        return this.syncedData.get(CHARGED);
    }

    @Environment(EnvType.CLIENT)
    public float getFuse(float f) {
        return (this.lastFuse + (this.fuse - this.lastFuse) * f) / (this.fuseTime - 2);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.CREEPER;
    }

    public int getFuseDirection() {
        return this.syncedData.get(FUSE_SPEED);
    }

    public void setFuseDirection(int i) {
        this.syncedData.set(FUSE_SPEED, i);
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
        super.struckByLightning(lightningBoltEntity);
        this.syncedData.set(CHARGED, true);
    }

    @Override
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.FLINT_AND_STEEL) {
            this.world
                .playSound(
                    playerEntity,
                    this.x,
                    this.y,
                    this.z,
                    SoundEvents.ITEM_FLINTANDSTEEL_USE,
                    this.getSoundCategory(),
                    1.0F,
                    this.random.nextFloat() * 0.4F + 0.8F
                );
            playerEntity.swingArm(interactionHand);
            if (!this.world.isClient) {
                this.setIgnited();
                itemStack.takeDamageAndBreak(1, playerEntity);
                return true;
            }
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    private void explode() {
        if (!this.world.isClient) {
            boolean bl = this.world.getGameRules().getBoolean("mobGriefing");
            float f = this.isCharged() ? 2.0F : 1.0F;
            this.dead = true;
            this.world.explode(this, this.x, this.y, this.z, this.explosionRadius * f, bl);
            this.remove();
            this.spawnEffectsCloud();
        }
    }

    private void spawnEffectsCloud() {
        Collection<StatusEffectInstance> collection = this.getStatusEffects();
        if (!collection.isEmpty()) {
            AreaEffectCloudEntity areaEffectCloudEntity = new AreaEffectCloudEntity(this.world, this.x, this.y, this.z);
            areaEffectCloudEntity.setRadius(2.5F);
            areaEffectCloudEntity.setRadiusOnUse(-0.5F);
            areaEffectCloudEntity.setWaitTime(10);
            areaEffectCloudEntity.setDuration(areaEffectCloudEntity.getDuration() / 2);
            areaEffectCloudEntity.setRadiusPerTick(-areaEffectCloudEntity.getRadius() / areaEffectCloudEntity.getDuration());

            for (StatusEffectInstance statusEffectInstance : collection) {
                areaEffectCloudEntity.addEffect(
                    new StatusEffectInstance(statusEffectInstance.getEffect(), statusEffectInstance.getDuration(), statusEffectInstance.getAmplifier())
                );
            }

            this.world.addEntity(areaEffectCloudEntity);
        }
    }

    public boolean getIgnited() {
        return this.syncedData.get(IGNITED);
    }

    public void setIgnited() {
        this.syncedData.set(IGNITED, true);
    }

    public boolean shouldDropMobHead() {
        return this.mobHeadDropCount < 1 && this.world.getGameRules().getBoolean("doMobLoot");
    }

    public void addMobHeadDrop() {
        this.mobHeadDropCount++;
    }
}

