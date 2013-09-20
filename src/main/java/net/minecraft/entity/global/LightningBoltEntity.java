package net.minecraft.entity.global;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class LightningBoltEntity extends GlobalEntity {
    private int stage;
    public long seed;
    private int fireAttempts;

    public LightningBoltEntity(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setPositionAndAngles(var2, var4, var6, 0.0F, 0.0F);
        this.stage = 2;
        this.seed = this.random.nextLong();
        this.fireAttempts = this.random.nextInt(3) + 1;
        if (!var1.isMultiplayer
            && var1.getGameRules().getBoolean("doFireTick")
            && var1.difficulty >= 2
            && var1.isAreaLoaded(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6), 10)) {
            int var8 = MathHelper.floor(var2);
            int var9 = MathHelper.floor(var4);
            int var10 = MathHelper.floor(var6);
            if (var1.getBlock(var8, var9, var10).getMaterial() == Material.AIR && Blocks.FIRE.canBePlaced(var1, var8, var9, var10)) {
                var1.setBlock(var8, var9, var10, Blocks.FIRE);
            }

            for (int var12 = 0; var12 < 4; var12++) {
                var9 = MathHelper.floor(var2) + this.random.nextInt(3) - 1;
                var10 = MathHelper.floor(var4) + this.random.nextInt(3) - 1;
                int var11 = MathHelper.floor(var6) + this.random.nextInt(3) - 1;
                if (var1.getBlock(var9, var10, var11).getMaterial() == Material.AIR && Blocks.FIRE.canBePlaced(var1, var9, var10, var11)) {
                    var1.setBlock(var9, var10, var11, Blocks.FIRE);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.stage == 2) {
            this.world.playSound(this.x, this.y, this.z, "ambient.weather.thunder", 10000.0F, 0.8F + this.random.nextFloat() * 0.2F, SoundCategory.WEATHER);
            this.world.playSound(this.x, this.y, this.z, "random.explode", 2.0F, 0.5F + this.random.nextFloat() * 0.2F, SoundCategory.WEATHER);
        }

        this.stage--;
        if (this.stage < 0) {
            if (this.fireAttempts == 0) {
                this.remove();
            } else if (this.stage < -this.random.nextInt(10)) {
                this.fireAttempts--;
                this.stage = 1;
                this.seed = this.random.nextLong();
                if (!this.world.isMultiplayer
                    && this.world.getGameRules().getBoolean("doFireTick")
                    && this.world.isAreaLoaded(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z), 10)) {
                    int var1 = MathHelper.floor(this.x);
                    int var2 = MathHelper.floor(this.y);
                    int var3 = MathHelper.floor(this.z);
                    if (this.world.getBlock(var1, var2, var3).getMaterial() == Material.AIR && Blocks.FIRE.canBePlaced(this.world, var1, var2, var3)) {
                        this.world.setBlock(var1, var2, var3, Blocks.FIRE);
                    }
                }
            }
        }

        if (this.stage >= 0) {
            if (this.world.isMultiplayer) {
                this.world.lightningCooldown = 2;
            } else {
                double var6 = 3.0;
                List var7 = this.world
                    .getEntities(this, Box.getPool().create(this.x - var6, this.y - var6, this.z - var6, this.x + var6, this.y + 6.0 + var6, this.z + var6));

                for (int var4 = 0; var4 < var7.size(); var4++) {
                    Entity var5 = (Entity)var7.get(var4);
                    var5.struckByLightning(this);
                }
            }
        }
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(Vec3d var1) {
        return this.stage >= 0;
    }
}

