package net.minecraft.client.resources.model;

import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelDiscovery {
    static final Logger LOGGER = LogUtils.getLogger();
    private final Map<ResourceLocation, UnbakedModel> inputModels;
    final UnbakedModel missingModel;
    private final List<ResolvableModel> topModels = new ArrayList<>();
    private final Map<ResourceLocation, UnbakedModel> referencedModels = new HashMap<>();

    public ModelDiscovery(Map<ResourceLocation, UnbakedModel> map, UnbakedModel unbakedModel) {
        this.inputModels = map;
        this.missingModel = unbakedModel;
        this.referencedModels.put(MissingBlockModel.LOCATION, unbakedModel);
    }

    public void registerSpecialModels() {
        this.referencedModels.put(ItemModelGenerator.GENERATED_ITEM_MODEL_ID, new ItemModelGenerator());
    }

    public void addRoot(ResolvableModel resolvableModel) {
        this.topModels.add(resolvableModel);
    }

    public void discoverDependencies() {
        this.topModels.forEach(resolvableModel -> resolvableModel.resolveDependencies(new ModelDiscovery.ResolverImpl()));
    }

    public Map<ResourceLocation, UnbakedModel> getReferencedModels() {
        return this.referencedModels;
    }

    public Set<ResourceLocation> getUnreferencedModels() {
        return Sets.difference(this.inputModels.keySet(), this.referencedModels.keySet());
    }

    UnbakedModel getBlockModel(ResourceLocation resourceLocation) {
        return this.referencedModels.computeIfAbsent(resourceLocation, this::loadBlockModel);
    }

    private UnbakedModel loadBlockModel(ResourceLocation resourceLocation) {
        UnbakedModel unbakedModel = this.inputModels.get(resourceLocation);
        if (unbakedModel == null) {
            LOGGER.warn("Missing block model: '{}'", resourceLocation);
            return this.missingModel;
        } else {
            return unbakedModel;
        }
    }

    @Environment(EnvType.CLIENT)
    class ResolverImpl implements ResolvableModel.Resolver {
        private final List<ResourceLocation> stack = new ArrayList<>();
        private final Set<ResourceLocation> resolvedModels = new HashSet<>();

        @Override
        public UnbakedModel resolve(ResourceLocation resourceLocation) {
            if (this.stack.contains(resourceLocation)) {
                ModelDiscovery.LOGGER.warn("Detected model loading loop: {}->{}", this.stacktraceToString(), resourceLocation);
                return ModelDiscovery.this.missingModel;
            }

            UnbakedModel unbakedModel = ModelDiscovery.this.getBlockModel(resourceLocation);
            if (this.resolvedModels.add(resourceLocation)) {
                this.stack.add(resourceLocation);
                unbakedModel.resolveDependencies(this);
                this.stack.remove(resourceLocation);
            }

            return unbakedModel;
        }

        private String stacktraceToString() {
            return this.stack.stream().map(ResourceLocation::toString).collect(Collectors.joining("->"));
        }
    }
}

