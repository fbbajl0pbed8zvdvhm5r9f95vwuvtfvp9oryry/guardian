package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.FaceShape;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.state.AbstractState;
import net.minecraft.state.State;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_84658683;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.LootContext;

public class BlockState extends AbstractState<Block, BlockState> implements State<BlockState> {
    @Nullable
    private BlockState.C_12358297 f_25355187 = null;
    private final int f_81294256;
    private final boolean f_44773951;

    public BlockState(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
        super(block, immutableMap);
        this.f_81294256 = block.getLight(this);
        this.f_44773951 = block.isCube(this);
    }

    public void m_71620788() {
        if (!this.getBlock().hasDynamicShape()) {
            this.f_25355187 = new BlockState.C_12358297(this);
        }
    }

    public Block getBlock() {
        return this.owner;
    }

    public Material getMaterial() {
        return this.getBlock().getMaterial(this);
    }

    public boolean canSpawn(Entity entity) {
        return this.getBlock().canSpawn(this, entity);
    }

    public boolean propagateSkylight(BlockView blockView, BlockPos blockPos) {
        return this.f_25355187 != null ? this.f_25355187.f_34329535 : this.getBlock().propagatesSkyLight(this, blockView, blockPos);
    }

    public int getOpacity(BlockView blockView, BlockPos blockPos) {
        return this.f_25355187 != null ? this.f_25355187.f_88849139 : this.getBlock().getOpacity(this, blockView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public VoxelShape m_54568982(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.f_25355187 != null && this.f_25355187.f_34311136 != null
            ? this.f_25355187.f_34311136[direction.ordinal()]
            : VoxelShapes.m_92916116(this.getOcclusionShape(blockView, blockPos), direction);
    }

    public int m_60929363(Direction direction, BlockState blockState, BlockView blockView, BlockPos blockPos, BlockPos blockPos2) {
        boolean bl = blockState.hasAmbientOcclusion() && blockState.m_10025167();
        boolean bl2 = this.hasAmbientOcclusion() && this.m_10025167();
        if (bl || bl2) {
            VoxelShape voxelShape = bl ? blockState.getOcclusionShape(blockView, blockPos2) : VoxelShapes.empty();
            VoxelShape voxelShape2 = bl2 ? this.getOcclusionShape(blockView, blockPos) : VoxelShapes.empty();
            if (VoxelShapes.adjacentSidesCoverSquare(voxelShape, voxelShape2, direction)) {
                return blockView.getMaxLight();
            }
        }

        return this.getOpacity(blockView, blockPos);
    }

    public boolean m_10025167() {
        return this.f_44773951;
    }

    public int getLight() {
        return this.f_81294256;
    }

    public boolean isAir() {
        return this.getBlock().isAir(this);
    }

    public boolean usesNeighborLight(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().usesNeighborLight(this, blockView, blockPos);
    }

    public MapColor getMapColor(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMapColor(this, blockView, blockPos);
    }

    public BlockState rotate(BlockRotation blockRotation) {
        return this.getBlock().rotate(this, blockRotation);
    }

    public BlockState mirror(BlockMirror blockMirror) {
        return this.getBlock().mirror(this, blockMirror);
    }

    public boolean isCube(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().blocksAmbientLight(this, blockView, blockPos);
    }

    public RenderType getRenderType() {
        return this.getBlock().getRenderType(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean hasCustomMiningProgress() {
        return this.getBlock().hasCustomMiningProgress(this);
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return this.getBlock().getLightColor(this, blockBiomeView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getAmbientOcclusionLightLevel(this, blockView, blockPos);
    }

    public boolean blocksAmbientLight(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().m_18288584(this, blockView, blockPos);
    }

    public boolean isSolid(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().isSolid(this, blockView, blockPos);
    }

    public boolean isSignalSource() {
        return this.getBlock().isSignalSource(this);
    }

    public int getSignal(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getSignal(this, blockView, blockPos, direction);
    }

    public boolean isAnalogSignalSource() {
        return this.getBlock().isAnalogSignalSource(this);
    }

    public int getAnalogSignal(World world, BlockPos blockPos) {
        return this.getBlock().getAnalogSignal(this, world, blockPos);
    }

    public float getMiningSpeed(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMiningTime(this, blockView, blockPos);
    }

    public float getMiningSpeed(PlayerEntity playerEntity, BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMiningSpeed(this, playerEntity, blockView, blockPos);
    }

    public int getDirectSignal(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getDirectSignal(this, blockView, blockPos, direction);
    }

    public PistonMoveBehavior getPistonMoveBehavior() {
        return this.getBlock().getPistonMoveBehavior(this);
    }

    public boolean isSolidRender(BlockView blockView, BlockPos blockPos) {
        return this.f_25355187 != null ? this.f_25355187.f_72890851 : this.getBlock().isSolidRender(this, blockView, blockPos);
    }

    public boolean hasAmbientOcclusion() {
        return this.f_25355187 != null ? this.f_25355187.f_58348939 : this.getBlock().hasAmbientOcclusion(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldNotRender(BlockState blockState, Direction direction) {
        return this.getBlock().shouldNotRender(this, blockState, direction);
    }

    public VoxelShape getShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getShape(this, blockView, blockPos);
    }

    public VoxelShape getCollisionShape(BlockView blockView, BlockPos blockPos) {
        return this.m_97764628(blockView, blockPos, C_76113457.m_79502571());
    }

    public VoxelShape m_97764628(BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.getBlock().getCollisionShape(this, blockView, blockPos, c_76113457);
    }

    public VoxelShape getOcclusionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOcclusionShape(this, blockView, blockPos);
    }

    public VoxelShape getInteractionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getInteractionShape(this, blockView, blockPos);
    }

    public boolean isFullBlock(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().isFullBlock(this, blockView, blockPos);
    }

    public Vec3d getOffset(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOffset(this, blockView, blockPos);
    }

    public boolean doEvent(World world, BlockPos blockPos, int i, int j) {
        return this.getBlock().doEvent(this, world, blockPos, i, j);
    }

    public void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.getBlock().neighborChanged(this, world, blockPos, block, blockPos2);
    }

    public void updateNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateNeighborShapes(this, worldAccess, blockPos, i);
    }

    public void updateIndirectNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateIndirectNeighborShapes(this, worldAccess, blockPos, i);
    }

    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.getBlock().onAdded(this, world, blockPos, blockState);
    }

