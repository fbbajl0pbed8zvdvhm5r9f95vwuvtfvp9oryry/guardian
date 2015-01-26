package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.LongObjectStorage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public class PortalTeleporter {
    private final ServerWorld world;
    private final Random random;
    private final LongObjectStorage<PortalTeleporter.Position> field_5472 = new LongObjectStorage<>();
    private final List<Long> field_5473 = Lists.newArrayList();

    public PortalTeleporter(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.random = new Random(serverWorld.getSeed());
    }

    public void method_8583(Entity entity, float f) {
        if (this.world.dimension.getType() != 1) {
            if (!this.method_8584(entity, f)) {
                this.method_3803(entity);
                this.method_8584(entity, f);
            }
        } else {
            int i = MathHelper.floor(entity.x);
            int j = MathHelper.floor(entity.y) - 1;
            int k = MathHelper.floor(entity.z);
            int l = 1;
            int m = 0;

            for (int n = -2; n <= 2; n++) {
                for (int o = -2; o <= 2; o++) {
                    for (int p = -1; p < 3; p++) {
                        int q = i + o * l + n * m;
                        int r = j + p;
                        int s = k + o * m - n * l;
                        boolean bl = p < 0;
                        this.world.setBlockState(new BlockPos(q, r, s), bl ? Blocks.OBSIDIAN.getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }

            entity.refreshPositionAndAngles(i, j, k, entity.yaw, 0.0F);
            entity.velocityX = entity.velocityY = entity.velocityZ = 0.0;
        }
    }

    public boolean method_8584(Entity entity, float f) {
        int i = 128;
        double d = -1.0;
        int j = MathHelper.floor(entity.x);
        int k = MathHelper.floor(entity.z);
        boolean bl = true;
        BlockPos blockPos = BlockPos.ORIGIN;
        long l = ChunkPos.getIdFromCoords(j, k);
        if (this.field_5472.contains(l)) {
            PortalTeleporter.Position position = this.field_5472.get(l);
            d = 0.0;
            blockPos = position;
            position.pos = this.world.getLastUpdateTime();
            bl = false;
        } else {
            BlockPos blockPos2 = new BlockPos(entity);

            for (int m = -128; m <= 128; m++) {
                for (int n = -128; n <= 128; n++) {
                    BlockPos blockPos3 = blockPos2.add(m, this.world.getEffectiveHeight() - 1 - blockPos2.getY(), n);

                    while (blockPos3.getY() >= 0) {
                        BlockPos blockPos4 = blockPos3.down();
                        if (this.world.getBlockState(blockPos3).getBlock() == Blocks.NETHER_PORTAL) {
                            while (this.world.getBlockState(blockPos4 = blockPos3.down()).getBlock() == Blocks.NETHER_PORTAL) {
                                blockPos3 = blockPos4;
                            }

                            double e = blockPos3.getSquaredDistance(blockPos2);
                            if (d < 0.0 || e < d) {
                                d = e;
                                blockPos = blockPos3;
                            }
                        }

                        blockPos3 = blockPos4;
                    }
                }
            }
        }

        if (d >= 0.0) {
            if (bl) {
                this.field_5472.set(l, new PortalTeleporter.Position(blockPos, this.world.getLastUpdateTime()));
                this.field_5473.add(l);
            }

            double g = blockPos.getX() + 0.5;
            double h = blockPos.getY() + 0.5;
            double o = blockPos.getZ() + 0.5;
            BlockPattern.Result result = Blocks.NETHER_PORTAL.findPortal(this.world, blockPos);
            boolean bl2 = result.getForwards().rotateYClockwise().getAxisDirection() == Direction.AxisDirection.NEGATIVE;
            double p = result.getForwards().getAxis() == Direction.Axis.X ? result.getFrontTopLeft().getZ() : result.getFrontTopLeft().getX();
            h = result.getFrontTopLeft().getY() + 1 - entity.getLastNetherPortalDirectionVector().y * result.getHeight();
            if (bl2) {
                p++;
            }

            if (result.getForwards().getAxis() == Direction.Axis.X) {
                g += result.getForwards().getOffsetX();
                o = p
                    + (1.0 - entity.getLastNetherPortalDirectionVector().x)
                        * result.getWidth()
                        * result.getForwards().rotateYClockwise().getAxisDirection().offset();
            } else {
                g = p
                    + (1.0 - entity.getLastNetherPortalDirectionVector().x)
                        * result.getWidth()
                        * result.getForwards().rotateYClockwise().getAxisDirection().offset();
                o += result.getForwards().getOffsetZ();
            }

            float q = 0.0F;
            float r = 0.0F;
            float s = 0.0F;
            float t = 0.0F;
            if (result.getForwards().getOpposite() == entity.getLastNetherPortalDirection()) {
                q = 1.0F;
                r = 1.0F;
            } else if (result.getForwards().getOpposite() == entity.getLastNetherPortalDirection().getOpposite()) {
                q = -1.0F;
                r = -1.0F;
            } else if (result.getForwards().getOpposite() == entity.getLastNetherPortalDirection().rotateYClockwise()) {
                s = 1.0F;
                t = -1.0F;
            } else {
                s = -1.0F;
                t = 1.0F;
            }

            double u = entity.velocityX;
            double v = entity.velocityZ;
            entity.velocityX = u * q + v * t;
            entity.velocityZ = u * s + v * r;
            entity.yaw = f - entity.getLastNetherPortalDirection().getOpposite().getHorizontal() * 90 + result.getForwards().getHorizontal() * 90;
            entity.refreshPositionAndAngles(g, h, o, entity.yaw, entity.pitch);
            return true;
        } else {
            return false;
        }
    }

    public boolean method_3803(Entity entity) {
        int i = 16;
        double d = -1.0;
        int j = MathHelper.floor(entity.x);
        int k = MathHelper.floor(entity.y);
        int l = MathHelper.floor(entity.z);
        int m = j;
        int n = k;
        int o = l;
        int p = 0;
        int q = this.random.nextInt(4);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int r = j - i; r <= j + i; r++) {
            double e = r + 0.5 - entity.x;

            for (int s = l - i; s <= l + i; s++) {
                double f = s + 0.5 - entity.z;

                label296:
                for (int t = this.world.getEffectiveHeight() - 1; t >= 0; t--) {
                    if (this.world.isAir(mutable.setPosition(r, t, s))) {
                        while (t > 0 && this.world.isAir(mutable.setPosition(r, t - 1, s))) {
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
                                        mutable.setPosition(ab, bb, cb);
                                        if (z < 0 && !this.world.getBlockState(mutable).getBlock().getMaterial().isSolid()
                                            || z >= 0 && !this.world.isAir(mutable)) {
                                            continue label296;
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
            for (int db = j - i; db <= j + i; db++) {
                double eb = db + 0.5 - entity.x;

                for (int fb = l - i; fb <= l + i; fb++) {
                    double gb = fb + 0.5 - entity.z;

                    label233:
                    for (int hb = this.world.getEffectiveHeight() - 1; hb >= 0; hb--) {
                        if (this.world.isAir(mutable.setPosition(db, hb, fb))) {
                            while (hb > 0 && this.world.isAir(mutable.setPosition(db, hb - 1, fb))) {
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
                                        mutable.setPosition(nb, ob, pb);
                                        if (mb < 0 && !this.world.getBlockState(mutable).getBlock().getMaterial().isSolid()
                                            || mb >= 0 && !this.world.isAir(mutable)) {
                                            continue label233;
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
            n = MathHelper.clamp(n, 70, this.world.getEffectiveHeight() - 10);
            ub = n;

            for (int yb = -1; yb <= 1; yb++) {
                for (int zb = 1; zb < 3; zb++) {
                    for (int ac = -1; ac < 3; ac++) {
                        int bc = tb + (zb - 1) * wb + yb * xb;
                        int cc = ub + ac;
                        int dc = vb + (zb - 1) * xb - yb * wb;
                        boolean bl = ac < 0;
                        this.world.setBlockState(new BlockPos(bc, cc, dc), bl ? Blocks.OBSIDIAN.getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        BlockState blockState = Blocks.NETHER_PORTAL.getDefaultState().with(NetherPortalBlock.AXIS, wb != 0 ? Direction.Axis.X : Direction.Axis.Z);

        for (int ec = 0; ec < 4; ec++) {
            for (int fc = 0; fc < 4; fc++) {
                for (int gc = -1; gc < 4; gc++) {
                    int hc = tb + (fc - 1) * wb;
                    int ic = ub + gc;
                    int jc = vb + (fc - 1) * xb;
                    boolean bl2 = fc == 0 || fc == 3 || gc == -1 || gc == 3;
                    this.world.setBlockState(new BlockPos(hc, ic, jc), bl2 ? Blocks.OBSIDIAN.getDefaultState() : blockState, 2);
                }
            }

            for (int kc = 0; kc < 4; kc++) {
                for (int lc = -1; lc < 4; lc++) {
                    int mc = tb + (kc - 1) * wb;
                    int nc = ub + lc;
                    int oc = vb + (kc - 1) * xb;
                    BlockPos blockPos = new BlockPos(mc, nc, oc);
                    this.world.updateNeighborsAlways(blockPos, this.world.getBlockState(blockPos).getBlock());
                }
            }
        }

        return true;
    }

    public void method_4698(long l) {
        if (l % 100L == 0L) {
            Iterator<Long> iterator = this.field_5473.iterator();
            long m = l - 300L;

            while (iterator.hasNext()) {
                Long long_ = iterator.next();
                PortalTeleporter.Position position = this.field_5472.get(long_);
                if (position == null || position.pos < m) {
                    iterator.remove();
                    this.field_5472.remove(long_);
                }
            }
        }
    }

    public class Position extends BlockPos {
        public long pos;

        public Position(BlockPos blockPos, long l) {
            super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.pos = l;
        }
    }
}

