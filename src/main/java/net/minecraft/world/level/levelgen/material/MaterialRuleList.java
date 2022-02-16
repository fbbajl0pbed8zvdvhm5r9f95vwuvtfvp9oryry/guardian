package net.minecraft.world.level.levelgen.material;

import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;

public record MaterialRuleList(List<NoiseChunk.BlockStateFiller> materialRuleList) implements NoiseChunk.BlockStateFiller {
    public MaterialRuleList(List<NoiseChunk.BlockStateFiller> list) {
        this.materialRuleList = list;
    }

    @Nullable
    public BlockState calculate(DensityFunction.FunctionContext functionContext) {
        Iterator var2 = this.materialRuleList.iterator();

        BlockState blockState;
        do {
            if (!var2.hasNext()) {
                return null;
            }

            NoiseChunk.BlockStateFiller blockStateFiller = (NoiseChunk.BlockStateFiller)var2.next();
            blockState = blockStateFiller.calculate(functionContext);
        } while(blockState == null);

        return blockState;
    }

    public List<NoiseChunk.BlockStateFiller> materialRuleList() {
        return this.materialRuleList;
    }
}

