package net.minecraft.entity;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class LightningBoltEntity extends WeatherEntity {
    private int ambientTick;
    public long seed;
    private int remainingActions;

    public LightningBoltEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.refreshPositionAndAngles(var2, var4, var6, 0.0F, 0.0F);
        this.ambientTick = 2;
        this.seed = this.random.nextLong();
        this.remainingActions = this.random.nextInt(3) + 1;
        if (!var1.isClient
            && var1.getGameRules().getBoolean("doFireTick")
            && (var1.getGlobalDifficulty() == Difficulty.NORMAL || var1.getGlobalDifficulty() == Difficulty.HARD)
            && var1.isRegionLoaded(new BlockPos(this), 10)) {
            BlockPos var8 = new BlockPos(this);
            if (var1.getBlockState(var8).getBlock().getMaterial() == Material.AIR && Blocks.FIRE.canBePlacedAtPos(var1, var8)) {
                var1.setBlockState(var8, Blocks.FIRE.getDefaultState());
            }

            for (int var9 = 0; var9 < 4; var9++) {
                BlockPos var10 = var8.add(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
                if (var1.getBlockState(var10).getBlock().getMaterial() == Material.AIR && Blocks.FIRE.canBePlacedAtPos(var1, var10)) {
                    var1.setBlockState(var10, Blocks.FIRE.getDefaultState());
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.ambientTick == 2) {
            this.world.playSound(this.x, this.y, this.z, "ambient.weather.thunder", 10000.0F, 0.8F + this.random.nextFloat() * 0.2F);
            this.world.playSound(this.x, this.y, this.z, "random.explode", 2.0F, 0.5F + this.random.nextFloat() * 0.2F);
        }

        this.ambientTick--;
        if (this.ambientTick < 0) {
            if (this.remainingActions == 0) {
                this.remove();
            } else if (this.ambientTick < -this.random.nextInt(10)) {
                this.remainingActions--;
                this.ambientTick = 1;
                this.seed = this.random.nextLong();
                BlockPos var1 = new BlockPos(this);
                if (!this.world.isClient
                    && this.world.getGameRules().getBoolean("doFireTick")
                    && this.world.isRegionLoaded(var1, 10)
                    && this.world.getBlockState(var1).getBlock().getMaterial() == Material.AIR
                    && Blocks.FIRE.canBePlacedAtPos(this.world, var1)) {
                    this.world.setBlockState(var1, Blocks.FIRE.getDefaultState());
                }
            }
        }

        if (this.ambientTick >= 0) {
            if (this.world.isClient) {
                this.world.setLightningTicksLeft(2);
            } else {
                double var6 = 3.0;
                List var3 = this.world
                    .getEntitiesIn(this, new Box(this.x - var6, this.y - var6, this.z - var6, this.x + var6, this.y + 6.0 + var6, this.z + var6));

                for (int var4 = 0; var4 < var3.size(); var4++) {
                    Entity var5 = (Entity)var3.get(var4);
                    var5.onLightningStrike(this);
                }
            }
        }
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
    }
}

