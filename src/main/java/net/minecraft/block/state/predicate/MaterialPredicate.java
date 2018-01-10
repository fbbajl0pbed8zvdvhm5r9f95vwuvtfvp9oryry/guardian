package net.minecraft.block.state.predicate;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;

public class MaterialPredicate implements Predicate<BlockState> {
    private static final MaterialPredicate AIR = new MaterialPredicate(Material.AIR) {
        @Override
        public boolean test(@Nullable BlockState blockState) {
            return blockState != null && blockState.isAir();
        }
    };
    private final Material material;

    private MaterialPredicate(Material material) {
        this.material = material;
    }

    public static MaterialPredicate of(Material material) {
        return material == Material.AIR ? AIR : new MaterialPredicate(material);
    }

    public boolean test(@Nullable BlockState blockState) {
        return blockState != null && blockState.getMaterial() == this.material;
    }
}

