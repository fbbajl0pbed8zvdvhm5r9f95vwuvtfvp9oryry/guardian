package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.state.AbstractState;
import net.minecraft.state.State;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_1379403;
import net.minecraft.unmapped.C_2273071;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.LootContext;

public class BlockState extends AbstractState<Block, BlockState> implements State<BlockState> {
    @Nullable
    private BlockState.C_1470089 f_0343748;
    private final int f_1199729;
    private final boolean f_9316971;

    public BlockState(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
        super(block, immutableMap);
        this.f_1199729 = block.getLight(this);
        this.f_9316971 = block.isCube(this);
    }

    public void m_5906754() {
        if (!this.getBlock().hasDynamicShape()) {
            this.f_0343748 = new BlockState.C_1470089(this);
        }
    }

    public Block getBlock() {
        return this.owner;
    }

    public Material getMaterial() {
        return this.getBlock().getMaterial(this);
    }

    public boolean canSpawn(BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return this.getBlock().canSpawn(this, blockView, blockPos, entityType);
    }

    public boolean propagateSkylight(BlockView blockView, BlockPos blockPos) {
        return this.f_0343748 != null ? this.f_0343748.f_9848353 : this.getBlock().propagatesSkyLight(this, blockView, blockPos);
    }

    public int getOpacity(BlockView blockView, BlockPos blockPos) {
        return this.f_0343748 != null ? this.f_0343748.f_9167663 : this.getBlock().getOpacity(this, blockView, blockPos);
    }

    public VoxelShape m_3883488(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.f_0343748 != null && this.f_0343748.f_2594345 != null
            ? this.f_0343748.f_2594345[direction.ordinal()]
            : VoxelShapes.m_9908529(this.getOcclusionShape(blockView, blockPos), direction);
    }

    public boolean m_7669660() {
        return this.f_0343748 == null || this.f_0343748.f_3476036;
    }

    public boolean m_5284400() {
        return this.f_9316971;
    }

    public int getLight() {
        return this.f_1199729;
    }

    public boolean isAir() {
        return this.getBlock().isAir(this);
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

    @Environment(EnvType.CLIENT)
    public boolean hasCustomMiningProgress() {
        return this.getBlock().hasCustomMiningProgress(this);
    }

    public RenderType getRenderType() {
        return this.getBlock().getRenderType(this);
    }

    public boolean isSolid(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().isSolid(this, blockView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return this.getBlock().getLightColor(this, blockBiomeView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getAmbientOcclusionLightLevel(this, blockView, blockPos);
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
        return this.f_0343748 != null ? this.f_0343748.f_8147274 : this.getBlock().isSolidRender(this, blockView, blockPos);
    }

    public boolean hasAmbientOcclusion() {
        return this.f_0343748 != null ? this.f_0343748.f_4280625 : this.getBlock().hasAmbientOcclusion(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldNotRender(BlockState blockState, Direction direction) {
        return this.getBlock().shouldNotRender(this, blockState, direction);
    }

    public VoxelShape m_7006476(BlockView blockView, BlockPos blockPos) {
        return this.getShape(blockView, blockPos, C_2273071.m_3265165());
    }

    public VoxelShape getShape(BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.getBlock().getShape(this, blockView, blockPos, c_2273071);
    }

    public VoxelShape getCollisionShape(BlockView blockView, BlockPos blockPos) {
        return this.f_0343748 != null ? this.f_0343748.f_0781972 : this.m_5027221(blockView, blockPos, C_2273071.m_3265165());
    }

    public VoxelShape m_5027221(BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
        return this.getBlock().getCollisionShape(this, blockView, blockPos, c_2273071);
    }

    public VoxelShape getOcclusionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOcclusionShape(this, blockView, blockPos);
    }

    public VoxelShape getInteractionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getInteractionShape(this, blockView, blockPos);
    }

    public final boolean isFullBlock(BlockView blockView, BlockPos blockPos, Entity entity) {
        return Block.isFaceFull(this.m_5027221(blockView, blockPos, C_2273071.m_5299361(entity)), Direction.UP);
    }

    public Vec3d getOffset(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOffset(this, blockView, blockPos);
    }

    public boolean doEvent(World world, BlockPos blockPos, int i, int j) {
        return this.getBlock().doEvent(this, world, blockPos, i, j);
    }

    public void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        this.getBlock().neighborChanged(this, world, blockPos, block, blockPos2, bl);
    }

    public void updateNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateNeighborShapes(this, worldAccess, blockPos, i);
    }

    public void updateIndirectNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateIndirectNeighborShapes(this, worldAccess, blockPos, i);
    }

