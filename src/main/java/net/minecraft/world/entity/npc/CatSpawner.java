package net.minecraft.world.entity.npc;

import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.phys.AABB;

public class CatSpawner implements CustomSpawner {
    private static final int TICK_DELAY = 1200;
    private int nextTick;

    @Override
    public int tick(ServerLevel level, boolean spawnHostiles, boolean spawnPassives) {
        if (spawnPassives && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            this.nextTick--;
            if (this.nextTick > 0) {
                return 0;
            }

            this.nextTick = 1200;
            Player player = level.getRandomPlayer();
            if (player == null) {
                return 0;
            }

            Random random = level.random;
            int i = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
            int j = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
            BlockPos blockPos = player.blockPosition().offset(i, 0, j);
            int k = 10;
            if (!level.hasChunksAt(blockPos.getX() - 10, blockPos.getZ() - 10, blockPos.getX() + 10, blockPos.getZ() + 10)) {
                return 0;
            }

            if (NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, level, blockPos, EntityType.CAT)) {
                if (level.isCloseToVillage(blockPos, 2)) {
                    return this.spawnInVillage(level, blockPos);
                }

                if (level.structureFeatureManager().getStructureWithPieceAt(blockPos, StructureFeature.SWAMP_HUT).isValid()) {
                    return this.spawnInHut(level, blockPos);
                }
            }

            return 0;
        } else {
            return 0;
        }
    }

    private int spawnInVillage(ServerLevel serverLevel, BlockPos blockPos) {
        int i = 48;
        if (serverLevel.getPoiManager().getCountInRange(PoiType.HOME.getPredicate(), blockPos, 48, PoiManager.Occupancy.IS_OCCUPIED) > 4L) {
            List<Cat> list = serverLevel.getEntitiesOfClass(Cat.class, new AABB(blockPos).inflate(48.0, 8.0, 48.0));
            if (list.size() < 5) {
                return this.spawnCat(blockPos, serverLevel);
            }
        }

        return 0;
    }

    private int spawnInHut(ServerLevel serverLevel, BlockPos blockPos) {
        int i = 16;
        List<Cat> list = serverLevel.getEntitiesOfClass(Cat.class, new AABB(blockPos).inflate(16.0, 8.0, 16.0));
        return list.size() < 1 ? this.spawnCat(blockPos, serverLevel) : 0;
    }

    private int spawnCat(BlockPos pos, ServerLevel level) {
        Cat cat = EntityType.CAT.create(level);
        if (cat == null) {
            return 0;
        }

        cat.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        cat.moveTo(pos, 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(cat);
        return 1;
    }
}

