package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4991;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.ai.goal.CreeperIgniteGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class CreeperEntity extends HostileEntity {
    private int lastFuseTime;
    private int currentFuseTime;
    private int fuseTime = 30;
    private int explosionRadius = 3;
    private int headsDropped = 0;

    public CreeperEntity(World var1) {
        super(var1);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, new CreeperIgniteGoal(this));
        this.goals.add(2, this.field_22424);
        this.goals.add(3, new FleeEntityGoal(this, new class_4991(this), 6.0F, 1.0, 1.2));
        this.goals.add(4, new MeleeAttackGoal(this, 1.0, false));
        this.goals.add(5, new WanderAroundGoal(this, 0.8));
        this.goals.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(6, new LookAroundGoal(this));
        this.attackGoals.add(1, new FollowTargetGoal(this, PlayerEntity.class, true));
        this.attackGoals.add(2, new RevengeGoal(this, false));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override
    public int getSafeFallDistance() {
        return this.getTarget() == null ? 3 : 3 + (int)(this.getHealth() - 1.0F);
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
        super.handleFallDamage(var1, var2);
        this.currentFuseTime = (int)(this.currentFuseTime + var1 * 1.5F);
        if (this.currentFuseTime > this.fuseTime - 5) {
            this.currentFuseTime = this.fuseTime - 5;
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)-1);
        this.dataTracker.track(17, (byte)0);
        this.dataTracker.track(18, (byte)0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        if (this.dataTracker.getByte(17) == 1) {
            var1.putBoolean("powered", true);
        }

        var1.putShort("Fuse", (short)this.fuseTime);
        var1.putByte("ExplosionRadius", (byte)this.explosionRadius);
        var1.putBoolean("ignited", this.isIgnited());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.dataTracker.setProperty(17, (byte)(var1.getBoolean("powered") ? 1 : 0));
        if (var1.contains("Fuse", 99)) {
            this.fuseTime = var1.getShort("Fuse");
        }

        if (var1.contains("ExplosionRadius", 99)) {
            this.explosionRadius = var1.getByte("ExplosionRadius");
        }

        if (var1.getBoolean("ignited")) {
            this.ignite();
        }
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastFuseTime = this.currentFuseTime;
            if (this.isIgnited()) {
                this.setFuseSpeed(1);
            }

            int var1 = this.getFuseSpeed();
            if (var1 > 0 && this.currentFuseTime == 0) {
                this.playSound("creeper.primed", 1.0F, 0.5F);
            }

            this.currentFuseTime += var1;
            if (this.currentFuseTime < 0) {
                this.currentFuseTime = 0;
            }

            if (this.currentFuseTime >= this.fuseTime) {
                this.currentFuseTime = this.fuseTime;
                this.explode();
            }
        }

        super.tick();
    }

    @Override
    protected String getHurtSound() {
        return "mob.creeper.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.creeper.death";
    }

    @Override
    public void onKilled(DamageSource var1) {
        super.onKilled(var1);
        if (var1.getAttacker() instanceof SkeletonEntity) {
            int var2 = Item.getRawId(Items.RECORD_13);
            int var3 = Item.getRawId(Items.RECORD_WAIT);
            int var4 = var2 + this.random.nextInt(var3 - var2 + 1);
            this.dropItem(Item.byRawId(var4), 1);
        } else if (var1.getAttacker() instanceof CreeperEntity
            && var1.getAttacker() != this
            && ((CreeperEntity)var1.getAttacker()).method_3074()
            && ((CreeperEntity)var1.getAttacker()).shouldDropHead()) {
            ((CreeperEntity)var1.getAttacker()).onHeadDropped();
            this.dropItem(new ItemStack(Items.SKULL, 1, 4), 0.0F);
        }
    }

    @Override
    public boolean tryAttack(Entity var1) {
        return true;
    }

    public boolean method_3074() {
        return this.dataTracker.getByte(17) == 1;
    }

    @Environment(EnvType.CLIENT)
    public float getClientFuseTime(float var1) {
        return (this.lastFuseTime + (this.currentFuseTime - this.lastFuseTime) * var1) / (this.fuseTime - 2);
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.GUNPOWDER;
    }

    public int getFuseSpeed() {
        return this.dataTracker.getByte(16);
    }

    public void setFuseSpeed(int var1) {
        this.dataTracker.setProperty(16, (byte)var1);
    }

    @Override
    public void onLightningStrike(LightningBoltEntity var1) {
        super.onLightningStrike(var1);
        this.dataTracker.setProperty(17, (byte)1);
    }

    @Override
    protected boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() == Items.FLINT_AND_STEEL) {
            this.world.playSound(this.x + 0.5, this.y + 0.5, this.z + 0.5, "fire.ignite", 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
            var1.swingHand();
            if (!this.world.isClient) {
                this.ignite();
                var2.damage(1, var1);
                return true;
            }
        }

        return super.method_2537(var1);
    }

    private void explode() {
        if (!this.world.isClient) {
            boolean var1 = this.world.getGameRules().getBoolean("mobGriefing");
            float var2 = this.method_3074() ? 2.0F : 1.0F;
            this.world.createExplosion(this, this.x, this.y, this.z, this.explosionRadius * var2, var1);
            this.remove();
        }
    }

    public boolean isIgnited() {
        return this.dataTracker.getByte(18) != 0;
    }

    public void ignite() {
        this.dataTracker.setProperty(18, (byte)1);
    }

    public boolean shouldDropHead() {
        return this.headsDropped < 1 && this.world.getGameRules().getBoolean("doMobLoot");
    }

    public void onHeadDropped() {
        this.headsDropped++;
    }
}

