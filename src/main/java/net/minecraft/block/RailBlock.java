package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class RailBlock extends AbstractRailBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "flat_ns", "flat_ew", "raised_e", "raised_w", "raised_n", "raised_s", "corner_se", "corner_sw", "corner_nw", "corner_ne"
    );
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

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.turnedSprite = var1.registerSprite(this.getSpriteName() + "_turned");
    }

    @Override
    protected void updateState(World var1, BlockPos var2, int var3, int var4, Block var5) {
        if (var5.isSignalSource() && new AbstractRailBlock__RailNode(this, var1, var2).countConnections() == 3) {
            this.updateShape(var1, var2, false);
        }
    }
}

