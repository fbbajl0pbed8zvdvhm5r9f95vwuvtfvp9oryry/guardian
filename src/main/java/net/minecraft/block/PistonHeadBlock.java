package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "down", "up", "north", "south", "west", "east", "sticky_down", "sticky_up", "sticky_north", "sticky_south", "sticky_west", "sticky_east"
    );
    private static final DirectionProperty FACING = DirectionProperty.of("facing");
    private static final EnumProperty TYPE = EnumProperty.of("type", PistonHeadBlock__Type.class);
    @Environment(EnvType.CLIENT)
    private Sprite forcedSprite;

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
    }

    @Environment(EnvType.CLIENT)
    public void setForcedSprite(Sprite var1) {
        this.forcedSprite = var1;
    }

    @Environment(EnvType.CLIENT)
    public void clearForcedSprite() {
        this.forcedSprite = null;
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode) {
            Direction var5 = getFacing(var3);
            if (var5 != null) {
                BlockPos var6 = var2.offset(var5.getOpposite());
                Block var7 = var1.getBlock(var6);
                if (var7 == Blocks.PISTON || var7 == Blocks.STICKY_PISTON) {
                    var1.removeBlock(var6);
                }
            }
        }

        super.beforeMinedByPlayer(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        super.onRemoved(var1, var2, var3, var4);
        Direction var5 = getFacing(var4);
        if (var5 != null) {
            Direction var6 = var5.getOpposite();
            var2 = var2.offset(var6);
            Block var7 = var1.getBlock(var2);
            if (var7 == Blocks.PISTON || var7 == Blocks.STICKY_PISTON) {
                var4 = var1.getBlockMetadata(var2);
                if (PistonBaseBlock.isExtended(var4)) {
                    var7.dropItems(var1, var2, var4, 0);
                    var1.removeBlock(var2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.NORTH) {
            if (this.forcedSprite != null) {
                return this.forcedSprite;
            } else {
                return (var2 & 8) != 0 ? PistonBaseBlock.getSprites("piston_top_sticky") : PistonBaseBlock.getSprites("piston_top_normal");
            }
        } else if (var1 == Direction.WEST) {
            return PistonBaseBlock.getSprites("piston_side");
        } else {
            return var1 == Direction.SOUTH ? PistonBaseBlock.getSprites("piston_top_normal") : PistonBaseBlock.getSprites("piston_top_normal");
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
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
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return false;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        int var6 = var1.getBlockMetadata(var2);
        float var7 = 0.25F;
        float var8 = 0.375F;
        float var9 = 0.625F;
        float var10 = 0.25F;
        float var11 = 0.75F;
        Direction var12 = getFacing(var6);
        if (var12 != null) {
            switch (var12) {
                case DOWN:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    break;
                case UP:
                    this.setShape(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    break;
                case NORTH:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    break;
                case SOUTH:
                    this.setShape(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    break;
                case WEST:
                    this.setShape(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    break;
                case EAST:
                    this.setShape(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    super.addCollisions(var1, var2, var3, var4, var5);
                    this.setShape(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
                    super.addCollisions(var1, var2, var3, var4, var5);
            }
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.25F;
        Direction var4 = getFacing(var1.getBlockMetadata(var2));
        if (var4 != null) {
            switch (var4) {
                case DOWN:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                    break;
                case UP:
                    this.setShape(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case NORTH:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                    break;
                case SOUTH:
                    this.setShape(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                    break;
                case WEST:
                    this.setShape(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                    break;
                case EAST:
                    this.setShape(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        Direction var4 = getFacing(var1.getBlockMetadata(var2));
        if (var4 != null) {
            BlockPos var5 = var2.offset(var4.getOpposite());
            Block var6 = var1.getBlock(var5);
            if (var6 != Blocks.PISTON && var6 != Blocks.STICKY_PISTON) {
                var1.removeBlock(var2);
            } else {
                var6.neighborChanged(var1, var5, var3);
            }
        }
    }

    public static Direction getFacing(int var0) {
        int var1 = var0 & 7;
        return var1 > 5 ? null : Direction.byId(var1);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TYPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return (var3 & 8) != 0 ? Item.byBlock(Blocks.STICKY_PISTON) : Item.byBlock(Blocks.PISTON);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(TYPE, (var3 & 8) > 0 ? PistonHeadBlock__Type.STICKY : PistonHeadBlock__Type.DEFAULT);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (var1.get(TYPE) == PistonHeadBlock__Type.STICKY) {
            var2 |= 8;
        }

        return var2;
    }
}

