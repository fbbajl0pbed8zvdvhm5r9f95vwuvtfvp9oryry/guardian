package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class FillPlayerHead extends LootItemConditionalFunction {
    public static final Codec<FillPlayerHead> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter((fillPlayerHead) -> {
            return fillPlayerHead.entityTarget;
        })).apply(instance, (BiFunction)(FillPlayerHead::new));
    });
    private final LootContext.EntityTarget entityTarget;

    public FillPlayerHead(List<LootItemCondition> list, LootContext.EntityTarget entityTarget) {
        super(list);
        this.entityTarget = entityTarget;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.FILL_PLAYER_HEAD;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.entityTarget.getParam());
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.is(Items.PLAYER_HEAD)) {
            Object var4 = lootContext.getParamOrNull(this.entityTarget.getParam());
            if (var4 instanceof Player) {
                Player player = (Player)var4;
                GameProfile gameProfile = player.getGameProfile();
                itemStack.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), gameProfile));
            }
        }

        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> fillPlayerHead(LootContext.EntityTarget entityTarget) {
        return simpleBuilder((list) -> {
            return new FillPlayerHead(list, entityTarget);
        });
    }
}

