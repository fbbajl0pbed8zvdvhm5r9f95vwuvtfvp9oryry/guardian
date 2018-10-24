package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.advancement.criterion.LocationPredicate;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_24054759 implements LootEntityProperty {
    private final LocationPredicate f_83653750;

    private C_24054759(LocationPredicate locationPredicate) {
        this.f_83653750 = locationPredicate;
    }

    public boolean test(LootContext lootContext) {
        BlockPos blockPos = lootContext.m_16290666(LootContextParameters.POSITION);
        return blockPos != null && this.f_83653750.matches(lootContext.getWorld(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static LootEntityProperty.C_99902508 m_58120862(LocationPredicate.C_33264085 c_33264085) {
        return () -> new C_24054759(c_33264085.m_64473847());
    }

    public static class C_17484277 extends LootEntityProperty.C_76358819<C_24054759> {
        public C_17484277() {
            super(new Identifier("location_check"), C_24054759.class);
        }

        public void m_51986878(JsonObject jsonObject, C_24054759 c_24054759, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_24054759.f_83653750.toJson());
        }

        public C_24054759 m_56714462(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("predicate"));
            return new C_24054759(locationPredicate);
        }
    }
}

