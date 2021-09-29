package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

class AnyOfPredicate extends CombiningPredicate {
    public static final Codec<AnyOfPredicate> CODEC = codec(AnyOfPredicate::new);

    public AnyOfPredicate(List<BlockPredicate> list) {
        super(list);
    }

    public boolean test(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        Iterator var3 = this.predicates.iterator();

        BlockPredicate blockPredicate;
        do {
            if (!var3.hasNext()) {
                return false;
            }

            blockPredicate = (BlockPredicate)var3.next();
        } while(!blockPredicate.test(worldGenLevel, blockPos));

        return true;
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.ANY_OF;
    }
}