    public void onRemoved(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        this.getBlock().onRemoved(this, world, blockPos, blockState, bl);
    }

    public void tick(World world, BlockPos blockPos, Random random) {
        this.getBlock().tick(this, world, blockPos, random);
    }

    public void randomTick(World world, BlockPos blockPos, Random random) {
        this.getBlock().randomTick(this, world, blockPos, random);
    }

    public void onEntityCollision(World world, BlockPos blockPos, Entity entity) {
        this.getBlock().onEntityCollision(this, world, blockPos, entity);
    }

    public void handleSpecialDrops(World world, BlockPos blockPos, ItemStack itemStack) {
        this.getBlock().handleSpecialDrops(this, world, blockPos, itemStack);
    }

    public List<ItemStack> getDropItems(LootContext.Builder builder) {
        return this.getBlock().getDropItems(this, builder);
    }

    public boolean use(
        World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        return this.getBlock().use(this, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
    }

    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.getBlock().startMining(this, world, blockPos, playerEntity);
    }

    public boolean isViewBlocking(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().m_20883305(this, blockView, blockPos);
    }

    public FaceShape getFaceShape(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getFaceShape(blockView, this, blockPos, direction);
    }

    public BlockState updateShape(Direction direction, BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2) {
        return this.getBlock().updateShape(this, direction, blockState, worldAccess, blockPos, blockPos2);
    }

