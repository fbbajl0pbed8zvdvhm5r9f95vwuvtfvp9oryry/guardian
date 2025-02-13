package net.minecraft.client.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.client.render.model.json.BlockModelDefinition;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.MultipartModelCondition;
import net.minecraft.client.render.model.json.MultipartModelConditionBuilder;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;

@Environment(EnvType.CLIENT)
public class MultipartBlockModelDefinitionCreator implements BlockModelDefinitionCreator {
    private final Block block;
    private final List<MultipartModelComponent> multiparts = new ArrayList<>();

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
        this.multiparts.add(new MultipartModelComponent(Optional.empty(), part));
        return this;
    }

    private void validate(MultipartModelCondition selector) {
        selector.instantiate(this.block.getStateManager());
    }

    public MultipartBlockModelDefinitionCreator with(MultipartModelCondition condition, WeightedUnbakedModel part) {
        this.validate(condition);
        this.multiparts.add(new MultipartModelComponent(Optional.of(condition), part));
        return this;
    }

    public MultipartBlockModelDefinitionCreator with(MultipartModelConditionBuilder conditionBuilder, WeightedUnbakedModel part) {
        return this.with(conditionBuilder.build(), part);
    }

    @Override
    public BlockModelDefinition createBlockModelDefinition() {
        return new BlockModelDefinition(Map.of(), Optional.of(new MultipartUnbakedModel.Serialized(List.copyOf(this.multiparts))));
    }
}

