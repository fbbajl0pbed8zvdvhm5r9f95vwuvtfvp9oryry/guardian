package net.minecraft.server.world;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_04366906;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PortalForcer {
    private static final Logger f_59679905 = LogManager.getLogger();
    private static final PortalBlock PORTAL_BLOCK = (PortalBlock)Blocks.NETHER_PORTAL;
    private final ServerWorld world;
    private final Random random;
    private final Map<C_04366906, PortalForcer.PortalPos> f_38771593 = Maps.newHashMapWithExpectedSize(4096);
    private final Object2LongMap<C_04366906> portalCache = new Object2LongOpenHashMap<>();

    public PortalForcer(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.random = new Random(serverWorld.getSeed());
    }

    public boolean findNetherPortal(Entity entity, float f) {
        Vec3d vec3d = entity.getLastPortalOffset();
        Direction direction = entity.getLastPortalFacing();
        Pair<Vec3d, Pair<Vec3d, Integer>> pair = this.m_24057900(
            new BlockPos(entity), entity.m_94091929(), direction, vec3d.x, vec3d.y, entity instanceof PlayerEntity
        );
        if (pair == null) {
            return false;
        }

        Vec3d vec3d2 = pair.getFirst();
        Vec3d vec3d3 = pair.getSecond().getFirst();
        entity.m_28162558(vec3d3);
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
    public Pair<Vec3d, Pair<Vec3d, Integer>> m_24057900(BlockPos blockPos, Vec3d vec3d, Direction direction, double d, double e, boolean bl) {
        int i = 128;
        boolean bl2 = true;
        BlockPos blockPos2 = null;
        C_04366906 c_04366906 = new C_04366906(blockPos);
        if (!bl && this.portalCache.containsKey(c_04366906)) {
            return null;
        }

        PortalForcer.PortalPos portalPos = this.f_38771593.get(c_04366906);
        if (portalPos != null) {
            blockPos2 = portalPos.f_81494230;
            portalPos.lastUseTime = this.world.getTime();
            bl2 = false;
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
            long l = this.world.getTime() + 300L;
            this.portalCache.put(c_04366906, l);
            return null;
        }

        if (bl2) {
            this.f_38771593.put(c_04366906, new PortalForcer.PortalPos(blockPos2, this.world.getTime()));
            f_59679905.debug("Adding nether portal ticket for {}:{}", this.world.getDimension()::getType, () -> c_04366906);
            this.world.getChunkSource().m_94955033(C_61669465.PORTAL, c_04366906.m_82403038(), 3, c_04366906);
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

    public void m_38355725(long l) {
        if (l % 100L == 0L) {
            this.tick(l);
            this.m_34025866(l);
        }
    }

    private void tick(long l) {
        LongIterator longIterator = this.portalCache.values().iterator();

        while (longIterator.hasNext()) {
            long m = longIterator.nextLong();
            if (m <= l) {
                longIterator.remove();
            }
        }
    }

    private void m_34025866(long l) {
        long m = l - 300L;
        Iterator<Entry<C_04366906, PortalForcer.PortalPos>> iterator = this.f_38771593.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<C_04366906, PortalForcer.PortalPos> entry = iterator.next();
            PortalForcer.PortalPos portalPos = entry.getValue();
            if (portalPos == null || portalPos.lastUseTime < m) {
                C_04366906 c_04366906 = entry.getKey();
                f_59679905.debug("Removing nether portal ticket for {}:{}", this.world.getDimension()::getType, () -> c_04366906);
                this.world.getChunkSource().m_81147796(C_61669465.PORTAL, c_04366906.m_82403038(), 3, c_04366906);
                iterator.remove();
            }
        }
    }

    public class PortalPos {
        public final BlockPos f_81494230;
        public long lastUseTime;

        public PortalPos(BlockPos blockPos, long l) {
            this.f_81494230 = blockPos;
            this.lastUseTime = l;
        }
    }
}

