package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

class MatchingFluidsPredicate extends StateTestingPredicate {
    private final List<Fluid> fluids;
    public static final Codec<MatchingFluidsPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return stateTestingCodec(instance).and((App)Registry.FLUID.byNameCodec().listOf().fieldOf("fluids").forGetter((matchingFluidsPredicate) -> {
            return matchingFluidsPredicate.fluids;
        })).apply(instance, (BiFunction)(MatchingFluidsPredicate::new));
    });

    public MatchingFluidsPredicate(Vec3i vec3i, List<Fluid> list) {
        super(vec3i);
        this.fluids = list;
    }

    protected boolean test(BlockState blockState) {
        return this.fluids.contains(blockState.getFluidState().getType());
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_FLUIDS;
    }
}

