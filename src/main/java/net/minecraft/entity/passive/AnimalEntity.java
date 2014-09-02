package net.minecraft.entity.passive;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class AnimalEntity extends PassiveEntity implements EntityCategoryProvider {
    protected Block field_11973 = Blocks.GRASS;
    private int loveTicks;
    private PlayerEntity lovingPlayer;

    public AnimalEntity(World var1) {
        super(var1);
    }

    @Override
    protected void creatureTick() {
        if (this.age() != 0) {
            this.loveTicks = 0;
        }

        super.creatureTick();
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.age() != 0) {
            this.loveTicks = 0;
        }

        if (this.loveTicks > 0) {
            this.loveTicks--;
            if (this.loveTicks % 10 == 0) {
                double var1 = this.random.nextGaussian() * 0.02;
                double var3 = this.random.nextGaussian() * 0.02;
                double var5 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleType.HEART,
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var1,
                        var3,
                        var5
                    );
            }
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        this.loveTicks = 0;
        return super.damage(var1, var2);
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlockState(var1.down()).getBlock() == Blocks.GRASS ? 10.0F : this.world.getBrightness(var1) - 0.5F;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("InLove", this.loveTicks);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.loveTicks = var1.getInt("InLove");
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.getBoundingBox().minY);
        int var3 = MathHelper.floor(this.z);
        BlockPos var4 = new BlockPos(var1, var2, var3);
        return this.world.getBlockState(var4.down()).getBlock() == this.field_11973 && this.world.getLightLevel(var4) > 8 && super.canSpawn();
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 120;
    }

    @Override
    protected boolean canImmediatelyDespawn() {
        return false;
    }

    @Override
    protected int getXpToDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack var1) {
        return var1 == null ? false : var1.getItem() == Items.WHEAT;
    }

    @Override
    public boolean method_2537(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getMainHandStack();
        if (var2 != null) {
            if (this.isBreedingItem(var2) && this.age() == 0 && this.loveTicks <= 0) {
                this.eat(var1, var2);
                this.lovePlayer(var1);
                return true;
            }

            if (this.isBaby() && this.isBreedingItem(var2)) {
                this.eat(var1, var2);
                this.method_10925((int)(-this.age() / 20 * 0.1F), true);
                return true;
            }
        }

        return super.method_2537(var1);
    }

    protected void eat(PlayerEntity var1, ItemStack var2) {
        if (!var1.abilities.creativeMode) {
            var2.count--;
            if (var2.count <= 0) {
                var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
            }
        }
    }

    public void lovePlayer(PlayerEntity var1) {
        this.loveTicks = 600;
        this.lovingPlayer = var1;
        this.world.sendEntityStatus(this, (byte)18);
    }

    public PlayerEntity getLovingPlayer() {
        return this.lovingPlayer;
    }

    public boolean isInLove() {
        return this.loveTicks > 0;
    }

    public void resetLoveTicks() {
        this.loveTicks = 0;
    }

    public boolean canBreedWith(AnimalEntity var1) {
        if (var1 == this) {
            return false;
        } else {
            return var1.getClass() != this.getClass() ? false : this.isInLove() && var1.isInLove();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 18) {
            for (int var2 = 0; var2 < 7; var2++) {
                double var3 = this.random.nextGaussian() * 0.02;
                double var5 = this.random.nextGaussian() * 0.02;
                double var7 = this.random.nextGaussian() * 0.02;
                this.world
                    .addParticle(
                        ParticleType.HEART,
                        this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                        this.y + 0.5 + this.random.nextFloat() * this.height,
                        this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                        var3,
                        var5,
                        var7
                    );
            }
        } else {
            super.handleStatus(var1);
        }
    }
}

