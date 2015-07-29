package net.minecraft.client.render.model.block;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;

@Environment(EnvType.CLIENT)
public interface Condition {
    Condition TRUE = new Condition() {
        @Override
        public Predicate<BlockState> getPredicate(StateDefinition stateDefinition) {
            return new Predicate<BlockState>() {
                public boolean apply(BlockState blockState) {
                    return true;
                }
            };
        }
    };
    Condition FALSE = new Condition() {
        @Override
        public Predicate<BlockState> getPredicate(StateDefinition stateDefinition) {
            return new Predicate<BlockState>() {
                public boolean apply(BlockState blockState) {
                    return false;
                }
            };
        }
    };

    Predicate<BlockState> getPredicate(StateDefinition stateDefinition);
}

