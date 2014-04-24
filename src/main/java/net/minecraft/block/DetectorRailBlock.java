package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DetectorRailBlock extends AbstractRailBlock {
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
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class, new DetectorRailBlock__48902148());
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");
    @Environment(EnvType.CLIENT)
    private Sprite[] sprites;

    public DetectorRailBlock() {
        super(true);
        this.setTicksRandomly(true);
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            if ((var4 & 8) == 0) {
                this.updateOutputState(var1, var2, var4);
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            if ((var4 & 8) != 0) {
                this.updateOutputState(var1, var2, var4);
            }
        }
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) != 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        if ((var1.getBlockMetadata(var2) & 8) == 0) {
            return 0;
        } else {
            return var3 == Direction.UP ? 15 : 0;
        }
    }

    private void updateOutputState(World var1, BlockPos var2, int var3) {
        boolean var4 = (var3 & 8) != 0;
        boolean var5 = false;
        float var6 = 0.125F;
        List var7 = var1.getEntitiesOfType(
            MinecartEntity.class,
            new Box(var2.getX() + var6, var2.getY(), var2.getZ() + var6, var2.getX() + 1 - var6, var2.getY() + 1 - var6, var2.getZ() + 1 - var6)
        );
        if (!var7.isEmpty()) {
            var5 = true;
        }

        if (var5 && !var4) {
            var1.setBlockMetadata(var2, var3 | 8, 3);
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.down(), this);
            var1.notifyRegionChanged(var2, var2);
        }

        if (!var5 && var4) {
            var1.setBlockMetadata(var2, var3 & 7, 3);
            var1.updateNeighbors(var2, this);
            var1.updateNeighbors(var2.down(), this);
            var1.notifyRegionChanged(var2, var2);
        }

        if (var5) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }

        var1.updateNeighborComparators(var2, this);
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.updateOutputState(var1, var2, var1.getBlockMetadata(var2));
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        if ((var1.getBlockMetadata(var2) & 8) > 0) {
            float var4 = 0.125F;
            List var5 = var1.getEntitiesOfType(
                CommandBlockMinecartEntity.class,
                new Box(var2.getX() + var4, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + 1 - var4, var2.getZ() + 1 - var4)
            );
            if (var5.size() > 0) {
                return ((CommandBlockMinecartEntity)var5.get(0)).getCommandExecutor().getSuccessCount();
            }

            List var6 = var1.getEntitiesOfType(
                MinecartEntity.class,
                new Box(var2.getX() + var4, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + 1 - var4, var2.getZ() + 1 - var4),
                EntityFilter.INVENTORY
            );
            if (var6.size() > 0) {
                return InventoryMenu.getAnalogSignal((Inventory)var6.get(0));
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites = new Sprite[2];
        this.sprites[0] = var1.registerSprite(this.getSpriteName());
        this.sprites[1] = var1.registerSprite(this.getSpriteName() + "_powered");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return (var2 & 8) != 0 ? this.sprites[1] : this.sprites[0];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE, POWERED);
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
}

