package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PortalForcer {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final NetherPortalBlock PORTAL_BLOCK = (NetherPortalBlock)Blocks.NETHER_PORTAL;
    private final ServerLevel level;
    private final Random random;
    private final Map<ColumnPos, PortalForcer.PortalPosition> cachedPortals = Maps.newHashMapWithExpectedSize(4096);
    private final Object2LongMap<ColumnPos> negativeChecks = new Object2LongOpenHashMap<>();

    public PortalForcer(ServerLevel serverLevel) {
        this.level = serverLevel;
        this.random = new Random(serverLevel.getSeed());
    }

    public boolean findAndMoveToPortal(Entity entity, float f) {
        Vec3 vec3 = entity.getPortalEntranceOffset();
        Direction direction = entity.getPortalEntranceForwards();
        BlockPattern.PortalInfo portalInfo = this.findPortal(
            new BlockPos(entity), entity.getDeltaMovement(), direction, vec3.x, vec3.y, entity instanceof Player
        );
        if (portalInfo == null) {
            return false;
        }

        Vec3 vec32 = portalInfo.pos;
        Vec3 vec33 = portalInfo.speed;
        entity.setDeltaMovement(vec33);
        entity.yRot = f + portalInfo.angle;
        if (entity instanceof ServerPlayer) {
            ((ServerPlayer)entity).connection.teleport(vec32.x, vec32.y, vec32.z, entity.yRot, entity.xRot);
            ((ServerPlayer)entity).connection.resetPosition();
        } else {
            entity.moveTo(vec32.x, vec32.y, vec32.z, entity.yRot, entity.xRot);
        }

        return true;
    }

    @Nullable
    public BlockPattern.PortalInfo findPortal(BlockPos blockPos, Vec3 vec3, Direction direction, double d, double e, boolean bl) {
        int i = 128;
        boolean bl2 = true;
        BlockPos blockPos2 = null;
        ColumnPos columnPos = new ColumnPos(blockPos);
        if (!bl && this.negativeChecks.containsKey(columnPos)) {
            return null;
        }

        PortalForcer.PortalPosition portalPosition = this.cachedPortals.get(columnPos);
        if (portalPosition != null) {
            blockPos2 = portalPosition.pos;
            portalPosition.lastUsed = this.level.getGameTime();
            bl2 = false;
        } else {
            double f = Double.MAX_VALUE;

            for (int j = -128; j <= 128; j++) {
                for (int k = -128; k <= 128; k++) {
                    BlockPos blockPos3 = blockPos.offset(j, this.level.getHeight() - 1 - blockPos.getY(), k);

                    while (blockPos3.getY() >= 0) {
                        BlockPos blockPos4 = blockPos3.below();
                        if (this.level.getBlockState(blockPos3).getBlock() == PORTAL_BLOCK) {
                            for (blockPos4 = blockPos3.below(); this.level.getBlockState(blockPos4).getBlock() == PORTAL_BLOCK; blockPos4 = blockPos3.below()) {
                                blockPos3 = blockPos4;
                            }

                            double g = blockPos3.distSqr(blockPos);
                            if (f < 0.0 || g < f) {
                                f = g;
                                blockPos2 = blockPos3;
                            }
                        }

                        blockPos3 = blockPos4;
                    }
                }
            }
        }

        if (blockPos2 == null) {
            long l = this.level.getGameTime() + 300L;
            this.negativeChecks.put(columnPos, l);
            return null;
        }

        if (bl2) {
            this.cachedPortals.put(columnPos, new PortalForcer.PortalPosition(blockPos2, this.level.getGameTime()));
            LOGGER.debug("Adding nether portal ticket for {}:{}", this.level.getDimension()::getType, () -> columnPos);
            this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPos2), 3, columnPos);
        }

        BlockPattern.BlockPatternMatch blockPatternMatch = PORTAL_BLOCK.getPortalShape(this.level, blockPos2);
        return blockPatternMatch.getPortalOutput(direction, blockPos2, e, vec3, d);
    }

    public boolean createPortal(Entity entity) {
        int i = 16;
        double d = -1.0;
        int j = Mth.floor(entity.x);
        int k = Mth.floor(entity.y);
        int l = Mth.floor(entity.z);
        int m = j;
        int n = k;
        int o = l;
        int p = 0;
        int q = this.random.nextInt(4);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int r = j - 16; r <= j + 16; r++) {
            double e = r + 0.5 - entity.x;

            for (int s = l - 16; s <= l + 16; s++) {
                double f = s + 0.5 - entity.z;

                label279:
                for (int t = this.level.getHeight() - 1; t >= 0; t--) {
                    if (this.level.isEmptyBlock(mutableBlockPos.set(r, t, s))) {
                        while (t > 0 && this.level.isEmptyBlock(mutableBlockPos.set(r, t - 1, s))) {
                            t--;
                        }

                        for (int u = q; u < q + 4; u++) {
                            int v = u % 2;
                            int w = 1 - v;
                            if (u % 4 >= 2) {
                                v = -v;
                                w = -w;
                            }

                            for (int x = 0; x < 3; x++) {
                                for (int y = 0; y < 4; y++) {
                                    for (int z = -1; z < 4; z++) {
                                        int ab = r + (y - 1) * v + x * w;
                                        int bb = t + z;
                                        int cb = s + (y - 1) * w - x * v;
                                        mutableBlockPos.set(ab, bb, cb);
                                        if (z < 0 && !this.level.getBlockState(mutableBlockPos).getMaterial().isSolid()
                                            || z >= 0 && !this.level.isEmptyBlock(mutableBlockPos)) {
                                            continue label279;
                                        }
                                    }
                                }
                            }

                            double g = t + 0.5 - entity.y;
                            double h = e * e + g * g + f * f;
                            if (d < 0.0 || h < d) {
                                d = h;
                                m = r;
                                n = t;
                                o = s;
                                p = u % 4;
                            }
                        }
                    }
                }
            }
        }

        if (d < 0.0) {
            for (int db = j - 16; db <= j + 16; db++) {
                double eb = db + 0.5 - entity.x;

                for (int fb = l - 16; fb <= l + 16; fb++) {
                    double gb = fb + 0.5 - entity.z;

                    label216:
                    for (int hb = this.level.getHeight() - 1; hb >= 0; hb--) {
                        if (this.level.isEmptyBlock(mutableBlockPos.set(db, hb, fb))) {
                            while (hb > 0 && this.level.isEmptyBlock(mutableBlockPos.set(db, hb - 1, fb))) {
                                hb--;
                            }

                            for (int ib = q; ib < q + 2; ib++) {
                                int jb = ib % 2;
                                int kb = 1 - jb;

                                for (int lb = 0; lb < 4; lb++) {
                                    for (int mb = -1; mb < 4; mb++) {
                                        int nb = db + (lb - 1) * jb;
                                        int ob = hb + mb;
                                        int pb = fb + (lb - 1) * kb;
                                        mutableBlockPos.set(nb, ob, pb);
                                        if (mb < 0 && !this.level.getBlockState(mutableBlockPos).getMaterial().isSolid()
                                            || mb >= 0 && !this.level.isEmptyBlock(mutableBlockPos)) {
                                            continue label216;
                                        }
                                    }
                                }

                                double qb = hb + 0.5 - entity.y;
                                double rb = eb * eb + qb * qb + gb * gb;
                                if (d < 0.0 || rb < d) {
                                    d = rb;
                                    m = db;
                                    n = hb;
                                    o = fb;
                                    p = ib % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int sb = p;
        int tb = m;
        int ub = n;
        int vb = o;
        int wb = sb % 2;
        int xb = 1 - wb;
        if (sb % 4 >= 2) {
            wb = -wb;
            xb = -xb;
        }

        if (d < 0.0) {
            n = Mth.clamp(n, 70, this.level.getHeight() - 10);
            ub = n;

            for (int yb = -1; yb <= 1; yb++) {
                for (int zb = 1; zb < 3; zb++) {
                    for (int ac = -1; ac < 3; ac++) {
                        int bc = tb + (zb - 1) * wb + yb * xb;
                        int cc = ub + ac;
                        int dc = vb + (zb - 1) * xb - yb * wb;
                        boolean bl = ac < 0;
                        mutableBlockPos.set(bc, cc, dc);
                        this.level.setBlockAndUpdate(mutableBlockPos, bl ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        for (int ec = -1; ec < 3; ec++) {
            for (int fc = -1; fc < 4; fc++) {
                if (ec == -1 || ec == 2 || fc == -1 || fc == 3) {
                    mutableBlockPos.set(tb + ec * wb, ub + fc, vb + ec * xb);
                    this.level.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        BlockState blockState = PORTAL_BLOCK.defaultBlockState().setValue(NetherPortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for (int gc = 0; gc < 2; gc++) {
            for (int hc = 0; hc < 3; hc++) {
                mutableBlockPos.set(tb + gc * wb, ub + hc, vb + gc * xb);
                this.level.setBlock(mutableBlockPos, blockState, 18);
            }
        }

        return true;
    }

    public void tick(long l) {
        if (l % 100L == 0L) {
            this.purgeNegativeChecks(l);
            this.clearStaleCacheEntries(l);
        }
    }

    private void purgeNegativeChecks(long l) {
        LongIterator longIterator = this.negativeChecks.values().iterator();

        while (longIterator.hasNext()) {
            long m = longIterator.nextLong();
            if (m <= l) {
                longIterator.remove();
            }
        }
    }

    private void clearStaleCacheEntries(long l) {
        long m = l - 300L;
        Iterator<Entry<ColumnPos, PortalForcer.PortalPosition>> iterator = this.cachedPortals.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<ColumnPos, PortalForcer.PortalPosition> entry = iterator.next();
            PortalForcer.PortalPosition portalPosition = entry.getValue();
            if (portalPosition.lastUsed < m) {
                ColumnPos columnPos = entry.getKey();
                LOGGER.debug("Removing nether portal ticket for {}:{}", this.level.getDimension()::getType, () -> columnPos);
                this.level.getChunkSource().removeRegionTicket(TicketType.PORTAL, new ChunkPos(portalPosition.pos), 3, columnPos);
                iterator.remove();
            }
        }
    }

    static class PortalPosition {
        public final BlockPos pos;
        public long lastUsed;

        public PortalPosition(BlockPos blockPos, long l) {
            this.pos = blockPos;
            this.lastUsed = l;
        }
    }
}

