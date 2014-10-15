package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2185;
import net.minecraft.class_2633;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.GoToEntityTargetGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.IronGolemLookGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class IronGolemEntity extends GolemEntity {
    private int field_3724;
    Village village;
    private int attackTicksLeft;
    private int lookingAtVillagerTicksLeft;

    public IronGolemEntity(World var1) {
        super(var1);
        this.setBounds(1.4F, 2.9F);
        ((MobNavigation)this.getNavigation()).method_11027(true);
        this.goals.add(1, new MeleeAttackGoal(this, 1.0, true));
        this.goals.add(2, new GoToEntityTargetGoal(this, 0.9, 32.0F));
        this.goals.add(3, new MoveThroughVillageGoal(this, 0.6, true));
        this.goals.add(4, new GoToWalkTargetGoal(this, 1.0));
        this.goals.add(5, new IronGolemLookGoal(this));
        this.goals.add(6, new WanderAroundGoal(this, 0.6));
        this.goals.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.attackGoals.add(1, new TrackIronGolemTargetGoal(this));
        this.attackGoals.add(2, new RevengeGoal(this, false));
        this.attackGoals.add(3, new class_2633(this, MobEntity.class, 10, false, true, Monster.VISIBLE_MONSTER_PREDICATE));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
    }

    @Override
    protected void creatureTick() {
        if (--this.field_3724 <= 0) {
            this.field_3724 = 70 + this.random.nextInt(50);
            this.village = this.world.getVillageState().method_11062(new BlockPos(this), 32);
            if (this.village == null) {
                this.method_6173();
            } else {
                BlockPos var1 = this.village.getMinPos();
                this.setPositionTarget(var1, (int)(this.village.getRadius() * 0.6F));
            }
        }

        super.creatureTick();
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
    }

    @Override
    protected int getNextAirUnderwater(int var1) {
        return var1;
    }

    @Override
    protected void pushAway(Entity var1) {
        if (var1 instanceof Monster && !(var1 instanceof CreeperEntity) && this.getRandom().nextInt(20) == 0) {
            this.setTarget((LivingEntity)var1);
        }

        super.pushAway(var1);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.attackTicksLeft > 0) {
            this.attackTicksLeft--;
        }

        if (this.lookingAtVillagerTicksLeft > 0) {
            this.lookingAtVillagerTicksLeft--;
        }

        if (this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 2.5000003E-7F && this.random.nextInt(5) == 0) {
            int var1 = MathHelper.floor(this.x);
            int var2 = MathHelper.floor(this.y - 0.2F);
            int var3 = MathHelper.floor(this.z);
            BlockState var4 = this.world.getBlockState(new BlockPos(var1, var2, var3));
            Block var5 = var4.getBlock();
            if (var5.getMaterial() != Material.AIR) {
                this.world
                    .addParticle(
                        ParticleType.BLOCK_CRACK,
                        this.x + (this.random.nextFloat() - 0.5) * this.width,
                        this.getBoundingBox().minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        4.0 * (this.random.nextFloat() - 0.5),
                        0.5,
                        (this.random.nextFloat() - 0.5) * 4.0,
                        Block.getByBlockState(var4)
                    );
            }
        }
    }

    @Override
    public boolean canAttackEntity(Class var1) {
        if (this.isPlayerCreated() && PlayerEntity.class.isAssignableFrom(var1)) {
            return false;
        } else {
            return var1 == CreeperEntity.class ? false : super.canAttackEntity(var1);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("PlayerCreated", this.isPlayerCreated());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setPlayerCreated(var1.getBoolean("PlayerCreated"));
    }

    @Override
    public boolean tryAttack(Entity var1) {
        this.attackTicksLeft = 10;
        this.world.sendEntityStatus(this, (byte)4);
        boolean var2 = var1.damage(DamageSource.mob(this), 7 + this.random.nextInt(15));
        if (var2) {
            var1.velocityY += 0.4F;
            this.dealDamage(this, var1);
        }

        this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 4) {
            this.attackTicksLeft = 10;
            this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        } else if (var1 == 11) {
            this.lookingAtVillagerTicksLeft = 400;
        } else {
            super.handleStatus(var1);
        }
    }

    public Village method_2870() {
        return this.village;
    }

    public void setLookingAtVillager(boolean var1) {
        this.lookingAtVillagerTicksLeft = var1 ? 400 : 0;
        this.world.sendEntityStatus(this, (byte)11);
    }

    @Environment(EnvType.CLIENT)
    public int getAttackTicksLeft() {
        return this.attackTicksLeft;
    }

    @Override
    protected String getHurtSound() {
        return "mob.irongolem.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.irongolem.death";
    }

    @Override
    protected void playStepSound(BlockPos var1, Block var2) {
        this.playSound("mob.irongolem.walk", 1.0F, 1.0F);
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(3);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Item.fromBlock(Blocks.RED_FLOWER), 1, class_2185.POPPY.method_8786());
        }

        int var6 = 3 + this.random.nextInt(3);

        for (int var5 = 0; var5 < var6; var5++) {
            this.dropItem(Items.IRON_INGOT, 1);
        }
    }

    public int getLookingAtVillagerTicks() {
        return this.lookingAtVillagerTicksLeft;
    }

    public boolean isPlayerCreated() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setPlayerCreated(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            this.dataTracker.setProperty(16, (byte)(var2 | 1));
        } else {
            this.dataTracker.setProperty(16, (byte)(var2 & -2));
        }
    }

    @Override
    public void onKilled(DamageSource var1) {
        if (!this.isPlayerCreated() && this.attackingPlayer != null && this.village != null) {
            this.village.method_4505(this.attackingPlayer.getTranslationKey(), -5);
        }

        super.onKilled(var1);
    }
}

