package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SkullBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = FacingBlock.FACING;
    public static final BooleanProperty NODROP = BooleanProperty.of("nodrop");
    private static final Predicate<BlockPointer> WITHER_SKULL_PREDICATE = new Predicate<BlockPointer>() {
        public boolean apply(@Nullable BlockPointer blockPointer) {
            return blockPointer.getState() != null
                && blockPointer.getState().getBlock() == Blocks.SKULL
                && blockPointer.getBlockEntity() instanceof SkullBlockEntity
                && ((SkullBlockEntity)blockPointer.getBlockEntity()).getType() == 1;
        }
    };
    protected static final Box FLOOR_SHAPE = new Box(0.25, 0.0, 0.25, 0.75, 0.5, 0.75);
    protected static final Box NORTH_SHAPE = new Box(0.25, 0.25, 0.5, 0.75, 0.75, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.25, 0.25, 0.0, 0.75, 0.75, 0.5);
    protected static final Box WEST_SHAPE = new Box(0.5, 0.25, 0.25, 1.0, 0.75, 0.75);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.25, 0.25, 0.5, 0.75, 0.75);
    private BlockPattern basePattern;
    private BlockPattern pattern;

    protected SkullBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(NODROP, false));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return I18n.translate("tile.skull.skeleton.name");
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case UP:
            default:
                return FLOOR_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing()).set(NODROP, false);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new SkullBlockEntity();
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        int i = 0;
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SkullBlockEntity) {
            i = ((SkullBlockEntity)blockEntity).getType();
        }

        return new ItemStack(Items.SKULL, 1, i);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (playerEntity.abilities.creativeMode) {
            blockState = blockState.set(NODROP, true);
            world.setBlockState(blockPos, blockState, 4);
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            if (!blockState.get(NODROP)) {
                BlockEntity blockEntity = world.getBlockEntity(blockPos);
                if (blockEntity instanceof SkullBlockEntity) {
                    SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity;
                    ItemStack itemStack = this.getPickItem(world, blockPos, blockState);
                    if (skullBlockEntity.getType() == 3 && skullBlockEntity.getProfile() != null) {
                        itemStack.setNbt(new NbtCompound());
                        NbtCompound nbtCompound = new NbtCompound();
                        NbtUtils.writeProfile(nbtCompound, skullBlockEntity.getProfile());
                        itemStack.getNbt().put("SkullOwner", nbtCompound);
                    }

                    dropItem(world, blockPos, itemStack);
                }
            }

            super.onRemoved(world, blockPos, blockState);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.SKULL;
    }

    public boolean canSpawn(World world, BlockPos blockPos, ItemStack itemStack) {
        return itemStack.getMetadata() == 1 && blockPos.getY() >= 2 && world.getDifficulty() != Difficulty.PEACEFUL && !world.isClient
            ? this.getBasePattern().find(world, blockPos) != null
            : false;
    }

    public void trySpawn(World world, BlockPos blockPos, SkullBlockEntity skullBlockEntity) {
        if (skullBlockEntity.getType() == 1 && blockPos.getY() >= 2 && world.getDifficulty() != Difficulty.PEACEFUL && !world.isClient) {
            BlockPattern blockPattern = this.getPattern();
            BlockPattern.Match match = blockPattern.find(world, blockPos);
            if (match != null) {
                for (int i = 0; i < 3; i++) {
                    BlockPointer blockPointer = match.getBlock(i, 0, 0);
                    world.setBlockState(blockPointer.getPos(), blockPointer.getState().set(NODROP, true), 2);
                }

                for (int j = 0; j < blockPattern.getHeight(); j++) {
                    for (int k = 0; k < blockPattern.getWidth(); k++) {
                        BlockPointer blockPointer2 = match.getBlock(j, k, 0);
                        world.setBlockState(blockPointer2.getPos(), Blocks.AIR.defaultState(), 2);
                    }
                }

                BlockPos blockPos2 = match.getBlock(1, 0, 0).getPos();
                WitherEntity witherEntity = new WitherEntity(world);
                BlockPos blockPos3 = match.getBlock(1, 2, 0).getPos();
                witherEntity.setPositionAndAngles(
                    blockPos3.getX() + 0.5,
                    blockPos3.getY() + 0.55,
                    blockPos3.getZ() + 0.5,
                    match.getForward().getAxis() == Direction.Axis.X ? 0.0F : 90.0F,
                    0.0F
                );
                witherEntity.bodyYaw = match.getForward().getAxis() == Direction.Axis.X ? 0.0F : 90.0F;
                witherEntity.onSummoned();

                for (ServerPlayerEntity serverPlayerEntity : world.getEntitiesOfType(ServerPlayerEntity.class, witherEntity.getShape().expand(50.0))) {
                    CriterionTriggers.SUMMONED_ENTITY.run(serverPlayerEntity, witherEntity);
                }

                world.addEntity(witherEntity);

                for (int l = 0; l < 120; l++) {
                    world.addParticle(
                        ParticleTypes.ITEM_SNOWBALL,
                        blockPos2.getX() + world.random.nextDouble(),
                        blockPos2.getY() - 2 + world.random.nextDouble() * 3.9,
                        blockPos2.getZ() + world.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                for (int m = 0; m < blockPattern.getHeight(); m++) {
                    for (int n = 0; n < blockPattern.getWidth(); n++) {
                        BlockPointer blockPointer3 = match.getBlock(m, n, 0);
                        world.onBlockChanged(blockPointer3.getPos(), Blocks.AIR, false);
                    }
                }
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byId(i & 7)).set(NODROP, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(NODROP)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, NODROP);
    }

    protected BlockPattern getBasePattern() {
        if (this.basePattern == null) {
            this.basePattern = BlockPatternBuilder.start()
                .aisle("   ", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return this.basePattern;
    }

    protected BlockPattern getPattern() {
        if (this.pattern == null) {
            this.pattern = BlockPatternBuilder.start()
                .aisle("^^^", "###", "~#~")
                .with('#', BlockPointer.hasState(BlockStatePredicate.of(Blocks.SOUL_SAND)))
                .with('^', WITHER_SKULL_PREDICATE)
                .with('~', BlockPointer.hasState(MaterialPredicate.of(Material.AIR)))
                .build();
        }

        return this.pattern;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

