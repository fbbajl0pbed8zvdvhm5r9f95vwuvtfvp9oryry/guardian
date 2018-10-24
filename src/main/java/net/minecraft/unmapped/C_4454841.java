package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Locale;
import java.util.Set;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_4454841 extends LootItemFunction {
    private static final Logger f_5643244 = LogManager.getLogger();
    public static final MapDecoration.Type f_8991677 = MapDecoration.Type.MANSION;
    private final String f_0255092;
    private final MapDecoration.Type f_9136848;
    private final byte f_8512216;
    private final int f_5269070;
    private final boolean f_2127645;

    private C_4454841(LootEntityProperty[] lootEntityPropertys, String string, MapDecoration.Type type, byte b, int i, boolean bl) {
        super(lootEntityPropertys);
        this.f_0255092 = string;
        this.f_9136848 = type;
        this.f_8512216 = b;
        this.f_5269070 = i;
        this.f_2127645 = bl;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.POSITION);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() != Items.EMPTY_MAP) {
            return itemStack;
        }

        BlockPos blockPos = lootContext.m_9437712(LootContextParameters.POSITION);
        if (blockPos != null) {
            ServerWorld serverWorld = lootContext.getWorld();
            BlockPos blockPos2 = serverWorld.findNearestStructure(this.f_0255092, blockPos, this.f_5269070, this.f_2127645);
            if (blockPos2 != null) {
                ItemStack itemStack2 = FilledMapItem.of(serverWorld, blockPos2.getX(), blockPos2.getZ(), this.f_8512216, true, true);
                FilledMapItem.updateExplorationMap(serverWorld, itemStack2);
                SavedMapData.addDecoration(itemStack2, blockPos2, "+", this.f_9136848);
                itemStack2.setHoverName(new TranslatableText("filled_map." + this.f_0255092.toLowerCase(Locale.ROOT)));
                return itemStack2;
            }
        }

        return itemStack;
    }

    public static C_4454841.C_6029554 m_1922871() {
        return new C_4454841.C_6029554();
    }

    public static class C_4383716 extends LootItemFunction.C_2184782<C_4454841> {
        protected C_4383716() {
            super(new Identifier("exploration_map"), C_4454841.class);
        }

        public void m_3867471(JsonObject jsonObject, C_4454841 c_4454841, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_4454841, jsonSerializationContext);
            if (!c_4454841.f_0255092.equals("Buried_Treasure")) {
                jsonObject.add("destination", jsonSerializationContext.serialize(c_4454841.f_0255092));
            }

            if (c_4454841.f_9136848 != C_4454841.f_8991677) {
                jsonObject.add("decoration", jsonSerializationContext.serialize(c_4454841.f_9136848.toString().toLowerCase(Locale.ROOT)));
            }

            if (c_4454841.f_8512216 != 2) {
                jsonObject.addProperty("zoom", c_4454841.f_8512216);
            }

            if (c_4454841.f_5269070 != 50) {
                jsonObject.addProperty("search_radius", c_4454841.f_5269070);
            }

            if (!c_4454841.f_2127645) {
                jsonObject.addProperty("skip_existing_chunks", c_4454841.f_2127645);
            }
        }

        public C_4454841 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            String string = jsonObject.has("destination") ? JsonUtils.getString(jsonObject, "destination") : "Buried_Treasure";
            string = Feature.DEFAULT_SPAWN_ENTRIES.containsKey(string.toLowerCase(Locale.ROOT)) ? string : "Buried_Treasure";
            String string2 = jsonObject.has("decoration") ? JsonUtils.getString(jsonObject, "decoration") : "mansion";
            MapDecoration.Type type = C_4454841.f_8991677;

            try {
                type = MapDecoration.Type.valueOf(string2.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException illegalArgumentException) {
                C_4454841.f_5643244.error("Error while parsing loot table decoration entry. Found {}. Defaulting to " + C_4454841.f_8991677, string2);
            }

            byte b = JsonUtils.m_0544166(jsonObject, "zoom", (byte)2);
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "search_radius", 50);
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "skip_existing_chunks", true);
            return new C_4454841(lootEntityPropertys, string, type, b, i, bl);
        }
    }

    public static class C_6029554 extends LootItemFunction.C_0997128<C_4454841.C_6029554> {
        private String f_2834189 = "Buried_Treasure";
        private MapDecoration.Type f_3994614 = C_4454841.f_8991677;
        private byte f_0097114 = 2;
        private int f_8726179 = 50;
        private boolean f_5004035 = true;

        protected C_4454841.C_6029554 m_4423247() {
            return this;
        }

        public C_4454841.C_6029554 m_5465897(String string) {
            this.f_2834189 = string;
            return this;
        }

        public C_4454841.C_6029554 m_0524125(MapDecoration.Type type) {
            this.f_3994614 = type;
            return this;
        }

        public C_4454841.C_6029554 m_0800165(byte b) {
            this.f_0097114 = b;
            return this;
        }

        public C_4454841.C_6029554 m_7707849(boolean bl) {
            this.f_5004035 = bl;
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new C_4454841(this.m_2146175(), this.f_2834189, this.f_3994614, this.f_0097114, this.f_8726179, this.f_5004035);
        }
    }
}

