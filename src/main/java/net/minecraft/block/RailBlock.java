package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RailBlock extends AbstractRailBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns", "flat_ew", "raised_e", "raised_w", "raised_n", "raised_s", "corner_se", "corner_sw", "corner_nw", "corner_ne"
    );
    protected static final EnumProperty SHAPE = EnumProperty.of("shape", AbstractRailBlock__Shape.class);
    @Environment(EnvType.CLIENT)
    private Sprite turnedSprite;

    protected RailBlock() {
        super(false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var2 >= 6 ? this.turnedSprite : this.sprite;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    protected void updateState(World var1, BlockPos var2, int var3, int var4, Block var5) {
        if (var5.isSignalSource() && new AbstractRailBlock__RailNode(this, var1, var2).countConnections() == 3) {
            this.updateShape(var1, var2, false);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.turnedSprite = var1.registerSprite(this.getSpriteName() + "_turned");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(SHAPE, AbstractRailBlock__Shape.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((AbstractRailBlock__Shape)var1.get(SHAPE)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SHAPE);
    }
}

