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
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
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
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", new AnvilBlock__09565386());
    protected static final IntegerProperty DAMAGE = IntegerProperty.of("damage", 0, 3);
    public static final String[] VARIANTS = new String[]{"intact", "slightlyDamaged", "veryDamaged"};
    private static final String[] TOP_SPRITE_NAMES = new String[]{"anvil_top_damaged_0", "anvil_top_damaged_1", "anvil_top_damaged_2"};
    @Environment(EnvType.CLIENT)
    private Sprite[] topSprites;

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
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
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            int var3 = getDamage(var2);
            return this.topSprites[var3 % this.topSprites.length];
        } else {
            return this.sprite;
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        Direction var5 = Direction.byIdHorizontal(((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) + 1) % 4);
        int var6 = getDamage(var1.getBlockMetadata(var2));
        var1.setBlockMetadata(var2, var5.getOpposite().getIdHorizontal() | getMetadata(var6), 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("anvil_base");
        this.topSprites = new Sprite[TOP_SPRITE_NAMES.length];

        for (int var2 = 0; var2 < this.topSprites.length; var2++) {
            this.topSprites[var2] = var1.registerSprite(TOP_SPRITE_NAMES[var2]);
        }
    }

    private static int getMetadata(int var0) {
        return var0 << 2;
    }

    private static int getDamage(int var0) {
        return (var0 & 15) >> 2;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        var3.openMenu(new AnvilBlock__MenuProvider(var1, var2));
        return true;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return getDamage(var1);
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DAMAGE);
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(DAMAGE, getDamage(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | getMetadata((Integer)var1.get(DAMAGE));
    }
}

