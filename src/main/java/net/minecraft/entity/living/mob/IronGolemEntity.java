package net.minecraft.entity.living.mob;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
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
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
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
    protected static final DataAttribute<Byte> PLAYER_CREATED = SyncedData.registerSerializer(IronGolemEntity.class, DataSerializers.BYTE);
    private int mobTickCooldown;
    Village village;
    private int attackTicksLeft;
    private int lookingAtVillagerTicksLeft;

    public IronGolemEntity(World world) {
        super(world);
        this.setSize(1.4F, 2.9F);
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
    }

    @Override
    protected void initGoals() {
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
        this.targetSelector.addGoal(3, new IronGolemEntity.ActiveTargetGoal<>(this, MobEntity.class, 10, false, true, Monster.VISIBLE_MONSTER_FILTER));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(PLAYER_CREATED, (byte)0);
    }

    @Override
    protected void mobAiTick() {
        if (--this.mobTickCooldown <= 0) {
            this.mobTickCooldown = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(new BlockPos(this), 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                BlockPos blockPos = this.village.getCenter();
                this.setVillagePosAndRadius(blockPos, (int)(this.village.getRadius() * 0.6F));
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
    protected int updateBreathUnderwater(int i) {
        return i;
    }

    @Override
    protected void pushAway(Entity entity) {
        if (entity instanceof Monster && !(entity instanceof CreeperEntity) && this.getRandom().nextInt(20) == 0) {
            this.setAttackTarget((LivingEntity)entity);
        }

        super.pushAway(entity);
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
            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y - 0.2F);
            int k = MathHelper.floor(this.z);
            BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
            Block block = blockState.getBlock();
            if (block.getMaterial() != Material.AIR) {
                this.world
                    .addParticle(
                        ParticleType.BLOCK_CRACK,
                        this.x + (this.random.nextFloat() - 0.5) * this.width,
                        this.getShape().minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        4.0 * (this.random.nextFloat() - 0.5),
                        0.5,
                        (this.random.nextFloat() - 0.5) * 4.0,
                        Block.serialize(blockState)
                    );
            }
        }
    }

    @Override
    public boolean canAttack(Class<? extends LivingEntity> class_) {
        if (this.isPlayerCreated() && PlayerEntity.class.isAssignableFrom(class_)) {
            return false;
        } else {
            return class_ == CreeperEntity.class ? false : super.canAttack(class_);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("PlayerCreated", this.isPlayerCreated());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setPlayerCreated(nbtCompound.getBoolean("PlayerCreated"));
    }

    @Override
    public boolean tryDamage(Entity entity) {
        this.attackTicksLeft = 10;
        this.world.doEntityEvent(this, (byte)4);
        boolean bl = entity.takeDamage(DamageSource.mob(this), 7 + this.random.nextInt(15));
        if (bl) {
            entity.velocityY += 0.4F;
            this.damageEntity(this, entity);
        }

        this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        return bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 4) {
            this.attackTicksLeft = 10;
            this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
        } else if (b == 11) {
            this.lookingAtVillagerTicksLeft = 400;
        } else {
            super.doEvent(b);
        }
    }

    public Village getVillage() {
        return this.village;
    }

    public void setLookingAtVillager(boolean bl) {
        this.lookingAtVillagerTicksLeft = bl ? 400 : 0;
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
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound("mob.irongolem.walk", 1.0F, 1.0F);
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(3);

        for (int k = 0; k < j; k++) {
            this.dropItem(Item.byBlock(Blocks.RED_FLOWER), 1, FlowerBlock.Type.POPPY.getId());
        }

        int l = 3 + this.random.nextInt(3);

        for (int m = 0; m < l; m++) {
            this.dropItem(Items.IRON_INGOT, 1);
        }
    }

    public int getLookingAtVillagerTicks() {
        return this.lookingAtVillagerTicksLeft;
    }

    public boolean isPlayerCreated() {
        return (this.syncedData.get(PLAYER_CREATED) & 1) != 0;
    }

    public void setPlayerCreated(boolean bl) {
        byte b = this.syncedData.get(PLAYER_CREATED);
        if (bl) {
            this.syncedData.set(PLAYER_CREATED, (byte)(b | 1));
        } else {
            this.syncedData.set(PLAYER_CREATED, (byte)(b & -2));
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.isPlayerCreated() && this.attackingPlayer != null && this.village != null) {
            this.village.updateReputation(this.attackingPlayer.getName(), -5);
        }

        super.die(damageSource);
    }

    static class ActiveTargetGoal<T extends LivingEntity> extends net.minecraft.entity.ai.goal.ActiveTargetGoal<T> {
        public ActiveTargetGoal(
            final PathFinderMobEntity pathFinderMobEntity, Class<T> class_, int i, boolean bl, boolean bl2, final Predicate<? super T> predicate
        ) {
            super(pathFinderMobEntity, class_, i, bl, bl2, predicate);
            this.targetFilter = new Predicate<T>() {
                public boolean apply(T livingEntity) {
                    if (predicate != null && !predicate.apply(livingEntity)) {
                        return false;
                    }

                    if (livingEntity instanceof CreeperEntity) {
                        return false;
                    }

                    if (livingEntity instanceof PlayerEntity) {
                        double d = ActiveTargetGoal.this.getFollowRange();
                        if (livingEntity.isSneaking()) {
                            d *= 0.8F;
                        }

                        if (livingEntity.isInvisible()) {
                            float f = ((PlayerEntity)livingEntity).getArmorEquippedRatio();
                            if (f < 0.1F) {
                                f = 0.1F;
                            }

                            d *= 0.7F * f;
                        }

                        if (livingEntity.distanceTo(pathFinderMobEntity) > d) {
                            return false;
                        }
                    }

                    return ActiveTargetGoal.this.canTarget(livingEntity, false);
                }
            };
        }
    }
}

