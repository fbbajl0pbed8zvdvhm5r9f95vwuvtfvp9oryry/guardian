package net.minecraft.entity.living.mob.passive.animal.tameable;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.AttackGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.OcelotSitOnBlockGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.UntamedActiveTargetGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

public class OcelotEntity extends TameableEntity {
    private FleeEntityGoal fleeGoal;
    private TemptGoal temptGoal;

    public OcelotEntity(World var1) {
        super(var1);
        this.setSize(0.6F, 0.7F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, this.sitGoal);
        this.goalSelector.addGoal(3, this.temptGoal = new TemptGoal(this, 0.6, Items.FISH, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
        this.goalSelector.addGoal(6, new OcelotSitOnBlockGoal(this, 0.8));
        this.goalSelector.addGoal(7, new PounceAtTargetGoal(this, 0.3F));
        this.goalSelector.addGoal(8, new AttackGoal(this));
        this.goalSelector.addGoal(9, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(10, new WanderAroundGoal(this, 0.8));
        this.goalSelector.addGoal(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.targetSelector.addGoal(1, new UntamedActiveTargetGoal(this, ChickenEntity.class, false, null));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(18, (byte)0);
    }

    @Override
    public void mobAiTick() {
        if (this.getMovementControl().isMoving()) {
            double var1 = this.getMovementControl().getSpeed();
            if (var1 == 0.6) {
                this.setSneaking(true);
                this.setSprinting(false);
            } else if (var1 == 1.33) {
                this.setSneaking(false);
                this.setSprinting(true);
            } else {
                this.setSneaking(false);
                this.setSprinting(false);
            }
        } else {
            this.setSneaking(false);
            this.setSprinting(false);
        }
    }

    @Override
    protected boolean canDespawn() {
        return !this.isTamed() && this.ticks > 2400;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("CatType", this.getVariant());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setCatVariant(var1.getInt("CatType"));
    }

    @Override
    protected String getAmbientSound() {
        if (this.isTamed()) {
            if (this.isInLove()) {
                return "mob.cat.purr";
            } else {
                return this.random.nextInt(4) == 0 ? "mob.cat.purreow" : "mob.cat.meow";
            }
        } else {
            return "";
        }
    }

    @Override
    protected String getHurtSound() {
        return "mob.cat.hitt";
    }

    @Override
    protected String getDeathSound() {
        return "mob.cat.hitt";
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected Item getDropItem() {
        return Items.LEATHER;
    }

    @Override
    public boolean tryDamage(Entity var1) {
        return var1.takeDamage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.sitGoal.setEnabledWithOwner(false);
        return super.takeDamage(var1, var2);
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (this.isTamed()) {
            if (this.isOwner(var1) && !this.world.isClient && !this.isBreedingItem(var2)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
            }
        } else if (this.temptGoal.isActive() && var2 != null && var2.getItem() == Items.FISH && var1.squaredDistanceTo(this) < 9.0) {
            if (!var1.abilities.creativeMode) {
                var2.size--;
            }

            if (var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.setCatVariant(1 + this.world.random.nextInt(3));
                    this.setOwnerName(var1.getUuid().toString());
                    this.addTamingParticles(true);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.world.doEntityEvent(this, (byte)7);
                } else {
                    this.addTamingParticles(false);
                    this.world.doEntityEvent(this, (byte)6);
                }
            }

            return true;
        }

        return super.interactMob(var1);
    }

    public OcelotEntity makeChild(PassiveEntity var1) {
        OcelotEntity var2 = new OcelotEntity(this.world);
        if (this.isTamed()) {
            var2.setOwnerName(this.getOwnerName());
            var2.setTamed(true);
            var2.setCatVariant(this.getVariant());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.getItem() == Items.FISH;
    }

    @Override
    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        }

        if (!this.isTamed()) {
            return false;
        }

        if (!(var1 instanceof OcelotEntity)) {
            return false;
        }

        OcelotEntity var2 = (OcelotEntity)var1;
        return !var2.isTamed() ? false : this.isInLove() && var2.isInLove();
    }

    public int getVariant() {
        return this.syncedData.getByte(18);
    }

    public void setCatVariant(int var1) {
        this.syncedData.update(18, (byte)var1);
    }

    @Override
    public boolean canSpawn() {
        return this.world.random.nextInt(3) != 0;
    }

    @Override
    public boolean isUnobstructed() {
        if (this.world.isUnobstructed(this.getShape(), this)
            && this.world.getCollisions(this, this.getShape()).isEmpty()
            && !this.world.containsLiquid(this.getShape())) {
            BlockPos var1 = new BlockPos(this.x, this.getShape().minY, this.z);
            if (var1.getY() < 63) {
                return false;
            }

            Block var2 = this.world.getBlockState(var1.down()).getBlock();
            if (var2 == Blocks.GRASS || var2.getMaterial() == Material.LEAVES) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getName() {
        if (this.hasCustomName()) {
            return this.getCustomName();
        } else {
            return this.isTamed() ? I18n.translate("entity.Cat.name") : super.getName();
        }
    }

    @Override
    public void setTamed(boolean var1) {
        super.setTamed(var1);
    }

    @Override
    protected void onTamedChanged() {
        if (this.fleeGoal == null) {
            this.fleeGoal = new FleeEntityGoal(this, new OcelotEntity__12043182(this), 16.0F, 0.8, 1.33);
        }

        this.goalSelector.removeGoal(this.fleeGoal);
        if (!this.isTamed()) {
            this.goalSelector.addGoal(4, this.fleeGoal);
        }
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        var2 = super.initialize(var1, var2);
        if (this.world.random.nextInt(7) == 0) {
            for (int var3 = 0; var3 < 2; var3++) {
                OcelotEntity var4 = new OcelotEntity(this.world);
                var4.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                var4.setBreedingAge(-24000);
                this.world.addEntity(var4);
            }
        }

        return var2;
    }
}

