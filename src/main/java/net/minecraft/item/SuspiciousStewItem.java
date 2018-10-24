package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public class SuspiciousStewItem extends FoodItem {
    public SuspiciousStewItem(int i, Item.Properties properties) {
        super(i, 0.6F, false, properties);
    }

    public static void addEffectToItem(ItemStack itemStack, StatusEffect statusEffect, int i) {
        NbtCompound nbtCompound = itemStack.getOrCreateNbt();
        NbtList nbtList = nbtCompound.getList("Effects", 9);
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putByte("EffectId", (byte)StatusEffect.getId(statusEffect));
        nbtCompound2.putInt("EffectDuration", i);
        nbtList.add(nbtCompound2);
        nbtCompound.put("Effects", nbtList);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        super.finishUsing(itemStack, world, livingEntity);
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("Effects", 9)) {
            NbtList nbtList = nbtCompound.getList("Effects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                int j = 160;
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                if (nbtCompound2.contains("EffectDuration", 3)) {
                    j = nbtCompound2.getInt("EffectDuration");
                }

                StatusEffect statusEffect = StatusEffect.byId(nbtCompound2.getByte("EffectId"));
                if (statusEffect != null) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(statusEffect, j));
                }
            }
        }

        return new ItemStack(Items.BOWL);
    }
}

