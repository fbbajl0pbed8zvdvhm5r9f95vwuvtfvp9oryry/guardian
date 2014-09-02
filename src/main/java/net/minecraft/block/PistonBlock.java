package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonBlock extends Block {
    public static final DirectionProperty DIRECTION = DirectionProperty.of("facing");
    public static final BooleanProperty EXTENDED = BooleanProperty.of("extended");
    private final boolean sticky;

    public PistonBlock(boolean var1) {
        super(Material.PISTON);
        this.setDefaultState(this.stateManager.getDefaultState().with(DIRECTION, Direction.NORTH).with(EXTENDED, false));
        this.sticky = var1;
        this.setBlockSoundGroup(STONE_SOUND_GROUP);
        this.setStrength(0.5F);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.with(DIRECTION, getDirectionFromEntity(var1, var2, var4)), 2);
        if (!var1.isClient) {
            this.tryMove(var1, var2, var3);
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            this.tryMove(var1, var2, var3);
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient && var1.getBlockEntity(var2) == null) {
            this.tryMove(var1, var2, var3);
        }
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(DIRECTION, getDirectionFromEntity(var1, var2, var8)).with(EXTENDED, false);
    }

    private void tryMove(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(DIRECTION);
        boolean var5 = this.shouldExtend(var1, var2, var4);
        if (var5 && !(Boolean)var3.get(EXTENDED)) {
            if (new PistonHandler(var1, var2, var4, true).calculatePush()) {
                var1.addBlockAction(var2, this, 0, var4.getId());
            }
        } else if (!var5 && (Boolean)var3.get(EXTENDED)) {
            var1.setBlockState(var2, var3.with(EXTENDED, false), 2);
            var1.addBlockAction(var2, this, 1, var4.getId());
        }
    }

    private boolean shouldExtend(World var1, BlockPos var2, Direction var3) {
        for (Direction var7 : Direction.values()) {
            if (var7 != var3 && var1.isEmittingRedstonePower(var2.offset(var7), var7)) {
                return true;
            }
        }

        if (var1.isEmittingRedstonePower(var2, Direction.NORTH)) {
            return true;
        }

        BlockPos var9 = var2.up();

        for (Direction var8 : Direction.values()) {
            if (var8 != Direction.DOWN && var1.isEmittingRedstonePower(var9.offset(var8), var8)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean onEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        Direction var6 = (Direction)var3.get(DIRECTION);
        if (!var1.isClient) {
            boolean var7 = this.shouldExtend(var1, var2, var6);
            if (var7 && var4 == 1) {
                var1.setBlockState(var2, var3.with(EXTENDED, true), 2);
                return false;
            }

            if (!var7 && var4 == 0) {
                return false;
            }
        }

        if (var4 == 0) {
            if (!this.move(var1, var2, var6, true)) {
                return false;
            }

            var1.setBlockState(var2, var3.with(EXTENDED, true), 2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.out", 0.5F, var1.random.nextFloat() * 0.25F + 0.6F);
        } else if (var4 == 1) {
            BlockEntity var13 = var1.getBlockEntity(var2.offset(var6));
            if (var13 instanceof PistonBlockEntity) {
                ((PistonBlockEntity)var13).finish();
            }

            var1.setBlockState(
                var2,
                Blocks.PISTON_EXTENSION
                    .getDefaultState()
                    .with(PistonExtensionBlock.FACING, var6)
                    .with(PistonExtensionBlock.TYPE, this.sticky ? PistonType.STICKY : PistonType.DEFAULT),
                3
            );
            var1.setBlockEntity(var2, PistonExtensionBlock.createPistonEntity(this.stateFromData(var5), var6, false, true));
            if (this.sticky) {
                BlockPos var8 = var2.add(var6.getOffsetX() * 2, var6.getOffsetY() * 2, var6.getOffsetZ() * 2);
                Block var9 = var1.getBlockState(var8).getBlock();
                boolean var10 = false;
                if (var9 == Blocks.PISTON_EXTENSION) {
                    BlockEntity var11 = var1.getBlockEntity(var8);
                    if (var11 instanceof PistonBlockEntity) {
                        PistonBlockEntity var12 = (PistonBlockEntity)var11;
                        if (var12.getFacing() == var6 && var12.isExtending()) {
                            var12.finish();
                            var10 = true;
                        }
                    }
                }

                if (!var10
                    && var9.getMaterial() != Material.AIR
                    && isMovable(var9, var1, var8, var6.getOpposite(), false)
                    && (var9.getPistonInteractionType() == 0 || var9 == Blocks.PISTON || var9 == Blocks.STICKY_PISTON)) {
                    this.move(var1, var2, var6, false);
                }
            } else {
                var1.setAir(var2.offset(var6));
            }

            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.in", 0.5F, var1.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this && (Boolean)var3.get(EXTENDED)) {
            float var4 = 0.25F;
            Direction var5 = (Direction)var3.get(DIRECTION);
            if (var5 != null) {
                switch (var5) {
                    case DOWN:
                        this.setBoundingBox(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case UP:
                        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                        break;
                    case NORTH:
                        this.setBoundingBox(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                        break;
                    case SOUTH:
                        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                        break;
                    case WEST:
                        this.setBoundingBox(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case EAST:
                        this.setBoundingBox(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
                }
            }
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        return super.getCollisionBox(var1, var2, var3);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    public static Direction getDirection(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : Direction.getById(var1);
    }

    public static Direction getDirectionFromEntity(World var0, BlockPos var1, LivingEntity var2) {
        if (MathHelper.abs((float)var2.x - var1.getX()) < 2.0F && MathHelper.abs((float)var2.z - var1.getZ()) < 2.0F) {
            double var3 = var2.y + var2.getEyeHeight();
            if (var3 - var1.getY() > 2.0) {
                return Direction.UP;
            }

            if (var1.getY() - var3 > 0.0) {
                return Direction.DOWN;
            }
        }

        return var2.getHorizontalDirection().getOpposite();
    }

    public static boolean isMovable(Block var0, World var1, BlockPos var2, Direction var3, boolean var4) {
        if (var0 == Blocks.OBSIDIAN) {
            return false;
        }

        if (!var1.getWorldBorder().contains(var2)) {
            return false;
        }

        if (var2.getY() >= 0 && (var3 != Direction.DOWN || var2.getY() != 0)) {
            if (var2.getY() <= var1.getMaxBuildHeight() - 1 && (var3 != Direction.UP || var2.getY() != var1.getMaxBuildHeight() - 1)) {
                if (var0 != Blocks.PISTON && var0 != Blocks.STICKY_PISTON) {
                    if (var0.getStrength(var1, var2) == -1.0F) {
                        return false;
                    }

                    if (var0.getPistonInteractionType() == 2) {
                        return false;
                    }

                    if (var0.getPistonInteractionType() == 1) {
                        if (!var4) {
                            return false;
                        }

                        return true;
                    }
                } else if ((Boolean)var1.getBlockState(var2).get(EXTENDED)) {
                    return false;
                }

                return !(var0 instanceof BlockEntityProvider);
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean move(World var1, BlockPos var2, Direction var3, boolean var4) {
        if (!var4) {
            var1.setAir(var2.offset(var3));
        }

        PistonHandler var5 = new PistonHandler(var1, var2, var3, var4);
        List var6 = var5.getMovedBlocks();
        List var7 = var5.getBrokenBlocks();
        if (!var5.calculatePush()) {
            return false;
        }

        int var8 = var6.size() + var7.size();
        Block[] var9 = new Block[var8];
        Direction var10 = var4 ? var3 : var3.getOpposite();

        for (int var11 = var7.size() - 1; var11 >= 0; var11--) {
            BlockPos var12 = (BlockPos)var7.get(var11);
            Block var13 = var1.getBlockState(var12).getBlock();
            var13.dropAsItem(var1, var12, var1.getBlockState(var12), 0);
            var1.setAir(var12);
            var9[--var8] = var13;
        }

        for (int var16 = var6.size() - 1; var16 >= 0; var16--) {
            BlockPos var18 = (BlockPos)var6.get(var16);
            BlockState var23 = var1.getBlockState(var18);
            Block var14 = var23.getBlock();
            int var15 = var14.getData(var23);
            var1.setAir(var18);
            var18 = var18.offset(var10);
            var1.setBlockState(var18, Blocks.PISTON_EXTENSION.getDefaultState().with(DIRECTION, var3), 4);
            var1.setBlockEntity(var18, PistonExtensionBlock.createPistonEntity(var23, var3, var4, false));
            var9[--var8] = var14;
        }

        BlockPos var17 = var2.offset(var3);
        if (var4) {
            PistonType var20 = this.sticky ? PistonType.STICKY : PistonType.DEFAULT;
            BlockState var24 = Blocks.PISTON_HEAD.getDefaultState().with(PistonHeadBlock.FACING, var3).with(PistonHeadBlock.TYPE, var20);
            BlockState var25 = Blocks.PISTON_EXTENSION
                .getDefaultState()
                .with(PistonExtensionBlock.FACING, var3)
                .with(PistonExtensionBlock.TYPE, this.sticky ? PistonType.STICKY : PistonType.DEFAULT);
            var1.setBlockState(var17, var25, 4);
            var1.setBlockEntity(var17, PistonExtensionBlock.createPistonEntity(var24, var3, true, false));
        }

        for (int var21 = var7.size() - 1; var21 >= 0; var21--) {
            var1.updateNeighborsAlways((BlockPos)var7.get(var21), var9[var8++]);
        }

        for (int var22 = var6.size() - 1; var22 >= 0; var22--) {
            var1.updateNeighborsAlways((BlockPos)var6.get(var22), var9[var8++]);
        }

        if (var4) {
            var1.updateNeighborsAlways(var17, Blocks.PISTON_HEAD);
            var1.updateNeighborsAlways(var2, this);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getRenderState(BlockState var1) {
        return this.getDefaultState().with(DIRECTION, Direction.UP);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(DIRECTION, getDirection(var1)).with(EXTENDED, (var1 & 8) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(DIRECTION)).getId();
        if ((Boolean)var1.get(EXTENDED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, DIRECTION, EXTENDED);
    }
}

