package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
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
import net.minecraft.world.level.dimension.Dimension;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.Supplier;

public class PortalForcer {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final NetherPortalBlock PORTAL_BLOCK;
    private final ServerLevel level;
    private final Random random;
    private final Map<ColumnPos, PortalPosition> cachedPortals = Maps.newHashMapWithExpectedSize(4096);
    private final Object2LongMap<ColumnPos> negativeChecks = new Object2LongOpenHashMap();

    public PortalForcer(ServerLevel serverLevel) {
        this.level = serverLevel;
        this.random = new Random(serverLevel.getSeed());
    }

    public boolean findAndMoveToPortal(Entity entity, float f) {
        Vec3 vec3 = entity.getPortalEntranceOffset();
        Direction direction = entity.getPortalEntranceForwards();
        BlockPattern.PortalInfo portalInfo = this.findPortal(new BlockPos(entity), entity.getDeltaMovement(), direction, vec3.x, vec3.y, entity instanceof Player);
        if (portalInfo == null) {
            return false;
        } else {
            Vec3 vec32 = portalInfo.pos;
            Vec3 vec33 = portalInfo.speed;
            entity.setDeltaMovement(vec33);
            entity.yRot = f + (float)portalInfo.angle;
            if (entity instanceof ServerPlayer) {
                ((ServerPlayer)entity).connection.teleport(vec32.x, vec32.y, vec32.z, entity.yRot, entity.xRot);
                ((ServerPlayer)entity).connection.resetPosition();
            } else {
                entity.moveTo(vec32.x, vec32.y, vec32.z, entity.yRot, entity.xRot);
            }

            return true;
        }
    }

