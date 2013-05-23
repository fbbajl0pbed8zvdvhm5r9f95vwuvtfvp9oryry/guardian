package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class MagmaCubeEntity extends SlimeEntity {
    public MagmaCubeEntity(World var1) {
        super(var1);
        this.texture = "mob/lava.png";
        this.immuneToFire = true;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    @Override
    public boolean canSpawn() {
        return this.world.difficulty > 0
            && this.world.isUnobstructed(this.shape)
            && this.world.getCollisions(this, this.shape).isEmpty()
            && !this.world.containsLiquid(this.shape);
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
    protected String getParticleType() {
        return "flame";
    }

    @Override
    protected SlimeEntity getInstance() {
        return new MagmaCubeEntity(this.world);
    }

    @Override
    protected int getDropItem() {
        return Item.MAGMA_CREAM.id;
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.getDropItem();
        if (var3 > 0 && this.getSize() > 1) {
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
    protected void takeFallDamage(float var1) {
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
    protected String getHurtSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected String getDeathSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected String getSoundName() {
        return this.getSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
    }

    @Override
    public boolean isInLava() {
        return false;
    }

    @Override
    protected boolean makesLandSound() {
        return true;
    }
}

