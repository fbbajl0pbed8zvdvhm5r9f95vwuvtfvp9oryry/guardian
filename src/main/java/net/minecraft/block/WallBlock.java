package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2222;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class WallBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2222.class);

    public WallBlock(Block var1) {
        super(var1.material);
        this.setDefaultState(
            this.stateManager
                .getDefaultState()
                .with(UP, false)
                .with(NORTH, false)
                .with(EAST, false)
                .with(SOUTH, false)
                .with(WEST, false)
                .with(VARIANT, class_2222.NORMAL)
        );
        this.setStrength(var1.hardness);
        this.setResistance(var1.blastResistance / 3.0F);
        this.setBlockSoundGroup(var1.soundGroup);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + "." + class_2222.NORMAL.method_8954() + ".name");
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        boolean var3 = this.canWallConnectTo(var1, var2.north());
        boolean var4 = this.canWallConnectTo(var1, var2.south());
        boolean var5 = this.canWallConnectTo(var1, var2.west());
        boolean var6 = this.canWallConnectTo(var1, var2.east());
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

        this.setBoundingBox(var7, 0.0F, var9, var8, var11, var10);
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        this.setBoundingBox(var1, var2);
        this.boundingBoxMaxY = 1.5;
        return super.getCollisionBox(var1, var2, var3);
    }

    public boolean canWallConnectTo(BlockView var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.BARRIER) {
            return false;
        } else if (var3 == this || var3 instanceof FenceGateBlock) {
            return true;
        } else {
            return var3.material.isOpaque() && var3.renderAsNormalBlock() ? var3.material != Material.PUMPKIN : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2222 var7 : class_2222.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8952()));
        }
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((class_2222)var1.get(VARIANT)).method_8952();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2222.method_8953(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.DOWN ? super.isSideInvisible(var1, var2, var3) : true;
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2222)var1.get(VARIANT)).method_8952();
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1.with(UP, !var2.isAir(var3.up()))
            .with(NORTH, this.canWallConnectTo(var2, var3.north()))
            .with(EAST, this.canWallConnectTo(var2, var3.east()))
            .with(SOUTH, this.canWallConnectTo(var2, var3.south()))
            .with(WEST, this.canWallConnectTo(var2, var3.west()));
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, UP, NORTH, EAST, WEST, SOUTH, VARIANT);
    }
}

