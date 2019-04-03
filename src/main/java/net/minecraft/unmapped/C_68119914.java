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

public class C_68119914 {
    private int f_53995210;

    public int m_11633928(World world, boolean bl, boolean bl2) {
        if (bl2 && world.getGameRules().getBoolean("doMobSpawning")) {
            this.f_53995210--;
            if (this.f_53995210 > 0) {
                return 0;
            }

            this.f_53995210 = 1200;
            if (world instanceof ServerWorld) {
                ServerWorld serverWorld = (ServerWorld)world;
                PlayerEntity playerEntity = serverWorld.m_08543066();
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

                if (NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, world, blockPos, EntityType.CAT)) {
                    if (serverWorld.m_50707307(blockPos, 2)) {
                        return this.m_53374353(serverWorld, blockPos);
                    }

                    if (Feature.WITCH_HUT.isValid(world, blockPos)) {
                        return this.m_68034052(world, blockPos);
                    }
                }
            }

            return 0;
        } else {
            return 0;
        }
    }

    private int m_53374353(ServerWorld serverWorld, BlockPos blockPos) {
        int i = 48;
        if (serverWorld.m_57890485().m_37355422(C_99937716.HOME.m_07288650(), blockPos, 48, C_94545702.C_69834923.IS_OCCUPIED) > 4L) {
            List<OcelotEntity> list = serverWorld.m_64906942(OcelotEntity.class, new Box(blockPos).grown(48.0, 8.0, 48.0));
            if (list.size() < 5) {
                return this.m_31371769(blockPos, serverWorld);
            }
        }

        return 0;
    }

    private int m_68034052(World world, BlockPos blockPos) {
        int i = 16;
        List<OcelotEntity> list = world.m_64906942(OcelotEntity.class, new Box(blockPos).grown(16.0, 8.0, 16.0));
        return list.size() < 1 ? this.m_31371769(blockPos, world) : 0;
    }

    private int m_31371769(BlockPos blockPos, World world) {
        OcelotEntity ocelotEntity = EntityType.CAT.create(world);
        if (ocelotEntity == null) {
            return 0;
        }

        ocelotEntity.initialize(world, world.getLocalDifficulty(blockPos), C_31453009.NATURAL, null, null);
        ocelotEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
        world.addEntity(ocelotEntity);
        return 1;
    }
}

