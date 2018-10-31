package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.authlib.GameProfile;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_84681933 extends LootItemFunction {
    private final LootContext.EntityTarget f_96746461;

    public C_84681933(LootEntityProperty[] lootEntityPropertys, LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_96746461 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(this.f_96746461.m_08857173());
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() == Items.PLAYER_HEAD) {
            Entity entity = lootContext.m_16290666(this.f_96746461.m_08857173());
            if (entity instanceof PlayerEntity) {
                GameProfile gameProfile = ((PlayerEntity)entity).getGameProfile();
                itemStack.getOrCreateNbt().put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
            }
        }

        return itemStack;
    }

    public static class C_58755975 extends LootItemFunction.C_95443618<C_84681933> {
        public C_58755975() {
            super(new Identifier("fill_player_head"), C_84681933.class);
        }

        public void m_49275193(JsonObject jsonObject, C_84681933 c_84681933, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_84681933, jsonSerializationContext);
            jsonObject.add("entity", jsonSerializationContext.serialize(c_84681933.f_96746461));
        }

        public C_84681933 m_68071474(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootContext.EntityTarget entityTarget = JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class);
            return new C_84681933(lootEntityPropertys, entityTarget);
        }
    }
}

