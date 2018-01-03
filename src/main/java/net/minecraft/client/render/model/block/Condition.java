package net.minecraft.client.render.model.block;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;

@Environment(EnvType.CLIENT)
public interface Condition {
    Condition TRUE = stateDefinition -> blockState -> true;
    Condition FALSE = stateDefinition -> blockState -> false;

    Predicate<BlockState> getPredicate(StateDefinition stateDefinition);
}

