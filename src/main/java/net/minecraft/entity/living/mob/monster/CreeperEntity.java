package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.CreeperIgniteGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class CreeperEntity extends MonsterEntity {
    private int lastFuse;
    private int fuse;
    private int fuseTime = 30;
    private int explosionRadius = 3;
    private int mobHeadDropCount = 0;

    public CreeperEntity(World var1) {
        super(var1);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new CreeperIgniteGoal(this));
        this.goalSelector.addGoal(2, this.fleeExplodingCreeperGoal);
        this.goalSelector.addGoal(3, new FleeEntityGoal(this, new CreeperEntity__61703096(this), 6.0F, 1.0, 1.2));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new WanderAroundGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(6, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new ActiveTargetGoal(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(2, new RevengeGoal(this, false));
        this.targetSelector.addGoal(3, new ActiveTargetGoal(this, IronGolemEntity.class, true));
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
    public void takeFallDamage(float var1, float var2) {
        super.takeFallDamage(var1, var2);
        this.fuse = (int)(this.fuse + var1 * 1.5F);
        if (this.fuse > this.fuseTime - 5) {
            this.fuse = this.fuseTime - 5;
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)-1);
        this.syncedData.register(17, (byte)0);
        this.syncedData.register(18, (byte)0);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        if (this.syncedData.getByte(17) == 1) {
            var1.putBoolean("powered", true);
        }

        var1.putShort("Fuse", (short)this.fuseTime);
        var1.putByte("ExplosionRadius", (byte)this.explosionRadius);
        var1.putBoolean("ignited", this.getIgnited());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.syncedData.update(17, (byte)(var1.getBoolean("powered") ? 1 : 0));
        if (var1.contains("Fuse", 99)) {
            this.fuseTime = var1.getShort("Fuse");
        }

        if (var1.contains("ExplosionRadius", 99)) {
            this.explosionRadius = var1.getByte("ExplosionRadius");
        }

        if (var1.getBoolean("ignited")) {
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

            int var1 = this.getFuseDirection();
            if (var1 > 0 && this.fuse == 0) {
                this.playSound("creeper.primed", 1.0F, 0.5F);
            }

            this.fuse += var1;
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
    protected String getHurtSound() {
        return "mob.creeper.say";
    }

    @Override
    protected String getDeathSound() {
        return "mob.creeper.death";
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        if (var1.getAttacker() instanceof SkeletonEntity) {
            int var2 = Item.getId(Items.RECORD_13);
            int var3 = Item.getId(Items.RECORD_WAIT);
            int var4 = var2 + this.random.nextInt(var3 - var2 + 1);
            this.dropItem(Item.byId(var4), 1);
        } else if (var1.getAttacker() instanceof CreeperEntity
            && var1.getAttacker() != this
            && ((CreeperEntity)var1.getAttacker()).isCharged()
            && ((CreeperEntity)var1.getAttacker()).shouldDropMobHead()) {
            ((CreeperEntity)var1.getAttacker()).addMobHeadDrop();
            this.dropItem(new ItemStack(Items.SKULL, 1, 4), 0.0F);
        }
    }

    @Override
    public boolean tryDamage(Entity var1) {
        return true;
    }

    public boolean isCharged() {
        return this.syncedData.getByte(17) == 1;
    }

    @Environment(EnvType.CLIENT)
    public float getFuse(float var1) {
        return (this.lastFuse + (this.fuse - this.lastFuse) * var1) / (this.fuseTime - 2);
    }

    @Override
    protected Item getDropItem() {
        return Items.GUNPOWDER;
    }

    public int getFuseDirection() {
        return this.syncedData.getByte(16);
    }

    public void setFuseDirection(int var1) {
        this.syncedData.update(16, (byte)var1);
    }

    @Override
    public void struckByLightning(LightningBoltEntity var1) {
        super.struckByLightning(var1);
        this.syncedData.update(17, (byte)1);
    }

    @Override
    protected boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() == Items.FLINT_AND_STEEL) {
            this.world.playSound(this.x + 0.5, this.y + 0.5, this.z + 0.5, "fire.ignite", 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
            var1.swingArm();
            if (!this.world.isClient) {
                this.setIgnited();
                var2.takeDamageAndBreak(1, var1);
                return true;
            }
        }

        return super.interactMob(var1);
    }

    private void explode() {
        if (!this.world.isClient) {
            boolean var1 = this.world.getGameRules().getBoolean("mobGriefing");
            if (this.isCharged()) {
                this.world.explode(this, this.x, this.y, this.z, this.explosionRadius * 2, var1);
            } else {
                this.world.explode(this, this.x, this.y, this.z, this.explosionRadius, var1);
            }

            this.remove();
        }
    }

    public boolean getIgnited() {
        return this.syncedData.getByte(18) != 0;
    }

    public void setIgnited() {
        this.syncedData.update(18, (byte)1);
    }

    public boolean shouldDropMobHead() {
        return this.mobHeadDropCount < 1 && this.world.getGameRules().getBoolean("doMobLoot");
    }

    public void addMobHeadDrop() {
        this.mobHeadDropCount++;
    }
}

