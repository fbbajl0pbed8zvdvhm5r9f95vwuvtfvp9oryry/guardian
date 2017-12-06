package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ElytraItem extends Item {
    public ElytraItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(432);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        this.addProperty(new Identifier("broken"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                return ElytraItem.canFly(itemStack) ? 0.0F : 1.0F;
            }
        });
        DispenserBlock.registerDispenseBehavior(this, ArmorItem.DISPENSE_BEHAVIOR);
    }

    public static boolean canFly(ItemStack itemStack) {
        return itemStack.getDamage() < itemStack.getMaxDamage() - 1;
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack2.getItem() == Items.LEATHER;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        ItemStack itemStack2 = playerEntity.getEquipment(equipmentSlot);
        if (itemStack2.isEmpty()) {
            playerEntity.setEquipment(equipmentSlot, itemStack.copy());
            itemStack.setSize(0);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }
}

