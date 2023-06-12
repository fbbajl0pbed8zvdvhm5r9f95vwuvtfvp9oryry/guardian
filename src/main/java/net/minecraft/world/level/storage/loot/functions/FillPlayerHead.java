package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.authlib.GameProfile;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that applies the {@code "SkullOwner"} NBT tag to any player heads based on the given {@link LootContext.EntityTarget}.
 * If the given target does not resolve to a player, nothing happens.
 */
public class FillPlayerHead extends LootItemConditionalFunction {
    final LootContext.EntityTarget entityTarget;

    public FillPlayerHead(LootItemCondition[] conditions, LootContext.EntityTarget entityTarget) {
        super(conditions);
        this.entityTarget = entityTarget;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.FILL_PLAYER_HEAD;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.entityTarget.getParam());
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.is(Items.PLAYER_HEAD)) {
            Entity entity = context.getParamOrNull(this.entityTarget.getParam());
            if (entity instanceof Player) {
                GameProfile gameProfile = ((Player)entity).getGameProfile();
                stack.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), gameProfile));
            }
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> fillPlayerHead(LootContext.EntityTarget entityTarget) {
        return simpleBuilder(conditions -> new FillPlayerHead(conditions, entityTarget));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<FillPlayerHead> {
        /**
         * Serialize the {@link FillPlayerHead} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, FillPlayerHead fillPlayerHead, JsonSerializationContext serializationContext) {
            super.serialize(json, fillPlayerHead, serializationContext);
            json.add("entity", serializationContext.serialize(fillPlayerHead.entityTarget));
        }

        public FillPlayerHead deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            LootContext.EntityTarget entityTarget = GsonHelper.getAsObject(object, "entity", deserializationContext, LootContext.EntityTarget.class);
            return new FillPlayerHead(conditions, entityTarget);
        }
    }
}

