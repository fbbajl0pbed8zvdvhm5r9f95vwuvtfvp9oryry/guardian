package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class MagmaCubeEntity extends SlimeEntity {
    public MagmaCubeEntity(EntityType<? extends MagmaCubeEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F);
    }

    public static boolean m_03355064(EntityType<MagmaCubeEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        return worldAccess.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this) && !worldView.containsFluid(this.getShape());
    }

    @Override
    protected void setSize(int i, boolean bl) {
        super.setSize(i, bl);
        this.getAttribute(EntityAttributes.ARMOR).setBase(i * 3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    protected ParticleOptions getParticleType() {
        return ParticleTypes.FLAME;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return this.isTiny() ? BuiltInLootTables.EMPTY : this.getType().m_97928943();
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
        Vec3d vec3d = this.m_94091929();
        this.m_32166403(vec3d.x, 0.42F + this.getSize() * 0.1F, vec3d.z);
        this.velocityDirty = true;
    }

    @Override
    protected void m_74407200(Tag<Fluid> tag) {
        if (tag == FluidTags.LAVA) {
            Vec3d vec3d = this.m_94091929();
            this.m_32166403(vec3d.x, 0.22F + this.getSize() * 0.05F, vec3d.z);
            this.velocityDirty = true;
        } else {
            super.m_74407200(tag);
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected boolean isBig() {
        return this.isLocallyControlled();
    }

    @Override
    protected int getDamageAmount() {
        return super.getDamageAmount() + 2;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_MAGMACUBE_HURT : SoundEvents.ENTITY_MAGMACUBE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_MAGMACUBE_DEATH : SoundEvents.ENTITY_MAGMACUBE_DEATH;
    }

    @Override
    protected SoundEvent getSoundName() {
        return this.isTiny() ? SoundEvents.ENTITY_SMALL_MAGMACUBE_SQUISH : SoundEvents.ENTITY_MAGMACUBE_SQUISH;
    }

    @Override
    protected SoundEvent getJumpSound() {
        return SoundEvents.ENTITY_MAGMACUBE_JUMP;
    }
}

