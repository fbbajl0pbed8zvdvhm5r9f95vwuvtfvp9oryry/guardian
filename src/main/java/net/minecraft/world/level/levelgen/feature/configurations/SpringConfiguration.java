package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class SpringConfiguration implements FeatureConfiguration {
    public final FluidState state;
    public final boolean requiresBlockBelow;
    public final int rockCount;
    public final int holeCount;
    public final Set<Block> validBlocks;

    public SpringConfiguration(FluidState fluidState, boolean bl, int i, int j, Set<Block> set) {
        this.state = fluidState;
        this.requiresBlockBelow = bl;
        this.rockCount = i;
        this.holeCount = j;
        this.validBlocks = set;
    }

    public <T> Dynamic<T> serialize(DynamicOps<T> dynamicOps) {
        Object var10004 = dynamicOps.createString("state");
        Object var10005 = FluidState.serialize(dynamicOps, this.state).getValue();
        Object var10006 = dynamicOps.createString("requires_block_below");
        Object var10007 = dynamicOps.createBoolean(this.requiresBlockBelow);
        Object var10008 = dynamicOps.createString("rock_count");
        Object var10009 = dynamicOps.createInt(this.rockCount);
        Object var10010 = dynamicOps.createString("hole_count");
        Object var10011 = dynamicOps.createInt(this.holeCount);
        Object var10012 = dynamicOps.createString("valid_blocks");
        Stream var10014 = this.validBlocks.stream();
        DefaultedRegistry var10015 = Registry.BLOCK;
        var10015.getClass();
        var10014 = var10014.map(var10015::getKey).map(ResourceLocation::toString);
        dynamicOps.getClass();
        return new Dynamic(dynamicOps, dynamicOps.createMap(ImmutableMap.of(var10004, var10005, var10006, var10007, var10008, var10009, var10010, var10011, var10012, dynamicOps.createList(var10014.map(dynamicOps::createString)))));
    }

    public static <T> SpringConfiguration deserialize(Dynamic<T> dynamic) {
        return new SpringConfiguration((FluidState)dynamic.get("state").map(FluidState::deserialize).orElse(Fluids.EMPTY.defaultFluidState()), dynamic.get("requires_block_below").asBoolean(true), dynamic.get("rock_count").asInt(4), dynamic.get("hole_count").asInt(1), ImmutableSet.copyOf((Collection)dynamic.get("valid_blocks").asList((dynamicx) -> {
            return (Block)Registry.BLOCK.get(new ResourceLocation(dynamicx.asString("minecraft:air")));
        })));
    }
}

