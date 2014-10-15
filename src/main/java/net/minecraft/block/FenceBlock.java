package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.LeadItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");

    public FenceBlock(Material var1) {
        this(var1, var1.getColor());
    }

    public FenceBlock(Material var1, MapColor var2) {
        super(var1, var2);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        boolean var7 = this.shouldConnectTo(var1, var2.north());
        boolean var8 = this.shouldConnectTo(var1, var2.south());
        boolean var9 = this.shouldConnectTo(var1, var2.west());
        boolean var10 = this.shouldConnectTo(var1, var2.east());
        float var11 = 0.375F;
        float var12 = 0.625F;
        float var13 = 0.375F;
        float var14 = 0.625F;
        if (var7) {
            var13 = 0.0F;
        }

        if (var8) {
            var14 = 1.0F;
        }

        if (var7 || var8) {
            this.setShape(var11, 0.0F, var13, var12, 1.5F, var14);
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }

        var13 = 0.375F;
        var14 = 0.625F;
        if (var9) {
            var11 = 0.0F;
        }

        if (var10) {
            var12 = 1.0F;
        }

        if (var9 || var10 || !var7 && !var8) {
            this.setShape(var11, 0.0F, var13, var12, 1.5F, var14);
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }

        if (var7) {
            var13 = 0.0F;
        }

        if (var8) {
            var14 = 1.0F;
        }

        this.setShape(var11, 0.0F, var13, var12, 1.0F, var14);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        boolean var3 = this.shouldConnectTo(var1, var2.north());
        boolean var4 = this.shouldConnectTo(var1, var2.south());
        boolean var5 = this.shouldConnectTo(var1, var2.west());
        boolean var6 = this.shouldConnectTo(var1, var2.east());
        float var7 = 0.375F;
        float var8 = 0.625F;
        float var9 = 0.375F;
        float var10 = 0.625F;
        if (var3) {
            var9 = 0.0F;
        }

        if (var4) {
            var10 = 1.0F;
        }

        if (var5) {
            var7 = 0.0F;
        }

        if (var6) {
            var8 = 1.0F;
        }

        this.setShape(var7, 0.0F, var9, var8, 1.0F, var10);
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
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return false;
    }

    public boolean shouldConnectTo(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.BARRIER) {
            return false;
        } else if ((!(var3 instanceof FenceBlock) || var3.material != this.material) && !(var3 instanceof FenceGateBlock)) {
            return var3.material.isSolidBlocking() && var3.isCube() ? var3.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        return var1.isClient ? true : LeadItem.attachLead(var4, var1, var2);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1.set(NORTH, this.shouldConnectTo(var2, var3.north()))
            .set(EAST, this.shouldConnectTo(var2, var3.east()))
            .set(SOUTH, this.shouldConnectTo(var2, var3.south()))
            .set(WEST, this.shouldConnectTo(var2, var3.west()));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }
}

