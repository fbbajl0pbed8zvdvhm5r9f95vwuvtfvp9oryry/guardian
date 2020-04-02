package net.minecraft.world.level.dimension.end;

import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;

public enum DragonRespawnAnimation {
    START {
        public void tick(ServerLevel serverLevel, EndDragonFight endDragonFight, List<EndCrystal> list, int i, BlockPos blockPos) {
            BlockPos blockPos2 = new BlockPos(0, 128, 0);
            Iterator var7 = list.iterator();

            while(var7.hasNext()) {
                EndCrystal endCrystal = (EndCrystal)var7.next();
                endCrystal.setBeamTarget(blockPos2);
            }

            endDragonFight.setRespawnStage(PREPARING_TO_SUMMON_PILLARS);
        }
    },
    PREPARING_TO_SUMMON_PILLARS {
        public void tick(ServerLevel serverLevel, EndDragonFight endDragonFight, List<EndCrystal> list, int i, BlockPos blockPos) {
            if (i < 100) {
                if (i == 0 || i == 50 || i == 51 || i == 52 || i >= 95) {
                    serverLevel.levelEvent(3001, new BlockPos(0, 128, 0), 0);
                }
            } else {
                endDragonFight.setRespawnStage(SUMMONING_PILLARS);
            }

        }
    },
    SUMMONING_PILLARS {
        public void tick(ServerLevel serverLevel, EndDragonFight endDragonFight, List<EndCrystal> list, int i, BlockPos blockPos) {
            int j = true;
            boolean bl = i % 40 == 0;
            boolean bl2 = i % 40 == 39;
            if (bl || bl2) {
                List<SpikeFeature.EndSpike> list2 = SpikeFeature.getSpikesForLevel(serverLevel);
                int k = i / 40;
                if (k < list2.size()) {
                    SpikeFeature.EndSpike endSpike = (SpikeFeature.EndSpike)list2.get(k);
                    if (bl) {
                        Iterator var12 = list.iterator();

                        while(var12.hasNext()) {
                            EndCrystal endCrystal = (EndCrystal)var12.next();
                            endCrystal.setBeamTarget(new BlockPos(endSpike.getCenterX(), endSpike.getHeight() + 1, endSpike.getCenterZ()));
                        }
                    } else {
                        int l = true;
                        Iterator var16 = BlockPos.betweenClosed(new BlockPos(endSpike.getCenterX() - 10, endSpike.getHeight() - 10, endSpike.getCenterZ() - 10), new BlockPos(endSpike.getCenterX() + 10, endSpike.getHeight() + 10, endSpike.getCenterZ() + 10)).iterator();

                        while(var16.hasNext()) {
                            BlockPos blockPos2 = (BlockPos)var16.next();
                            serverLevel.removeBlock(blockPos2, false);
                        }

                        serverLevel.explode((Entity)null, (double)((float)endSpike.getCenterX() + 0.5F), (double)endSpike.getHeight(), (double)((float)endSpike.getCenterZ() + 0.5F), 5.0F, Explosion.BlockInteraction.DESTROY);
                        SpikeConfiguration spikeConfiguration = new SpikeConfiguration(true, ImmutableList.of(endSpike), new BlockPos(0, 128, 0));
                        Feature.END_SPIKE.configured(spikeConfiguration).place(serverLevel, serverLevel.structureFeatureManager(), serverLevel.getChunkSource().getGenerator(), new Random(), new BlockPos(endSpike.getCenterX(), 45, endSpike.getCenterZ()));
                    }
                } else if (bl) {
                    endDragonFight.setRespawnStage(SUMMONING_DRAGON);
                }
            }

        }
    },
    SUMMONING_DRAGON {
        public void tick(ServerLevel serverLevel, EndDragonFight endDragonFight, List<EndCrystal> list, int i, BlockPos blockPos) {
            Iterator var6;
            EndCrystal endCrystal2;
            if (i >= 100) {
                endDragonFight.setRespawnStage(END);
                endDragonFight.resetSpikeCrystals();
                var6 = list.iterator();

                while(var6.hasNext()) {
                    endCrystal2 = (EndCrystal)var6.next();
                    endCrystal2.setBeamTarget((BlockPos)null);
                    serverLevel.explode(endCrystal2, endCrystal2.getX(), endCrystal2.getY(), endCrystal2.getZ(), 6.0F, Explosion.BlockInteraction.NONE);
                    endCrystal2.remove();
                }
            } else if (i >= 80) {
                serverLevel.levelEvent(3001, new BlockPos(0, 128, 0), 0);
            } else if (i == 0) {
                var6 = list.iterator();

                while(var6.hasNext()) {
                    endCrystal2 = (EndCrystal)var6.next();
                    endCrystal2.setBeamTarget(new BlockPos(0, 128, 0));
                }
            } else if (i < 5) {
                serverLevel.levelEvent(3001, new BlockPos(0, 128, 0), 0);
            }

        }
    },
    END {
        public void tick(ServerLevel serverLevel, EndDragonFight endDragonFight, List<EndCrystal> list, int i, BlockPos blockPos) {
        }
    };

    private DragonRespawnAnimation() {
    }

    public abstract void tick(ServerLevel var1, EndDragonFight var2, List<EndCrystal> var3, int var4, BlockPos var5);
}

