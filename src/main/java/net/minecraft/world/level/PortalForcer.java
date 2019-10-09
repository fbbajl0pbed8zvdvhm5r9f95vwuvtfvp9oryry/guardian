package net.minecraft.world.level;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.phys.Vec3;

public class PortalForcer {
    private final ServerLevel level;
    private final Random random;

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
        PoiManager poiManager = this.level.getPoiManager();
        poiManager.ensureLoadedAndValid(this.level, blockPos, 128);
        List<PoiRecord> list = poiManager.getInSquare(poiType -> poiType == PoiType.NETHER_PORTAL, blockPos, 128, PoiManager.Occupancy.ANY)
            .collect(Collectors.toList());
        Optional<PoiRecord> optional = list.stream()
            .min(
                Comparator.<PoiRecord>comparingDouble(poiRecord -> poiRecord.getPos().distSqr(blockPos))
                    .thenComparingInt(poiRecord -> poiRecord.getPos().getY())
            );
        return optional.<BlockPattern.PortalInfo>map(poiRecord -> {
            BlockPos blockPosx = poiRecord.getPos();
            this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPosx), 3, blockPosx);
            BlockPattern.BlockPatternMatch blockPatternMatch = NetherPortalBlock.getPortalShape(this.level, blockPosx);
            return blockPatternMatch.getPortalOutput(direction, blockPosx, e, vec3, d);
        }).orElse(null);
    }

    public boolean createPortal(Entity entity) {
        int i = 16;
        double d = -1.0;
        int j = Mth.floor(entity.getX());
        int k = Mth.floor(entity.getY());
        int l = Mth.floor(entity.getZ());
        int m = j;
        int n = k;
        int o = l;
        int p = 0;
        int q = this.random.nextInt(4);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int r = j - 16; r <= j + 16; r++) {
            double e = r + 0.5 - entity.getX();

            for (int s = l - 16; s <= l + 16; s++) {
                double f = s + 0.5 - entity.getZ();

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

                            double g = t + 0.5 - entity.getY();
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
                double eb = db + 0.5 - entity.getX();

                for (int fb = l - 16; fb <= l + 16; fb++) {
                    double gb = fb + 0.5 - entity.getZ();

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

                                double qb = hb + 0.5 - entity.getY();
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

        BlockState blockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for (int gc = 0; gc < 2; gc++) {
            for (int hc = 0; hc < 3; hc++) {
                mutableBlockPos.set(tb + gc * wb, ub + hc, vb + gc * xb);
                this.level.setBlock(mutableBlockPos, blockState, 18);
            }
        }

        return true;
    }
}

