package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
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

public class LeverBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "off_ceil_e",
        "off_wall_e",
        "off_wall_w",
        "off_wall_s",
        "off_wall_n",
        "off_floor_n",
        "off_floor_e",
        "off_ceil_n",
        "on_ceil_e",
        "on_wall_e",
        "on_wall_w",
        "on_wall_s",
        "on_wall_n",
        "on_floor_n",
        "on_floor_e",
        "on_ceil_n"
    );
    public static final EnumProperty FACING = EnumProperty.of("facing", LeverBlock__Facing.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");

    protected LeverBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.DOWN ? Blocks.COBBLESTONE.getSprite(var1) : this.sprite;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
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
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP && World.hasSolidTop(var1, var2.down()) ? true : var1.getBlock(var2.offset(var3.getOpposite())).isSolid();
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.east()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.north()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.south()).isSolid()) {
            return true;
        } else {
            return World.hasSolidTop(var1, var2.down()) ? true : var1.getBlock(var2.up()).isSolid();
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        int var9 = var8 & 8;
        var8 &= 7;
        byte var11 = -1;
        if (var3 == Direction.DOWN && var1.getBlock(var2.up()).isSolid()) {
            var11 = 0;
        }

        if (var3 == Direction.UP && World.hasSolidTop(var1, var2.down())) {
            var11 = 5;
        }

        if (var3 == Direction.NORTH && var1.getBlock(var2.south()).isSolid()) {
            var11 = 4;
        }

        if (var3 == Direction.SOUTH && var1.getBlock(var2.north()).isSolid()) {
            var11 = 3;
        }

        if (var3 == Direction.WEST && var1.getBlock(var2.east()).isSolid()) {
            var11 = 2;
        }

        if (var3 == Direction.EAST && var1.getBlock(var2.west()).isSolid()) {
            var11 = 1;
        }

        return var11 + var9;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = var1.getBlockMetadata(var2);
        int var6 = var5 & 7;
        int var7 = var5 & 8;
        if (var6 == getMetadataUnpowered(Direction.UP)) {
            if ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.setBlockMetadata(var2, 5 | var7, 2);
            } else {
                var1.setBlockMetadata(var2, 6 | var7, 2);
            }
        } else if (var6 == getMetadataUnpowered(Direction.DOWN)) {
            if ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.setBlockMetadata(var2, 7 | var7, 2);
            } else {
                var1.setBlockMetadata(var2, 0 | var7, 2);
            }
        }
    }

    public static int getMetadataUnpowered(Direction var0) {
        switch (var0) {
            case DOWN:
                return 0;
            case UP:
                return 5;
            case NORTH:
                return 4;
            case SOUTH:
                return 3;
            case WEST:
                return 2;
            case EAST:
                return 1;
            default:
                return -1;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (this.canSurviveOrBreak(var1, var2)) {
            int var4 = var1.getBlockMetadata(var2) & 7;
            boolean var5 = false;
            if (!var1.getBlock(var2.west()).isSolid() && var4 == 1) {
                var5 = true;
            }

            if (!var1.getBlock(var2.east()).isSolid() && var4 == 2) {
                var5 = true;
            }

            if (!var1.getBlock(var2.north()).isSolid() && var4 == 3) {
                var5 = true;
            }

            if (!var1.getBlock(var2.south()).isSolid() && var4 == 4) {
                var5 = true;
            }

            if (!World.hasSolidTop(var1, var2.down()) && var4 == 5) {
                var5 = true;
            }

            if (!World.hasSolidTop(var1, var2.down()) && var4 == 6) {
                var5 = true;
            }

            if (!var1.getBlock(var2.up()).isSolid() && var4 == 0) {
                var5 = true;
            }

            if (!var1.getBlock(var2.up()).isSolid() && var4 == 7) {
                var5 = true;
            }

            if (var5) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 7;
        float var4 = 0.1875F;
        if (var3 == 1) {
            this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 2) {
            this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 3) {
            this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (var3 == 4) {
            this.setShape(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        } else if (var3 == 5 || var3 == 6) {
            var4 = 0.25F;
            this.setShape(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, 0.6F, 0.5F + var4);
        } else if (var3 == 0 || var3 == 7) {
            var4 = 0.25F;
            this.setShape(0.5F - var4, 0.4F, 0.5F - var4, 0.5F + var4, 1.0F, 0.5F + var4);
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 7;
        int var10 = 8 - (var8 & 8);
        var1.setBlockMetadata(var2, var9 + var10, 3);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var10 > 0 ? 0.6F : 0.5F);
        var1.updateNeighbors(var2, this);
        if (var9 == 1) {
            var1.updateNeighbors(var2.west(), this);
        } else if (var9 == 2) {
            var1.updateNeighbors(var2.east(), this);
        } else if (var9 == 3) {
            var1.updateNeighbors(var2.north(), this);
        } else if (var9 == 4) {
            var1.updateNeighbors(var2.south(), this);
        } else if (var9 == 5 || var9 == 6) {
            var1.updateNeighbors(var2.down(), this);
        } else if (var9 == 0 || var9 == 7) {
            var1.updateNeighbors(var2.up(), this);
        }

        return true;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if ((var4 & 8) > 0) {
            var1.updateNeighbors(var2, this);
            int var5 = var4 & 7;
            if (var5 == 1) {
                var1.updateNeighbors(var2.west(), this);
            } else if (var5 == 2) {
                var1.updateNeighbors(var2.east(), this);
            } else if (var5 == 3) {
                var1.updateNeighbors(var2.north(), this);
            } else if (var5 == 4) {
                var1.updateNeighbors(var2.south(), this);
            } else if (var5 == 5 || var5 == 6) {
                var1.updateNeighbors(var2.down(), this);
            } else if (var5 == 0 || var5 == 7) {
                var1.updateNeighbors(var2.up(), this);
            }
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            return 0;
        } else {
            int var5 = var4 & 7;
            if (var5 == 0 && var3 == Direction.DOWN) {
                return 15;
            } else if (var5 == 7 && var3 == Direction.DOWN) {
                return 15;
            } else if (var5 == 6 && var3 == Direction.UP) {
                return 15;
            } else if (var5 == 5 && var3 == Direction.UP) {
                return 15;
            } else if (var5 == 4 && var3 == Direction.NORTH) {
                return 15;
            } else if (var5 == 3 && var3 == Direction.SOUTH) {
                return 15;
            } else if (var5 == 2 && var3 == Direction.WEST) {
                return 15;
            } else {
                return var5 == 1 && var3 == Direction.EAST ? 15 : 0;
            }
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, LeverBlock__Facing.byId(var3 & 7));
        var4.put(POWERED, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((LeverBlock__Facing)var1.get(FACING)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }
}

