package net.minecraft.fluid;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.fluid.state.FluidStateImpl;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.state.StateDefinition;
import net.minecraft.tag.Tag;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class Fluid {
    private static final Identifier EMPTY_KEY = new Identifier("empty");
    public static final DefaultedIdRegistry<Identifier, Fluid> REGISTRY = new DefaultedIdRegistry<>(EMPTY_KEY);
    public static final Id2ObjectBiMap<FluidState> STATE_REGISTRY = new Id2ObjectBiMap<>();
    protected final StateDefinition<Fluid, FluidState> stateDefinition;
    private FluidState defaultState;

    protected Fluid() {
        StateDefinition.Builder<Fluid, FluidState> builder = new StateDefinition.Builder<>(this);
        this.buildStateDefinition(builder);
        this.stateDefinition = builder.build(FluidStateImpl::new);
        this.setDefaultState(this.stateDefinition.any());
    }

    protected void buildStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
    }

    public StateDefinition<Fluid, FluidState> stateDefinition() {
        return this.stateDefinition;
    }

    protected final void setDefaultState(FluidState fluidState) {
        this.defaultState = fluidState;
    }

    public final FluidState defaultState() {
        return this.defaultState;
    }

    @Environment(EnvType.CLIENT)
    protected abstract BlockLayer getRenderLayer();

    public abstract Item asItem();

    protected void tick(World world, BlockPos blockPos, FluidState fluidState) {
    }

    @Environment(EnvType.CLIENT)
    protected void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    protected void randomTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    protected abstract boolean canBeReplaced(FluidState fluidState, Fluid fluid, Direction direction);

    @Nullable
    @Environment(EnvType.CLIENT)
    protected ParticleOptions getDripParticle() {
        return null;
    }

    protected abstract Vec3d getFlow(WorldView worldView, BlockPos blockPos, FluidState fluidState);

    public abstract int getTickRate(WorldView worldView);

    protected boolean ticksRandomly() {
        return false;
    }

    protected boolean isEmpty() {
        return false;
    }

    protected abstract float getBlastResistance();

    public abstract float getHeight(FluidState fluidState);

    protected abstract BlockState getLegacyBlockState(FluidState fluidState);

    public abstract boolean isSource(FluidState fluidState);

    public abstract int getLevel(FluidState fluidState);

    public boolean is(Fluid fluid) {
        return fluid == this;
    }

    public boolean is(Tag<Fluid> tag) {
        return tag.contains(this);
    }

    public static void init() {
        register(EMPTY_KEY, new EmptyFluid());
        register("flowing_water", new WaterFluid.Flowing());
        register("water", new WaterFluid.Source());
        register("flowing_lava", new LavaFluid.Flowing());
        register("lava", new LavaFluid.Source());
        REGISTRY.validate();

        for (Fluid fluid : REGISTRY) {
            for (FluidState fluidState : fluid.stateDefinition().all()) {
                STATE_REGISTRY.put(fluidState);
            }
        }
    }

    private static void register(String string, Fluid fluid) {
        register(new Identifier(string), fluid);
    }

    private static void register(Identifier identifier, Fluid fluid) {
        REGISTRY.put(identifier, fluid);
    }
}

