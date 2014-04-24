package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonBaseBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "inventory",
        "down",
        "up",
        "north",
        "south",
        "west",
        "east",
        "extended_down",
        "extended_up",
        "extended_north",
        "extended_south",
        "extended_west",
        "extended_east"
    );
    private static final DirectionProperty FACING = DirectionProperty.of("facing");
    private static final BooleanProperty EXTENDED = BooleanProperty.of("extended");
    private final boolean sticky;
    @Environment(EnvType.CLIENT)
    private Sprite pistonInnerSprite;
    @Environment(EnvType.CLIENT)
    private Sprite pistonBottomSprite;
    @Environment(EnvType.CLIENT)
    private Sprite pistonTopSprite;

    public PistonBaseBlock(boolean var1) {
        super(Material.PISTON);
        this.sticky = var1;
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    public Sprite getTopSprite() {
        return this.pistonTopSprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.NORTH) {
            return this.pistonTopSprite;
        } else if (var1 == Direction.SOUTH) {
            return this.pistonBottomSprite;
        } else {
            return var1 == Direction.UP ? this.pistonInnerSprite : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprites(String var0) {
        if (var0.equals("piston_side")) {
            return Blocks.PISTON.sprite;
        } else if (var0.equals("piston_top_normal")) {
            return Blocks.PISTON.pistonTopSprite;
        } else if (var0.equals("piston_top_sticky")) {
            return Blocks.STICKY_PISTON.pistonTopSprite;
        } else {
            return var0.equals("piston_inner") ? Blocks.PISTON.pistonInnerSprite : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("piston_side");
        this.pistonTopSprite = var1.registerSprite(this.sticky ? "piston_top_sticky" : "piston_top_normal");
        this.pistonInnerSprite = var1.registerSprite("piston_inner");
        this.pistonBottomSprite = var1.registerSprite("piston_bottom");
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        return false;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = getFacingForPlacement(var1, var2, var3).getId();
        var1.setBlockMetadata(var2, var5, 2);
        if (!var1.isClient) {
            this.checkExtended(var1, var2);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            this.checkExtended(var1, var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (!var1.isClient && var1.getBlockEntity(var2) == null) {
            this.checkExtended(var1, var2);
        }
    }

    private void checkExtended(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        Direction var4 = getFacing(var3);
        if (var4 != null) {
            boolean var5 = this.shouldExtend(var1, var2, var4);
            if (var5 && !isExtended(var3)) {
                if (canExtend(var1, var2, var4)) {
                    var1.addBlockEvent(var2, this, 0, var4.getId());
                }
            } else if (!var5 && isExtended(var3)) {
                var1.setBlockMetadata(var2, var4.getId(), 2);
                var1.addBlockEvent(var2, this, 1, var4.getId());
            }
        }
    }

    private boolean shouldExtend(World var1, BlockPos var2, Direction var3) {
        if (var3 != Direction.DOWN && var1.hasSignal(var2.down(), Direction.DOWN)) {
            return true;
        } else if (var3 != Direction.UP && var1.hasSignal(var2.up(), Direction.UP)) {
            return true;
        } else if (var3 != Direction.NORTH && var1.hasSignal(var2.north(), Direction.NORTH)) {
            return true;
        } else if (var3 != Direction.SOUTH && var1.hasSignal(var2.south(), Direction.SOUTH)) {
            return true;
        } else if (var3 != Direction.EAST && var1.hasSignal(var2.east(), Direction.EAST)) {
            return true;
        } else if (var3 != Direction.WEST && var1.hasSignal(var2.west(), Direction.WEST)) {
            return true;
        } else if (var1.hasSignal(var2, Direction.NORTH)) {
            return true;
        } else {
            BlockPos var4 = var2.up();
            if (var1.hasSignal(var4.up(), Direction.UP)) {
                return true;
            } else if (var1.hasSignal(var4.north(), Direction.NORTH)) {
                return true;
            } else if (var1.hasSignal(var4.south(), Direction.SOUTH)) {
                return true;
            } else {
                return var1.hasSignal(var4.west(), Direction.WEST) ? true : var1.hasSignal(var4.east(), Direction.EAST);
            }
        }
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, int var3, int var4) {
        Direction var5 = Direction.byId(var4);
        if (!var1.isClient) {
            boolean var6 = this.shouldExtend(var1, var2, var5);
            if (var6 && var3 == 1) {
                var1.setBlockMetadata(var2, var4 | 8, 2);
                return false;
            }

            if (!var6 && var3 == 0) {
                return false;
            }
        }

        if (var3 == 0) {
            if (!this.push(var1, var2, var5)) {
                return false;
            }

            var1.setBlockMetadata(var2, var4 | 8, 2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.out", 0.5F, var1.random.nextFloat() * 0.25F + 0.6F);
        } else if (var3 == 1) {
            BlockEntity var13 = var1.getBlockEntity(var2.offset(var5));
            if (var13 instanceof MovingBlockEntity) {
                ((MovingBlockEntity)var13).finish();
            }

            var1.setBlockWithMetadata(var2, Blocks.MOVING_BLOCK, var4, 3);
            var1.setBlockEntity(var2, MovingBlock.createMovingBlockEntity(this, var4, var5, false, true));
            if (this.sticky) {
                BlockPos var7 = var2.add(var5.getOffsetX() * 2, var5.getOffsetY() * 2, var5.getOffsetZ() * 2);
                Block var8 = var1.getBlock(var7);
                int var9 = var1.getBlockMetadata(var7);
                boolean var10 = false;
                if (var8 == Blocks.MOVING_BLOCK) {
                    BlockEntity var11 = var1.getBlockEntity(var7);
                    if (var11 instanceof MovingBlockEntity) {
                        MovingBlockEntity var12 = (MovingBlockEntity)var11;
                        if (var12.getFacing() == var5 && var12.isExtending()) {
                            var12.finish();
                            var8 = var12.getMovedBlock();
                            var9 = var12.getBlockMetadata();
                            var10 = true;
                        }
                    }
                }

                if (var10
                    || var8.getMaterial() == Material.AIR
                    || !canMoveBlock(var8, var1, var7, false)
                    || var8.getPistonMoveBehavior() != 0 && var8 != Blocks.PISTON && var8 != Blocks.STICKY_PISTON) {
                    if (!var10) {
                        var1.removeBlock(var2.offset(var5));
                    }
                } else {
                    var2 = var2.offset(var5);
                    var1.setBlockWithMetadata(var2, Blocks.MOVING_BLOCK, var9, 3);
                    var1.setBlockEntity(var2, MovingBlock.createMovingBlockEntity(var8, var9, var5, false, false));
                    var1.removeBlock(var7);
                }
            } else {
                var1.removeBlock(var2.offset(var5));
            }

            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "tile.piston.in", 0.5F, var1.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (isExtended(var3)) {
            float var4 = 0.25F;
            Direction var5 = getFacing(var3);
            if (var5 != null) {
                switch (var5) {
                    case DOWN:
                        this.setShape(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case UP:
                        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                        break;
                    case NORTH:
                        this.setShape(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                        break;
                    case SOUTH:
                        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                        break;
                    case WEST:
                        this.setShape(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                        break;
                    case EAST:
                        this.setShape(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
                }
            }
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    public static Direction getFacing(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : Direction.byId(var1);
    }

    public static boolean isExtended(int var0) {
        return (var0 & 8) != 0;
    }

    public static Direction getFacingForPlacement(World var0, BlockPos var1, LivingEntity var2) {
        if (MathHelper.abs((float)var2.x - var1.getX()) < 2.0F && MathHelper.abs((float)var2.z - var1.getZ()) < 2.0F) {
            double var3 = var2.y + var2.getEyeHeight();
            if (var3 - var1.getY() > 2.0) {
                return Direction.UP;
            }

            if (var1.getY() - var3 > 0.0) {
                return Direction.DOWN;
            }
        }

        return var2.getHorizontalFacing().getOpposite();
    }

    private static boolean canMoveBlock(Block var0, World var1, BlockPos var2, boolean var3) {
        if (var0 == Blocks.OBSIDIAN) {
            return false;
        }

        if (var0 != Blocks.PISTON && var0 != Blocks.STICKY_PISTON) {
            if (var0.getMiningTime(var1, var2) == -1.0F) {
                return false;
            }

            if (var0.getPistonMoveBehavior() == 2) {
                return false;
            }

            if (var0.getPistonMoveBehavior() == 1) {
                if (!var3) {
                    return false;
                }

                return true;
            }
        } else if (isExtended(var1.getBlockMetadata(var2))) {
            return false;
        }

        return !(var0 instanceof BlockEntityProvider);
    }

    private static boolean canExtend(World var0, BlockPos var1, Direction var2) {
        BlockPos var3 = var1.offset(var2);

        for (int var4 = 0; var4 < 13; var4++) {
            if (var3.getY() <= 0 || var3.getY() >= 255) {
                return false;
            }

            Block var5 = var0.getBlock(var3);
            if (var5.getMaterial() != Material.AIR) {
                if (!canMoveBlock(var5, var0, var3, true)) {
                    return false;
                }

                if (var5.getPistonMoveBehavior() != 1) {
                    if (var4 == 12) {
                        return false;
                    }

                    var3 = var3.offset(var2);
                    continue;
                }
            }
            break;
        }

        return true;
    }

    private boolean push(World var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        int var5 = 0;

        while (var5 < 13) {
            if (var4.getY() <= 0 || var4.getY() >= 255) {
                return false;
            }

            Block var6 = var1.getBlock(var4);
            if (var6.getMaterial() == Material.AIR) {
                break;
            }

            if (!canMoveBlock(var6, var1, var4, true)) {
                return false;
            }

            if (var6.getPistonMoveBehavior() != 1) {
                if (var5 == 12) {
                    return false;
                }

                var4 = var4.offset(var3);
                var5++;
            } else {
                var6.dropItems(var1, var4, var1.getBlockMetadata(var4), 0);
                var1.removeBlock(var4);
                break;
            }
        }

        BlockPos var12 = var4;
        int var13 = 0;
        Block[] var7 = new Block[13];

        while (!var4.equals(var2)) {
            BlockPos var8 = var4.offset(var3.getOpposite());
            Block var9 = var1.getBlock(var8);
            int var10 = var1.getBlockMetadata(var8);
            if (var9 == this && var8.equals(var2)) {
                var1.setBlockWithMetadata(var4, Blocks.MOVING_BLOCK, var3.getId() | (this.sticky ? 8 : 0), 4);
                var1.setBlockEntity(var4, MovingBlock.createMovingBlockEntity(Blocks.PISTON_HEAD, var3.getId() | (this.sticky ? 8 : 0), var3, true, false));
            } else {
                var1.setBlockWithMetadata(var4, Blocks.MOVING_BLOCK, var10, 4);
                var1.setBlockEntity(var4, MovingBlock.createMovingBlockEntity(var9, var10, var3, true, false));
            }

            var7[var13++] = var9;
            var4 = var8;
        }

        var4 = var12;
        var13 = 0;

        while (!var4.equals(var2)) {
            BlockPos var15 = var4.offset(var3.getOpposite());
            var1.updateNeighbors(var15, var7[var13++]);
            var4 = var15;
        }

        return true;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, EXTENDED);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return Direction.UP.getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(EXTENDED, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(EXTENDED)) {
            var2 |= 8;
        }

        return var2;
    }
}

