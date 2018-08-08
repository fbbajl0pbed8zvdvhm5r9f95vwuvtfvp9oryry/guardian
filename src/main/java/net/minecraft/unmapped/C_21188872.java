package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Locale;
import java.util.Random;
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
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_21188872 extends LootItemFunction {
    private static final Logger f_51592967 = LogManager.getLogger();
    private final String f_06299815;
    private final MapDecoration.Type f_90289455;
    private final byte f_09817782;
    private final int f_01041764;
    private final boolean f_15018151;

    public C_21188872(LootItemCondition[] lootItemConditions, String string, MapDecoration.Type type, byte b, int i, boolean bl) {
        super(lootItemConditions);
        this.f_06299815 = string;
        this.f_90289455 = type;
        this.f_09817782 = b;
        this.f_01041764 = i;
        this.f_15018151 = bl;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (itemStack.getItem() != Items.EMPTY_MAP) {
            return itemStack;
        } else {
            BlockPos blockPos = lootContext.getPosition();
            if (blockPos == null) {
                return itemStack;
            } else {
                ServerWorld serverWorld = lootContext.getWorld();
                BlockPos blockPos2 = serverWorld.findNearestStructure(this.f_06299815, blockPos, this.f_01041764, this.f_15018151);
                if (blockPos2 != null) {
                    ItemStack itemStack2 = FilledMapItem.of(serverWorld, blockPos2.getX(), blockPos2.getZ(), this.f_09817782, true, true);
                    FilledMapItem.updateExplorationMap(serverWorld, itemStack2);
                    SavedMapData.addDecoration(itemStack2, blockPos2, "+", this.f_90289455);
                    itemStack2.setHoverName(new TranslatableText("filled_map." + this.f_06299815.toLowerCase(Locale.ROOT)));
                    return itemStack2;
                } else {
                    return itemStack;
                }
            }
        }
    }

    public static class C_43001445 extends LootItemFunction.Serializer<C_21188872> {
        protected C_43001445() {
            super(new Identifier("exploration_map"), C_21188872.class);
        }

        public void m_42881860(JsonObject jsonObject, C_21188872 c_21188872, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("destination", jsonSerializationContext.serialize(c_21188872.f_06299815));
            jsonObject.add("decoration", jsonSerializationContext.serialize(c_21188872.f_90289455.toString().toLowerCase(Locale.ROOT)));
        }

        public C_21188872 m_61974260(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            String string = jsonObject.has("destination") ? JsonUtils.getString(jsonObject, "destination") : "Buried_Treasure";
            string = Feature.STRUCTURES.containsKey(string.toLowerCase(Locale.ROOT)) ? string : "Buried_Treasure";
            String string2 = jsonObject.has("decoration") ? JsonUtils.getString(jsonObject, "decoration") : "mansion";
            MapDecoration.Type type = MapDecoration.Type.MANSION;

            try {
                type = MapDecoration.Type.valueOf(string2.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException illegalArgumentException) {
                C_21188872.f_51592967.error("Error while parsing loot table decoration entry. Found {}. Defaulting to MANSION", string2);
            }

            byte b = jsonObject.has("zoom") ? JsonUtils.m_22820545(jsonObject, "zoom") : 2;
            int i = jsonObject.has("search_radius") ? JsonUtils.getInteger(jsonObject, "search_radius") : 50;
            boolean bl = jsonObject.has("skip_existing_chunks") ? JsonUtils.getBoolean(jsonObject, "skip_existing_chunks") : true;
            return new C_21188872(lootItemConditions, string, type, b, i, bl);
        }
    }
}

