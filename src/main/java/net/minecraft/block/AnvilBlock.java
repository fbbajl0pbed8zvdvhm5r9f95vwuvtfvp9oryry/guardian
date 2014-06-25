package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AnvilBlock extends FallingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "undamaged_s",
        "undamaged_w",
        "undamaged_n",
        "undamaged_e",
        "slightly_damaged_s",
        "slightly_damaged_w",
        "slightly_damaged_n",
        "slightly_damaged_e",
        "very_damaged_s",
        "very_damaged_w",
        "very_damaged_n",
        "very_damaged_e"
    );
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final IntegerProperty DAMAGE = IntegerProperty.of("damage", 0, 2);
    public static final String[] VARIANTS = new String[]{"intact", "slightlyDamaged", "veryDamaged"};

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Lists.newArrayList(var1 + "_intact", var1 + "_slightly_damaged", var1 + "_very_damaged");
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants(String var1) {
        return MODEL_VARIANTS;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        Direction var9 = Direction.byIdHorizontal((var8.getHorizontalFacing().getIdHorizontal() + 1) % 4);
        return super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(FACING, var9);
    }

    private static int getMetadata(int var0) {
        return var0 << 2;
    }

    private static int getDamage(int var0) {
        return (var0 & 15) >> 2;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        var4.openMenu(new AnvilBlock__MenuProvider(var1, var2));
        return true;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return (Integer)var1.get(DAMAGE);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = getFacing(var1.getBlockMetadata(var2));
        if (var3 != Direction.EAST && var3 != Direction.WEST) {
            this.setShape(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        }
    }

    private static Direction getFacing(int var0) {
        return Direction.byIdHorizontal(var0 & 3);
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    public void onTickFallingBlockEntity(World var1, BlockPos var2, int var3) {
        var1.doEvent(1022, var2, 0);
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, getFacing(var1)).set(DAMAGE, getDamage(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return var1 << 2;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | getMetadata((Integer)var1.get(DAMAGE));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DAMAGE);
    }
}

