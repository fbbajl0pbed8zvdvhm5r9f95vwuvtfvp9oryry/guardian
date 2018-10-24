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

public class C_21188872 extends LootItemFunction {
    private static final Logger f_51592967 = LogManager.getLogger();
    public static final MapDecoration.Type f_73984314 = MapDecoration.Type.MANSION;
    private final String f_06299815;
    private final MapDecoration.Type f_90289455;
    private final byte f_09817782;
    private final int f_01041764;
    private final boolean f_15018151;

    private C_21188872(LootEntityProperty[] lootEntityPropertys, String string, MapDecoration.Type type, byte b, int i, boolean bl) {
        super(lootEntityPropertys);
        this.f_06299815 = string;
        this.f_90289455 = type;
        this.f_09817782 = b;
        this.f_01041764 = i;
        this.f_15018151 = bl;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.POSITION);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() != Items.EMPTY_MAP) {
            return itemStack;
        }

        BlockPos blockPos = lootContext.m_16290666(LootContextParameters.POSITION);
        if (blockPos != null) {
            ServerWorld serverWorld = lootContext.getWorld();
            BlockPos blockPos2 = serverWorld.findNearestStructure(this.f_06299815, blockPos, this.f_01041764, this.f_15018151);
            if (blockPos2 != null) {
                ItemStack itemStack2 = FilledMapItem.of(serverWorld, blockPos2.getX(), blockPos2.getZ(), this.f_09817782, true, true);
                FilledMapItem.updateExplorationMap(serverWorld, itemStack2);
                SavedMapData.addDecoration(itemStack2, blockPos2, "+", this.f_90289455);
                itemStack2.setHoverName(new TranslatableText("filled_map." + this.f_06299815.toLowerCase(Locale.ROOT)));
                return itemStack2;
            }
        }

        return itemStack;
    }

    public static C_21188872.C_53598450 m_35476034() {
        return new C_21188872.C_53598450();
    }

    public static class C_43001445 extends LootItemFunction.C_95443618<C_21188872> {
        protected C_43001445() {
            super(new Identifier("exploration_map"), C_21188872.class);
        }

        public void m_42881860(JsonObject jsonObject, C_21188872 c_21188872, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_21188872, jsonSerializationContext);
            if (!c_21188872.f_06299815.equals("Buried_Treasure")) {
                jsonObject.add("destination", jsonSerializationContext.serialize(c_21188872.f_06299815));
            }

            if (c_21188872.f_90289455 != C_21188872.f_73984314) {
                jsonObject.add("decoration", jsonSerializationContext.serialize(c_21188872.f_90289455.toString().toLowerCase(Locale.ROOT)));
            }

            if (c_21188872.f_09817782 != 2) {
                jsonObject.addProperty("zoom", c_21188872.f_09817782);
            }

            if (c_21188872.f_01041764 != 50) {
                jsonObject.addProperty("search_radius", c_21188872.f_01041764);
            }

            if (!c_21188872.f_15018151) {
                jsonObject.addProperty("skip_existing_chunks", c_21188872.f_15018151);
            }
        }

        public C_21188872 m_61974260(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            String string = jsonObject.has("destination") ? JsonUtils.getString(jsonObject, "destination") : "Buried_Treasure";
            string = Feature.DEFAULT_SPAWN_ENTRIES.containsKey(string.toLowerCase(Locale.ROOT)) ? string : "Buried_Treasure";
            String string2 = jsonObject.has("decoration") ? JsonUtils.getString(jsonObject, "decoration") : "mansion";
            MapDecoration.Type type = C_21188872.f_73984314;

            try {
                type = MapDecoration.Type.valueOf(string2.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException illegalArgumentException) {
                C_21188872.f_51592967.error("Error while parsing loot table decoration entry. Found {}. Defaulting to " + C_21188872.f_73984314, string2);
            }

            byte b = JsonUtils.m_96076146(jsonObject, "zoom", (byte)2);
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "search_radius", 50);
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "skip_existing_chunks", true);
            return new C_21188872(lootEntityPropertys, string, type, b, i, bl);
        }
    }

    public static class C_53598450 extends LootItemFunction.C_16118229<C_21188872.C_53598450> {
        private String f_53667151 = "Buried_Treasure";
        private MapDecoration.Type f_73338146 = C_21188872.f_73984314;
        private byte f_03676601 = 2;
        private int f_92243283 = 50;
        private boolean f_21110567 = true;

        protected C_21188872.C_53598450 m_86556021() {
            return this;
        }

        public C_21188872.C_53598450 m_19936349(String string) {
            this.f_53667151 = string;
            return this;
        }

        public C_21188872.C_53598450 m_85829487(MapDecoration.Type type) {
            this.f_73338146 = type;
            return this;
        }

        public C_21188872.C_53598450 m_43087686(byte b) {
            this.f_03676601 = b;
            return this;
        }

        public C_21188872.C_53598450 m_85766490(boolean bl) {
            this.f_21110567 = bl;
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new C_21188872(this.m_16731334(), this.f_53667151, this.f_73338146, this.f_03676601, this.f_92243283, this.f_21110567);
        }
    }
}

