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

public class C_0427905 implements LootEntityProperty {
    private final LocationPredicate f_5494608;

    private C_0427905(LocationPredicate locationPredicate) {
        this.f_5494608 = locationPredicate;
    }

    public boolean test(LootContext lootContext) {
        BlockPos blockPos = lootContext.m_9437712(LootContextParameters.POSITION);
        return blockPos != null && this.f_5494608.matches(lootContext.getWorld(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static LootEntityProperty.C_4630898 m_8189913(LocationPredicate.C_9884105 c_9884105) {
        return () -> new C_0427905(c_9884105.m_6474929());
    }

    public static class C_2073242 extends LootEntityProperty.C_8711434<C_0427905> {
        public C_2073242() {
            super(new Identifier("location_check"), C_0427905.class);
        }

        public void m_7088413(JsonObject jsonObject, C_0427905 c_0427905, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("predicate", c_0427905.f_5494608.toJson());
        }

        public C_0427905 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("predicate"));
            return new C_0427905(locationPredicate);
        }
    }
}

