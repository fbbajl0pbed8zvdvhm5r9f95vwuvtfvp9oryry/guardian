package net.minecraft.entity.living.mob;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SnowGolemEntity extends GolemEntity implements RangedAttackMob {
    public SnowGolemEntity(World world) {
        super(world);
        this.setSize(0.7F, 1.9F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new ProjectileAttackGoal(this, 1.25, 20, 10.0F));
        this.goalSelector.addGoal(2, new WanderAroundGoal(this, 1.0));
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
    public void mobTick() {
        super.mobTick();
        if (!this.world.isClient) {
            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y);
            int k = MathHelper.floor(this.z);
            if (this.isInWaterOrRain()) {
                this.takeDamage(DamageSource.DROWN, 1.0F);
            }

            if (this.world.getBiome(new BlockPos(i, 0, k)).getTemperature(new BlockPos(i, j, k)) > 1.0F) {
                this.takeDamage(DamageSource.ON_FIRE, 1.0F);
            }

            for (int l = 0; l < 4; l++) {
                i = MathHelper.floor(this.x + (l % 2 * 2 - 1) * 0.25F);
                j = MathHelper.floor(this.y);
                k = MathHelper.floor(this.z + (l / 2 % 2 * 2 - 1) * 0.25F);
                BlockPos blockPos = new BlockPos(i, j, k);
                if (this.world.getBlockState(blockPos).getMaterial() == Material.AIR
                    && this.world.getBiome(new BlockPos(i, 0, k)).getTemperature(blockPos) < 0.8F
                    && Blocks.SNOW_LAYER.canBePlaced(this.world, blockPos)) {
                    this.world.setBlockState(blockPos, Blocks.SNOW_LAYER.defaultState());
                }
            }
        }
    }

    @Override
    protected Item getDropItem() {
        return Items.SNOWBALL;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(16);

        for (int k = 0; k < j; k++) {
            this.dropItem(Items.SNOWBALL, 1);
        }
    }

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
}

