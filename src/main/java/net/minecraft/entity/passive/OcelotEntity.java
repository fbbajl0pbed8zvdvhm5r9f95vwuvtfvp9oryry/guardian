package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.AttackGoal;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.FollowTargetIfTamedGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OcelotEntity extends TameableEntity {
    private TemptGoal field_3705;

    public OcelotEntity(World var1) {
        super(var1);
        this.setBounds(0.6F, 0.8F);
        this.getNavigation().method_2780(true);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, this.sitGoal);
        this.goals.add(3, this.field_3705 = new TemptGoal(this, 0.6, Items.RAW_FISH, true));
        this.goals.add(4, new FleeEntityGoal(this, PlayerEntity.class, 16.0F, 0.8, 1.33));
        this.goals.add(5, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
        this.goals.add(6, new CatSitOnBlockGoal(this, 1.33));
        this.goals.add(7, new PounceAtTargetGoal(this, 0.3F));
        this.goals.add(8, new AttackGoal(this));
        this.goals.add(9, new BreedGoal(this, 0.8));
        this.goals.add(10, new WanderAroundGoal(this, 0.8));
        this.goals.add(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.attackGoals.add(1, new FollowTargetIfTamedGoal(this, ChickenEntity.class, 750, false));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(18, (byte)0);
    }

    @Override
    public void method_2634() {
        if (this.getMotionHelper().isMoving()) {
            double var1 = this.getMotionHelper().getSpeed();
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
    protected boolean canImmediatelyDespawn() {
        return !this.isTamed() && this.ticksAlive > 2400;
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(10.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("CatType", this.getCatVariant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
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
    protected Item getDefaultDrop() {
        return Items.LEATHER;
    }

    @Override
    public boolean tryAttack(Entity var1) {
        return var1.damage(DamageSource.mob(this), 3.0F);
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
            return false;
        }

        this.sitGoal.setEnabledWithOwner(false);
        return super.damage(var1, var2);
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (this.isTamed()) {
            if (var1.getTranslationKey().equalsIgnoreCase(this.getOwnerId()) && !this.world.isClient && !this.isBreedingItem(var2)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
            }
        } else if (this.field_3705.isActive() && var2 != null && var2.getItem() == Items.RAW_FISH && var1.squaredDistanceTo(this) < 9.0) {
            if (!var1.abilities.creativeMode) {
                var2.count--;
            }

            if (var2.count <= 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
            }

            if (!this.world.isClient) {
                if (this.random.nextInt(3) == 0) {
                    this.setTamed(true);
                    this.setCatVariant(1 + this.world.random.nextInt(3));
                    this.method_2713(var1.getTranslationKey());
                    this.showEmoteParticle(true);
                    this.sitGoal.setEnabledWithOwner(true);
                    this.world.sendEntityStatus(this, (byte)7);
                } else {
                    this.showEmoteParticle(false);
                    this.world.sendEntityStatus(this, (byte)6);
                }
            }

            return true;
        }

        return super.method_2537(var1);
    }

    public OcelotEntity breed(PassiveEntity var1) {
        OcelotEntity var2 = new OcelotEntity(this.world);
        if (this.isTamed()) {
            var2.method_2713(this.getOwnerId());
            var2.setTamed(true);
            var2.setCatVariant(this.getCatVariant());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.getItem() == Items.RAW_FISH;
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

    public int getCatVariant() {
        return this.dataTracker.getByte(18);
    }

    public void setCatVariant(int var1) {
        this.dataTracker.setProperty(18, (byte)var1);
    }

    @Override
    public boolean canSpawn() {
        if (this.world.random.nextInt(3) == 0) {
            return false;
        }

        if (this.world.hasEntityIn(this.boundingBox)
            && this.world.doesBoxCollide(this, this.boundingBox).isEmpty()
            && !this.world.containsFluid(this.boundingBox)) {
            int var1 = MathHelper.floor(this.x);
            int var2 = MathHelper.floor(this.boundingBox.minY);
            int var3 = MathHelper.floor(this.z);
            if (var2 < 63) {
                return false;
            }

            Block var4 = this.world.getBlock(var1, var2 - 1, var3);
            if (var4 == Blocks.GRASS || var4.getMaterial() == Material.FOLIAGE) {
                return true;
            }
        }

        return false;
    }

    @Override
    public String getTranslationKey() {
        if (this.method_5392()) {
            return this.method_5391();
        } else {
            return this.isTamed() ? CommonI18n.translate("entity.Cat.name") : super.getTranslationKey();
        }
    }

    @Override
    public EntityData method_6156(EntityData var1) {
        var1 = super.method_6156(var1);
        if (this.world.random.nextInt(7) == 0) {
            for (int var2 = 0; var2 < 2; var2++) {
                OcelotEntity var3 = new OcelotEntity(this.world);
                var3.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                var3.setAge(-24000);
                this.world.spawnEntity(var3);
            }
        }

        return var1;
    }
}

