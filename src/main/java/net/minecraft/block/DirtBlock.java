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
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DirtBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("dirt", "podzol");
    private static final EnumProperty VARIANT = EnumProperty.of("variant", DirtBlock__Variant.class);
    private static final BooleanProperty SNOWY = BooleanProperty.of("snowy");
    private final StateDefinition stateDefinition = new StateDefinition(VARIANT, SNOWY);
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteSide;

    protected DirtBlock() {
        super(Material.DIRT);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 == DirtBlock__Variant.PODZOL.getId()) {
            if (var1 == Direction.UP) {
                return this.spriteTop;
            }

            if (var1 != Direction.DOWN) {
                return this.spriteSide;
            }
        }

        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (var4 == DirtBlock__Variant.PODZOL.getId()) {
            if (var3 == Direction.UP) {
                return this.spriteTop;
            }

            if (var3 != Direction.DOWN) {
                Material var5 = var1.getBlock(var2.up()).getMaterial();
                if (var5 == Material.SNOW_LAYER || var5 == Material.SNOW) {
                    return Blocks.GRASS.getSprite(var1, var2, var3);
                }

                Block var6 = var1.getBlock(var2.up());
                if (var6 != Blocks.DIRT && var6 != Blocks.GRASS) {
                    return this.spriteSide;
                }
            }
        }

        return this.sprite;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return 0;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        if (var1 == DirtBlock__Variant.DOARSE_DIRT.getId()) {
            var1 = DirtBlock__Variant.DIRT.getId();
        }

        return super.getSilkTouchDrop(var1);
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 == DirtBlock__Variant.DOARSE_DIRT.getId() || DirtBlock__Variant.byId(var3) == null) {
            var3 = DirtBlock__Variant.DIRT.getId();
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.DIRT.getId()));
        var3.add(new ItemStack(this, 1, DirtBlock__Variant.DOARSE_DIRT.getId()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_" + "podzol_top");
        this.spriteSide = var1.registerSprite(this.getSpriteName() + "_" + "podzol_side");
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2) {
        HashMap var3 = Maps.newHashMap();
        Material var4 = var1.getBlock(var2.up()).getMaterial();
        var3.put(VARIANT, DirtBlock__Variant.byId(var1.getBlockMetadata(var2)));
        var3.put(SNOWY, var4 == Material.SNOW_LAYER || var4 == Material.SNOW);
        return this.stateDefinition.get(var3);
    }
}

