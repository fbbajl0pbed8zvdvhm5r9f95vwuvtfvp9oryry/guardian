package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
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
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OcelotEntity extends TameableEntity {
    private TemptGoal field_3705;

    public OcelotEntity(World var1) {
        super(var1);
        this.texture = "/mob/ozelot.png";
        this.setBounds(0.6F, 0.8F);
        this.getNavigation().method_2780(true);
        this.goals.add(1, new SwimGoal(this));
        this.goals.add(2, this.sitGoal);
        this.goals.add(3, this.field_3705 = new TemptGoal(this, 0.18F, Item.FISH.id, true));
        this.goals.add(4, new FleeEntityGoal(this, PlayerEntity.class, 16.0F, 0.23F, 0.4F));
        this.goals.add(5, new FollowOwnerGoal(this, 0.3F, 10.0F, 5.0F));
        this.goals.add(6, new CatSitOnBlockGoal(this, 0.4F));
        this.goals.add(7, new PounceAtTargetGoal(this, 0.3F));
        this.goals.add(8, new AttackGoal(this));
        this.goals.add(9, new BreedGoal(this, 0.23F));
        this.goals.add(10, new WanderAroundGoal(this, 0.23F));
        this.goals.add(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.attackGoals.add(1, new FollowTargetIfTamedGoal(this, ChickenEntity.class, 14.0F, 750, false));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(18, (byte)0);
    }

    @Override
    public void mobTick() {
        if (this.getMotionHelper().isMoving()) {
            float var1 = this.getMotionHelper().method_2733();
            if (var1 == 0.18F) {
                this.setSneaking(true);
                this.setSprinting(false);
            } else if (var1 == 0.4F) {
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
        return !this.isTamed();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTexture() {
        switch (this.getCatVariant()) {
            case 0:
                return "/mob/ozelot.png";
            case 1:
                return "/mob/cat_black.png";
            case 2:
                return "/mob/cat_red.png";
            case 3:
                return "/mob/cat_siamese.png";
            default:
                return super.getTexture();
        }
    }

    @Override
    public boolean method_2608() {
        return true;
    }

    @Override
    public int method_2599() {
        return 10;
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
    protected float method_2602() {
        return 0.4F;
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.LEATHER.id;
    }

    @Override
    public boolean method_2671(Entity var1) {
        return var1.damage(DamageSource.mob(this), 3);
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        if (this.method_4447()) {
            return false;
        }

        this.sitGoal.setEnabledWithOwner(false);
        return super.damage(var1, var2);
    }

    @Override
    protected void method_2587(boolean var1, int var2) {
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (this.isTamed()) {
            if (var1.username.equalsIgnoreCase(this.method_2719()) && !this.world.isClient && !this.isBreedingItem(var2)) {
                this.sitGoal.setEnabledWithOwner(!this.isSitting());
            }
        } else if (this.field_3705.isActive() && var2 != null && var2.id == Item.FISH.id && var1.squaredDistanceTo(this) < 9.0) {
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
                    this.method_2713(var1.username);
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
            var2.method_2713(this.method_2719());
            var2.setTamed(true);
            var2.setCatVariant(this.getCatVariant());
        }

        return var2;
    }

    @Override
    public boolean isBreedingItem(ItemStack var1) {
        return var1 != null && var1.id == Item.FISH.id;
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

            int var4 = this.world.getBlock(var1, var2 - 1, var3);
            if (var4 == Block.GRASS_BLOCK.id || var4 == Block.LEAVES.id) {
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
            return this.isTamed() ? "entity.Cat.name" : super.getTranslationKey();
        }
    }

    @Override
    public void method_4475() {
        if (this.world.random.nextInt(7) == 0) {
            for (int var1 = 0; var1 < 2; var1++) {
                OcelotEntity var2 = new OcelotEntity(this.world);
                var2.refreshPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
                var2.setAge(-24000);
                this.world.spawnEntity(var2);
            }
        }
    }
}

