package net.minecraft.world.village;

import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;

public class VillageSiege {
    private boolean ready;
    private VillageSiege.C_86734948 f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
    private int zombieCount;
    private int cooldown;
    private int siegeX;
    private int siegeY;
    private int siegeZ;

    public int tick(ServerWorld serverWorld, boolean bl, boolean bl2) {
        if (!serverWorld.isSunny() && bl) {
            float f = serverWorld.getTimeOfDay(0.0F);
            if (f == 0.5) {
                this.f_13043929 = serverWorld.random.nextInt(10) == 0 ? VillageSiege.C_86734948.SIEGE_TONIGHT : VillageSiege.C_86734948.SIEGE_DONE;
            }

            if (this.f_13043929 == VillageSiege.C_86734948.SIEGE_DONE) {
                return 0;
            }

            if (!this.ready) {
                if (!this.initSiege(serverWorld)) {
                    return 0;
                }

                this.ready = true;
            }

            if (this.cooldown > 0) {
                this.cooldown--;
                return 0;
            }

            this.cooldown = 2;
            if (this.zombieCount > 0) {
                this.spawnZombies(serverWorld);
                this.zombieCount--;
            } else {
                this.f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
            }

            return 1;
        } else {
            this.f_13043929 = VillageSiege.C_86734948.SIEGE_DONE;
            this.ready = false;
            return 0;
        }
    }

    private boolean initSiege(ServerWorld serverWorld) {
        for (PlayerEntity playerEntity : serverWorld.m_82008136()) {
            if (!playerEntity.isSpectator()) {
                BlockPos blockPos = playerEntity.getSourceBlockPos();
                if (serverWorld.m_26091050(blockPos) && serverWorld.getBiome(blockPos).getBiomeCategory() != Biome.BiomeCategory.MUSHROOM) {
                    for (int i = 0; i < 10; i++) {
                        float f = serverWorld.random.nextFloat() * (float) (Math.PI * 2);
                        this.siegeX = blockPos.getX() + MathHelper.floor(MathHelper.cos(f) * 32.0F);
                        this.siegeY = blockPos.getY();
                        this.siegeZ = blockPos.getZ() + MathHelper.floor(MathHelper.sin(f) * 32.0F);
                        if (this.findSpawnPos(serverWorld, new BlockPos(this.siegeX, this.siegeY, this.siegeZ)) != null) {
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

    private void spawnZombies(ServerWorld serverWorld) {
        Vec3d vec3d = this.findSpawnPos(serverWorld, new BlockPos(this.siegeX, this.siegeY, this.siegeZ));
        if (vec3d != null) {
            ZombieEntity zombieEntity;
            try {
                zombieEntity = new ZombieEntity(serverWorld);
                zombieEntity.initialize(serverWorld, serverWorld.getLocalDifficulty(new BlockPos(zombieEntity)), C_31453009.EVENT, null, null);
            } catch (Exception exception) {
                exception.printStackTrace();
                return;
            }

            zombieEntity.setPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, serverWorld.random.nextFloat() * 360.0F, 0.0F);
            serverWorld.addEntity(zombieEntity);
        }
    }

    @Nullable
    private Vec3d findSpawnPos(ServerWorld serverWorld, BlockPos blockPos) {
        for (int i = 0; i < 10; i++) {
            int j = blockPos.getX() + serverWorld.random.nextInt(16) - 8;
            int k = blockPos.getZ() + serverWorld.random.nextInt(16) - 8;
            int l = serverWorld.getHeight(HeightMap.Type.WORLD_SURFACE, j, k);
            BlockPos blockPos2 = new BlockPos(j, l, k);
            if (serverWorld.m_26091050(blockPos2) && MonsterEntity.m_49546421(EntityType.ZOMBIE, serverWorld, C_31453009.EVENT, blockPos2, serverWorld.random)) {
                return new Vec3d(blockPos2.getX() + 0.5, blockPos2.getY(), blockPos2.getZ() + 0.5);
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

