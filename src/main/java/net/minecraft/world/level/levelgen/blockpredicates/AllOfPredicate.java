package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

class AllOfPredicate extends CombiningPredicate {
    public static final Codec<AllOfPredicate> CODEC = codec(AllOfPredicate::new);

    public AllOfPredicate(List<BlockPredicate> list) {
        super(list);
    }

    public boolean test(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        Iterator var3 = this.predicates.iterator();

        BlockPredicate blockPredicate;
        do {
            if (!var3.hasNext()) {
                return true;
            }

            blockPredicate = (BlockPredicate)var3.next();
        } while(blockPredicate.test(worldGenLevel, blockPos));

        return false;
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.ALL_OF;
    }
}

