package net.minecraft.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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
            && var1.difficulty >= 2
            && var1.isRegionAroundLoaded(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6), 10)) {
            int var8 = MathHelper.floor(var2);
            int var9 = MathHelper.floor(var4);
            int var10 = MathHelper.floor(var6);
            if (var1.getBlock(var8, var9, var10) == 0 && Block.FIRE.canPlaceBlockAt(var1, var8, var9, var10)) {
                var1.method_4719(var8, var9, var10, Block.FIRE.id);
            }

            for (int var12 = 0; var12 < 4; var12++) {
                var9 = MathHelper.floor(var2) + this.random.nextInt(3) - 1;
                var10 = MathHelper.floor(var4) + this.random.nextInt(3) - 1;
                int var11 = MathHelper.floor(var6) + this.random.nextInt(3) - 1;
                if (var1.getBlock(var9, var10, var11) == 0 && Block.FIRE.canPlaceBlockAt(var1, var9, var10, var11)) {
                    var1.method_4719(var9, var10, var11, Block.FIRE.id);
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
                if (!this.world.isClient
                    && this.world.getGameRules().getBoolean("doFireTick")
                    && this.world.isRegionAroundLoaded(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z), 10)) {
                    int var1 = MathHelper.floor(this.x);
                    int var2 = MathHelper.floor(this.y);
                    int var3 = MathHelper.floor(this.z);
                    if (this.world.getBlock(var1, var2, var3) == 0 && Block.FIRE.canPlaceBlockAt(this.world, var1, var2, var3)) {
                        this.world.method_4719(var1, var2, var3, Block.FIRE.id);
                    }
                }
            }
        }

        if (this.ambientTick >= 0) {
            if (this.world.isClient) {
                this.world.field_4553 = 2;
            } else {
                double var6 = 3.0;
                List var7 = this.world
                    .getEntitiesIn(
                        this, Box.getLocalPool().getOrCreate(this.x - var6, this.y - var6, this.z - var6, this.x + var6, this.y + 6.0 + var6, this.z + var6)
                    );

                for (int var4 = 0; var4 < var7.size(); var4++) {
                    Entity var5 = (Entity)var7.get(var4);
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(Vec3d var1) {
        return this.ambientTick >= 0;
    }
}

