package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.logging.LogUtils;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ConfiguredStructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class ExplorationMapFunction extends LootItemConditionalFunction {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final TagKey<ConfiguredStructureFeature<?, ?>> DEFAULT_FEATURE;
    public static final String DEFAULT_DECORATION_NAME = "mansion";
    public static final MapDecoration.Type DEFAULT_DECORATION;
    public static final byte DEFAULT_ZOOM = 2;
    public static final int DEFAULT_SEARCH_RADIUS = 50;
    public static final boolean DEFAULT_SKIP_EXISTING = true;
    final TagKey<ConfiguredStructureFeature<?, ?>> destination;
    final MapDecoration.Type mapDecoration;
    final byte zoom;
    final int searchRadius;
    final boolean skipKnownStructures;

    ExplorationMapFunction(LootItemCondition[] lootItemConditions, TagKey<ConfiguredStructureFeature<?, ?>> tagKey, MapDecoration.Type type, byte b, int i, boolean bl) {
        super(lootItemConditions);
        this.destination = tagKey;
        this.mapDecoration = type;
        this.zoom = b;
        this.searchRadius = i;
        this.skipKnownStructures = bl;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.EXPLORATION_MAP;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.ORIGIN);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (!itemStack.is(Items.MAP)) {
            return itemStack;
        } else {
            Vec3 vec3 = (Vec3)lootContext.getParamOrNull(LootContextParams.ORIGIN);
            if (vec3 != null) {
                ServerLevel serverLevel = lootContext.getLevel();
                BlockPos blockPos = serverLevel.findNearestMapFeature(this.destination, new BlockPos(vec3), this.searchRadius, this.skipKnownStructures);
                if (blockPos != null) {
                    ItemStack itemStack2 = MapItem.create(serverLevel, blockPos.getX(), blockPos.getZ(), this.zoom, true, true);
                    MapItem.renderBiomePreviewMap(serverLevel, itemStack2);
                    MapItemSavedData.addTargetDecoration(itemStack2, blockPos, "+", this.mapDecoration);
                    return itemStack2;
                }
            }

            return itemStack;
        }
    }

    public static Builder makeExplorationMap() {
        return new Builder();
    }

    static {
        DEFAULT_FEATURE = ConfiguredStructureTags.ON_TREASURE_MAPS;
        DEFAULT_DECORATION = MapDecoration.Type.MANSION;
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private TagKey<ConfiguredStructureFeature<?, ?>> destination;
        private MapDecoration.Type mapDecoration;
        private byte zoom;
        private int searchRadius;
        private boolean skipKnownStructures;

        public Builder() {
            this.destination = ExplorationMapFunction.DEFAULT_FEATURE;
            this.mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
            this.zoom = 2;
            this.searchRadius = 50;
            this.skipKnownStructures = true;
        }

        protected Builder getThis() {
            return this;
        }

        public Builder setDestination(TagKey<ConfiguredStructureFeature<?, ?>> tagKey) {
            this.destination = tagKey;
            return this;
        }

        public Builder setMapDecoration(MapDecoration.Type type) {
            this.mapDecoration = type;
            return this;
        }

        public Builder setZoom(byte b) {
            this.zoom = b;
            return this;
        }

        public Builder setSearchRadius(int i) {
            this.searchRadius = i;
            return this;
        }

        public Builder setSkipKnownStructures(boolean bl) {
            this.skipKnownStructures = bl;
            return this;
        }

        public LootItemFunction build() {
            return new ExplorationMapFunction(this.getConditions(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<ExplorationMapFunction> {
        public void serialize(JsonObject jsonObject, ExplorationMapFunction explorationMapFunction, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)explorationMapFunction, jsonSerializationContext);
            if (!explorationMapFunction.destination.equals(ExplorationMapFunction.DEFAULT_FEATURE)) {
                jsonObject.addProperty("destination", explorationMapFunction.destination.location().toString());
            }

            if (explorationMapFunction.mapDecoration != ExplorationMapFunction.DEFAULT_DECORATION) {
                jsonObject.add("decoration", jsonSerializationContext.serialize(explorationMapFunction.mapDecoration.toString().toLowerCase(Locale.ROOT)));
            }

            if (explorationMapFunction.zoom != 2) {
                jsonObject.addProperty("zoom", (Number)explorationMapFunction.zoom);
            }

            if (explorationMapFunction.searchRadius != 50) {
                jsonObject.addProperty("search_radius", (Number)explorationMapFunction.searchRadius);
            }

            if (!explorationMapFunction.skipKnownStructures) {
                jsonObject.addProperty("skip_existing_chunks", explorationMapFunction.skipKnownStructures);
            }

        }

        public ExplorationMapFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            TagKey<ConfiguredStructureFeature<?, ?>> tagKey = readStructure(jsonObject);
            String string = jsonObject.has("decoration") ? GsonHelper.getAsString(jsonObject, "decoration") : "mansion";
            MapDecoration.Type type = ExplorationMapFunction.DEFAULT_DECORATION;

            try {
                type = MapDecoration.Type.valueOf(string.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException var10) {
                ExplorationMapFunction.LOGGER.error((String)"Error while parsing loot table decoration entry. Found {}. Defaulting to {}", (Object)string, (Object)ExplorationMapFunction.DEFAULT_DECORATION);
            }

            byte b = GsonHelper.getAsByte(jsonObject, "zoom", (byte)2);
            int i = GsonHelper.getAsInt(jsonObject, "search_radius", 50);
            boolean bl = GsonHelper.getAsBoolean(jsonObject, "skip_existing_chunks", true);
            return new ExplorationMapFunction(lootItemConditions, tagKey, type, b, i, bl);
        }

        private static TagKey<ConfiguredStructureFeature<?, ?>> readStructure(JsonObject jsonObject) {
            if (jsonObject.has("destination")) {
                String string = GsonHelper.getAsString(jsonObject, "destination");
                return TagKey.create(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, new ResourceLocation(string));
            } else {
                return ExplorationMapFunction.DEFAULT_FEATURE;
            }
        }
    }
}

