package net.minecraft.entity.vehicle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntMinecartEntity extends MinecartEntity {
    private int fuseTicks = -1;

    public TntMinecartEntity(World world) {
        super(EntityType.TNT_MINECART, world);
    }

    public TntMinecartEntity(World world, double d, double e, double f) {
        super(EntityType.TNT_MINECART, world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MinecartEntity.registerSchema(dataFixerUpper, "tnt_minecart");
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.TNT;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.TNT.defaultState();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuseTicks > 0) {
            this.fuseTicks--;
            this.world.addParticle(ParticleTypes.SMOKE, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0);
        } else if (this.fuseTicks == 0) {
            this.explode(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        }

        if (this.collidingHorizontally) {
            double d = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
            if (d >= 0.01F) {
                this.explode(d);
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        Entity entity = damageSource.getSource();
        if (entity instanceof AbstractArrowEntity) {
            AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
            if (abstractArrowEntity.isOnFire()) {
                this.explode(
                    abstractArrowEntity.velocityX * abstractArrowEntity.velocityX
                        + abstractArrowEntity.velocityY * abstractArrowEntity.velocityY
                        + abstractArrowEntity.velocityZ * abstractArrowEntity.velocityZ
                );
            }
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        double d = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
        if (!damageSource.isFire() && !damageSource.isExplosive() && !(d >= 0.01F)) {
            super.dropItems(damageSource);
            if (!damageSource.isExplosive() && this.world.getGameRules().getBoolean("doEntityDrops")) {
                this.dropItem(Blocks.TNT);
            }
        } else {
            if (this.fuseTicks < 0) {
                this.prime();
                this.fuseTicks = this.random.nextInt(20) + this.random.nextInt(20);
            }
        }
    }

    protected void explode(double d) {
        if (!this.world.isClient) {
            double e = Math.sqrt(d);
            if (e > 5.0) {
                e = 5.0;
            }

            this.world.explode(this, this.x, this.y, this.z, (float)(4.0 + this.random.nextDouble() * 1.5 * e), true);
            this.remove();
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        if (f >= 3.0F) {
            float h = f / 10.0F;
            this.explode(h * h);
        }

        super.takeFallDamage(f, g);
    }

    @Override
    public void onActivatorRail(int i, int j, int k, boolean bl) {
        if (bl && this.fuseTicks < 0) {
            this.prime();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 10) {
            this.prime();
        } else {
            super.doEvent(b);
        }
    }

    public void prime() {
        this.fuseTicks = 80;
        if (!this.world.isClient) {
            this.world.doEntityEvent(this, (byte)10);
            if (!this.isSilent()) {
                this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    public boolean isPrimed() {
        return this.fuseTicks > -1;
    }

    @Environment(EnvType.CLIENT)
    public int getFuseTicks() {
        return this.fuseTicks;
    }

    @Override
    public float getBlastResistance(Explosion explosion, BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return !this.isPrimed() || !blockState.is(BlockTags.RAILS) && !blockView.getBlockState(blockPos.up()).is(BlockTags.RAILS)
            ? super.getBlastResistance(explosion, blockView, blockPos, blockState)
            : 0.0F;
    }

    @Override
    public boolean canExplodeBlock(Explosion explosion, BlockView blockView, BlockPos blockPos, BlockState blockState, float f) {
        return !this.isPrimed() || !blockState.is(BlockTags.RAILS) && !blockView.getBlockState(blockPos.up()).is(BlockTags.RAILS)
            ? super.canExplodeBlock(explosion, blockView, blockPos, blockState, f)
            : false;
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("TNTFuse", 99)) {
            this.fuseTicks = nbtCompound.getInt("TNTFuse");
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("TNTFuse", this.fuseTicks);
    }
}

