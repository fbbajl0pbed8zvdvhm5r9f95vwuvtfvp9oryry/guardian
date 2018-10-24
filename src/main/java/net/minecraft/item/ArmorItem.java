package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ArmorItem extends Item {
    private static final UUID[] ARMOR_MODIFIER_UUIDS = new UUID[]{
        UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B"),
        UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"),
        UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"),
        UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150")
    };
    public static final DispenseBehavior DISPENSE_BEHAVIOR = new DispenseItemBehavior() {
        @Override
        protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            ItemStack itemStack2 = ArmorItem.dispense(iBlockSource, itemStack);
            return itemStack2.isEmpty() ? super.dispenseItem(iBlockSource, itemStack) : itemStack2;
        }
    };
    protected final EquipmentSlot slot;
    protected final int protection;
    protected final float toughness;
    protected final ArmorTier tier;

    public static ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
        BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
        List<LivingEntity> list = iBlockSource.getWorld()
            .getEntities(LivingEntity.class, new Box(blockPos), EntityFilter.NOT_SPECTATOR.and(new EntityFilter.CanPickUpItemsFilter(itemStack)));
        if (list.isEmpty()) {
            return ItemStack.EMPTY;
        }

        LivingEntity livingEntity = list.get(0);
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        ItemStack itemStack2 = itemStack.split(1);
        livingEntity.setEquipment(equipmentSlot, itemStack2);
        if (livingEntity instanceof MobEntity) {
            ((MobEntity)livingEntity).setInventoryDropChances(equipmentSlot, 2.0F);
            ((MobEntity)livingEntity).setPersistent();
        }

        return itemStack;
    }

    public ArmorItem(ArmorTier armorTier, EquipmentSlot equipmentSlot, Item.Properties properties) {
        super(properties.maxDamage(armorTier.getDurability(equipmentSlot)));
        this.tier = armorTier;
        this.slot = equipmentSlot;
        this.protection = armorTier.getProtection(equipmentSlot);
        this.toughness = armorTier.getToughness();
        DispenserBlock.registerDispenseBehavior(this, DISPENSE_BEHAVIOR);
    }

    public EquipmentSlot getSlot() {
        return this.slot;
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }

    public ArmorTier getTier() {
        return this.tier;
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return this.tier.getRepairIngredient().test(itemStack2) || super.isRepairable(itemStack, itemStack2);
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

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == this.slot) {
            multimap.put(
                EntityAttributes.ARMOR.getName(),
                new AttributeModifier(ARMOR_MODIFIER_UUIDS[equipmentSlot.getId()], "Armor modifier", this.protection, AttributeModifier.C_61314145.ADDITION)
            );
            multimap.put(
                EntityAttributes.ARMOR_TOUGHNESS.getName(),
                new AttributeModifier(ARMOR_MODIFIER_UUIDS[equipmentSlot.getId()], "Armor toughness", this.toughness, AttributeModifier.C_61314145.ADDITION)
            );
        }

        return multimap;
    }

    public int getProtection() {
        return this.protection;
    }
}

