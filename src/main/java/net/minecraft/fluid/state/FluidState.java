package net.minecraft.fluid.state;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.resource.Identifier;
import net.minecraft.state.State;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.tag.Tag;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public interface FluidState extends State<FluidState> {
    Fluid getFluid();

    default boolean isSource() {
        return this.getFluid().isSource(this);
    }

    default boolean isEmpty() {
        return this.getFluid().isEmpty();
    }

    default float getHeight(BlockView blockView, BlockPos blockPos) {
        return this.getFluid().getHeight(this, blockView, blockPos);
    }

    default float m_10879879() {
        return this.getFluid().m_78356736(this);
    }

    default int getLevel() {
        return this.getFluid().getLevel(this);
    }

    @Environment(EnvType.CLIENT)
    default boolean shouldRenderBackwardUpFace(BlockView blockView, BlockPos blockPos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos blockPos2 = blockPos.add(i, 0, j);
                FluidState fluidState = blockView.getFluidState(blockPos2);
                if (!fluidState.getFluid().is(this.getFluid()) && !blockView.getBlockState(blockPos2).isSolidRender(blockView, blockPos2)) {
                    return true;
                }
            }
        }

        return false;
    }

    default void tick(World world, BlockPos blockPos) {
        this.getFluid().tick(world, blockPos, this);
    }

    default boolean ticksRandomly() {
        return this.getFluid().ticksRandomly();
    }

    @Environment(EnvType.CLIENT)
    default void randomDisplayTick(World world, BlockPos blockPos, Random random) {
        this.getFluid().randomDisplayTick(world, blockPos, this, random);
    }

    default void randomTick(World world, BlockPos blockPos, Random random) {
        this.getFluid().randomTick(world, blockPos, this, random);
    }

    default Vec3d getFlow(BlockView blockView, BlockPos blockPos) {
        return this.getFluid().getFlow(blockView, blockPos, this);
    }

    default BlockState getLegacyBlockState() {
        return this.getFluid().getLegacyBlockState(this);
    }

    default boolean is(Tag<Fluid> tag) {
        return this.getFluid().is(tag);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    default ParticleOptions getDripParticle() {
        return this.getFluid().getDripParticle();
    }

    @Environment(EnvType.CLIENT)
    default BlockLayer getRenderLayer() {
        return this.getFluid().getRenderLayer();
    }

    default float getBlastResistance() {
        return this.getFluid().getBlastResistance();
    }

    default boolean canBeReplaced(BlockView blockView, BlockPos blockPos, Fluid fluid, Direction direction) {
        return this.getFluid().canBeReplaced(this, blockView, blockPos, fluid, direction);
    }

    static <T> Dynamic<T> m_84130962(DynamicOps<T> dynamicOps, FluidState fluidState) {
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = fluidState.values();
        T object;
        if (immutableMap.isEmpty()) {
            object = dynamicOps.createMap(
                ImmutableMap.of(dynamicOps.createString("Name"), dynamicOps.createString(Registry.FLUID.getKey(fluidState.getFluid()).toString()))
            );
        } else {
            object = dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("Name"),
                    dynamicOps.createString(Registry.FLUID.getKey(fluidState.getFluid()).toString()),
                    dynamicOps.createString("Properties"),
                    dynamicOps.createMap(
                        immutableMap.entrySet()
                            .stream()
                            .map(
                                entry -> Pair.of(
                                    dynamicOps.createString(entry.getKey().getName()),
                                    dynamicOps.createString(State.m_99650571(entry.getKey(), entry.getValue()))
                                )
                            )
                            .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
                    )
                )
            );
        }

        return new Dynamic<>(dynamicOps, object);
    }

    static <T> FluidState m_81908934(Dynamic<T> dynamic) {
        Fluid fluid = Registry.FLUID
            .getOrDefault(new Identifier(dynamic.getElement("Name").flatMap(dynamic.getOps()::getStringValue).orElse("minecraft:empty")));
        Map<String, String> map = dynamic.get("Properties").asMap(dynamicx -> dynamicx.asString(""), dynamicx -> dynamicx.asString(""));
        FluidState fluidState = fluid.defaultState();
        StateDefinition<Fluid, FluidState> stateDefinition = fluid.stateDefinition();

        for (Entry<String, String> entry : map.entrySet()) {
            String string = entry.getKey();
            Property<?> property = stateDefinition.getProperty(string);
            if (property != null) {
                fluidState = State.m_43912076(fluidState, property, string, dynamic.toString(), entry.getValue());
            }
        }

        return fluidState;
    }

    default VoxelShape m_67091619(BlockView blockView, BlockPos blockPos) {
        return this.getFluid().m_42859791(this, blockView, blockPos);
    }
}

