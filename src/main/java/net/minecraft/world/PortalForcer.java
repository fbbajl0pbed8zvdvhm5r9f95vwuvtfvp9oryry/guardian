package net.minecraft.world;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.PointOfInterest;
import net.minecraft.village.PointOfInterestStorage;
import net.minecraft.village.PointOfInterestType;

public class PortalForcer {
    private final ServerWorld world;
    private final Random random;

    public PortalForcer(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.random = new Random(serverWorld.getSeed());
    }

    public boolean usePortal(Entity entity, float f) {
        Vec3d vec3d = entity.getLastPortalDirectionVector();
        Direction direction = entity.getLastPortalDirection();
        BlockPattern.TeleportTarget teleportTarget = this.getPortal(
            new BlockPos(entity), entity.getVelocity(), direction, vec3d.x, vec3d.y, entity instanceof PlayerEntity
        );
        if (teleportTarget == null) {
            return false;
        }

        Vec3d vec3d2 = teleportTarget.pos;
        Vec3d vec3d3 = teleportTarget.velocity;
        entity.setVelocity(vec3d3);
        entity.yaw = f + teleportTarget.yaw;
        if (entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)entity).networkHandler.requestTeleport(vec3d2.x, vec3d2.y, vec3d2.z, entity.yaw, entity.pitch);
            ((ServerPlayerEntity)entity).networkHandler.syncWithPlayerPosition();
        } else {
            entity.setPositionAndAngles(vec3d2.x, vec3d2.y, vec3d2.z, entity.yaw, entity.pitch);
        }

        return true;
    }

    @Nullable
    public BlockPattern.TeleportTarget getPortal(BlockPos blockPos, Vec3d vec3d, Direction direction, double d, double e, boolean bl) {
        PointOfInterestStorage pointOfInterestStorage = this.world.getPointOfInterestStorage();
        pointOfInterestStorage.method_22439(this.world, blockPos, 128);
        List<PointOfInterest> list = pointOfInterestStorage.method_22383(
                pointOfInterestType -> pointOfInterestType == PointOfInterestType.NETHER_PORTAL, blockPos, 128, PointOfInterestStorage.OccupationStatus.ANY
            )
            .collect(Collectors.toList());
        Optional<PointOfInterest> optional = list.stream()
            .min(
                Comparator.<PointOfInterest>comparingDouble(pointOfInterest -> pointOfInterest.getPos().getSquaredDistance(blockPos))
                    .thenComparingInt(pointOfInterest -> pointOfInterest.getPos().getY())
            );
        return optional.<BlockPattern.TeleportTarget>map(pointOfInterest -> {
            BlockPos blockPosx = pointOfInterest.getPos();
            this.world.method_14178().addTicket(ChunkTicketType.PORTAL, new ChunkPos(blockPosx), 3, blockPosx);
            BlockPattern.Result result = PortalBlock.findPortal(this.world, blockPosx);
            return result.getTeleportTarget(direction, blockPosx, e, vec3d, d);
        }).orElse(null);
    }

    public boolean createPortal(Entity entity) {
        int i = 16;
        double d = -1.0;
        int j = MathHelper.floor(entity.getX());
        int k = MathHelper.floor(entity.getY());
        int l = MathHelper.floor(entity.getZ());
        int m = j;
        int n = k;
        int o = l;
        int p = 0;
        int q = this.random.nextInt(4);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int r = j - 16; r <= j + 16; r++) {
            double e = r + 0.5 - entity.getX();

            for (int s = l - 16; s <= l + 16; s++) {
                double f = s + 0.5 - entity.getZ();

                label279:
                for (int t = this.world.getEffectiveHeight() - 1; t >= 0; t--) {
                    if (this.world.isAir(mutable.set(r, t, s))) {
                        while (t > 0 && this.world.isAir(mutable.set(r, t - 1, s))) {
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
                                        mutable.set(ab, bb, cb);
                                        if (z < 0 && !this.world.getBlockState(mutable).getMaterial().isSolid() || z >= 0 && !this.world.isAir(mutable)) {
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
                    for (int hb = this.world.getEffectiveHeight() - 1; hb >= 0; hb--) {
                        if (this.world.isAir(mutable.set(db, hb, fb))) {
                            while (hb > 0 && this.world.isAir(mutable.set(db, hb - 1, fb))) {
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
                                        mutable.set(nb, ob, pb);
                                        if (mb < 0 && !this.world.getBlockState(mutable).getMaterial().isSolid() || mb >= 0 && !this.world.isAir(mutable)) {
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
            n = MathHelper.clamp(n, 70, this.world.getEffectiveHeight() - 10);
            ub = n;

            for (int yb = -1; yb <= 1; yb++) {
                for (int zb = 1; zb < 3; zb++) {
                    for (int ac = -1; ac < 3; ac++) {
                        int bc = tb + (zb - 1) * wb + yb * xb;
                        int cc = ub + ac;
                        int dc = vb + (zb - 1) * xb - yb * wb;
                        boolean bl = ac < 0;
                        mutable.set(bc, cc, dc);
                        this.world.setBlockState(mutable, bl ? Blocks.OBSIDIAN.getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        for (int ec = -1; ec < 3; ec++) {
            for (int fc = -1; fc < 4; fc++) {
                if (ec == -1 || ec == 2 || fc == -1 || fc == 3) {
                    mutable.set(tb + ec * wb, ub + fc, vb + ec * xb);
                    this.world.setBlockState(mutable, Blocks.OBSIDIAN.getDefaultState(), 3);
                }
            }
        }

        BlockState blockState = Blocks.NETHER_PORTAL.getDefaultState().with(PortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for (int gc = 0; gc < 2; gc++) {
            for (int hc = 0; hc < 3; hc++) {
                mutable.set(tb + gc * wb, ub + hc, vb + gc * xb);
                this.world.setBlockState(mutable, blockState, 18);
            }
        }

        return true;
    }
}

