package net.minecraft.village;

import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ZombieSiegeManager {
    private World world;
    private boolean spawned = false;
    private int field_3684 = -1;
    private int field_3685;
    private int field_3686;
    private Village village;
    private int field_3688;
    private int field_3689;
    private int field_3690;

    public ZombieSiegeManager(World var1) {
        this.world = var1;
    }

    public void method_2835() {
        boolean var1 = false;
        if (var1) {
            if (this.field_3684 == 2) {
                this.field_3685 = 100;
                return;
            }
        } else {
            if (this.world.isDay()) {
                this.field_3684 = 0;
                return;
            }

            if (this.field_3684 == 2) {
                return;
            }

            if (this.field_3684 == 0) {
                float var2 = this.world.getSkyAngle(0.0F);
                if (var2 < 0.5 || var2 > 0.501) {
                    return;
                }

                this.field_3684 = this.world.random.nextInt(10) == 0 ? 1 : 2;
                this.spawned = false;
                if (this.field_3684 == 2) {
                    return;
                }
            }
        }

        if (!this.spawned) {
            if (!this.method_2837()) {
                return;
            }

            this.spawned = true;
        }

        if (this.field_3686 > 0) {
            this.field_3686--;
        } else {
            this.field_3686 = 2;
            if (this.field_3685 > 0) {
                this.method_2838();
                this.field_3685--;
            } else {
                this.field_3684 = 2;
            }
        }
    }

    private boolean method_2837() {
        for (PlayerEntity var3 : this.world.playerEntities) {
            this.village = this.world.villageState.method_2841((int)var3.x, (int)var3.y, (int)var3.z, 1);
            if (this.village != null && this.village.getDoorsAmount() >= 10 && this.village.method_2824() >= 20 && this.village.getPopulationSize() >= 20) {
                BlockPos var4 = this.village.method_2812();
                float var5 = this.village.getRadius();
                boolean var6 = false;

                for (int var7 = 0; var7 < 10; var7++) {
                    this.field_3688 = var4.x + (int)(MathHelper.cos(this.world.random.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                    this.field_3689 = var4.y;
                    this.field_3690 = var4.z + (int)(MathHelper.sin(this.world.random.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                    var6 = false;

                    for (Village var9 : this.world.villageState.method_2843()) {
                        if (var9 != this.village && var9.method_2814(this.field_3688, this.field_3689, this.field_3690)) {
                            var6 = true;
                            break;
                        }
                    }

                    if (!var6) {
                        break;
                    }
                }

                if (var6) {
                    return false;
                }

                Vec3d var10 = this.method_2836(this.field_3688, this.field_3689, this.field_3690);
                if (var10 != null) {
                    this.field_3686 = 0;
                    this.field_3685 = 20;
                    return true;
                }
            }
        }

        return false;
    }

    private boolean method_2838() {
        Vec3d var1 = this.method_2836(this.field_3688, this.field_3689, this.field_3690);
        if (var1 == null) {
            return false;
        }

        ZombieEntity var2;
        try {
            var2 = new ZombieEntity(this.world);
            var2.method_4475();
            var2.setVillager(false);
        } catch (Exception var4) {
            var4.printStackTrace();
            return false;
        }

        var2.refreshPositionAndAngles(var1.x, var1.y, var1.z, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.spawnEntity(var2);
        BlockPos var3 = this.village.method_2812();
        var2.method_2625(var3.x, var3.y, var3.z, this.village.getRadius());
        return true;
    }

    private Vec3d method_2836(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < 10; var4++) {
            int var5 = var1 + this.world.random.nextInt(16) - 8;
            int var6 = var2 + this.world.random.nextInt(6) - 3;
            int var7 = var3 + this.world.random.nextInt(16) - 8;
            if (this.village.method_2814(var5, var6, var7) && MobSpawnerHelper.canSpawnAt(EntityCategory.MONSTER, this.world, var5, var6, var7)) {
                this.world.getVectorPool().getOrCreate(var5, var6, var7);
            }
        }

        return null;
    }
}

