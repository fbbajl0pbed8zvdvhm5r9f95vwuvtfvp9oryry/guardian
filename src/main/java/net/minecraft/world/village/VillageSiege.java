package net.minecraft.world.village;

import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;

public class VillageSiege {
    private World world;
    private boolean ready;
    private int state = -1;
    private int zombieCount;
    private int cooldown;
    private Village village;
    private int siegeX;
    private int siegeY;
    private int siegeZ;

    public VillageSiege(World var1) {
        this.world = var1;
    }

    public void tick() {
        boolean var1 = false;
        if (var1) {
            if (this.state == 2) {
                this.zombieCount = 100;
                return;
            }
        } else {
            if (this.world.isSunny()) {
                this.state = 0;
                return;
            }

            if (this.state == 2) {
                return;
            }

            if (this.state == 0) {
                float var2 = this.world.getTimeOfDay(0.0F);
                if (var2 < 0.5 || var2 > 0.501) {
                    return;
                }

                this.state = this.world.random.nextInt(10) == 0 ? 1 : 2;
                this.ready = false;
                if (this.state == 2) {
                    return;
                }
            }
        }

        if (!this.ready) {
            if (!this.initSiege()) {
                return;
            }

            this.ready = true;
        }

        if (this.cooldown > 0) {
            this.cooldown--;
        } else {
            this.cooldown = 2;
            if (this.zombieCount > 0) {
                this.spawnZombies();
                this.zombieCount--;
            } else {
                this.state = 2;
            }
        }
    }

    private boolean initSiege() {
        for (PlayerEntity var3 : this.world.players) {
            if (!var3.isSpectator()) {
                this.village = this.world.getVillages().getNearestVillage(new BlockPos(var3), 1);
                if (this.village != null
                    && this.village.getDoorCount() >= 10
                    && this.village.getTicksSinceUpdate() >= 20
                    && this.village.getPopulationSize() >= 20) {
                    BlockPos var4 = this.village.getCenter();
                    float var5 = this.village.getRadius();
                    boolean var6 = false;

                    for (int var7 = 0; var7 < 10; var7++) {
                        this.siegeX = var4.getX() + (int)(MathHelper.cos(this.world.random.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                        this.siegeY = var4.getY();
                        this.siegeZ = var4.getZ() + (int)(MathHelper.sin(this.world.random.nextFloat() * (float) Math.PI * 2.0F) * var5 * 0.9);
                        var6 = false;

                        for (Village var9 : this.world.getVillages().getVillages()) {
                            if (var9 != this.village && var9.contains(new BlockPos(this.siegeX, this.siegeY, this.siegeZ))) {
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

                    Vec3d var10 = this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
                    if (var10 != null) {
                        this.cooldown = 0;
                        this.zombieCount = 20;
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean spawnZombies() {
        Vec3d var1 = this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
        if (var1 == null) {
            return false;
        }

        ZombieEntity var2;
        try {
            var2 = new ZombieEntity(this.world);
            var2.initialize(this.world.getLocalDifficulty(new BlockPos(var2)), null);
            var2.setType(false);
        } catch (Exception var4) {
            var4.printStackTrace();
            return false;
        }

        var2.setPositionAndAngles(var1.x, var1.y, var1.z, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.addEntity(var2);
        BlockPos var3 = this.village.getCenter();
        var2.setVillagePosAndRadius(var3, this.village.getRadius());
        return true;
    }

    private Vec3d findSpawnPos(BlockPos var1) {
        for (int var2 = 0; var2 < 10; var2++) {
            BlockPos var3 = var1.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.village.contains(var3) && NaturalSpawner.isValidSpawnPos(MobCategory.MONSTER, this.world, var3)) {
                new Vec3d(var3.getX(), var3.getY(), var3.getZ());
            }
        }

        return null;
    }
}

