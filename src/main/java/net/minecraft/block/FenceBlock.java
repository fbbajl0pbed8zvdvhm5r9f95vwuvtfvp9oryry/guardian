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
import net.minecraft.client.render.texture.SpriteRegistry;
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
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "inventory", "none", "n", "e", "s", "w", "ne", "es", "sw", "nw", "ns", "ew", "nse", "sew", "swn", "new", "nsew"
    );
    private static final BooleanProperty NORTH = BooleanProperty.of("north");
    private static final BooleanProperty EAST = BooleanProperty.of("east");
    private static final BooleanProperty SOUTH = BooleanProperty.of("south");
    private static final BooleanProperty WEST = BooleanProperty.of("west");
    private final String blockSprite;

    public FenceBlock(String var1, Material var2) {
        super(var2);
        this.blockSprite = var1;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        boolean var6 = this.shouldConnectTo(var1, var2.north());
        boolean var7 = this.shouldConnectTo(var1, var2.south());
        boolean var8 = this.shouldConnectTo(var1, var2.west());
        boolean var9 = this.shouldConnectTo(var1, var2.east());
        float var10 = 0.375F;
        float var11 = 0.625F;
        float var12 = 0.375F;
        float var13 = 0.625F;
        if (var6) {
            var12 = 0.0F;
        }

        if (var7) {
            var13 = 1.0F;
        }

        if (var6 || var7) {
            this.setShape(var10, 0.0F, var12, var11, 1.5F, var13);
            super.addCollisions(var1, var2, var3, var4, var5);
        }

        var12 = 0.375F;
        var13 = 0.625F;
        if (var8) {
            var10 = 0.0F;
        }

        if (var9) {
            var11 = 1.0F;
        }

        if (var8 || var9 || !var6 && !var7) {
            this.setShape(var10, 0.0F, var12, var11, 1.5F, var13);
            super.addCollisions(var1, var2, var3, var4, var5);
        }

        if (var6) {
            var12 = 0.0F;
        }

        if (var7) {
            var13 = 1.0F;
        }

        this.setShape(var10, 0.0F, var12, var11, 1.0F, var13);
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

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public boolean shouldConnectTo(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        if (var3 == Blocks.BARRIER) {
            return false;
        } else if (var3 == this || var3 == Blocks.FENCE_GATE) {
            return true;
        } else {
            return var3.material.isSolidBlocking() && var3.isCube() ? var3.material != Material.PUMPKIN : false;
        }
    }

    public static boolean isFence(Block var0) {
        return var0 == Blocks.FENCE || var0 == Blocks.NETHER_BRICK_FENCE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.blockSprite);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        return var1.isClient ? true : LeadItem.attachLead(var3, var1, var2);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(NORTH, this.shouldConnectTo(var1, var2.north()));
        var4.put(EAST, this.shouldConnectTo(var1, var2.east()));
        var4.put(SOUTH, this.shouldConnectTo(var1, var2.south()));
        var4.put(WEST, this.shouldConnectTo(var1, var2.west()));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return 0;
    }
}

