package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", WallBlock__Variant.class);

    public WallBlock(Block var1) {
        super(var1.material);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(UP, false)
                .set(NORTH, false)
                .set(EAST, false)
                .set(SOUTH, false)
                .set(WEST, false)
                .set(VARIANT, WallBlock__Variant.NORMAL)
        );
        this.setStrength(var1.miningTime);
        this.setBlastResistance(var1.blastResistance / 3.0F);
        this.setSounds(var1.sounds);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + "." + WallBlock__Variant.NORMAL.getName() + ".name");
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        boolean var3 = this.shouldConnectTo(var1, var2.north());
        boolean var4 = this.shouldConnectTo(var1, var2.south());
        boolean var5 = this.shouldConnectTo(var1, var2.west());
        boolean var6 = this.shouldConnectTo(var1, var2.east());
        float var7 = 0.25F;
        float var8 = 0.75F;
        float var9 = 0.25F;
        float var10 = 0.75F;
        float var11 = 1.0F;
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

        if (var3 && var4 && !var5 && !var6) {
            var11 = 0.8125F;
            var7 = 0.3125F;
            var8 = 0.6875F;
        } else if (!var3 && !var4 && var5 && var6) {
            var11 = 0.8125F;
            var9 = 0.3125F;
            var10 = 0.6875F;
        }

        this.setShape(var7, 0.0F, var9, var8, var11, var10);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        this.maxY = 1.5;
        return super.getCollisionShape(var1, var2, var3);
    }

    public boolean shouldConnectTo(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.BARRIER) {
            return false;
        } else if (var3 == this || var3 instanceof FenceGateBlock) {
            return true;
        } else {
            return var3.material.isSolidBlocking() && var3.isCube() ? var3.material != Material.PUMPKIN : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (WallBlock__Variant var7 : WallBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((WallBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, WallBlock__Variant.byId(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.DOWN ? super.shouldRenderFace(var1, var2, var3) : true;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((WallBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        return var1.set(UP, !var2.isAir(var3.up()))
            .set(NORTH, this.shouldConnectTo(var2, var3.north()))
            .set(EAST, this.shouldConnectTo(var2, var3.east()))
            .set(SOUTH, this.shouldConnectTo(var2, var3.south()))
            .set(WEST, this.shouldConnectTo(var2, var3.west()));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }
}

