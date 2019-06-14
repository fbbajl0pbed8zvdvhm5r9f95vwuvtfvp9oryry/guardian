package net.minecraft.world.village;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.chunk.HeightMap;

public class VillageSiege {
    private final ServerWorld world;
    private boolean ready;
    private VillageSiege.C_86734948 f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
    private int zombieCount;
    private int cooldown;
    private int siegeX;
    private int siegeY;
    private int siegeZ;

    public VillageSiege(ServerWorld serverWorld) {
        this.world = serverWorld;
    }

    public void tick() {
        if (this.world.isSunny()) {
            this.f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
            this.ready = false;
        } else {
            float f = this.world.getTimeOfDay(0.0F);
            if (f == 0.5) {
                this.f_13043929 = this.world.random.nextInt(10) == 0 ? VillageSiege.C_86734948.SIEGE_TONIGHT : VillageSiege.C_86734948.SIEGE_DONE;
            }

            if (this.f_13043929 != VillageSiege.C_86734948.SIEGE_DONE) {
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
                        this.f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
                    }
                }
            }
        }
    }

    private boolean initSiege() {
        for (PlayerEntity playerEntity : this.world.m_82008136()) {
            if (!playerEntity.isSpectator()) {
                BlockPos blockPos = playerEntity.getSourceBlockPos();
                if (this.world.m_26091050(blockPos)) {
                    for (int i = 0; i < 10; i++) {
                        float f = this.world.random.nextFloat() * (float) (Math.PI * 2);
                        this.siegeX = blockPos.getX() + MathHelper.floor(MathHelper.cos(f) * 32.0F);
                        this.siegeY = blockPos.getY();
                        this.siegeZ = blockPos.getZ() + MathHelper.floor(MathHelper.sin(f) * 32.0F);
                        if (this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ)) != null) {
                            this.cooldown = 0;
                            this.zombieCount = 20;
                            break;
                        }
                    }

                    return true;
                }
            }
        }

        return false;
    }

    private void spawnZombies() {
        Vec3d vec3d = this.findSpawnPos(new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
        if (vec3d != null) {
            ZombieEntity zombieEntity;
            try {
                zombieEntity = new ZombieEntity(this.world);
                zombieEntity.initialize(this.world, this.world.getLocalDifficulty(new BlockPos(zombieEntity)), C_31453009.EVENT, null, null);
            } catch (Exception exception) {
                exception.printStackTrace();
                return;
            }

            zombieEntity.setPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, this.world.random.nextFloat() * 360.0F, 0.0F);
            this.world.addEntity(zombieEntity);
        }
    }

    @Nullable
    private Vec3d findSpawnPos(BlockPos blockPos) {
        for (int i = 0; i < 10; i++) {
            int j = blockPos.getX() + this.world.random.nextInt(16) - 8;
            int k = blockPos.getZ() + this.world.random.nextInt(16) - 8;
            int l = this.world.getHeight(HeightMap.Type.WORLD_SURFACE, j, k);
            BlockPos blockPos2 = new BlockPos(j, l, k);
            if (this.world.m_26091050(blockPos2)
                && NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, this.world, blockPos2, EntityType.ZOMBIE)) {
                return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            }
        }

        return null;
    }

    enum C_86734948 {
        SIEGE_CAN_ACTIVATE,
        SIEGE_TONIGHT,
        SIEGE_DONE;
    }
}

