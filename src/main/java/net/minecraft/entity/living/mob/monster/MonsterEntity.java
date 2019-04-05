package net.minecraft.entity.living.mob.monster;

import java.util.function.Predicate;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_61943377;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public abstract class MonsterEntity extends PathFinderMobEntity implements Monster {
    protected MonsterEntity(EntityType<? extends MonsterEntity> entityType, World world) {
        super(entityType, world);
        this.xpDrop = 5;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    public void mobTick() {
        this.updateArmSwing();
        this.m_76327181();
        super.mobTick();
    }

    protected void m_76327181() {
        float f = this.getBrightness();
        if (f > 0.5F) {
            this.farFromPlayerTicks += 2;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_HOSTILE_SWIM;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_HOSTILE_SPLASH;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return this.isInvulnerable(damageSource) ? false : super.takeDamage(damageSource, f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_HOSTILE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_HOSTILE_DEATH;
    }

    @Override
    protected SoundEvent getFallSound(int i) {
        return i > 4 ? SoundEvents.ENTITY_HOSTILE_BIG_FALL : SoundEvents.ENTITY_HOSTILE_SMALL_FALL;
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return 0.5F - worldView.getBrightness(blockPos);
    }

    protected boolean canSpawnAtLightLevel() {
        BlockPos blockPos = new BlockPos(this.x, this.getShape().minY, this.z);
        if (this.world.getLight(LightType.SKY, blockPos) > this.random.nextInt(32)) {
            return false;
        }

        int i = this.world.isThundering() ? this.world.getBrightness(blockPos, 10) : this.world.getRawBrightness(blockPos);
        return i <= this.random.nextInt(8);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return worldAccess.getDifficulty() != Difficulty.PEACEFUL && this.canSpawnAtLightLevel() && super.canSpawn(worldAccess, c_31453009);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
    }

    @Override
    protected boolean isGrownUp() {
        return true;
    }

    public boolean isAngryAt(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public ItemStack m_73736534(ItemStack itemStack) {
        if (itemStack.getItem() instanceof C_61943377) {
            Predicate<ItemStack> predicate = ((C_61943377)itemStack.getItem()).m_31455315();
            ItemStack itemStack2 = C_61943377.m_57582019(this, predicate);
            return itemStack2.isEmpty() ? new ItemStack(Items.ARROW) : itemStack2;
        } else {
            return ItemStack.EMPTY;
        }
    }
}

