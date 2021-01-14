package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * A LootItemCondition that does a random chance check with a bonus based on the {@linkplain EnchantmentHelper#getMobLooting looting enchantment}.
 */
public class LootItemRandomChanceWithLootingCondition implements LootItemCondition {
    private final float percent;
    private final float lootingMultiplier;

    private LootItemRandomChanceWithLootingCondition(float percent, float lootingMultiplier) {
        this.percent = percent;
        this.lootingMultiplier = lootingMultiplier;
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE_WITH_LOOTING;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.KILLER_ENTITY);
    }

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getParamOrNull(LootContextParams.KILLER_ENTITY);
        int i = 0;
        if (entity instanceof LivingEntity) {
            i = EnchantmentHelper.getMobLooting((LivingEntity)entity);
        }

        return lootContext.getRandom().nextFloat() < this.percent + i * this.lootingMultiplier;
    }

    /**
     * @param chance The base chance
     * @param lootingMultiplier The multiplier for the looting level. The result of the multiplication is added to the chance.
     */
    public static LootItemCondition.Builder randomChanceAndLootingBoost(float chance, float lootingMultiplier) {
        return () -> new LootItemRandomChanceWithLootingCondition(chance, lootingMultiplier);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<LootItemRandomChanceWithLootingCondition> {
        public void serialize(
            JsonObject jsonObject,
            LootItemRandomChanceWithLootingCondition lootItemRandomChanceWithLootingCondition,
            JsonSerializationContext jsonSerializationContext
        ) {
            jsonObject.addProperty("chance", lootItemRandomChanceWithLootingCondition.percent);
            jsonObject.addProperty("looting_multiplier", lootItemRandomChanceWithLootingCondition.lootingMultiplier);
        }

        public LootItemRandomChanceWithLootingCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new LootItemRandomChanceWithLootingCondition(
                GsonHelper.getAsFloat(jsonObject, "chance"), GsonHelper.getAsFloat(jsonObject, "looting_multiplier")
            );
        }
    }
}

