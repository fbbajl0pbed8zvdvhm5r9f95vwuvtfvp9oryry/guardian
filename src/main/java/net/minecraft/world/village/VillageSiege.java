package net.minecraft.world.village;

import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombieType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;

public class VillageSiege {
    private final World world;
    private boolean ready;
    private int state = -1;
    private int zombieCount;
    private int cooldown;
    private Village village;
    private int siegeX;
    private int siegeY;
    private int siegeZ;

    public VillageSiege(World world) {
        this.world = world;
    }

    public void tick() {
        if (this.world.isSunny()) {
            this.state = 0;
        } else if (this.state != 2) {
            if (this.state == 0) {
                float f = this.world.getTimeOfDay(0.0F);
                if (f < 0.5 || f > 0.501) {
                    return;
                }

                this.state = this.world.random.nextInt(10) == 0 ? 1 : 2;
                this.ready = false;
                if (this.state == 2) {
                    return;
                }
            }

            if (this.state != -1) {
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
        }
    }

    private boolean initSiege() {
        for (PlayerEntity playerEntity : this.world.players) {
            if (!playerEntity.isSpectator()) {
                this.village = this.world.getVillages().getNearestVillage(new BlockPos(playerEntity), 1);
                if (this.village != null
                    && this.village.getDoorCount() >= 10
                    && this.village.getTicksSinceUpdate() >= 20
                    && this.village.getPopulationSize() >= 20) {
                    BlockPos blockPos = this.village.getCenter();
                    float f = this.village.getRadius();
                    boolean bl = false;

                    for (int i = 0; i < 10; i++) {
                        float g = this.world.random.nextFloat() * (float) (Math.PI * 2);
                        this.siegeX = blockPos.getX() + (int)(MathHelper.cos(g) * f * 0.9);
                        this.siegeY = blockPos.getY();
                        this.siegeZ = blockPos.getZ() + (int)(MathHelper.sin(g) * f * 0.9);
                        bl = false;

                        for (Village village : this.world.getVillages().getVillages()) {
                            if (village != this.village && village.contains(new BlockPos(this.siegeX, this.siegeY, this.siegeZ))) {
                                bl = true;
                                break;
                            }
                        }

                        if (!bl) {
                            break;
                        }
                    }

                    if (bl) {
                        return false;
                    }

                    Vec3d vec3d = this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
                    if (vec3d != null) {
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
        Vec3d vec3d = this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
        if (vec3d == null) {
            return false;
        }

        ZombieEntity zombieEntity;
        try {
            zombieEntity = new ZombieEntity(this.world);
            zombieEntity.initialize(this.world.getLocalDifficulty(new BlockPos(zombieEntity)), null);
            zombieEntity.setType(ZombieType.NORMAL);
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }

        zombieEntity.setPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.addEntity(zombieEntity);
        BlockPos blockPos = this.village.getCenter();
        zombieEntity.setVillagePosAndRadius(blockPos, this.village.getRadius());
        return true;
    }

    @Nullable
    private Vec3d findSpawnPos(BlockPos blockPos) {
        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(this.world.random.nextInt(16) - 8, this.world.random.nextInt(6) - 3, this.world.random.nextInt(16) - 8);
            if (this.village.contains(blockPos2) && NaturalSpawner.isValidSpawnPos(MobEntity.SpawnEnvironment.ON_GROUND, this.world, blockPos2)) {
                return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            }
        }

        return null;
    }
}