    public boolean canWalkThrough(BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return this.getBlock().canWalkThrough(this, blockView, blockPos, entityNavigationType);
    }

    public boolean canBeReplaced(BlockPlaceContext blockPlaceContext) {
        return this.getBlock().canBeReplaced(this, blockPlaceContext);
    }

    public boolean canSurvive(WorldView worldView, BlockPos blockPos) {
        return this.getBlock().canBePlaced(this, worldView, blockPos);
    }

    public boolean needsPostProcessing(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().needsPostProcessing(this, blockView, blockPos);
    }

    public boolean is(Tag<Block> tag) {
        return this.getBlock().is(tag);
    }

    public FluidState getFluidState() {
        return this.getBlock().getFluidState(this);
    }

    public boolean ticksRandomly() {
        return this.getBlock().ticksRandomly(this);
    }

    @Environment(EnvType.CLIENT)
    public long getSeed(BlockPos blockPos) {
        return this.getBlock().getSeed(this, blockPos);
    }

    public BlockSounds m_40112543() {
        return this.getBlock().getSounds(this);
    }

    public static <T> Dynamic<T> m_12177257(DynamicOps<T> dynamicOps, BlockState blockState) {
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = blockState.values();
        T object;
        if (immutableMap.isEmpty()) {
            object = dynamicOps.createMap(
                ImmutableMap.of(dynamicOps.createString("Name"), dynamicOps.createString(Registry.BLOCK.getKey(blockState.getBlock()).toString()))
            );
        } else {
            object = dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("Name"),
                    dynamicOps.createString(Registry.BLOCK.getKey(blockState.getBlock()).toString()),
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

    public static <T> BlockState m_49083147(Dynamic<T> dynamic) {
        Block block = Registry.BLOCK.getOrDefault(new Identifier(dynamic.getElement("Name").flatMap(dynamic.getOps()::getStringValue).orElse("minecraft:air")));
        Optional<Map<Dynamic<T>, Dynamic<T>>> optional = dynamic.get("Properties").flatMap(Dynamic::getMapValues);
        BlockState blockState = block.defaultState();
        if (optional.isPresent()) {
            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();

            for (Entry<Dynamic<T>, Dynamic<T>> entry : optional.get().entrySet()) {
                String string = entry.getKey().getStringValue().orElse("");
                Property<?> property = stateDefinition.getProperty(string);
                if (property != null) {
                    blockState = State.m_43912076(blockState, property, string, dynamic.toString(), entry.getValue().getStringValue().orElse(""));
                }
            }
        }

        return blockState;
    }

    static final class C_12358297 {
        private static final Direction[] f_35633726 = Direction.values();
        private final boolean f_58348939;
        private final boolean f_72890851;
        private final boolean f_34329535;
        private final int f_88849139;
        private final VoxelShape[] f_34311136;

        private C_12358297(BlockState blockState) {
            Block block = blockState.getBlock();
            this.f_58348939 = block.hasAmbientOcclusion(blockState);
            this.f_72890851 = block.isSolidRender(blockState, C_84658683.INSTANCE, BlockPos.ORIGIN);
            this.f_34329535 = block.propagatesSkyLight(blockState, C_84658683.INSTANCE, BlockPos.ORIGIN);
            this.f_88849139 = block.getOpacity(blockState, C_84658683.INSTANCE, BlockPos.ORIGIN);
            if (!blockState.hasAmbientOcclusion()) {
                this.f_34311136 = null;
            } else {
                this.f_34311136 = new VoxelShape[f_35633726.length];
                VoxelShape voxelShape = block.getOcclusionShape(blockState, C_84658683.INSTANCE, BlockPos.ORIGIN);

                for (Direction direction : f_35633726) {
                    this.f_34311136[direction.ordinal()] = VoxelShapes.m_92916116(voxelShape, direction);
                }
            }
        }
    }
}

