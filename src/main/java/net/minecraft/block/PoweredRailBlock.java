package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PoweredRailBlock extends AbstractRailBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns",
        "flat_ew",
        "raised_e",
        "raised_w",
        "raised_n",
        "raised_s",
        "active_flat_ns",
        "active_flat_ew",
        "active_raised_e",
        "active_raised_w",
        "active_raised_n",
        "active_raised_s"
    );
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class, new PoweredRailBlock__17890923());
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;

    protected PoweredRailBlock() {
        super(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return (var2 & 8) == 0 ? this.sprite : this.sprite;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    protected boolean isPoweredByConnectedRails(World var1, BlockPos var2, int var3, boolean var4, int var5) {
        if (var5 >= 8) {
            return false;
        }

        int var6 = var3 & 7;
        int var7 = var2.getX();
        int var8 = var2.getY();
        int var9 = var2.getZ();
        boolean var10 = true;
        switch (var6) {
            case 0:
                if (var4) {
                    var9++;
                } else {
                    var9--;
                }
                break;
            case 1:
                if (var4) {
                    var7--;
                } else {
                    var7++;
                }
                break;
            case 2:
                if (var4) {
                    var7--;
                } else {
                    var7++;
                    var8++;
                    var10 = false;
                }

                var6 = 1;
                break;
            case 3:
                if (var4) {
                    var7--;
                    var8++;
                    var10 = false;
                } else {
                    var7++;
                }

                var6 = 1;
                break;
            case 4:
                if (var4) {
                    var9++;
                } else {
                    var9--;
                    var8++;
                    var10 = false;
                }

                var6 = 0;
                break;
            case 5:
                if (var4) {
                    var9++;
                    var8++;
                    var10 = false;
                } else {
                    var9--;
                }

                var6 = 0;
        }

        return this.isPoweredByRail(var1, new BlockPos(var7, var8, var9), var4, var5, var6)
            ? true
            : var10 && this.isPoweredByRail(var1, new BlockPos(var7, var8 - 1, var9), var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.sprite = var1.registerSprite(this.getSpriteName() + "_powered");
    }

    protected boolean isPoweredByRail(World var1, BlockPos var2, boolean var3, int var4, int var5) {
        Block var6 = var1.getBlock(var2);
        if (var6 == this) {
            int var7 = var1.getBlockMetadata(var2);
            int var8 = var7 & 7;
            if (var5 == 1 && (var8 == 0 || var8 == 4 || var8 == 5)) {
                return false;
            }

            if (var5 == 0 && (var8 == 1 || var8 == 2 || var8 == 3)) {
                return false;
            }

            if ((var7 & 8) != 0) {
                if (var1.hasNeighborSignal(var2)) {
                    return true;
                }

                return this.isPoweredByConnectedRails(var1, var2, var7, var3, var4 + 1);
            }
        }

        return false;
    }

    @Override
    protected void updateState(World var1, BlockPos var2, int var3, int var4, Block var5) {
        boolean var6 = var1.hasNeighborSignal(var2);
        var6 = var6 || this.isPoweredByConnectedRails(var1, var2, var3, true, 0) || this.isPoweredByConnectedRails(var1, var2, var3, false, 0);
        boolean var7 = false;
        if (var6 && (var3 & 8) == 0) {
            var1.setBlockMetadata(var2, var4 | 8, 3);
            var7 = true;
        } else if (!var6 && (var3 & 8) != 0) {
            var1.setBlockMetadata(var2, var4, 3);
            var7 = true;
        }

        if (var7) {
            var1.updateNeighbors(var2.down(), this);
            if (var4 == 2 || var4 == 3 || var4 == 4 || var4 == 5) {
                var1.updateNeighbors(var2.up(), this);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(SHAPE, AbstractRailBlock__Shape.byId(var3 & 7));
        var4.put(POWERED, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((AbstractRailBlock__Shape)var1.get(SHAPE)).getId();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
    }
}

