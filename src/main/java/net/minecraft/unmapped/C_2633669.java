package net.minecraft.unmapped;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;

public class C_2633669 {
    private int f_6439103;

    public int m_1689049(World world, boolean bl, boolean bl2) {
        if (bl2 && world.getGameRules().getBoolean("doMobSpawning")) {
            this.f_6439103--;
            if (this.f_6439103 > 0) {
                return 0;
            }

            this.f_6439103 = 1200;
            if (world instanceof ServerWorld) {
                ServerWorld serverWorld = (ServerWorld)world;
                PlayerEntity playerEntity = serverWorld.m_2083645();
                if (playerEntity == null) {
                    return 0;
                }

                Random random = world.random;
                int i = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                int j = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                BlockPos blockPos = new BlockPos(playerEntity).add(i, 0, j);
                if (!world.isAreaLoaded(
                    blockPos.getX() - 10, blockPos.getY() - 10, blockPos.getZ() - 10, blockPos.getX() + 10, blockPos.getY() + 10, blockPos.getZ() + 10
                )) {
                    return 0;
                }

                if (NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, world, blockPos, EntityType.f_1035284)) {
                    if (serverWorld.m_5492750(blockPos, 2)) {
                        return this.m_9572821(serverWorld, blockPos);
                    }

                    if (Feature.WITCH_HUT.isValid(world, blockPos)) {
                        return this.m_1030578(world, blockPos);
                    }
                }
            }

            return 0;
        } else {
            return 0;
        }
    }

    private int m_9572821(ServerWorld serverWorld, BlockPos blockPos) {
        int i = 48;
        if (serverWorld.m_4612032().m_9872875(C_4402181.f_5473632.m_8988515(), blockPos, 48, C_6863048.C_8566788.f_9018643) > 4L) {
            List<OcelotEntity> list = serverWorld.m_8025410(OcelotEntity.class, new Box(blockPos).grown(48.0, 8.0, 48.0));
            if (list.size() < 5) {
                return this.m_5773153(blockPos, serverWorld);
            }
        }

        return 0;
    }

    private int m_1030578(World world, BlockPos blockPos) {
        int i = 16;
        List<OcelotEntity> list = world.m_8025410(OcelotEntity.class, new Box(blockPos).grown(16.0, 8.0, 16.0));
        return list.size() < 1 ? this.m_5773153(blockPos, world) : 0;
    }

    private int m_5773153(BlockPos blockPos, World world) {
        OcelotEntity ocelotEntity = EntityType.f_1035284.create(world);
        if (ocelotEntity == null) {
            return 0;
        }

        ocelotEntity.initialize(world, world.getLocalDifficulty(blockPos), C_6558498.f_4203633, null, null);
        ocelotEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
        world.addEntity(ocelotEntity);
        return 1;
    }
}

