package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class MagmaCubeEntity extends SlimeEntity {
    public MagmaCubeEntity(World var1) {
        super(var1);
        this.isFireImmune = true;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.2F);
    }

    @Override
    public boolean canSpawn() {
        return this.world.difficulty > 0
            && this.world.hasEntityIn(this.boundingBox)
            && this.world.doesBoxCollide(this, this.boundingBox).isEmpty()
            && !this.world.containsFluid(this.boundingBox);
    }

    @Override
    public int getArmorProtectionValue() {
        return this.getSize() * 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Override
    protected String method_3090() {
        return "flame";
    }

    @Override
    protected SlimeEntity method_3091() {
        return new MagmaCubeEntity(this.world);
    }

    @Override
    protected int dropOnDeathItemId() {
        return Item.MAGMA_CREAM.id;
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.dropOnDeathItemId();
        if (var3 > 0 && this.getSize() > 1) {
            int var4 = this.random.nextInt(4) - 2;
            if (var2 > 0) {
                var4 += this.random.nextInt(var2 + 1);
            }

            for (int var5 = 0; var5 < var4; var5++) {
                this.method_2526(var3, 1);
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
    protected void method_2490(float var1) {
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
    protected String getSound() {
        return this.getSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
    }

    @Override
    public boolean method_2469() {
        return false;
    }

    @Override
    protected boolean method_3097() {
        return true;
    }
}

