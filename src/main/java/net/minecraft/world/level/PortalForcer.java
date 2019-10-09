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
        PoiManager poiManager = this.level.getPoiManager();
        poiManager.ensureLoadedAndValid(this.level, blockPos, 128);
        List<PoiRecord> list = (List)poiManager.getInSquare((poiType) -> {
            return poiType == PoiType.NETHER_PORTAL;
        }, blockPos, 128, PoiManager.Occupancy.ANY).collect(Collectors.toList());
        Optional<PoiRecord> optional = list.stream().min(Comparator.comparingDouble((poiRecord) -> {
            return poiRecord.getPos().distSqr(blockPos);
        }).thenComparingInt((poiRecord) -> {
            return poiRecord.getPos().getY();
        }));
        return (BlockPattern.PortalInfo)optional.map((poiRecord) -> {
            BlockPos blockPos = poiRecord.getPos();
            this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPos), 3, blockPos);
            BlockPattern.BlockPatternMatch blockPatternMatch = NetherPortalBlock.getPortalShape(this.level, blockPos);
            return blockPatternMatch.getPortalOutput(direction, blockPos, e, vec3, d);
        }).orElse((Object)null);
    }

    public boolean createPortal(Entity entity) {
        int i = true;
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
            eb = (double)db + 0.5 - entity.getX();

            for(fb = l - 16; fb <= l + 16; ++fb) {
                gb = (double)fb + 0.5 - entity.getZ();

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

                            qb = (double)hb + 0.5 - entity.getY();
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
                eb = (double)db + 0.5 - entity.getX();

                for(fb = l - 16; fb <= l + 16; ++fb) {
                    gb = (double)fb + 0.5 - entity.getZ();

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

                                qb = (double)hb + 0.5 - entity.getY();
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

        BlockState blockState = (BlockState)Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for(ib = 0; ib < 2; ++ib) {
            for(jb = 0; jb < 3; ++jb) {
                mutableBlockPos.set(tb + ib * wb, ub + jb, fb + ib * xb);
                this.level.setBlock(mutableBlockPos, blockState, 18);
            }
        }

        return true;
    }
}

