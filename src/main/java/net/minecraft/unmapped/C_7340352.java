package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7340352 extends LootItemFunction {
    private static final Logger f_0140354 = LogManager.getLogger();
    private final Text f_6802291;
    @Nullable
    private final LootContext.EntityTarget f_5938334;

    private C_7340352(LootEntityProperty[] lootEntityPropertys, @Nullable Text text, @Nullable LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_6802291 = text;
        this.f_5938334 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return this.f_5938334 != null ? ImmutableSet.of(this.f_5938334.m_5118136()) : ImmutableSet.of();
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (this.f_6802291 != null) {
            Text text = this.f_6802291;
            if (this.f_5938334 != null) {
                Entity entity = lootContext.m_9437712(this.f_5938334.m_5118136());
                if (entity != null) {
                    try {
                        text = TextUtils.m_2905418(entity.createCommandSourceStack(), text, entity);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        f_0140354.warn("Failed to resolve text component", commandSyntaxException);
                    }
                }
            }

            itemStack.setHoverName(text);
        }

        return itemStack;
    }

    public static class C_7279058 extends LootItemFunction.C_2184782<C_7340352> {
        public C_7279058() {
            super(new Identifier("set_name"), C_7340352.class);
        }

        public void m_6694184(JsonObject jsonObject, C_7340352 c_7340352, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_7340352, jsonSerializationContext);
            if (c_7340352.f_6802291 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_7340352.f_6802291));
            }

            if (c_7340352.f_5938334 != null) {
                jsonObject.add("entity", jsonSerializationContext.serialize(c_7340352.f_5938334));
            }
        }

        public C_7340352 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            LootContext.EntityTarget entityTarget = JsonUtils.deserializeOrDefault(
                jsonObject, "entity", null, jsonDeserializationContext, LootContext.EntityTarget.class
            );
            return new C_7340352(lootEntityPropertys, text, entityTarget);
        }
    }
}

