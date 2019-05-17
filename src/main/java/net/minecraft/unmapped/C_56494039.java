package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_56494039 extends LootItemFunction {
    private static final Logger f_86081526 = LogManager.getLogger();
    private final Text f_27099348;
    @Nullable
    private final LootContext.EntityTarget f_60355266;

    private C_56494039(LootEntityProperty[] lootEntityPropertys, @Nullable Text text, @Nullable LootContext.EntityTarget entityTarget) {
        super(lootEntityPropertys);
        this.f_27099348 = text;
        this.f_60355266 = entityTarget;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return this.f_60355266 != null ? ImmutableSet.of(this.f_60355266.m_08857173()) : ImmutableSet.of();
    }

    public static UnaryOperator<Text> m_89670002(LootContext lootContext, @Nullable LootContext.EntityTarget entityTarget) {
        if (entityTarget != null) {
            Entity entity = lootContext.m_16290666(entityTarget.m_08857173());
            if (entity != null) {
                CommandSourceStack commandSourceStack = entity.createCommandSourceStack().withPermissions(2);
                return text -> {
                    try {
                        return TextUtils.m_58513138(commandSourceStack, text, entity, 0);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        f_86081526.warn("Failed to resolve text component", commandSyntaxException);
                        return text;
                    }
                };
            }
        }

        return text -> text;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (this.f_27099348 != null) {
            itemStack.setHoverName(m_89670002(lootContext, this.f_60355266).apply(this.f_27099348));
        }

        return itemStack;
    }

    public static class C_69617555 extends LootItemFunction.C_95443618<C_56494039> {
        public C_69617555() {
            super(new Identifier("set_name"), C_56494039.class);
        }

        public void m_63636645(JsonObject jsonObject, C_56494039 c_56494039, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_56494039, jsonSerializationContext);
            if (c_56494039.f_27099348 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_56494039.f_27099348));
            }

            if (c_56494039.f_60355266 != null) {
                jsonObject.add("entity", jsonSerializationContext.serialize(c_56494039.f_60355266));
            }
        }

        public C_56494039 m_71302967(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            LootContext.EntityTarget entityTarget = JsonUtils.deserializeOrDefault(
                jsonObject, "entity", null, jsonDeserializationContext, LootContext.EntityTarget.class
            );
            return new C_56494039(lootEntityPropertys, text, entityTarget);
        }
    }
}

