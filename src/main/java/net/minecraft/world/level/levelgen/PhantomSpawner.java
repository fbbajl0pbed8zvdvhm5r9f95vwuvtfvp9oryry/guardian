package net.minecraft.world.level.levelgen;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class PhantomSpawner implements CustomSpawner {
    private int nextTick;

    public int tick(ServerLevel serverLevel, boolean bl, boolean bl2) {
        if (!bl) {
            return 0;
        } else if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_DOINSOMNIA)) {
            return 0;
        } else {
            RandomSource randomSource = serverLevel.random;
            --this.nextTick;
            if (this.nextTick > 0) {
                return 0;
            } else {
                this.nextTick += (60 + randomSource.nextInt(60)) * 20;
                if (serverLevel.getSkyDarken() < 5 && serverLevel.dimensionType().hasSkyLight()) {
                    return 0;
                } else {
                    int i = 0;
                    Iterator var6 = serverLevel.players().iterator();

                    while(true) {
                        DifficultyInstance difficultyInstance;
                        BlockPos blockPos2;
                        BlockState blockState;
                        FluidState fluidState;
                        do {
                            BlockPos blockPos;
                            int j;
                            do {
                                Player player;
                                do {
                                    do {
                                        do {
                                            if (!var6.hasNext()) {
                                                return i;
                                            }

                                            player = (Player)var6.next();
                                        } while(player.isSpectator());

                                        blockPos = player.blockPosition();
                                    } while(serverLevel.dimensionType().hasSkyLight() && (blockPos.getY() < serverLevel.getSeaLevel() || !serverLevel.canSeeSky(blockPos)));

                                    difficultyInstance = serverLevel.getCurrentDifficultyAt(blockPos);
                                } while(!difficultyInstance.isHarderThan(randomSource.nextFloat() * 3.0F));

                                ServerStatsCounter serverStatsCounter = ((ServerPlayer)player).getStats();
                                j = Mth.clamp((int)serverStatsCounter.getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), (int)1, (int)Integer.MAX_VALUE);
                                int k = true;
                            } while(randomSource.nextInt(j) < 72000);

                            blockPos2 = blockPos.above(20 + randomSource.nextInt(15)).east(-10 + randomSource.nextInt(21)).south(-10 + randomSource.nextInt(21));
                            blockState = serverLevel.getBlockState(blockPos2);
                            fluidState = serverLevel.getFluidState(blockPos2);
                        } while(!NaturalSpawner.isValidEmptySpawnBlock(serverLevel, blockPos2, blockState, fluidState, EntityType.PHANTOM));

                        SpawnGroupData spawnGroupData = null;
                        int l = 1 + randomSource.nextInt(difficultyInstance.getDifficulty().getId() + 1);

                        for(int m = 0; m < l; ++m) {
                            Phantom phantom = (Phantom)EntityType.PHANTOM.create(serverLevel);
                            if (phantom != null) {
                                phantom.moveTo(blockPos2, 0.0F, 0.0F);
                                spawnGroupData = phantom.finalizeSpawn(serverLevel, difficultyInstance, MobSpawnType.NATURAL, spawnGroupData, (CompoundTag)null);
                                serverLevel.addFreshEntityWithPassengers(phantom);
                                ++i;
                            }
                        }
                    }
                }
            }
        }
    }
}

