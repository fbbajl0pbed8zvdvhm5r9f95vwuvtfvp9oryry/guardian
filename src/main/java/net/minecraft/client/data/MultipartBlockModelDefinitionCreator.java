package net.minecraft.client.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.model.json.BlockModelDefinition;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.MultipartModelCondition;
import net.minecraft.client.render.model.json.MultipartModelConditionBuilder;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;

@Environment(EnvType.CLIENT)
public class MultipartBlockModelDefinitionCreator implements BlockModelDefinitionCreator {
    private final Block block;
    private final List<MultipartBlockModelDefinitionCreator.class_10887> multiparts = new ArrayList<>();

    private MultipartBlockModelDefinitionCreator(Block block) {
        this.block = block;
    }

    @Override
    public Block getBlock() {
        return this.block;
    }

    public static MultipartBlockModelDefinitionCreator create(Block block) {
        return new MultipartBlockModelDefinitionCreator(block);
    }

    public MultipartBlockModelDefinitionCreator with(WeightedUnbakedModel part) {
        this.multiparts.add(new MultipartBlockModelDefinitionCreator.class_10887(Optional.empty(), part));
        return this;
    }

    private void validate(MultipartModelCondition selector) {
        selector.instantiate(this.block.getStateManager());
    }

    public MultipartBlockModelDefinitionCreator with(MultipartModelCondition condition, WeightedUnbakedModel part) {
        this.validate(condition);
        this.multiparts.add(new MultipartBlockModelDefinitionCreator.class_10887(Optional.of(condition), part));
        return this;
    }

    public MultipartBlockModelDefinitionCreator with(MultipartModelConditionBuilder conditionBuilder, WeightedUnbakedModel part) {
        return this.with(conditionBuilder.build(), part);
    }

    @Override
    public BlockModelDefinition createBlockModelDefinition() {
        return new BlockModelDefinition(
            Optional.empty(),
            Optional.of(
                new BlockModelDefinition.Serialized(this.multiparts.stream().map(MultipartBlockModelDefinitionCreator.class_10887::method_68472).toList())
            )
        );
    }

    @Environment(EnvType.CLIENT)
    record class_10887(Optional<MultipartModelCondition> condition, WeightedUnbakedModel variants) {
        public MultipartModelComponent method_68472() {
            return new MultipartModelComponent(this.condition, this.variants.method_68471());
        }
    }
}

