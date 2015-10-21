package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class MagmaCubeEntity extends SlimeEntity {
    public MagmaCubeEntity(World world) {
        super(world);
        this.immuneToFire = true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    @Override
    public boolean canSpawn() {
        return this.world.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean isUnobstructed() {
        return this.world.isUnobstructed(this.getShape(), this)
            && this.world.getCollisions(this, this.getShape()).isEmpty()
            && !this.world.containsLiquid(this.getShape());
    }

    @Override
    protected void setSize(int i) {
        super.setSize(i);
        this.getAttribute(EntityAttributes.ARMOR).setBase(i * 3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float f) {
        return 15728880;
    }

    @Override
    public float getBrightness(float f) {
        return 1.0F;
    }

    @Override
    protected ParticleType getParticleType() {
        return ParticleType.FLAME;
    }

    @Override
    protected SlimeEntity getInstance() {
        return new MagmaCubeEntity(this.world);
    }

    @Override
    protected Item getDropItem() {
        return Items.MAGMA_CREAM;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        Item item = this.getDropItem();
        if (item != null && this.getSize() > 1) {
            int j = this.random.nextInt(4) - 2;
            if (i > 0) {
                j += this.random.nextInt(i + 1);
            }

            for (int k = 0; k < j; k++) {
                this.dropItem(item, 1);
            }
        }
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return this.getSize() > 1 ? BuiltInLootTables.MAGMA_CUBE : BuiltInLootTables.EMPTY;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    protected int getTicksUntilNextJump() {
        return super.getTicksUntilNextJump() * 4;
    }

    @Override
    protected void updateStretch() {
        this.targetStretch *= 0.9F;
    }

    @Override
    protected void jump() {
        this.velocityY = 0.42F + this.getSize() * 0.1F;
        this.velocityDirty = true;
    }

    @Override
    protected void jumpInLava() {
        this.velocityY = 0.22F + this.getSize() * 0.05F;
        this.velocityDirty = true;
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected boolean isBig() {
        return true;
    }

    @Override
    protected int getDamageAmount() {
        return super.getDamageAmount() + 2;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return this.getSize() > 1 ? SoundEvents.ENTITY_MAGMACUBE_HURT : SoundEvents.ENTITY_SMALL_MAGMACUBE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.getSize() > 1 ? SoundEvents.ENTITY_MAGMACUBE_DEATH : SoundEvents.ENTITY_SMALL_MAGMACUBE_DEATH;
    }

    @Override
    protected SoundEvent getSoundName() {
        return this.getSize() > 1 ? SoundEvents.ENTITY_MAGMACUBE_SQUISH : SoundEvents.ENTITY_SMALL_MAGMACUBE_SQUISH;
    }

    @Override
    protected SoundEvent getJumpSound() {
        return SoundEvents.ENTITY_MAGMACUBE_JUMP;
    }

    @Override
    protected boolean makesLandSound() {
        return true;
    }
}

