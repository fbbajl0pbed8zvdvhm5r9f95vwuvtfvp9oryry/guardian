package net.minecraft.world.dimension.end;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerBossEvent;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BossEvent;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.feature.EndExitPortalFeature;
import net.minecraft.world.gen.feature.EndGatewayFeature;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DragonFight {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Predicate<ServerPlayerEntity> VALID_PLAYER = Predicates.and(EntityFilter.ALIVE, EntityFilter.withinRange(0.0, 128.0, 0.0, 192.0));
    private final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent(
            new TranslatableText("entity.EnderDragon.name"), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS
        )
        .setHasMusic(true)
        .setHasFog(true);
    private final ServerWorld world;
    private final List<Integer> gateways = Lists.newArrayList();
    private final BlockPattern exitPortalPattern;
    private int ticksSinceBossEventUpdate = 0;
    private int aliveCrystalCount = 0;
    private int ticksSinceCrystalsUpdate = 0;
    private int ticksSincePlayersUpdate = 0;
    private boolean dragonKilled = false;
    private boolean dragonPreviouslyKilled = false;
    private UUID dragonId = null;
    private boolean shouldScanForLegacyFight = false;
    private BlockPos exitPortalPos = null;
    private boolean f_58881343 = false;
    private int respawnTime = 0;
    private List<EnderCrystalEntity> respawnCrystals;

    public DragonFight(ServerWorld serverWorld, NbtCompound nbtCompound) {
        this.world = serverWorld;
        if (nbtCompound.contains("DragonKilled", 1)) {
            if (nbtCompound.hasUuid("DragonUUID")) {
                this.dragonId = nbtCompound.getUuid("DragonUUID");
            }

            this.dragonKilled = nbtCompound.getBoolean("DragonKilled");
            this.dragonPreviouslyKilled = nbtCompound.getBoolean("PreviouslyKilled");
            this.f_58881343 = nbtCompound.getBoolean("IsRespawning");
            if (nbtCompound.contains("ExitPortalLocation", 10)) {
                this.exitPortalPos = NbtUtils.readBlockPos(nbtCompound.getCompound("ExitPortalLocation"));
            }
        } else {
            this.shouldScanForLegacyFight = true;
            this.dragonKilled = true;
            this.dragonPreviouslyKilled = true;
            this.f_58881343 = false;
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
        if (this.shouldScanForLegacyFight) {
            return new NbtCompound();
        }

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
            nbtList.addElement(new NbtInt(i));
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

        if (!this.bossEvent.getPlayers().isEmpty()) {
            if (this.shouldScanForLegacyFight) {
                LOGGER.info("Scanning for legacy world dragon fight...");
                this.loadArena();
                this.shouldScanForLegacyFight = false;
                if (this.hasActiveExitPortal()) {
                    LOGGER.info("Found that the dragon has been killed in this world already.");
                    this.dragonPreviouslyKilled = true;
                } else {
                    LOGGER.info("Found that the dragon has not yet been killed in this world.");
                    this.dragonPreviouslyKilled = false;
                }

                List<EnderDragonEntity> list = this.world.getEntities(EnderDragonEntity.class, EntityFilter.ALIVE);
                if (!list.isEmpty()) {
                    EnderDragonEntity enderDragonEntity = list.get(0);
                    this.dragonId = enderDragonEntity.getUuid();
                    LOGGER.info("Found that there's a dragon still alive (" + enderDragonEntity + ")");
                    this.dragonKilled = false;
                } else {
                    this.dragonKilled = true;
                }

                if (!this.dragonPreviouslyKilled && this.dragonKilled) {
                    this.dragonKilled = false;
                }
            }

            if (this.f_58881343) {
                if (this.respawnCrystals == null) {
                    this.f_58881343 = false;
                    this.respawnDragon();
                }

                this.m_82142633();
                this.respawnTime++;
            }

            if (!this.dragonKilled) {
                if (this.dragonId == null || ++this.ticksSinceBossEventUpdate >= 1200) {
                    this.loadArena();
                    List<EnderDragonEntity> list2 = this.world.getEntities(EnderDragonEntity.class, EntityFilter.ALIVE);
                    if (!list2.isEmpty()) {
                        this.dragonId = list2.get(0).getUuid();
                    } else {
                        this.createDragon();
                        this.placeExitPortal(false);
                    }

                    this.ticksSinceBossEventUpdate = 0;
                }

                if (++this.ticksSinceCrystalsUpdate >= 100) {
                    this.updateAliveCrystalCount();
                    this.ticksSinceCrystalsUpdate = 0;
                }
            }
        }
    }

    private void m_82142633() {
        if (this.respawnTime == 0) {
            for (int i = 0; i < this.respawnCrystals.size(); i++) {
                EnderCrystalEntity enderCrystalEntity = this.respawnCrystals.get(i);
                EnderCrystalEntity enderCrystalEntity2 = this.respawnCrystals.get((i + 1) % this.respawnCrystals.size());
                enderCrystalEntity.setBeamTarget(new BlockPos(enderCrystalEntity2));
            }
        } else if (this.respawnTime != 40) {
            int j = this.respawnTime - 40;
            if (j <= 400) {
                if (j % 40 == 0) {
                    EndPillarFeature.Instance[] instances = EndIslandDecorator.getPillars(this.world);
                    int k = j / 40;
                    if (k >= 0 && k < instances.length) {
                        EndPillarFeature.Instance instance = instances[k];
                        int l = 10;

                        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
                            new BlockPos(instance.getCenterX() - l, instance.getHeight() - l, instance.getCenterZ() - l),
                            new BlockPos(instance.getCenterX() + l, instance.getHeight() + l, instance.getCenterZ() + l)
                        )) {
                            this.world.removeBlock(mutable);
                        }

                        this.world.explode(null, instance.getCenterX() + 0.5F, instance.getHeight(), instance.getCenterZ() + 0.5F, 5.0F, true);
                        EndPillarFeature endPillarFeature = new EndPillarFeature();
                        endPillarFeature.prime(instance);
                        endPillarFeature.setCrystalInvulnerable(false);
                        endPillarFeature.place(this.world, new Random(), new BlockPos(instance.getCenterX(), 45, instance.getCenterZ()));

                        for (EnderCrystalEntity enderCrystalEntity3 : this.respawnCrystals) {
                            enderCrystalEntity3.setBeamTarget(new BlockPos(instance.getCenterX(), instance.getHeight() + 1, instance.getCenterZ()));
                        }
                    }
                }
            } else {
                EndPillarFeature.Instance[] instances2 = EndIslandDecorator.getPillars(this.world);
                EndPillarFeature endPillarFeature2 = new EndPillarFeature();
                Random random = new Random();
                this.f_58881343 = false;
                this.respawnTime = 0;
                this.dragonKilled = false;

                for (EndPillarFeature.Instance instance2 : instances2) {
                    endPillarFeature2.prime(instance2);
                    endPillarFeature2.place(this.world, random, new BlockPos(instance2.getCenterX(), 45, instance2.getCenterZ()));
                }

                for (EnderCrystalEntity enderCrystalEntity4 : this.respawnCrystals) {
                    enderCrystalEntity4.setBeamTarget(null);
                    this.world.explode(null, enderCrystalEntity4.x, enderCrystalEntity4.y, enderCrystalEntity4.z, 6.0F, true);
                    enderCrystalEntity4.remove();
                }

                this.createDragon();
            }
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

    private BlockPattern.Match findExitPortal() {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                WorldChunk worldChunk = this.world.getChunkAt(i, j);

                for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                    if (blockEntity instanceof EndPortalBlockEntity) {
                        BlockPattern.Match match = this.exitPortalPattern.find(this.world, blockEntity.getPos());
                        if (match != null) {
                            BlockPos blockPos = match.getBlock(3, 3, 4).getPos();
                            if (this.exitPortalPos == null && blockPos.getX() == 0 && blockPos.getZ() == 0) {
                                this.exitPortalPos = blockPos;
                            }

                            return match;
                        }
                    }
                }
            }
        }

        int k = this.world.getHeight(EndExitPortalFeature.PORTAL_POS).getY();

        for (int l = k; l >= 0; l--) {
            BlockPattern.Match match2 = this.exitPortalPattern
                .find(this.world, new BlockPos(EndExitPortalFeature.PORTAL_POS.getX(), l, EndExitPortalFeature.PORTAL_POS.getZ()));
            if (match2 != null) {
                if (this.exitPortalPos == null) {
                    this.exitPortalPos = match2.getBlock(3, 3, 4).getPos();
                }

                return match2;
            }
        }

        return null;
    }

    private void loadArena() {
        for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
                this.world.getChunkAt(i, j);
            }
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
            this.aliveCrystalCount = this.aliveCrystalCount + this.world.getEntitiesOfType(EnderCrystalEntity.class, instance.getCrystalBox()).size();
        }

        LOGGER.debug("Found {} end crystals still alive", new Object[]{this.aliveCrystalCount});
    }

    public void onDragonKilled(EnderDragonEntity enderDragonEntity) {
        if (enderDragonEntity.getUuid().equals(this.dragonId)) {
            this.bossEvent.setProgress(0.0F);
            this.bossEvent.setVisible(false);
            this.placeExitPortal(true);
            this.placeNextGateway();
            if (!this.dragonPreviouslyKilled) {
                this.world.setBlockState(this.world.getHeight(EndExitPortalFeature.PORTAL_POS), Blocks.DRAGON_EGG.defaultState());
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
        new EndGatewayFeature().place(this.world, new Random(), blockPos);
    }

    private void placeExitPortal(boolean bl) {
        EndExitPortalFeature endExitPortalFeature = new EndExitPortalFeature(bl);
        if (this.exitPortalPos == null) {
            this.exitPortalPos = this.world.getSurfaceHeight(EndExitPortalFeature.PORTAL_POS).down();

            while (this.world.getBlockState(this.exitPortalPos).getBlock() == Blocks.BEDROCK && this.exitPortalPos.getY() > this.world.getSeaLevel()) {
                this.exitPortalPos = this.exitPortalPos.down();
            }
        }

        endExitPortalFeature.place(this.world, new Random(), this.exitPortalPos);
    }

    private void createDragon() {
        this.world.getChunk(new BlockPos(0, 128, 0));
        EnderDragonEntity enderDragonEntity = new EnderDragonEntity(this.world);
        enderDragonEntity.setPositionAndAngles(0.0, 128.0, 0.0, this.world.random.nextFloat() * 360.0F, 0.0F);
        this.world.addEntity(enderDragonEntity);
        this.dragonId = enderDragonEntity.getUuid();
    }

    public void updateBossEvent(EnderDragonEntity enderDragonEntity) {
        if (enderDragonEntity.getUuid().equals(this.dragonId)) {
            this.bossEvent.setProgress(enderDragonEntity.getHealth() / enderDragonEntity.getMaxHealth());
            this.ticksSinceBossEventUpdate = 0;
        }
    }

    public int getAliveCrystalCount() {
        return this.aliveCrystalCount;
    }

    public void onCrystalDestroyed(EnderCrystalEntity enderCrystalEntity, DamageSource damageSource) {
        if (this.f_58881343 && this.respawnCrystals.contains(enderCrystalEntity)) {
            LOGGER.debug("Aborting respawn sequence");
            this.f_58881343 = false;
            this.respawnTime = 0;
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
        if (this.dragonKilled && !this.f_58881343) {
            if (this.exitPortalPos == null) {
                LOGGER.debug("Tried to respawn, but need to find the portal first.");
                if (this.findExitPortal() == null) {
                    LOGGER.debug("Couldn't find a portal, so we made one.");
                    this.placeExitPortal(true);
                }
            }

            List<EnderCrystalEntity> list = Lists.newArrayList();
            BlockPos blockPos = this.exitPortalPos.up(1);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                List<EnderCrystalEntity> list2 = this.world.getEntitiesOfType(EnderCrystalEntity.class, new Box(blockPos.offset(direction, 2)));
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
        if (this.dragonKilled && !this.f_58881343) {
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

            this.f_58881343 = true;
            this.respawnTime = 0;
            this.placeExitPortal(false);
            this.respawnCrystals = list;
        }
    }
}

