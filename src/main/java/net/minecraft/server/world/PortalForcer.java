package net.minecraft.server.world;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class PortalForcer {
    private static final PortalBlock PORTAL_BLOCK = (PortalBlock)Blocks.NETHER_PORTAL;
    private final ServerWorld world;
    private final Random random;
    private final Long2ObjectMap<PortalForcer.PortalPos> portalCache = new Long2ObjectOpenHashMap<>(4096);

    public PortalForcer(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.random = new Random(serverWorld.getSeed());
    }

    public boolean findNetherPortal(Entity entity, float f) {
        Vec3d vec3d = entity.getLastPortalOffset();
        Direction direction = entity.getLastPortalFacing();
        long l = ChunkPos.toLong(MathHelper.floor(entity.x), MathHelper.floor(entity.z));
        Pair<Vec3d, Pair<Vec3d, Integer>> pair = this.m_24057900(
            new BlockPos(entity), new Vec3d(entity.velocityX, entity.velocityY, entity.velocityZ), l, direction, vec3d.x, vec3d.y
        );
        if (pair == null) {
            return false;
        }

        Vec3d vec3d2 = pair.getFirst();
        Vec3d vec3d3 = pair.getSecond().getFirst();
        entity.velocityX = vec3d3.x;
        entity.velocityY = vec3d3.y;
        entity.velocityZ = vec3d3.z;
        entity.yaw = f + pair.getSecond().getSecond().intValue();
        if (entity instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)entity).networkHandler.teleport(vec3d2.x, vec3d2.y, vec3d2.z, entity.yaw, entity.pitch);
            ((ServerPlayerEntity)entity).networkHandler.resetPosition();
        } else {
            entity.setPositionAndAngles(vec3d2.x, vec3d2.y, vec3d2.z, entity.yaw, entity.pitch);
        }

        return true;
    }

    @Nullable
    public Pair<Vec3d, Pair<Vec3d, Integer>> m_24057900(BlockPos blockPos, Vec3d vec3d, long l, Direction direction, double d, double e) {
        int i = 128;
        boolean bl = true;
        BlockPos blockPos2 = null;
        if (this.portalCache.containsKey(l)) {
            PortalForcer.PortalPos portalPos = this.portalCache.get(l);
            blockPos2 = portalPos;
            portalPos.lastUseTime = this.world.getTime();
            bl = false;
        } else {
            double f = Double.MAX_VALUE;

            for (int j = -128; j <= 128; j++) {
                for (int k = -128; k <= 128; k++) {
                    BlockPos blockPos3 = blockPos.add(j, this.world.getDimensionHeight() - 1 - blockPos.getY(), k);

                    while (blockPos3.getY() >= 0) {
                        BlockPos blockPos4 = blockPos3.down();
                        if (this.world.getBlockState(blockPos3).getBlock() == PORTAL_BLOCK) {
                            for (blockPos4 = blockPos3.down(); this.world.getBlockState(blockPos4).getBlock() == PORTAL_BLOCK; blockPos4 = blockPos3.down()) {
                                blockPos3 = blockPos4;
                            }

                            double g = blockPos3.squaredDistanceTo(blockPos);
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
            return null;
        }

        if (bl) {
            this.portalCache.put(l, new PortalForcer.PortalPos(blockPos2, this.world.getTime()));
        }

        BlockPattern.Match match = PORTAL_BLOCK.findPortalShape(this.world, blockPos2);
        return match.m_08407431(direction, blockPos2, e, vec3d, d);
    }

    public boolean generateNetherPortal(Entity entity) {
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

        for (int r = j - 16; r <= j + 16; r++) {
            double e = r + 0.5 - entity.x;

            for (int s = l - 16; s <= l + 16; s++) {
                double f = s + 0.5 - entity.z;

                label279:
                for (int t = this.world.getDimensionHeight() - 1; t >= 0; t--) {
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
                    for (int hb = this.world.getDimensionHeight() - 1; hb >= 0; hb--) {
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
            n = MathHelper.clamp(n, 70, this.world.getDimensionHeight() - 10);
            ub = n;

            for (int yb = -1; yb <= 1; yb++) {
                for (int zb = 1; zb < 3; zb++) {
                    for (int ac = -1; ac < 3; ac++) {
                        int bc = tb + (zb - 1) * wb + yb * xb;
                        int cc = ub + ac;
                        int dc = vb + (zb - 1) * xb - yb * wb;
                        boolean bl = ac < 0;
                        mutable.set(bc, cc, dc);
                        this.world.setBlockState(mutable, bl ? Blocks.OBSIDIAN.defaultState() : Blocks.AIR.defaultState());
                    }
                }
            }
        }

        for (int ec = -1; ec < 3; ec++) {
            for (int fc = -1; fc < 4; fc++) {
                if (ec == -1 || ec == 2 || fc == -1 || fc == 3) {
                    mutable.set(tb + ec * wb, ub + fc, vb + ec * xb);
                    this.world.setBlockState(mutable, Blocks.OBSIDIAN.defaultState(), 3);
                }
            }
        }

        BlockState blockState = PORTAL_BLOCK.defaultState().set(PortalBlock.AXIS, wb == 0 ? Direction.Axis.Z : Direction.Axis.X);

        for (int gc = 0; gc < 2; gc++) {
            for (int hc = 0; hc < 3; hc++) {
                mutable.set(tb + gc * wb, ub + hc, vb + gc * xb);
                this.world.setBlockState(mutable, blockState, 18);
            }
        }

        return true;
    }

    public void tick(long l) {
        if (l % 100L == 0L) {
            long m = l - 300L;
            ObjectIterator<PortalForcer.PortalPos> objectIterator = this.portalCache.values().iterator();

            while (objectIterator.hasNext()) {
                PortalForcer.PortalPos portalPos = objectIterator.next();
                if (portalPos == null || portalPos.lastUseTime < m) {
                    objectIterator.remove();
                }
            }
        }
    }

    public class PortalPos extends BlockPos {
        public long lastUseTime;

        public PortalPos(BlockPos blockPos, long l) {
            super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.lastUseTime = l;
        }
    }
}

