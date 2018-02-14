package net.minecraft.entity.living.mob;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SnowGolemEntity extends GolemEntity implements RangedAttackMob {
    private static final DataAttribute<Byte> SHEARED = SyncedData.registerSerializer(SnowGolemEntity.class, DataSerializers.BYTE);

    public SnowGolemEntity(World world) {
        super(EntityType.SNOWMAN, world);
        this.setSize(0.7F, 1.9F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "snowman");
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new ProjectileAttackGoal(this, 1.25, 20, 10.0F));
        this.goalSelector.addGoal(2, new WaterAvoidingWanderAroundGoal(this, 1.0, 1.0000001E-5F));
        this.goalSelector.addGoal(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(4, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, MobEntity.class, 10, true, false, Monster.FILTER));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(4.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SHEARED, (byte)16);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Pumpkin", this.isSheared());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Pumpkin")) {
            this.setSheared(nbtCompound.getBoolean("Pumpkin"));
        }
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (!this.world.isClient) {
            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y);
            int k = MathHelper.floor(this.z);
            if (this.isWetOrInBubbleColumn()) {
                this.takeDamage(DamageSource.DROWN, 1.0F);
            }

            if (this.world.getBiome(new BlockPos(i, 0, k)).getTemperature(new BlockPos(i, j, k)) > 1.0F) {
                this.takeDamage(DamageSource.ON_FIRE, 1.0F);
            }

            if (!this.world.getGameRules().getBoolean("mobGriefing")) {
                return;
            }

            BlockState blockState = Blocks.SNOW_LAYER.defaultState();

            for (int l = 0; l < 4; l++) {
                i = MathHelper.floor(this.x + (l % 2 * 2 - 1) * 0.25F);
                j = MathHelper.floor(this.y);
                k = MathHelper.floor(this.z + (l / 2 % 2 * 2 - 1) * 0.25F);
                BlockPos blockPos = new BlockPos(i, j, k);
                if (this.world.getBlockState(blockPos).isAir()
                    && this.world.getBiome(blockPos).getTemperature(blockPos) < 0.8F
                    && blockState.canSurvive(this.world, blockPos)) {
                    this.world.setBlockState(blockPos, blockState);
                }
            }
        }
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SNOWMAN;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        SnowballEntity snowballEntity = new SnowballEntity(this.world, this);
        double d = livingEntity.y + livingEntity.getEyeHeight() - 1.1F;
        double e = livingEntity.x - this.x;
        double g = d - snowballEntity.y;
        double h = livingEntity.z - this.z;
        float i = MathHelper.sqrt(e * e + h * h) * 0.2F;
        snowballEntity.dispense(e, g + i, h, 1.6F, 12.0F);
        this.playSound(SoundEvents.ENTITY_SNOWMAN_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(snowballEntity);
    }

    @Override
    public float getEyeHeight() {
        return 1.7F;
    }

    @Override
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.SHEARS && this.isSheared() && !this.world.isClient) {
            this.setSheared(false);
            itemStack.takeDamageAndBreak(1, playerEntity);
        }

        return super.interactMob(playerEntity, interactionHand);
    }

    public boolean isSheared() {
        return (this.syncedData.get(SHEARED) & 16) != 0;
    }

    public void setSheared(boolean bl) {
        byte b = this.syncedData.get(SHEARED);
        if (bl) {
            this.syncedData.set(SHEARED, (byte)(b | 16));
        } else {
            this.syncedData.set(SHEARED, (byte)(b & -17));
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SNOWMAN_AMBIENT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SNOWMAN_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SNOWMAN_DEATH;
    }

    @Override
    public void setAggressive(boolean bl) {
    }
}

