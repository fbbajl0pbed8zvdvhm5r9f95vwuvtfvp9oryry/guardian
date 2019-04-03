package net.minecraft.world.dimension.end;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_2799107;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;

public enum DragonRespawnStage {
    START {
        @Override
        public void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos) {
            BlockPos blockPos2 = new BlockPos(0, 128, 0);

            for (EnderCrystalEntity enderCrystalEntity : list) {
                enderCrystalEntity.setBeamTarget(blockPos2);
            }

            dragonFight.setRespawnStage(PREPARING_TO_SUMMON_PILLARS);
        }
    },
    PREPARING_TO_SUMMON_PILLARS {
        @Override
        public void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos) {
            if (i < 100) {
                if (i == 0 || i == 50 || i == 51 || i == 52 || i >= 95) {
                    serverWorld.m_5097261(3001, new BlockPos(0, 128, 0), 0);
                }
            } else {
                dragonFight.setRespawnStage(SUMMONING_PILLARS);
            }
        }
    },
    SUMMONING_PILLARS {
        @Override
        public void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos) {
            int j = 40;
            boolean bl = i % 40 == 0;
            boolean bl2 = i % 40 == 39;
            if (bl || bl2) {
                List<EndIslandDecorator.C_2547748> list2 = EndIslandDecorator.getPillars(serverWorld);
                int k = i / 40;
                if (k < list2.size()) {
                    EndIslandDecorator.C_2547748 c_2547748 = list2.get(k);
                    if (bl) {
                        for (EnderCrystalEntity enderCrystalEntity : list) {
                            enderCrystalEntity.setBeamTarget(new BlockPos(c_2547748.m_9921332(), c_2547748.m_1248177() + 1, c_2547748.m_7270325()));
                        }
                    } else {
                        int l = 10;

                        for (BlockPos blockPos2 : BlockPos.iterateRegion(
                            new BlockPos(c_2547748.m_9921332() - 10, c_2547748.m_1248177() - 10, c_2547748.m_7270325() - 10),
                            new BlockPos(c_2547748.m_9921332() + 10, c_2547748.m_1248177() + 10, c_2547748.m_7270325() + 10)
                        )) {
                            serverWorld.removeBlock(blockPos2, false);
                        }

                        serverWorld.explode(
                            null, c_2547748.m_9921332() + 0.5F, c_2547748.m_1248177(), c_2547748.m_7270325() + 0.5F, 5.0F, Explosion.C_0195050.f_5680471
                        );
                        C_2799107 c_2799107 = new C_2799107(true, ImmutableList.of(c_2547748), new BlockPos(0, 128, 0));
                        Feature.END_ISLAND
                            .place(
                                serverWorld,
                                (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)serverWorld.getChunkSource().getGenerator(),
                                new Random(),
                                new BlockPos(c_2547748.m_9921332(), 45, c_2547748.m_7270325()),
                                c_2799107
                            );
                    }
                } else if (bl) {
                    dragonFight.setRespawnStage(SUMMONING_DRAGON);
                }
            }
        }
    },
    SUMMONING_DRAGON {
        @Override
        public void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos) {
            if (i >= 100) {
                dragonFight.setRespawnStage(END);
                dragonFight.resetCrystals();

                for (EnderCrystalEntity enderCrystalEntity : list) {
                    enderCrystalEntity.setBeamTarget(null);
                    serverWorld.explode(
                        enderCrystalEntity, enderCrystalEntity.x, enderCrystalEntity.y, enderCrystalEntity.z, 6.0F, Explosion.C_0195050.f_7485344
                    );
                    enderCrystalEntity.remove();
                }
            } else if (i >= 80) {
                serverWorld.m_5097261(3001, new BlockPos(0, 128, 0), 0);
            } else if (i == 0) {
                for (EnderCrystalEntity enderCrystalEntity2 : list) {
                    enderCrystalEntity2.setBeamTarget(new BlockPos(0, 128, 0));
                }
            } else if (i < 5) {
                serverWorld.m_5097261(3001, new BlockPos(0, 128, 0), 0);
            }
        }
    },
    END {
        @Override
        public void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos) {
        }
    };

    DragonRespawnStage() {
    }

    public abstract void tick(ServerWorld serverWorld, DragonFight dragonFight, List<EnderCrystalEntity> list, int i, BlockPos blockPos);
}

