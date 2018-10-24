package net.minecraft.world.dimension.end;

import com.google.common.collect.ContiguousSet;
import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Lists;
import com.google.common.collect.Range;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.predicate.BlockPredicate;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.dragon.EnderDragonPhase;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BossEvent;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EndExitPortalFeature;
import net.minecraft.world.gen.feature.EndGatewayConfiguration;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DragonFight {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Predicate<Entity> VALID_PLAYER = EntityFilter.ALIVE.and(EntityFilter.withinRange(0.0, 128.0, 0.0, 192.0));
    private final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent(
            new TranslatableText("entity.minecraft.ender_dragon"), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS
        )
        .setHasMusic(true)
        .setHasFog(true);
    private final ServerWorld world;
    private final List<Integer> gateways = Lists.newArrayList();
    private final BlockPattern exitPortalPattern;
    private int ticksSinceBossEventUpdate;
    private int aliveCrystalCount;
    private int ticksSinceCrystalsUpdate;
    private int ticksSincePlayersUpdate;
    private boolean dragonKilled;
    private boolean dragonPreviouslyKilled;
    private UUID dragonId;
    private boolean shouldScanForLegacyFight = true;
    private BlockPos exitPortalPos;
    private DragonRespawnStage respawnStage;
    private int respawnTime;
    private List<EnderCrystalEntity> respawnCrystals;

    public DragonFight(ServerWorld serverWorld, NbtCompound nbtCompound) {
        this.world = serverWorld;
        if (nbtCompound.contains("DragonKilled", 99)) {
            if (nbtCompound.hasUuid("DragonUUID")) {
                this.dragonId = nbtCompound.getUuid("DragonUUID");
            }

            this.dragonKilled = nbtCompound.getBoolean("DragonKilled");
            this.dragonPreviouslyKilled = nbtCompound.getBoolean("PreviouslyKilled");
            if (nbtCompound.getBoolean("IsRespawning")) {
                this.respawnStage = DragonRespawnStage.START;
            }

            if (nbtCompound.contains("ExitPortalLocation", 10)) {
                this.exitPortalPos = NbtUtils.readBlockPos(nbtCompound.getCompound("ExitPortalLocation"));
            }
        } else {
            this.dragonKilled = true;
            this.dragonPreviouslyKilled = true;
        }

        if (nbtCompound.contains("Gateways", 9)) {
            NbtList nbtList = nbtCompound.getList("Gateways", 3);

            for (int i = 0; i < nbtList.size(); i++) {
                this.gateways.add(nbtList.getInt(i));
            }
        } else {
            this.gateways.addAll(ContiguousSet.create(Range.closedOpen(0, 20), DiscreteDomain.integers()));
            Collections.shuffle(this.gateways, new Random(serverWorld.getSeed()));
        }

        this.exitPortalPattern = BlockPatternBuilder.start()
            .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
            .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
            .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
            .aisle("  ###  ", " #   # ", "#     #", "#  #  #", "#     #", " #   # ", "  ###  ")
            .aisle("       ", "  ###  ", " ##### ", " ##### ", " ##### ", "  ###  ", "       ")
            .with('#', BlockPointer.hasState(BlockPredicate.of(Blocks.BEDROCK)))
            .build();
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        if (this.dragonId != null) {
            nbtCompound.putUuid("DragonUUID", this.dragonId);
        }

        nbtCompound.putBoolean("DragonKilled", this.dragonKilled);
        nbtCompound.putBoolean("PreviouslyKilled", this.dragonPreviouslyKilled);
        if (this.exitPortalPos != null) {
            nbtCompound.put("ExitPortalLocation", NbtUtils.writeBlockPos(this.exitPortalPos));
        }

        NbtList nbtList = new NbtList();

        for (int i : this.gateways) {
            nbtList.add(new NbtInt(i));
        }

        nbtCompound.put("Gateways", nbtList);
        return nbtCompound;
    }

    public void tick() {
        this.bossEvent.setVisible(!this.dragonKilled);
        if (++this.ticksSincePlayersUpdate >= 20) {
            this.updatePlayers();
            this.ticksSincePlayersUpdate = 0;
        }

        DragonFight.Arena arena = new DragonFight.Arena();
        if (!this.bossEvent.getPlayers().isEmpty()) {
            if (this.shouldScanForLegacyFight && arena.isLoaded()) {
                this.scanForLegacyFight();
                this.shouldScanForLegacyFight = false;
            }

            if (this.respawnStage != null) {
                if (this.respawnCrystals == null && arena.isLoaded()) {
                    this.respawnStage = null;
                    this.respawnDragon();
                }

                this.respawnStage.tick(this.world, this, this.respawnCrystals, this.respawnTime++, this.exitPortalPos);
            }

            if (!this.dragonKilled) {
                if ((this.dragonId == null || ++this.ticksSinceBossEventUpdate >= 1200) && arena.isLoaded()) {
                    this.findOrRespawnDragon();
                    this.ticksSinceBossEventUpdate = 0;
                }

                if (++this.ticksSinceCrystalsUpdate >= 100 && arena.isLoaded()) {
                    this.updateAliveCrystalCount();
                    this.ticksSinceCrystalsUpdate = 0;
                }
            }
        }
    }

    private void scanForLegacyFight() {
        LOGGER.info("Scanning for legacy world dragon fight...");
        boolean bl = this.hasActiveExitPortal();
        if (bl) {
            LOGGER.info("Found that the dragon has been killed in this world already.");
            this.dragonPreviouslyKilled = true;
        } else {
            LOGGER.info("Found that the dragon has not yet been killed in this world.");
            this.dragonPreviouslyKilled = false;
            this.placeExitPortal(false);
        }

        List<EnderDragonEntity> list = this.world.getEntities(EnderDragonEntity.class, EntityFilter.ALIVE);
        if (list.isEmpty()) {
            this.dragonKilled = true;
        } else {
            EnderDragonEntity enderDragonEntity = list.get(0);
            this.dragonId = enderDragonEntity.getUuid();
            LOGGER.info("Found that there's a dragon still alive ({})", enderDragonEntity);
            this.dragonKilled = false;
            if (!bl) {
                LOGGER.info("But we didn't have a portal, let's remove it.");
                enderDragonEntity.remove();
                this.dragonId = null;
            }
        }

        if (!this.dragonPreviouslyKilled && this.dragonKilled) {
            this.dragonKilled = false;
        }
    }

    private void findOrRespawnDragon() {
        List<EnderDragonEntity> list = this.world.getEntities(EnderDragonEntity.class, EntityFilter.ALIVE);
        if (list.isEmpty()) {
            LOGGER.debug("Haven't seen the dragon, respawning it");
            this.createDragon();
        } else {
            LOGGER.debug("Haven't seen our dragon, but found another one to use.");
            this.dragonId = list.get(0).getUuid();
        }
    }

    protected void setRespawnStage(DragonRespawnStage dragonRespawnStage) {
        if (this.respawnStage == null) {
            throw new IllegalStateException("Dragon respawn isn't in progress, can't skip ahead in the animation.");
        }

        this.respawnTime = 0;
        if (dragonRespawnStage == DragonRespawnStage.END) {
            this.respawnStage = null;
            this.dragonKilled = false;
            EnderDragonEntity enderDragonEntity = this.createDragon();

            for (ServerPlayerEntity serverPlayerEntity : this.bossEvent.getPlayers()) {
                CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity, enderDragonEntity);
            }
        } else {
            this.respawnStage = dragonRespawnStage;
        }
    }

    private boolean hasActiveExitPortal() {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                WorldChunk worldChunk = this.world.getChunkAt(i, j);

                for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                    if (blockEntity instanceof EndPortalBlockEntity) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Nullable
    private BlockPattern.Match findExitPortal() {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                WorldChunk worldChunk = this.world.getChunkAt(i, j);

                for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                    if (blockEntity instanceof EndPortalBlockEntity) {
                        BlockPattern.Match match = this.exitPortalPattern.find(this.world, blockEntity.getPos());
                        if (match != null) {
                            BlockPos blockPos = match.getBlock(3, 3, 3).getPos();
                            if (this.exitPortalPos == null && blockPos.getX() == 0 && blockPos.getZ() == 0) {
                                this.exitPortalPos = blockPos;
                            }

                            return match;
                        }
                    }
                }
            }
        }

        int k = this.world.getHeight(HeightMap.Type.MOTION_BLOCKING, EndExitPortalFeature.PORTAL_POS).getY();

        for (int l = k; l >= 0; l--) {
            BlockPattern.Match match2 = this.exitPortalPattern
                .find(this.world, new BlockPos(EndExitPortalFeature.PORTAL_POS.getX(), l, EndExitPortalFeature.PORTAL_POS.getZ()));
            if (match2 != null) {
                if (this.exitPortalPos == null) {
                    this.exitPortalPos = match2.getBlock(3, 3, 3).getPos();
                }

                return match2;
            }
        }

        return null;
    }

    private boolean isArenaLoaded(int i, int j, int k, int l) {
        if (this.areChunksLoaded(i, j, k, l)) {
            return true;
        }

        this.loadArenaChunks(i, j, k, l);
        return false;
    }

    private boolean areChunksLoaded(int i, int j, int k, int l) {
        boolean bl = true;

        for (int m = i; m <= j; m++) {
            for (int n = k; n <= l; n++) {
                ChunkHolder.C_75441385 c_75441385 = this.world.getChunkAt(m, n).m_90749287();
                bl &= c_75441385 != null && c_75441385.m_68311977(ChunkHolder.C_75441385.TICKING);
            }
        }

        return bl;
    }

    private void loadArenaChunks(int i, int j, int k, int l) {
        for (int m = i - 1; m <= j + 1; m++) {
            this.world.getChunkAt(m, k - 1);
            this.world.getChunkAt(m, l + 1);
        }

        for (int n = k - 1; n <= l + 1; n++) {
            this.world.getChunkAt(i - 1, n);
            this.world.getChunkAt(j + 1, n);
        }
    }

    private void updatePlayers() {
        Set<ServerPlayerEntity> set = Sets.newHashSet();

        for (ServerPlayerEntity serverPlayerEntity : this.world.getPlayers(ServerPlayerEntity.class, VALID_PLAYER)) {
            this.bossEvent.addPlayer(serverPlayerEntity);
            set.add(serverPlayerEntity);
        }

        Set<ServerPlayerEntity> set2 = Sets.newHashSet(this.bossEvent.getPlayers());
        set2.removeAll(set);

        for (ServerPlayerEntity serverPlayerEntity2 : set2) {
            this.bossEvent.removePlayer(serverPlayerEntity2);
        }
    }

    private void updateAliveCrystalCount() {
        this.ticksSinceCrystalsUpdate = 0;
        this.aliveCrystalCount = 0;

        for (EndPillarFeature.Instance instance : EndIslandDecorator.getPillars(this.world)) {
            this.aliveCrystalCount = this.aliveCrystalCount + this.world.getEntities(EnderCrystalEntity.class, instance.getCrystalBox()).size();
        }

        LOGGER.debug("Found {} end crystals still alive", this.aliveCrystalCount);
    }

    public void onDragonKilled(EnderDragonEntity enderDragonEntity) {
        if (enderDragonEntity.getUuid().equals(this.dragonId)) {
            this.bossEvent.setProgress(0.0F);
            this.bossEvent.setVisible(false);
            this.placeExitPortal(true);
            this.placeNextGateway();
            if (!this.dragonPreviouslyKilled) {
                this.world
                    .setBlockState(this.world.getHeight(HeightMap.Type.MOTION_BLOCKING, EndExitPortalFeature.PORTAL_POS), Blocks.DRAGON_EGG.defaultState());
            }

            this.dragonPreviouslyKilled = true;
            this.dragonKilled = true;
        }
    }

    private void placeNextGateway() {
        if (!this.gateways.isEmpty()) {
            int i = this.gateways.remove(this.gateways.size() - 1);
            int j = (int)(96.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 20) * i)));
            int k = (int)(96.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 20) * i)));
            this.placeGateway(new BlockPos(j, 75, k));
        }
    }

    private void placeGateway(BlockPos blockPos) {
        this.world.doEvent(3000, blockPos, 0);
        Feature.END_GATEWAY
            .place(
                this.world,
                (ChunkGenerator<? extends ChunkGeneratorSettings>)this.world.getChunkSource().getGenerator(),
                new Random(),
                blockPos,
                new EndGatewayConfiguration(false)
            );
    }

    private void placeExitPortal(boolean bl) {
        EndExitPortalFeature endExitPortalFeature = new EndExitPortalFeature(bl);
        if (this.exitPortalPos == null) {
            this.exitPortalPos = this.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndExitPortalFeature.PORTAL_POS).down();

            while (this.world.getBlockState(this.exitPortalPos).getBlock() == Blocks.BEDROCK && this.exitPortalPos.getY() > this.world.getSeaLevel()) {
                this.exitPortalPos = this.exitPortalPos.down();
            }
        }

        endExitPortalFeature.place(
            this.world,
            (ChunkGenerator<? extends ChunkGeneratorSettings>)this.world.getChunkSource().getGenerator(),
            new Random(),
            this.exitPortalPos,
            Configuration.NONE
        );
    }

    private EnderDragonEntity createDragon() {
        this.world.getChunk(new BlockPos(0, 128, 0));
        EnderDragonEntity enderDragonEntity = new EnderDragonEntity(this.world);
        enderDragonEntity.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        enderDragonEntity.setPositionAndAngles(0.0, 128.0, 0.0, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.addEntity(enderDragonEntity);
        this.dragonId = enderDragonEntity.getUuid();
        return enderDragonEntity;
    }

    public void updateBossEvent(EnderDragonEntity enderDragonEntity) {
        if (enderDragonEntity.getUuid().equals(this.dragonId)) {
            this.bossEvent.setProgress(enderDragonEntity.getHealth() / enderDragonEntity.getMaxHealth());
            this.ticksSinceBossEventUpdate = 0;
            if (enderDragonEntity.hasCustomName()) {
                this.bossEvent.setName(enderDragonEntity.getDisplayName());
            }
        }
    }

    public int getAliveCrystalCount() {
        return this.aliveCrystalCount;
    }

    public void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, DamageSource damageSource) {
        if (this.respawnStage != null && this.respawnCrystals.contains(enderCrystalEntity)) {
            LOGGER.debug("Aborting respawn sequence");
            this.respawnStage = null;
            this.respawnTime = 0;
            this.resetCrystals();
            this.placeExitPortal(true);
        } else {
            this.updateAliveCrystalCount();
            Entity entity = this.world.getEntity(this.dragonId);
            if (entity instanceof EnderDragonEntity) {
                ((EnderDragonEntity)entity).onCrystalDestroyed(enderCrystalEntity, new BlockPos(enderCrystalEntity), damageSource);
            }
        }
    }

    public boolean wasPreviouslyKilled() {
        return this.dragonPreviouslyKilled;
    }

    public void respawnDragon() {
        if (this.dragonKilled && this.respawnStage == null) {
            BlockPos blockPos = this.exitPortalPos;
            if (blockPos == null) {
                LOGGER.debug("Tried to respawn, but need to find the portal first.");
                BlockPattern.Match match = this.findExitPortal();
                if (match == null) {
                    LOGGER.debug("Couldn't find a portal, so we made one.");
                    this.placeExitPortal(true);
                } else {
                    LOGGER.debug("Found the exit portal & temporarily using it.");
                }

                blockPos = this.exitPortalPos;
            }

            List<EnderCrystalEntity> list = Lists.newArrayList();
            BlockPos blockPos2 = blockPos.up(1);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                List<EnderCrystalEntity> list2 = this.world.getEntities(EnderCrystalEntity.class, new Box(blockPos2.offset(direction, 2)));
                if (list2.isEmpty()) {
                    return;
                }

                list.addAll(list2);
            }

            LOGGER.debug("Found all crystals, respawning dragon.");
            this.respawn(list);
        }
    }

    private void respawn(List<EnderCrystalEntity> list) {
        if (this.dragonKilled && this.respawnStage == null) {
            for (BlockPattern.Match match = this.findExitPortal(); match != null; match = this.findExitPortal()) {
                for (int i = 0; i < this.exitPortalPattern.getHeight(); i++) {
                    for (int j = 0; j < this.exitPortalPattern.getWidth(); j++) {
                        for (int k = 0; k < this.exitPortalPattern.getDepth(); k++) {
                            BlockPointer blockPointer = match.getBlock(i, j, k);
                            if (blockPointer.getState().getBlock() == Blocks.BEDROCK || blockPointer.getState().getBlock() == Blocks.END_PORTAL) {
                                this.world.setBlockState(blockPointer.getPos(), Blocks.END_STONE.defaultState());
                            }
                        }
                    }
                }
            }

            this.respawnStage = DragonRespawnStage.START;
            this.respawnTime = 0;
            this.placeExitPortal(false);
            this.respawnCrystals = list;
        }
    }

    public void resetCrystals() {
        for (EndPillarFeature.Instance instance : EndIslandDecorator.getPillars(this.world)) {
            for (EnderCrystalEntity enderCrystalEntity : this.world.getEntities(EnderCrystalEntity.class, instance.getCrystalBox())) {
                enderCrystalEntity.setInvulnerable(false);
                enderCrystalEntity.setBeamTarget(null);
            }
        }
    }

    class Arena {
        private DragonFight.ArenaStatus status = DragonFight.ArenaStatus.UNKNOWN;

        private Arena() {
        }

        private boolean isLoaded() {
            if (this.status == DragonFight.ArenaStatus.UNKNOWN) {
                this.status = DragonFight.this.isArenaLoaded(-8, 8, -8, 8) ? DragonFight.ArenaStatus.LOADED : DragonFight.ArenaStatus.NOT_LOADED;
            }

            return this.status == DragonFight.ArenaStatus.LOADED;
        }
    }

    enum ArenaStatus {
        UNKNOWN,
        NOT_LOADED,
        LOADED;
    }
}

