package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class MagmaCubeEntity extends SlimeEntity {
    public MagmaCubeEntity(World var1) {
        super(var1);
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
    public int getArmorProtection() {
        return this.getSize() * 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightness(float var1) {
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
    protected void dropItems(boolean var1, int var2) {
        Item var3 = this.getDropItem();
        if (var3 != null && this.getSize() > 1) {
            int var4 = this.random.nextInt(4) - 2;
            if (var2 > 0) {
                var4 += this.random.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.dropItem(var3, 1);
            }
        }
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
    public void takeFallDamage(float var1, float var2) {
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
    protected String getSoundName() {
        return this.getSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
    }

    @Override
    protected boolean makesLandSound() {
        return true;
    }
}

