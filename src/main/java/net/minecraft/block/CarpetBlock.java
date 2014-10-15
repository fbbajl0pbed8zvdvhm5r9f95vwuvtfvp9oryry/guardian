package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CarpetBlock extends Block {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    protected CarpetBlock() {
        super(Material.CARPET);
        this.setDefaultState(this.stateManager.getDefaultState().with(COLOR, DyeColor.WHITE));
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBoundingBoxWithData(0);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMaterialColor();
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBoxWithData(0);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBoxWithData(0);
    }

    protected void setBoundingBoxWithData(int var1) {
        byte var2 = 0;
        float var3 = 1 * (1 + var2) / 16.0F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) && this.isOnSolidBlock(var1, var2);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.continueToExist(var1, var2, var3);
    }

    private boolean continueToExist(World var1, BlockPos var2, BlockState var3) {
        if (!this.isOnSolidBlock(var1, var2)) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
            return false;
        } else {
            return true;
        }
    }

    private boolean isOnSolidBlock(World var1, BlockPos var2) {
        return !var1.isAir(var2.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? true : super.isSideInvisible(var1, var2, var3);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(COLOR, DyeColor.byId(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public int getData(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, COLOR);
    }
}

