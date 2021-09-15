package net.minecraft.world.level.levelgen.material;

import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseChunk;

public class MaterialRuleList implements WorldGenMaterialRule {
    private final List<WorldGenMaterialRule> materialRuleList;

    public MaterialRuleList(List<WorldGenMaterialRule> list) {
        this.materialRuleList = list;
    }

    @Nullable
    public BlockState apply(NoiseChunk noiseChunk, int i, int j, int k) {
        Iterator var5 = this.materialRuleList.iterator();

        BlockState blockState;
        do {
            if (!var5.hasNext()) {
                return null;
            }

            WorldGenMaterialRule worldGenMaterialRule = (WorldGenMaterialRule)var5.next();
            blockState = worldGenMaterialRule.apply(noiseChunk, i, j, k);
        } while(blockState == null);

        return blockState;
    }
}

