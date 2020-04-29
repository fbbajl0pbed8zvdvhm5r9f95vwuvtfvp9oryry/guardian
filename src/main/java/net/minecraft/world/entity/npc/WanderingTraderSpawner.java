package net.minecraft.world.entity.npc;

import java.util.Iterator;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;

public class WanderingTraderSpawner {
    private final Random random = new Random();
    private final ServerLevel level;
    private final ServerLevelData serverLevelData;
    private int tickDelay;
    private int spawnDelay;
    private int spawnChance;

    public WanderingTraderSpawner(ServerLevel serverLevel, ServerLevelData serverLevelData) {
        this.level = serverLevel;
        this.serverLevelData = serverLevelData;
        this.tickDelay = 1200;
        this.spawnDelay = serverLevelData.getWanderingTraderSpawnDelay();
        this.spawnChance = serverLevelData.getWanderingTraderSpawnChance();
        if (this.spawnDelay == 0 && this.spawnChance == 0) {
            this.spawnDelay = 24000;
            serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay);
            this.spawnChance = 25;
            serverLevelData.setWanderingTraderSpawnChance(this.spawnChance);
        }

    }

    public void tick() {
        if (this.level.getGameRules().getBoolean(GameRules.RULE_DO_TRADER_SPAWNING)) {
            if (--this.tickDelay <= 0) {
                this.tickDelay = 1200;
                this.spawnDelay -= 1200;
                this.serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay);
                if (this.spawnDelay <= 0) {
                    this.spawnDelay = 24000;
                    if (this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                        int i = this.spawnChance;
                        this.spawnChance = Mth.clamp(this.spawnChance + 25, 25, 75);
                        this.serverLevelData.setWanderingTraderSpawnChance(this.spawnChance);
                        if (this.random.nextInt(100) <= i) {
                            if (this.spawn()) {
                                this.spawnChance = 25;
                            }

                        }
                    }
                }
            }
        }
    }

    private boolean spawn() {
        Player player = this.level.getRandomPlayer();
        if (player == null) {
            return true;
        } else if (this.random.nextInt(10) != 0) {
            return false;
        } else {
            BlockPos blockPos = player.blockPosition();
            int i = true;
            PoiManager poiManager = this.level.getPoiManager();
            Optional<BlockPos> optional = poiManager.find(PoiType.MEETING.getPredicate(), (blockPosx) -> {
                return true;
            }, blockPos, 48, PoiManager.Occupancy.ANY);
            BlockPos blockPos2 = (BlockPos)optional.orElse(blockPos);
            BlockPos blockPos3 = this.findSpawnPositionNear(blockPos2, 48);
            if (blockPos3 != null && this.hasEnoughSpace(blockPos3)) {
                if (this.level.getBiome(blockPos3) == Biomes.THE_VOID) {
                    return false;
                }

                WanderingTrader wanderingTrader = (WanderingTrader)EntityType.WANDERING_TRADER.spawn(this.level, (CompoundTag)null, (Component)null, (Player)null, blockPos3, MobSpawnType.EVENT, false, false);
                if (wanderingTrader != null) {
                    for(int j = 0; j < 2; ++j) {
                        this.tryToSpawnLlamaFor(wanderingTrader, 4);
                    }

                    this.serverLevelData.setWanderingTraderId(wanderingTrader.getUUID());
                    wanderingTrader.setDespawnDelay(48000);
                    wanderingTrader.setWanderTarget(blockPos2);
                    wanderingTrader.restrictTo(blockPos2, 16);
                    return true;
                }
            }

            return false;
        }
    }

    private void tryToSpawnLlamaFor(WanderingTrader wanderingTrader, int i) {
        BlockPos blockPos = this.findSpawnPositionNear(wanderingTrader.blockPosition(), i);
        if (blockPos != null) {
            TraderLlama traderLlama = (TraderLlama)EntityType.TRADER_LLAMA.spawn(this.level, (CompoundTag)null, (Component)null, (Player)null, blockPos, MobSpawnType.EVENT, false, false);
            if (traderLlama != null) {
                traderLlama.setLeashedTo(wanderingTrader, true);
            }
        }
    }

    @Nullable
    private BlockPos findSpawnPositionNear(BlockPos blockPos, int i) {
        BlockPos blockPos2 = null;

        for(int j = 0; j < 10; ++j) {
            int k = blockPos.getX() + this.random.nextInt(i * 2) - i;
            int l = blockPos.getZ() + this.random.nextInt(i * 2) - i;
            int m = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, k, l);
            BlockPos blockPos3 = new BlockPos(k, m, l);
            if (NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, this.level, blockPos3, EntityType.WANDERING_TRADER)) {
                blockPos2 = blockPos3;
                break;
            }
        }

        return blockPos2;
    }

    private boolean hasEnoughSpace(BlockPos blockPos) {
        Iterator var2 = BlockPos.betweenClosed(blockPos, blockPos.offset(1, 2, 1)).iterator();

        BlockPos blockPos2;
        do {
            if (!var2.hasNext()) {
                return true;
            }

            blockPos2 = (BlockPos)var2.next();
        } while(this.level.getBlockState(blockPos2).getCollisionShape(this.level, blockPos2).isEmpty());

        return false;
    }
}