    public void onAdded(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        this.getBlock().onAdded(this, world, blockPos, blockState, bl);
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

    public boolean use(World world, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        return this.getBlock().use(this, world, blockHitResult.getPos(), playerEntity, interactionHand, blockHitResult);
    }

    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.getBlock().startMining(this, world, blockPos, playerEntity);
    }

    public boolean isViewBlocking(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().m_9148842(this, blockView, blockPos);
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

    @Nullable
    public NamedMenuProvider m_6834596(World world, BlockPos blockPos) {
        return this.getBlock().m_3798062(this, world, blockPos);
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

    public BlockSounds m_2759403() {
        return this.getBlock().getSounds(this);
    }

    @Environment(EnvType.CLIENT)
    public long getSeed(BlockPos blockPos) {
        return this.getBlock().getSeed(this, blockPos);
    }

    public void m_0298882(World world, BlockState blockState, BlockHitResult blockHitResult, Entity entity) {
        this.getBlock().m_0997328(world, blockState, blockHitResult, entity);
    }

    public boolean m_7924424(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.f_0343748 != null ? this.f_0343748.f_6946263[direction.ordinal()] : Block.m_2291999(this, blockView, blockPos, direction);
    }

    public boolean m_5000366(BlockView blockView, BlockPos blockPos) {
        return this.f_0343748 != null ? this.f_0343748.f_3331174 : Block.isShapeFullBlock(this.getCollisionShape(blockView, blockPos));
    }

    public static <T> Dynamic<T> m_0532093(DynamicOps<T> dynamicOps, BlockState blockState) {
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
                                    dynamicOps.createString(State.m_5455144(entry.getKey(), entry.getValue()))
                                )
                            )
                            .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
                    )
                )
            );
        }

        return new Dynamic<>(dynamicOps, object);
    }

    public static <T> BlockState m_3594061(Dynamic<T> dynamic) {
        Block block = Registry.BLOCK.getOrDefault(new Identifier(dynamic.getElement("Name").flatMap(dynamic.getOps()::getStringValue).orElse("minecraft:air")));
        Map<String, String> map = dynamic.get("Properties").asMap(dynamicx -> dynamicx.asString(""), dynamicx -> dynamicx.asString(""));
        BlockState blockState = block.defaultState();
        StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();

        for (Entry<String, String> entry : map.entrySet()) {
            String string = entry.getKey();
            Property<?> property = stateDefinition.getProperty(string);
            if (property != null) {
                blockState = State.m_8419292(blockState, property, string, dynamic.toString(), entry.getValue());
            }
        }

        return blockState;
    }

    static final class C_1470089 {
        private static final Direction[] f_1517694 = Direction.values();
        private final boolean f_4280625;
        private final boolean f_8147274;
        private final boolean f_9848353;
        private final int f_9167663;
        private final VoxelShape[] f_2594345;
        private final VoxelShape f_0781972;
        private final boolean f_3476036;
        private final boolean[] f_6946263;
        private final boolean f_3331174;

        private C_1470089(BlockState blockState) {
            Block block = blockState.getBlock();
            this.f_4280625 = block.hasAmbientOcclusion(blockState);
            this.f_8147274 = block.isSolidRender(blockState, C_1379403.f_4875439, BlockPos.ORIGIN);
            this.f_9848353 = block.propagatesSkyLight(blockState, C_1379403.f_4875439, BlockPos.ORIGIN);
            this.f_9167663 = block.getOpacity(blockState, C_1379403.f_4875439, BlockPos.ORIGIN);
            if (!blockState.hasAmbientOcclusion()) {
                this.f_2594345 = null;
            } else {
                this.f_2594345 = new VoxelShape[f_1517694.length];
                VoxelShape voxelShape = block.getOcclusionShape(blockState, C_1379403.f_4875439, BlockPos.ORIGIN);

                for (Direction direction : f_1517694) {
                    this.f_2594345[direction.ordinal()] = VoxelShapes.m_9908529(voxelShape, direction);
                }
            }

            this.f_0781972 = block.getCollisionShape(blockState, C_1379403.f_4875439, BlockPos.ORIGIN, C_2273071.m_3265165());
            this.f_3476036 = Arrays.stream(Direction.Axis.values()).anyMatch(axis -> this.f_0781972.min(axis) < 0.0 || this.f_0781972.max(axis) > 1.0);
            this.f_6946263 = new boolean[6];

            for (Direction direction2 : f_1517694) {
                this.f_6946263[direction2.ordinal()] = Block.m_2291999(blockState, C_1379403.f_4875439, BlockPos.ORIGIN, direction2);
            }

            this.f_3331174 = Block.isShapeFullBlock(blockState.getCollisionShape(C_1379403.f_4875439, BlockPos.ORIGIN));
        }
    }
}

