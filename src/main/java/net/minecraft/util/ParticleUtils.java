package net.minecraft.util;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ParticleUtils {
    public static void spawnParticlesOnBlockFaces(Level level, BlockPos pos, ParticleOptions particle, IntProvider count) {
        for (Direction direction : Direction.values()) {
            spawnParticlesOnBlockFace(level, pos, particle, count, direction, () -> getRandomSpeedRanges(level.random), 0.55);
        }
    }

    public static void spawnParticlesOnBlockFace(
        Level level, BlockPos pos, ParticleOptions particle, IntProvider count, Direction direction, Supplier<Vec3> speedSupplier, double d
    ) {
        int i = count.sample(level.random);

        for (int j = 0; j < i; j++) {
            spawnParticleOnFace(level, pos, direction, particle, speedSupplier.get(), d);
        }
    }

    private static Vec3 getRandomSpeedRanges(RandomSource random) {
        return new Vec3(Mth.nextDouble(random, -0.5, 0.5), Mth.nextDouble(random, -0.5, 0.5), Mth.nextDouble(random, -0.5, 0.5));
    }

    public static void spawnParticlesAlongAxis(Direction.Axis axis, Level level, BlockPos pos, double d, ParticleOptions particle, UniformInt count) {
        Vec3 vec3 = Vec3.atCenterOf(pos);
        boolean bl = axis == Direction.Axis.X;
        boolean bl2 = axis == Direction.Axis.Y;
        boolean bl3 = axis == Direction.Axis.Z;
        int i = count.sample(level.random);

        for (int j = 0; j < i; j++) {
            double e = vec3.x + Mth.nextDouble(level.random, -1.0, 1.0) * (bl ? 0.5 : d);
            double f = vec3.y + Mth.nextDouble(level.random, -1.0, 1.0) * (bl2 ? 0.5 : d);
            double g = vec3.z + Mth.nextDouble(level.random, -1.0, 1.0) * (bl3 ? 0.5 : d);
            double h = bl ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            double k = bl2 ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            double l = bl3 ? Mth.nextDouble(level.random, -1.0, 1.0) : 0.0;
            level.addParticle(particle, e, f, g, h, k, l);
        }
    }

    public static void spawnParticleOnFace(Level level, BlockPos pos, Direction direction, ParticleOptions particle, Vec3 speed, double d) {
        Vec3 vec3 = Vec3.atCenterOf(pos);
        int i = direction.getStepX();
        int j = direction.getStepY();
        int k = direction.getStepZ();
        double e = vec3.x + (i == 0 ? Mth.nextDouble(level.random, -0.5, 0.5) : i * d);
        double f = vec3.y + (j == 0 ? Mth.nextDouble(level.random, -0.5, 0.5) : j * d);
        double g = vec3.z + (k == 0 ? Mth.nextDouble(level.random, -0.5, 0.5) : k * d);
        double h = i == 0 ? speed.x() : 0.0;
        double l = j == 0 ? speed.y() : 0.0;
        double m = k == 0 ? speed.z() : 0.0;
        level.addParticle(particle, e, f, g, h, l, m);
    }

    public static void spawnParticleBelow(Level level, BlockPos pos, RandomSource random, ParticleOptions particle) {
        double d = pos.getX() + random.nextDouble();
        double e = pos.getY() - 0.05;
        double f = pos.getZ() + random.nextDouble();
        level.addParticle(particle, d, e, f, 0.0, 0.0, 0.0);
    }
}

