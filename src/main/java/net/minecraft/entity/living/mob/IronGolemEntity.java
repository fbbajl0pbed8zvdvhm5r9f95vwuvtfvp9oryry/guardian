package net.minecraft.entity.living.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.GoToEntityTargetGoal;
import net.minecraft.entity.ai.goal.IronGolemLookGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.village.Village;

public class IronGolemEntity extends GolemEntity {
    private int mobTickCooldown;
    Village village;
    private int attackTicksLeft;
    private int lookingAtVillagerTicksLeft;

    public IronGolemEntity(World var1) {
        super(var1);
        this.setSize(1.4F, 2.9F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(2, new GoToEntityTargetGoal(this, 0.9, 32.0F));
        this.goalSelector.addGoal(3, new WanderThroughVillageAtNightGoal(this, 0.6, true));
        this.goalSelector.addGoal(4, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(5, new IronGolemLookGoal(this));
        this.goalSelector.addGoal(6, new WanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new TrackIronGolemTargetGoal(this));
        this.targetSelector.addGoal(2, new RevengeGoal(this, false));
        this.targetSelector.addGoal(3, new IronGolemEntity__ActiveTargetGoal(this, MobEntity.class, 10, false, true, Monster.VISIBLE_MONSTER_FILTER));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)0);
    }

    @Override
    protected void mobAiTick() {
        if (--this.mobTickCooldown <= 0) {
            this.mobTickCooldown = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(new BlockPos(this), 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                BlockPos var1 = this.village.getCenter();
                this.setVillagePosAndRadius(var1, (int)(this.village.getRadius() * 0.6F));
            }
        }

        super.mobAiTick();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(100.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
    }

    @Override
    protected int updateBreathUnderwater(int var1) {
        return var1;
    }

    @Override
    protected void pushAway(Entity var1) {
        if (var1 instanceof Monster && !(var1 instanceof CreeperEntity) && this.getRandom().nextInt(20) == 0) {
            this.setAttackTarget((LivingEntity)var1);
        }

        super.pushAway(var1);
    }

    @Override
    public void mobTick() {
        super.mobTick();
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
                        this.getShape().minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        4.0 * (this.random.nextFloat() - 0.5),
                        0.5,
                        (this.random.nextFloat() - 0.5) * 4.0,
                        Block.serialize(var4)
                    );
            }
        }
    }

    @Override
    public boolean canAttack(Class var1) {
        if (this.isPlayerCreated() && PlayerEntity.class.isAssignableFrom(var1)) {
            return false;
        } else {
            return var1 == CreeperEntity.class ? false : super.canAttack(var1);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("PlayerCreated", this.isPlayerCreated());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setPlayerCreated(var1.getBoolean("PlayerCreated"));
    }

    @Override
    public boolean tryDamage(Entity var1) {
        this.attackTicksLeft = 10;
        this.world.doEntityEvent(this, (byte)4);
        boolean var2 = var1.takeDamage(DamageSource.mob(this), 7 + this.random.nextInt(15));
        if (var2) {
            var1.velocityY += 0.4F;
            this.damageEntity(this, var1);
        }

        this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 4) {
            this.attackTicksLeft = 10;
            this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        } else if (var1 == 11) {
            this.lookingAtVillagerTicksLeft = 400;
        } else {
            super.doEvent(var1);
        }
    }

    public Village getVillage() {
        return this.village;
    }

    public void setLookingAtVillager(boolean var1) {
        this.lookingAtVillagerTicksLeft = var1 ? 400 : 0;
        this.world.doEntityEvent(this, (byte)11);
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
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3);

        for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Item.byBlock(Blocks.RED_FLOWER), 1, FlowerBlock__Type.POPPY.getId());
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
        return (this.syncedData.getByte(16) & 1) != 0;
    }

    public void setPlayerCreated(boolean var1) {
        byte var2 = this.syncedData.getByte(16);
        if (var1) {
            this.syncedData.update(16, (byte)(var2 | 1));
        } else {
            this.syncedData.update(16, (byte)(var2 & -2));
        }
    }

    @Override
    public void die(DamageSource var1) {
        if (!this.isPlayerCreated() && this.attackingPlayer != null && this.village != null) {
            this.village.updateReputation(this.attackingPlayer.getName(), -5);
        }

        super.die(var1);
    }
}

