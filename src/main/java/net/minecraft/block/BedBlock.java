package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biomes;

public class BedBlock extends HorizontalFacingBlock implements BlockEntityProvider {
    public static final EnumProperty<BedBlock.Part> PART = EnumProperty.of("part", BedBlock.Part.class);
    public static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.5625, 1.0);

    public BedBlock() {
        super(Material.WOOL);
        this.setDefaultState(this.stateDefinition.any().set(PART, BedBlock.Part.FOOT).set(OCCUPIED, false));
        this.hasBlockEntity = true;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(PART) == BedBlock.Part.FOOT) {
            BlockEntity blockEntity = worldView.getBlockEntity(blockPos);
            if (blockEntity instanceof BedBlockEntity) {
                DyeColor dyeColor = ((BedBlockEntity)blockEntity).getColor();
                return MapColor.of(dyeColor);
            }
        }

        return MapColor.WEB;
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        if (blockState.get(PART) != BedBlock.Part.HEAD) {
            blockPos = blockPos.offset(blockState.get(FACING));
            blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() != this) {
                return true;
            }
        }

        if (world.dimension.hasSpawnPoint() && world.getBiome(blockPos) != Biomes.HELL) {
            if (blockState.get(OCCUPIED)) {
                PlayerEntity playerEntity2 = this.getOccupant(world, blockPos);
                if (playerEntity2 != null) {
                    playerEntity.addMessage(new TranslatableText("tile.bed.occupied"), true);
                    return true;
                }

                blockState = blockState.set(OCCUPIED, false);
                world.setBlockState(blockPos, blockState, 4);
            }

            PlayerEntity.SleepAllowedStatus sleepAllowedStatus = playerEntity.trySleep(blockPos);
            if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.OK) {
                blockState = blockState.set(OCCUPIED, true);
                world.setBlockState(blockPos, blockState, 4);
                return true;
            }

            if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                playerEntity.addMessage(new TranslatableText("tile.bed.noSleep"), true);
            } else if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.NOT_SAFE) {
                playerEntity.addMessage(new TranslatableText("tile.bed.notSafe"), true);
            } else if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.TOO_FAR_AWAY) {
                playerEntity.addMessage(new TranslatableText("tile.bed.tooFarAway"), true);
            }

            return true;
        } else {
            world.removeBlock(blockPos);
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            if (world.getBlockState(blockPos2).getBlock() == this) {
                world.removeBlock(blockPos2);
            }

            world.explode(null, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 5.0F, true, true);
            return true;
        }
    }

    @Nullable
    private PlayerEntity getOccupant(World world, BlockPos blockPos) {
        for (PlayerEntity playerEntity : world.players) {
            if (playerEntity.isSleeping() && playerEntity.sleepingPos.equals(blockPos)) {
                return playerEntity;
            }
        }

        return null;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        super.onFallenOn(world, blockPos, entity, f * 0.5F);
    }

    @Override
    public void beforeCollision(World world, Entity entity) {
        if (entity.isSneaking()) {
            super.beforeCollision(world, entity);
        } else if (entity.velocityY < 0.0) {
            entity.velocityY = -entity.velocityY * 0.66F;
            if (!(entity instanceof LivingEntity)) {
                entity.velocityY *= 0.8;
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        Direction direction = blockState.get(FACING);
        if (blockState.get(PART) == BedBlock.Part.FOOT) {
            if (world.getBlockState(blockPos.offset(direction)).getBlock() != this) {
                world.removeBlock(blockPos);
            }
        } else if (world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock() != this) {
            if (!world.isClient) {
                this.dropItems(world, blockPos, blockState, 0);
            }

            world.removeBlock(blockPos);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return blockState.get(PART) == BedBlock.Part.FOOT ? Items.AIR : Items.BED;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Nullable
    public static BlockPos getSpawnPoint(World world, BlockPos blockPos, int i) {
        Direction direction = world.getBlockState(blockPos).get(FACING);
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();

        for (int m = 0; m <= 1; m++) {
            int n = j - direction.getOffsetX() * m - 1;
            int o = l - direction.getOffsetZ() * m - 1;
            int p = n + 2;
            int q = o + 2;

            for (int r = n; r <= p; r++) {
                for (int s = o; s <= q; s++) {
                    BlockPos blockPos2 = new BlockPos(r, k, s);
                    if (isValidSpawnPos(world, blockPos2)) {
                        if (i <= 0) {
                            return blockPos2;
                        }

                        i--;
                    }
                }
            }
        }

        return null;
    }

    protected static boolean isValidSpawnPos(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock()
            && !world.getBlockState(blockPos).getMaterial().isSolid()
            && !world.getBlockState(blockPos.up()).getMaterial().isSolid();
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (blockState.get(PART) == BedBlock.Part.HEAD) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            DyeColor dyeColor = blockEntity instanceof BedBlockEntity ? ((BedBlockEntity)blockEntity).getColor() : DyeColor.RED;
            dropItem(world, blockPos, new ItemStack(Items.BED, 1, dyeColor.getId()));
        }
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        BlockPos blockPos2 = blockPos;
        if (blockState.get(PART) == BedBlock.Part.FOOT) {
            blockPos2 = blockPos.offset(blockState.get(FACING));
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos2);
        DyeColor dyeColor = blockEntity instanceof BedBlockEntity ? ((BedBlockEntity)blockEntity).getColor() : DyeColor.RED;
        return new ItemStack(Items.BED, 1, dyeColor.getId());
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (playerEntity.abilities.creativeMode && blockState.get(PART) == BedBlock.Part.FOOT) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING));
            if (world.getBlockState(blockPos2).getBlock() == this) {
                world.removeBlock(blockPos2);
            }
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (blockState.get(PART) == BedBlock.Part.HEAD && blockEntity instanceof BedBlockEntity) {
            BedBlockEntity bedBlockEntity = (BedBlockEntity)blockEntity;
            ItemStack itemStack2 = bedBlockEntity.getDropItem();
            dropItem(world, blockPos, itemStack2);
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, null, itemStack);
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        world.removeBlockEntity(blockPos);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byIdHorizontal(i);
        return (i & 8) > 0
            ? this.defaultState().set(PART, BedBlock.Part.HEAD).set(FACING, direction).set(OCCUPIED, (i & 4) > 0)
            : this.defaultState().set(PART, BedBlock.Part.FOOT).set(FACING, direction);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(PART) == BedBlock.Part.FOOT) {
            BlockState blockState2 = worldView.getBlockState(blockPos.offset(blockState.get(FACING)));
            if (blockState2.getBlock() == this) {
                blockState = blockState.set(OCCUPIED, blockState2.get(OCCUPIED));
            }
        }

        return blockState;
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
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(PART) == BedBlock.Part.HEAD) {
            i |= 8;
            if (blockState.get(OCCUPIED)) {
                i |= 4;
            }
        }

        return i;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, PART, OCCUPIED);
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new BedBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    public static boolean isHead(int i) {
        return (i & 8) != 0;
    }

    public enum Part implements StringSerializable {
        HEAD("head"),
        FOOT("foot");

        private final String key;

        Part(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

