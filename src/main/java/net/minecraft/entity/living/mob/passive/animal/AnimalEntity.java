package net.minecraft.entity.living.mob.passive.animal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class AnimalEntity extends PassiveEntity implements SpawnableEntity {
    protected Block spawnableBlock = Blocks.GRASS;
    private int inLoveTimer;
    private PlayerEntity loveCausingPlayer;

    public AnimalEntity(World var1) {
        super(var1);
    }

    @Override
    protected void mobAiTick() {
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        super.mobAiTick();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.getBreedingAge() != 0) {
            this.inLoveTimer = 0;
        }

        if (this.inLoveTimer > 0) {
            this.inLoveTimer--;
            if (this.inLoveTimer % 10 == 0) {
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
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        this.inLoveTimer = 0;
        return super.takeDamage(var1, var2);
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlockState(var1.down()).getBlock() == Blocks.GRASS ? 10.0F : this.world.getBrightness(var1) - 0.5F;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("InLove", this.inLoveTimer);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.inLoveTimer = var1.getInt("InLove");
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.getShape().minY);
        int var3 = MathHelper.floor(this.z);
        BlockPos var4 = new BlockPos(var1, var2, var3);
        return this.world.getBlockState(var4.down()).getBlock() == this.spawnableBlock && this.world.getActualLight(var4) > 8 && super.canSpawn();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack var1) {
        return var1 == null ? false : var1.getItem() == Items.WHEAT;
    }

    @Override
    public boolean interactMob(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 != null) {
            if (this.isBreedingItem(var2) && this.getBreedingAge() == 0 && this.inLoveTimer <= 0) {
                this.eat(var1, var2);
                this.lovePlayer(var1);
                return true;
            }

            if (this.isBaby() && this.isBreedingItem(var2)) {
                this.eat(var1, var2);
                this.growUp((int)(-this.getBreedingAge() / 20 * 0.1F), true);
                return true;
            }
        }

        return super.interactMob(var1);
    }

    protected void eat(PlayerEntity var1, ItemStack var2) {
        if (!var1.abilities.creativeMode) {
            var2.size--;
            if (var2.size <= 0) {
                var1.inventory.setItem(var1.inventory.selectedSlot, null);
            }
        }
    }

    public void lovePlayer(PlayerEntity var1) {
        this.inLoveTimer = 600;
        this.loveCausingPlayer = var1;
        this.world.doEntityEvent(this, (byte)18);
    }

    public PlayerEntity getLoveCausingPlayer() {
        return this.loveCausingPlayer;
    }

    public boolean isInLove() {
        return this.inLoveTimer > 0;
    }

    public void resetLoveTicks() {
        this.inLoveTimer = 0;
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
    public void doEvent(byte var1) {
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
            super.doEvent(var1);
        }
    }
}

