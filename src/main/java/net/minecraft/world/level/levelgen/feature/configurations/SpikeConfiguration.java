package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;

public class SpikeConfiguration implements FeatureConfiguration {
    private final boolean crystalInvulnerable;
    private final List<SpikeFeature.EndSpike> spikes;
    @Nullable
    private final BlockPos crystalBeamTarget;

    public SpikeConfiguration(boolean bl, List<SpikeFeature.EndSpike> list, @Nullable BlockPos blockPos) {
        this.crystalInvulnerable = bl;
        this.spikes = list;
        this.crystalBeamTarget = blockPos;
    }

    public <T> Dynamic<T> serialize(DynamicOps<T> dynamicOps) {
        Dynamic var10000 = new Dynamic;
        Object var10004 = dynamicOps.createString("crystalInvulnerable");
        Object var10005 = dynamicOps.createBoolean(this.crystalInvulnerable);
        Object var10006 = dynamicOps.createString("spikes");
        Object var10007 = dynamicOps.createList(this.spikes.stream().map((endSpike) -> {
            return endSpike.serialize(dynamicOps).getValue();
        }));
        Object var10008 = dynamicOps.createString("crystalBeamTarget");
        Object var10009;
        if (this.crystalBeamTarget == null) {
            var10009 = dynamicOps.createList(Stream.empty());
        } else {
            IntStream var10010 = IntStream.of(new int[]{this.crystalBeamTarget.getX(), this.crystalBeamTarget.getY(), this.crystalBeamTarget.getZ()});
            dynamicOps.getClass();
            var10009 = dynamicOps.createList(var10010.mapToObj(dynamicOps::createInt));
        }

        var10000.<init>(dynamicOps, dynamicOps.createMap(ImmutableMap.of(var10004, var10005, var10006, var10007, var10008, var10009)));
        return var10000;
    }

    public static <T> SpikeConfiguration deserialize(Dynamic<T> dynamic) {
        List<SpikeFeature.EndSpike> list = dynamic.get("spikes").asList(SpikeFeature.EndSpike::deserialize);
        List<Integer> list2 = dynamic.get("crystalBeamTarget").asList((dynamicx) -> {
            return dynamicx.asInt(0);
        });
        BlockPos blockPos2;
        if (list2.size() == 3) {
            blockPos2 = new BlockPos((Integer)list2.get(0), (Integer)list2.get(1), (Integer)list2.get(2));
        } else {
            blockPos2 = null;
        }

        return new SpikeConfiguration(dynamic.get("crystalInvulnerable").asBoolean(false), list, blockPos2);
    }

    public boolean isCrystalInvulnerable() {
        return this.crystalInvulnerable;
    }

    public List<SpikeFeature.EndSpike> getSpikes() {
        return this.spikes;
    }

    @Nullable
    public BlockPos getCrystalBeamTarget() {
        return this.crystalBeamTarget;
    }
}

