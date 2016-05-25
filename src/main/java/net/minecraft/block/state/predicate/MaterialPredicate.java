package net.minecraft.block.state.predicate;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class MaterialPredicate implements Predicate<BlockState> {
    private final Material material;

    private MaterialPredicate(Material material) {
        this.material = material;
    }

    public static MaterialPredicate of(Material material) {
        return new MaterialPredicate(material);
    }

    public boolean apply(@Nullable BlockState blockState) {
        return blockState != null && blockState.getMaterial() == this.material;
    }
}

