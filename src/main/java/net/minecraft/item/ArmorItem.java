package net.minecraft.item;

import com.google.common.base.Predicates;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ArmorItem extends Item {
    private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};
    private static final UUID[] ARMOR_MODIFIER_UUIDS = new UUID[]{
        UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B"),
        UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"),
        UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"),
        UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150")
    };
    public static final String[] EMPTY_SLOTS = new String[]{
        "minecraft:items/empty_armor_slot_boots",
        "minecraft:items/empty_armor_slot_leggings",
        "minecraft:items/empty_armor_slot_chestplate",
        "minecraft:items/empty_armor_slot_helmet"
    };
    public static final DispenseBehavior DISPENSE_BEHAVIOR = new DispenseItemBehavior() {
        @Override
        protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            ItemStack itemStack2 = ArmorItem.dispense(iBlockSource, itemStack);
            return itemStack2 != null ? itemStack2 : super.dispenseItem(iBlockSource, itemStack);
        }
    };
    public final EquipmentSlot slot;
    public final int protection;
    public final float toughness;
    public final int material;
    private final ArmorItem.Tier tier;

    public static ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
        BlockPos blockPos = iBlockSource.getPos().offset(DispenserBlock.getDirection(iBlockSource.getBlockMetadata()));
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        Box box = new Box(i, j, k, i + 1, j + 1, k + 1);
        List<LivingEntity> list = iBlockSource.getWorld()
            .getEntitiesOfType(LivingEntity.class, box, Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityFilter.CanPickUpItemsFilter(itemStack)));
        if (list.isEmpty()) {
            return null;
        }

        LivingEntity livingEntity = list.get(0);
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.size = 1;
        livingEntity.setEquipment(equipmentSlot, itemStack2);
        if (livingEntity instanceof MobEntity) {
            ((MobEntity)livingEntity).setInventoryDropChances(equipmentSlot, 2.0F);
        }

        itemStack.size--;
        return itemStack;
    }

    public ArmorItem(ArmorItem.Tier tier, int i, EquipmentSlot equipmentSlot) {
        this.tier = tier;
        this.slot = equipmentSlot;
        this.material = i;
        this.protection = tier.getProtection(equipmentSlot);
        this.setMaxDamage(tier.getDurability(equipmentSlot));
        this.toughness = tier.getToughness();
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        DispenserBlock.BEHAVIORS.put(this, DISPENSE_BEHAVIOR);
    }

    @Environment(EnvType.CLIENT)
    public EquipmentSlot getSlot() {
        return this.slot;
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }

    public ArmorItem.Tier getTier() {
        return this.tier;
    }

    public boolean hasColor(ItemStack itemStack) {
        if (this.tier != ArmorItem.Tier.CLOTH) {
            return false;
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null && nbtCompound.contains("display", 10) ? nbtCompound.getCompound("display").contains("color", 3) : false;
    }

    public int getColor(ItemStack itemStack) {
        if (this.tier != ArmorItem.Tier.CLOTH) {
            return 16777215;
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
            if (nbtCompound2 != null && nbtCompound2.contains("color", 3)) {
                return nbtCompound2.getInt("color");
            }
        }

        return 10511680;
    }

    public void removeColor(ItemStack itemStack) {
        if (this.tier == ArmorItem.Tier.CLOTH) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null) {
                NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
                if (nbtCompound2.contains("color")) {
                    nbtCompound2.remove("color");
                }
            }
        }
    }

    public void setColor(ItemStack itemStack, int i) {
        if (this.tier != ArmorItem.Tier.CLOTH) {
            throw new UnsupportedOperationException("Can't dye non-leather!");
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound == null) {
            nbtCompound = new NbtCompound();
            itemStack.setNbt(nbtCompound);
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
        if (!nbtCompound.contains("display", 10)) {
            nbtCompound.put("display", nbtCompound2);
        }

        nbtCompound2.putInt("color", i);
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return this.tier.getRepairIngredient() == itemStack2.getItem() ? true : super.isRepairable(itemStack, itemStack2);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
        ItemStack itemStack2 = playerEntity.getEquipment(equipmentSlot);
        if (itemStack2 == null) {
            playerEntity.setEquipment(equipmentSlot, itemStack.copy());
            itemStack.size = 0;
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
                EntityAttributes.ARMOR.getName(), new AttributeModifier(ARMOR_MODIFIER_UUIDS[equipmentSlot.getId()], "Armor modifier", this.protection, 0)
            );
            multimap.put(
                EntityAttributes.ARMOR_TOUGHNESS.getName(),
                new AttributeModifier(ARMOR_MODIFIER_UUIDS[equipmentSlot.getId()], "Armor toughness", this.toughness, 0)
            );
        }

        return multimap;
    }

    public enum Tier {
        CLOTH("leather", 5, new int[]{1, 2, 3, 1}, 15, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 0.0F),
        CHAIN("chainmail", 15, new int[]{1, 4, 5, 2}, 12, SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, 0.0F),
        IRON("iron", 15, new int[]{2, 5, 6, 2}, 9, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 0.0F),
        GOLD("gold", 7, new int[]{1, 3, 5, 2}, 25, SoundEvents.ITEM_ARMOR_EQUIP_GOLD, 0.0F),
        DIAMOND("diamond", 33, new int[]{3, 6, 8, 3}, 10, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 2.0F);

        private final String key;
        private final int durability;
        private final int[] protection;
        private final int enchantability;
        private final SoundEvent equipSound;
        private final float toughness;

        Tier(String string, int i, int[] is, int j, SoundEvent soundEvent, float f) {
            this.key = string;
            this.durability = i;
            this.protection = is;
            this.enchantability = j;
            this.equipSound = soundEvent;
            this.toughness = f;
        }

        public int getDurability(EquipmentSlot equipmentSlot) {
            return ArmorItem.BASE_DURABILITY[equipmentSlot.getId()] * this.durability;
        }

        public int getProtection(EquipmentSlot equipmentSlot) {
            return this.protection[equipmentSlot.getId()];
        }

        public int getEnchantability() {
            return this.enchantability;
        }

        public SoundEvent getEquipSound() {
            return this.equipSound;
        }

        public Item getRepairIngredient() {
            if (this == CLOTH) {
                return Items.LEATHER;
            } else if (this == CHAIN) {
                return Items.IRON_INGOT;
            } else if (this == GOLD) {
                return Items.GOLD_INGOT;
            } else if (this == IRON) {
                return Items.IRON_INGOT;
            } else {
                return this == DIAMOND ? Items.DIAMOND : null;
            }
        }

        @Environment(EnvType.CLIENT)
        public String getKey() {
            return this.key;
        }

        public float getToughness() {
            return this.toughness;
        }
    }
}

