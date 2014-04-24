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
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CarpetBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    );
    private static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    protected CarpetBlock() {
        super(Material.CARPET);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.updateShape(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.WOOL.getSprite(var1, var2);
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
    public Box getCollisionShape(World var1, BlockPos var2) {
        byte var3 = 0;
        float var4 = 0.0625F;
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + var3 * var4,
            var2.getZ() + this.maxZ
        );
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
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockMetadata(var2));
    }

    protected void updateShape(int var1) {
        byte var2 = 0;
        float var3 = 1 * (1 + var2) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && this.canSurvive(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.canSurviveOrBreak(var1, var2);
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canSurvive(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    private boolean canSurvive(World var1, BlockPos var2) {
        return !var1.isAir(var2.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.UP ? true : super.shouldRenderFace(var1, var2, var3);
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(COLOR, DyeColor.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }
}

