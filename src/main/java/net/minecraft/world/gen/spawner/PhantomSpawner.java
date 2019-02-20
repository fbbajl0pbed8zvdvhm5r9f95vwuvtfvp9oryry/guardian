package net.minecraft.world.gen.spawner;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;

public class PhantomSpawner {
    private int nextTick;

    public int tick(World world, boolean bl, boolean bl2) {
        if (!bl) {
            return 0;
        }

        Random random = world.random;
        this.nextTick--;
        if (this.nextTick > 0) {
            return 0;
        }

        this.nextTick = this.nextTick + (60 + random.nextInt(60)) * 20;
        if (world.getAmbientDarkness() < 5 && world.dimension.hasSkyLight()) {
            return 0;
        }

        int i = 0;

        for (PlayerEntity playerEntity : world.m_82008136()) {
            if (!playerEntity.isSpectator()) {
                BlockPos blockPos = new BlockPos(playerEntity);
                if (!world.dimension.hasSkyLight() || blockPos.getY() >= world.getSeaLevel() && world.hasSkyAccess(blockPos)) {
                    LocalDifficulty localDifficulty = world.getLocalDifficulty(blockPos);
                    if (localDifficulty.isGreaterThan(random.nextFloat() * 3.0F)) {
                        ServerPlayerStats serverPlayerStats = ((ServerPlayerEntity)playerEntity).getStats();
                        int j = MathHelper.clamp(serverPlayerStats.get(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE);
                        int k = 24000;
                        if (random.nextInt(j) >= 72000) {
                            BlockPos blockPos2 = blockPos.up(20 + random.nextInt(15)).east(-10 + random.nextInt(21)).south(-10 + random.nextInt(21));
                            BlockState blockState = world.getBlockState(blockPos2);
                            FluidState fluidState = world.getFluidState(blockPos2);
                            if (NaturalSpawner.canSpawnInside(world, blockPos2, blockState, fluidState)) {
                                EntityData entityData = null;
                                int l = 1 + random.nextInt(localDifficulty.getBase().getId() + 1);

                                for (int m = 0; m < l; m++) {
                                    PhantomEntity phantomEntity = EntityType.PHANTOM.create(world);
                                    phantomEntity.refreshPositionAndAngles(blockPos2, 0.0F, 0.0F);
                                    entityData = phantomEntity.initialize(world, localDifficulty, C_31453009.NATURAL, entityData, null);
                                    world.addEntity(phantomEntity);
                                }

                                i += l;
                            }
                        }
                    }
                }
            }
        }

        return i;
    }
}

