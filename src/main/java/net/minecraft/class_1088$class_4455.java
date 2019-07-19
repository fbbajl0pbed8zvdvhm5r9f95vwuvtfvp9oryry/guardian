package net.minecraft;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;

@Environment(EnvType.CLIENT)
class class_1088$class_4455 {
    private final List<UnbakedModel> field_20275;
    private final List<Object> field_20276;

    public class_1088$class_4455(List<UnbakedModel> list, List<Object> list2) {
        this.field_20275 = list;
        this.field_20276 = list2;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof class_1088$class_4455)) {
            return false;
        }

        class_1088$class_4455 lvt2 = (class_1088$class_4455)object;
        return Objects.equals(this.field_20275, lvt2.field_20275) && Objects.equals(this.field_20276, lvt2.field_20276);
    }

    @Override
    public int hashCode() {
        return 31 * this.field_20275.hashCode() + this.field_20276.hashCode();
    }

    public static class_1088$class_4455 method_21607(BlockState blockState, MultipartUnbakedModel multipartUnbakedModel, Collection<Property<?>> collection) {
        StateManager<Block, BlockState> stateManager = blockState.getBlock().getStateManager();
        List<UnbakedModel> list = multipartUnbakedModel.getComponents()
            .stream()
            .filter(multipartModelComponent -> multipartModelComponent.getPredicate(stateManager).test(blockState))
            .map(MultipartModelComponent::getModel)
            .collect(ImmutableList.toImmutableList());
        List<Object> list2 = method_21609(blockState, collection);
        return new class_1088$class_4455(list, list2);
    }

    public static class_1088$class_4455 method_21608(BlockState blockState, UnbakedModel unbakedModel, Collection<Property<?>> collection) {
        List<Object> list = method_21609(blockState, collection);
        return new class_1088$class_4455(ImmutableList.of(unbakedModel), list);
    }

    private static List<Object> method_21609(BlockState blockState, Collection<Property<?>> collection) {
        return collection.stream().map(blockState::get).collect(ImmutableList.toImmutableList());
    }
}