    @Nullable
    public BlockPattern.PortalInfo findPortal(BlockPos blockPos, Vec3 vec3, Direction direction, double d, double e, boolean bl) {
        int i = true;
        boolean bl2 = true;
        BlockPos blockPos2 = null;
        ColumnPos columnPos = new ColumnPos(blockPos);
        if (!bl && this.negativeChecks.containsKey(columnPos)) {
            return null;
        } else {
            PortalPosition portalPosition = (PortalPosition)this.cachedPortals.get(columnPos);
            if (portalPosition != null) {
                blockPos2 = portalPosition.pos;
                portalPosition.lastUsed = this.level.getGameTime();
                bl2 = false;
            } else {
                double f = Double.MAX_VALUE;

                for(int j = -128; j <= 128; ++j) {
                    BlockPos blockPos4;
                    for(int k = -128; k <= 128; ++k) {
                        for(BlockPos blockPos3 = blockPos.offset(j, this.level.getHeight() - 1 - blockPos.getY(), k); blockPos3.getY() >= 0; blockPos3 = blockPos4) {
                            blockPos4 = blockPos3.below();
                            if (this.level.getBlockState(blockPos3).getBlock() == PORTAL_BLOCK) {
                                for(blockPos4 = blockPos3.below(); this.level.getBlockState(blockPos4).getBlock() == PORTAL_BLOCK; blockPos4 = blockPos4.below()) {
                                    blockPos3 = blockPos4;
                                }

                                double g = blockPos3.distSqr(blockPos);
                                if (f < 0.0 || g < f) {
                                    f = g;
                                    blockPos2 = blockPos3;
                                }
                            }
                        }
                    }
                }
            }

            if (blockPos2 == null) {
                long l = this.level.getGameTime() + 300L;
                this.negativeChecks.put(columnPos, l);
                return null;
            } else {
                if (bl2) {
                    this.cachedPortals.put(columnPos, new PortalPosition(blockPos2, this.level.getGameTime()));
                    Logger var10000 = LOGGER;
                    Supplier[] var10002 = new Supplier[2];
                    Dimension var10005 = this.level.getDimension();
                    var10002[0] = var10005::getType;
                    var10002[1] = () -> {
                        return columnPos;
                    };
                    var10000.debug("Adding nether portal ticket for {}:{}", var10002);
                    this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPos2), 3, columnPos);
                }

                BlockPattern.BlockPatternMatch blockPatternMatch = PORTAL_BLOCK.getPortalShape(this.level, blockPos2);
                return blockPatternMatch.getPortalOutput(direction, blockPos2, e, vec3, d);
            }
        }
    }

    public boolean createPortal(Entity entity) {
        int i = true;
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

        int db;
        double eb;
        int fb;
        double gb;
        int hb;
        int ib;
        int jb;
        int kb;
        int lb;
        int mb;
        int nb;
        int ob;
        int pb;
        double qb;
        double rb;
        for(db = j - 16; db <= j + 16; ++db) {
            eb = (double)db + 0.5 - entity.x;

            for(fb = l - 16; fb <= l + 16; ++fb) {
                gb = (double)fb + 0.5 - entity.z;

                label276:
                for(hb = this.level.getHeight() - 1; hb >= 0; --hb) {
                    if (this.level.isEmptyBlock(mutableBlockPos.set(db, hb, fb))) {
                        while(hb > 0 && this.level.isEmptyBlock(mutableBlockPos.set(db, hb - 1, fb))) {
                            --hb;
                        }

                        for(ib = q; ib < q + 4; ++ib) {
                            jb = ib % 2;
                            kb = 1 - jb;
                            if (ib % 4 >= 2) {
                                jb = -jb;
                                kb = -kb;
                            }

                            for(lb = 0; lb < 3; ++lb) {
                                for(mb = 0; mb < 4; ++mb) {
                                    for(nb = -1; nb < 4; ++nb) {
                                        ob = db + (mb - 1) * jb + lb * kb;
                                        pb = hb + nb;
                                        int cb = fb + (mb - 1) * kb - lb * jb;
                                        mutableBlockPos.set(ob, pb, cb);
                                        if (nb < 0 && !this.level.getBlockState(mutableBlockPos).getMaterial().isSolid() || nb >= 0 && !this.level.isEmptyBlock(mutableBlockPos)) {
                                            continue label276;
                                        }
                                    }
                                }
                            }

                            qb = (double)hb + 0.5 - entity.y;
                            rb = eb * eb + qb * qb + gb * gb;
                            if (d < 0.0 || rb < d) {
                                d = rb;
                                m = db;
                                n = hb;
                                o = fb;
                                p = ib % 4;
                            }
                        }
                    }
                }
            }
        }

        if (d < 0.0) {
            for(db = j - 16; db <= j + 16; ++db) {
                eb = (double)db + 0.5 - entity.x;

                for(fb = l - 16; fb <= l + 16; ++fb) {
                    gb = (double)fb + 0.5 - entity.z;

                    label214:
                    for(hb = this.level.getHeight() - 1; hb >= 0; --hb) {
                        if (this.level.isEmptyBlock(mutableBlockPos.set(db, hb, fb))) {
                            while(hb > 0 && this.level.isEmptyBlock(mutableBlockPos.set(db, hb - 1, fb))) {
                                --hb;
                            }

                            for(ib = q; ib < q + 2; ++ib) {
                                jb = ib % 2;
                                kb = 1 - jb;

                                for(lb = 0; lb < 4; ++lb) {
                                    for(mb = -1; mb < 4; ++mb) {
                                        nb = db + (lb - 1) * jb;
                                        ob = hb + mb;
                                        pb = fb + (lb - 1) * kb;
                                        mutableBlockPos.set(nb, ob, pb);
                                        if (mb < 0 && !this.level.getBlockState(mutableBlockPos).getMaterial().isSolid() || mb >= 0 && !this.level.isEmptyBlock(mutableBlockPos)) {
                                            continue label214;
                                        }
                                    }
                                }

                                qb = (double)hb + 0.5 - entity.y;
                                rb = eb * eb + qb * qb + gb * gb;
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

        int tb = m;
        int ub = n;
        fb = o;
        int wb = p % 2;
        int xb = 1 - wb;
        if (p % 4 >= 2) {
            wb = -wb;
            xb = -xb;
        }

        if (d < 0.0) {
            n = Mth.clamp(n, 70, this.level.getHeight() - 10);
            ub = n;

            for(hb = -1; hb <= 1; ++hb) {
                for(ib = 1; ib < 3; ++ib) {
                    for(jb = -1; jb < 3; ++jb) {
                        kb = tb + (ib - 1) * wb + hb * xb;
                        lb = ub + jb;
                        mb = fb + (ib - 1) * xb - hb * wb;
                        boolean bl = jb < 0;
                        mutableBlockPos.set(kb, lb, mb);
                        this.level.setBlockAndUpdate(mutableBlockPos, bl ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        for(hb = -1; hb < 3; ++hb) {
            for(ib = -1; ib < 4; ++ib) {
                if (hb == -1 || hb == 2 || ib == -1 || ib == 3) {
                    mutableBlockPos.set(tb + hb * wb, ub + ib, fb + hb * xb);
                    this.level.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        BlockState blockState = (BlockState)PORTAL_BLOCK.defaultBlockState().setValue(NetherPortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for(ib = 0; ib < 2; ++ib) {
            for(jb = 0; jb < 3; ++jb) {
                mutableBlockPos.set(tb + ib * wb, ub + jb, fb + ib * xb);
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

        while(longIterator.hasNext()) {
            long m = longIterator.nextLong();
            if (m <= l) {
                longIterator.remove();
            }
        }

    }

    private void clearStaleCacheEntries(long l) {
        long m = l - 300L;
        Iterator<Map.Entry<ColumnPos, PortalPosition>> iterator = this.cachedPortals.entrySet().iterator();

        while(iterator.hasNext()) {
            Map.Entry<ColumnPos, PortalPosition> entry = (Map.Entry)iterator.next();
            PortalPosition portalPosition = (PortalPosition)entry.getValue();
            if (portalPosition.lastUsed < m) {
                ColumnPos columnPos = (ColumnPos)entry.getKey();
                Logger var10000 = LOGGER;
                Supplier[] var10002 = new Supplier[2];
                Dimension var10005 = this.level.getDimension();
                var10002[0] = var10005::getType;
                var10002[1] = () -> {
                    return columnPos;
                };
                var10000.debug("Removing nether portal ticket for {}:{}", var10002);
                this.level.getChunkSource().removeRegionTicket(TicketType.PORTAL, new ChunkPos(portalPosition.pos), 3, columnPos);
                iterator.remove();
            }
        }

    }

    static {
        PORTAL_BLOCK = (NetherPortalBlock)Blocks.NETHER_PORTAL;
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

