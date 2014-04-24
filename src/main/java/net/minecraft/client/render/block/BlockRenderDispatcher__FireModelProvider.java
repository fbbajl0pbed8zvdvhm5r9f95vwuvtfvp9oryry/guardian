package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__FireModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();
    private final int f_77406819 = 0;
    private final int f_45757147 = 1;
    private final int f_40949411 = 2;
    private final int f_69366988 = 3;
    private final int f_63595793 = 1;
    private final int f_85385437 = 2;
    private final int f_67733095 = 4;
    private final int f_91847161 = 8;
    private final int f_71165614 = 15;
    private final int f_42738195 = 15;
    private final int f_07692964 = 30;
    private final int f_45020937 = 45;

    public BlockRenderDispatcher__FireModelProvider() {
        String var1 = Block.REGISTRY.getKey(Blocks.FIRE);

        for (String var3 : Blocks.FIRE.getModelVariants()) {
            this.models.add(new ModelIdentifier(var1, var3));
        }
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = 0;
        if (!World.hasSolidTop(var1, var2.down()) && !Blocks.FIRE.isFlammable(var1, var2.down())) {
            var3 |= Blocks.FIRE.isFlammable(var1, var2.west()) ? 2 : 0;
            var3 |= Blocks.FIRE.isFlammable(var1, var2.east()) ? 8 : 0;
            var3 |= Blocks.FIRE.isFlammable(var1, var2.north()) ? 4 : 0;
            var3 |= Blocks.FIRE.isFlammable(var1, var2.south()) ? 1 : 0;
            int var4 = var2.getX();
            int var5 = var2.getY();
            int var6 = var2.getZ();
            if (var3 == 0) {
                if (Blocks.FIRE.isFlammable(var1, var2.up())) {
                    return (var4 + var5 + var6 & 1) == 0 ? (ModelIdentifier)this.models.get(2) : (ModelIdentifier)this.models.get(1);
                }
            } else {
                var3--;
            }

            if (Blocks.FIRE.isFlammable(var1, var2.up())) {
                var3 += (var4 + var5 + var6 & 1) == 0 ? 30 : 15;
            }

            int var7 = (var4 + var5 + var6 & 1) == 1 ? 1 : 0;
            var7 += (var4 / 2 + var5 / 2 + var6 / 2 & 1) == 1 ? 2 : 0;
            var3 += var7 * 45;
            var3 += 3;
            return (ModelIdentifier)this.models.get(var3);
        } else {
            return (ModelIdentifier)this.models.get(0);
        }
    }
}

