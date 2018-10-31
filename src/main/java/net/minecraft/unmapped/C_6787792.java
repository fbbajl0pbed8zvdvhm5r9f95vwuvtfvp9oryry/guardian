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

public class C_6787792 extends LootItemFunction {
    private final LootContext.EntityTarget f_7387719;

    public C_6787792(LootEntityProperty[] lootEntityPropertys, LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_7387719 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(this.f_7387719.m_5118136());
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() == Items.PLAYER_HEAD) {
            Entity entity = lootContext.m_9437712(this.f_7387719.m_5118136());
            if (entity instanceof PlayerEntity) {
                GameProfile gameProfile = ((PlayerEntity)entity).getGameProfile();
                itemStack.getOrCreateNbt().put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
            }
        }

        return itemStack;
    }

    public static class C_7457762 extends LootItemFunction.C_2184782<C_6787792> {
        public C_7457762() {
            super(new Identifier("fill_player_head"), C_6787792.class);
        }

        public void m_6694184(JsonObject jsonObject, C_6787792 c_6787792, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_6787792, jsonSerializationContext);
            jsonObject.add("entity", jsonSerializationContext.serialize(c_6787792.f_7387719));
        }

        public C_6787792 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootContext.EntityTarget entityTarget = JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class);
            return new C_6787792(lootEntityPropertys, entityTarget);
        }
    }
}

