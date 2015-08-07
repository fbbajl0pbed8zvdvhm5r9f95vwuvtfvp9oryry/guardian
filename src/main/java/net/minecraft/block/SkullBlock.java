package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.stat.achievement.Achievements;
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
        public boolean apply(BlockPointer blockPointer) {
            return blockPointer.getState() != null
                && blockPointer.getState().getBlock() == Blocks.SKULL
                && blockPointer.getBlockEntity() instanceof SkullBlockEntity
                && ((SkullBlockEntity)blockPointer.getBlockEntity()).getType() == 1;
        }
    };
    private BlockPattern basePattern;
    private BlockPattern pattern;

    protected SkullBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(NODROP, false));
        this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
    }

    @Override
    public String getName() {
        return I18n.translate("tile.skull.skeleton.name");
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(worldView.getBlockState(blockPos));
    }

    private void updateShape(BlockState blockState) {
        switch ((Direction)blockState.get(FACING)) {
            case UP:
            default:
                this.setShape(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case NORTH:
                this.setShape(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case SOUTH:
                this.setShape(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case WEST:
                this.setShape(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case EAST:
                this.setShape(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        this.updateShape(blockState);
        return super.getCollisionShape(world, blockPos, blockState);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing()).set(NODROP, false);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new SkullBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World world, BlockPos blockPos) {
        return Items.SKULL;
    }

    @Override
    public int getPickItemMetadata(World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        return blockEntity instanceof SkullBlockEntity ? ((SkullBlockEntity)blockEntity).getType() : super.getPickItemMetadata(world, blockPos);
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
                    ItemStack itemStack = new ItemStack(Items.SKULL, 1, this.getPickItemMetadata(world, blockPos));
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

                for (PlayerEntity playerEntity : world.getEntitiesOfType(PlayerEntity.class, witherEntity.getShape().grown(50.0, 50.0, 50.0))) {
                    playerEntity.incrementStat(Achievements.SUMMON_WITHER);
                }

                world.addEntity(witherEntity);

                for (int l = 0; l < 120; l++) {
                    world.addParticle(
                        ParticleType.SNOWBALL,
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
                        world.onBlockChanged(blockPointer3.getPos(), Blocks.AIR);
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
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING)));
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
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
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
                .with('~', BlockPointer.hasState(BlockStatePredicate.of(Blocks.AIR)))
                .build();
        }

        return this.pattern;
    }
}

