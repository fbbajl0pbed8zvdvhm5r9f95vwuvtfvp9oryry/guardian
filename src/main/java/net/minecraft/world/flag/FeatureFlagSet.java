package net.minecraft.world.flag;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import javax.annotation.Nullable;

public final class FeatureFlagSet {
    private static final FeatureFlagSet EMPTY = new FeatureFlagSet((FeatureFlagUniverse)null, 0L);
    public static final int MAX_CONTAINER_SIZE = 64;
    @Nullable
    private final FeatureFlagUniverse universe;
    private final long mask;

    private FeatureFlagSet(@Nullable FeatureFlagUniverse featureFlagUniverse, long l) {
        this.universe = featureFlagUniverse;
        this.mask = l;
    }

    static FeatureFlagSet create(FeatureFlagUniverse featureFlagUniverse, Collection<FeatureFlag> collection) {
        if (collection.isEmpty()) {
            return EMPTY;
        } else {
            long l = computeMask(featureFlagUniverse, 0L, collection);
            return new FeatureFlagSet(featureFlagUniverse, l);
        }
    }

    public static FeatureFlagSet of() {
        return EMPTY;
    }

    public static FeatureFlagSet of(FeatureFlag featureFlag) {
        return new FeatureFlagSet(featureFlag.universe, featureFlag.mask);
    }

    public static FeatureFlagSet of(FeatureFlag featureFlag, FeatureFlag... featureFlags) {
        long l = featureFlags.length == 0 ? featureFlag.mask : computeMask(featureFlag.universe, featureFlag.mask, Arrays.asList(featureFlags));
        return new FeatureFlagSet(featureFlag.universe, l);
    }

    private static long computeMask(FeatureFlagUniverse featureFlagUniverse, long l, Iterable<FeatureFlag> iterable) {
        FeatureFlag featureFlag;
        for(Iterator var4 = iterable.iterator(); var4.hasNext(); l |= featureFlag.mask) {
            featureFlag = (FeatureFlag)var4.next();
            if (featureFlagUniverse != featureFlag.universe) {
                throw new IllegalStateException("Mismatched feature universe, expected '" + featureFlagUniverse + "', but got '" + featureFlag.universe + "'");
            }
        }

        return l;
    }

    public boolean contains(FeatureFlag featureFlag) {
        if (this.universe != featureFlag.universe) {
            return false;
        } else {
            return (this.mask & featureFlag.mask) != 0L;
        }
    }

    public boolean isSubsetOf(FeatureFlagSet featureFlagSet) {
        if (this.universe == null) {
            return true;
        } else if (this.universe != featureFlagSet.universe) {
            return false;
        } else {
            return (this.mask & ~featureFlagSet.mask) == 0L;
        }
    }

    public FeatureFlagSet join(FeatureFlagSet featureFlagSet) {
        if (this.universe == null) {
            return featureFlagSet;
        } else if (featureFlagSet.universe == null) {
            return this;
        } else if (this.universe != featureFlagSet.universe) {
            throw new IllegalArgumentException("Mismatched set elements: '" + this.universe + "' != '" + featureFlagSet.universe + "'");
        } else {
            return new FeatureFlagSet(this.universe, this.mask | featureFlagSet.mask);
        }
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof FeatureFlagSet) {
                FeatureFlagSet featureFlagSet = (FeatureFlagSet)object;
                if (this.universe == featureFlagSet.universe && this.mask == featureFlagSet.mask) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return (int)HashCommon.mix(this.mask);
    }
}

