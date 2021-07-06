package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Convert any empty maps into explorer maps that lead to a structure that is nearest to the current {@linkplain LootContextParams.ORIGIN}, if present.
 */
public class ExplorationMapFunction extends LootItemConditionalFunction {
    static final Logger LOGGER = LogManager.getLogger();
    public static final StructureFeature<?> DEFAULT_FEATURE = StructureFeature.BURIED_TREASURE;
    public static final String DEFAULT_DECORATION_NAME = "mansion";
    public static final MapDecoration.Type DEFAULT_DECORATION = MapDecoration.Type.MANSION;
    public static final byte DEFAULT_ZOOM = 2;
    public static final int DEFAULT_SEARCH_RADIUS = 50;
    public static final boolean DEFAULT_SKIP_EXISTING = true;
    final StructureFeature<?> destination;
    final MapDecoration.Type mapDecoration;
    final byte zoom;
    final int searchRadius;
    final boolean skipKnownStructures;

    ExplorationMapFunction(
        LootItemCondition[] conditions,
        StructureFeature<?> destination,
        MapDecoration.Type mapDecoration,
        byte zoom,
        int searchRadius,
        boolean skipKnownStructures
    ) {
        super(conditions);
        this.destination = destination;
        this.mapDecoration = mapDecoration;
        this.zoom = zoom;
        this.searchRadius = searchRadius;
        this.skipKnownStructures = skipKnownStructures;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.EXPLORATION_MAP;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.ORIGIN);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (!stack.is(Items.MAP)) {
            return stack;
        }

        Vec3 vec3 = context.getParamOrNull(LootContextParams.ORIGIN);
        if (vec3 != null) {
            ServerLevel serverLevel = context.getLevel();
            BlockPos blockPos = serverLevel.findNearestMapFeature(this.destination, new BlockPos(vec3), this.searchRadius, this.skipKnownStructures);
            if (blockPos != null) {
                ItemStack itemStack = MapItem.create(serverLevel, blockPos.getX(), blockPos.getZ(), this.zoom, true, true);
                MapItem.renderBiomePreviewMap(serverLevel, itemStack);
                MapItemSavedData.addTargetDecoration(itemStack, blockPos, "+", this.mapDecoration);
                itemStack.setHoverName(new TranslatableComponent("filled_map." + this.destination.getFeatureName().toLowerCase(Locale.ROOT)));
                return itemStack;
            }
        }

        return stack;
    }

    public static ExplorationMapFunction.Builder makeExplorationMap() {
        return new ExplorationMapFunction.Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<ExplorationMapFunction.Builder> {
        private StructureFeature<?> destination = ExplorationMapFunction.DEFAULT_FEATURE;
        private MapDecoration.Type mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
        private byte zoom = 2;
        private int searchRadius = 50;
        private boolean skipKnownStructures = true;

        protected ExplorationMapFunction.Builder getThis() {
            return this;
        }

        public ExplorationMapFunction.Builder setDestination(StructureFeature<?> structureFeature) {
            this.destination = structureFeature;
            return this;
        }

        public ExplorationMapFunction.Builder setMapDecoration(MapDecoration.Type type) {
            this.mapDecoration = type;
            return this;
        }

        public ExplorationMapFunction.Builder setZoom(byte b) {
            this.zoom = b;
            return this;
        }

        public ExplorationMapFunction.Builder setSearchRadius(int i) {
            this.searchRadius = i;
            return this;
        }

        public ExplorationMapFunction.Builder setSkipKnownStructures(boolean bl) {
            this.skipKnownStructures = bl;
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new ExplorationMapFunction(
                this.getConditions(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures
            );
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<ExplorationMapFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, ExplorationMapFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            if (!value.destination.equals(ExplorationMapFunction.DEFAULT_FEATURE)) {
                json.add("destination", serializationContext.serialize(value.destination.getFeatureName()));
            }

            if (value.mapDecoration != ExplorationMapFunction.DEFAULT_DECORATION) {
                json.add("decoration", serializationContext.serialize(value.mapDecoration.toString().toLowerCase(Locale.ROOT)));
            }

            if (value.zoom != 2) {
                json.addProperty("zoom", value.zoom);
            }

            if (value.searchRadius != 50) {
                json.addProperty("search_radius", value.searchRadius);
            }

            if (!value.skipKnownStructures) {
                json.addProperty("skip_existing_chunks", value.skipKnownStructures);
            }
        }

        public ExplorationMapFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            StructureFeature<?> structureFeature = readStructure(object);
            String string = object.has("decoration") ? GsonHelper.getAsString(object, "decoration") : "mansion";
            MapDecoration.Type type = ExplorationMapFunction.DEFAULT_DECORATION;

            try {
                type = MapDecoration.Type.valueOf(string.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException illegalArgumentException) {
                ExplorationMapFunction.LOGGER
                    .error("Error while parsing loot table decoration entry. Found {}. Defaulting to {}", string, ExplorationMapFunction.DEFAULT_DECORATION);
            }

            byte b = GsonHelper.getAsByte(object, "zoom", (byte)2);
            int i = GsonHelper.getAsInt(object, "search_radius", 50);
            boolean bl = GsonHelper.getAsBoolean(object, "skip_existing_chunks", true);
            return new ExplorationMapFunction(conditions, structureFeature, type, b, i, bl);
        }

        private static StructureFeature<?> readStructure(JsonObject jsonObject) {
            if (jsonObject.has("destination")) {
                String string = GsonHelper.getAsString(jsonObject, "destination");
                StructureFeature<?> structureFeature = StructureFeature.STRUCTURES_REGISTRY.get(string.toLowerCase(Locale.ROOT));
                if (structureFeature != null) {
                    return structureFeature;
                }
            }

            return ExplorationMapFunction.DEFAULT_FEATURE;
        }
    }
}

