package net.minecraft.world.dimension.end;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;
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
                    serverWorld.doEvent(3001, new BlockPos(0, 128, 0), 0);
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
                EndPillarFeature.Instance[] instances = EndIslandDecorator.getPillars(serverWorld);
                int k = i / 40;
                if (k < instances.length) {
                    EndPillarFeature.Instance instance = instances[k];
                    if (bl) {
                        for (EnderCrystalEntity enderCrystalEntity : list) {
                            enderCrystalEntity.setBeamTarget(new BlockPos(instance.getCenterX(), instance.getHeight() + 1, instance.getCenterZ()));
                        }
                    } else {
                        int l = 10;

                        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
                            new BlockPos(instance.getCenterX() - 10, instance.getHeight() - 10, instance.getCenterZ() - 10),
                            new BlockPos(instance.getCenterX() + 10, instance.getHeight() + 10, instance.getCenterZ() + 10)
                        )) {
                            serverWorld.removeBlock(mutable);
                        }

                        serverWorld.explode(null, instance.getCenterX() + 0.5F, instance.getHeight(), instance.getCenterZ() + 0.5F, 5.0F, true);
                        EndPillarFeature endPillarFeature = new EndPillarFeature(FlowerConfiguration::m_09962017);
                        endPillarFeature.prime(instance);
                        endPillarFeature.setCrystalInvulnerable(true);
                        endPillarFeature.setCrystalBeamTarget(new BlockPos(0, 128, 0));
                        endPillarFeature.place(
                            serverWorld,
                            (ChunkGenerator<? extends ChunkGeneratorSettings>)serverWorld.getChunkSource().getGenerator(),
                            new Random(),
                            new BlockPos(instance.getCenterX(), 45, instance.getCenterZ()),
                            Configuration.NONE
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
                    serverWorld.explode(enderCrystalEntity, enderCrystalEntity.x, enderCrystalEntity.y, enderCrystalEntity.z, 6.0F, false);
                    enderCrystalEntity.remove();
                }
            } else if (i >= 80) {
                serverWorld.doEvent(3001, new BlockPos(0, 128, 0), 0);
            } else if (i == 0) {
                for (EnderCrystalEntity enderCrystalEntity2 : list) {
                    enderCrystalEntity2.setBeamTarget(new BlockPos(0, 128, 0));
                }
            } else if (i < 5) {
                serverWorld.doEvent(3001, new BlockPos(0, 128, 0), 0);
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

