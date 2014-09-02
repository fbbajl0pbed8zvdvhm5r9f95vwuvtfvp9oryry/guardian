package net.minecraft.village;

import net.minecraft.class_2612;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ZombieSiegeManager {
    private World world;
    private boolean spawned;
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
        if (this.world.isDay()) {
            this.field_3684 = 0;
        } else if (this.field_3684 != 2) {
            if (this.field_3684 == 0) {
                float var1 = this.world.getSkyAngle(0.0F);
                if (var1 < 0.5 || var1 > 0.501) {
                    return;
                }

                this.field_3684 = this.world.random.nextInt(10) == 0 ? 1 : 2;
                this.spawned = false;
                if (this.field_3684 == 2) {
                    return;
                }
            }

            if (this.field_3684 != -1) {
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
        }
    }

    private boolean method_2837() {
        for (PlayerEntity var3 : this.world.playerEntities) {
            if (!var3.isSpectator()) {
                this.village = this.world.getVillageState().method_11062(new BlockPos(var3), 1);
                if (this.village != null && this.village.getDoorsAmount() >= 10 && this.village.method_2824() >= 20 && this.village.getPopulationSize() >= 20) {
                    BlockPos var4 = this.village.getMinPos();
                    float var5 = this.village.getRadius();
                    boolean var6 = false;

                    for (int var7 = 0; var7 < 10; var7++) {
                        float var8 = this.world.random.nextFloat() * (float) Math.PI * 2.0F;
                        this.field_3688 = var4.getX() + (int)(MathHelper.cos(var8) * var5 * 0.9);
                        this.field_3689 = var4.getY();
                        this.field_3690 = var4.getZ() + (int)(MathHelper.sin(var8) * var5 * 0.9);
                        var6 = false;

                        for (Village var10 : this.world.getVillageState().method_2843()) {
                            if (var10 != this.village && var10.method_11052(new BlockPos(this.field_3688, this.field_3689, this.field_3690))) {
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

                    Vec3d var11 = this.method_11059(new BlockPos(this.field_3688, this.field_3689, this.field_3690));
                    if (var11 != null) {
                        this.field_3686 = 0;
                        this.field_3685 = 20;
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean method_2838() {
        Vec3d var1 = this.method_11059(new BlockPos(this.field_3688, this.field_3689, this.field_3690));
        if (var1 == null) {
            return false;
        }

        ZombieEntity var2;
        try {
            var2 = new ZombieEntity(this.world);
            var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
            var2.setVillager(false);
        } catch (Exception var4) {
            var4.printStackTrace();
            return false;
        }

        var2.refreshPositionAndAngles(var1.x, var1.y, var1.z, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.spawnEntity(var2);
        BlockPos var3 = this.village.getMinPos();
        var2.setPositionTarget(var3, this.village.getRadius());
        return true;
    }

    private Vec3d method_11059(BlockPos var1) {
        for (int var2 = 0; var2 < 10; var2++) {
            BlockPos var3 = var1.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.village.method_11052(var3) && MobSpawnerHelper.method_8582(class_2612.ON_GROUND, this.world, var3)) {
                return new Vec3d(var3.getX(), var3.getY(), var3.getZ());
            }
        }

        return null;
    }
}

