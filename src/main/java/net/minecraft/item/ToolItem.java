package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ToolItem extends Item {
    private Set<Block> effectiveBlocks;
    protected float miningSpeed = 4.0F;
    private float attackDamage;
    private float attackSpeed;
    protected Item.Tier tier;

    protected ToolItem(float f, float g, Item.Tier tier, Set<Block> set) {
        this.tier = tier;
        this.effectiveBlocks = set;
        this.maxStackSize = 1;
        this.setMaxDamage(tier.getDurability());
        this.miningSpeed = tier.getMiningSpeed();
        this.attackDamage = f + tier.getAttackDamage();
        this.attackSpeed = g;
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, Block block) {
        return this.effectiveBlocks.contains(block) ? this.miningSpeed : 1.0F;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(2, livingEntity2);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, Block block, BlockPos blockPos, LivingEntity livingEntity) {
        if (block.getMiningTime(world, blockPos) != 0.0) {
            itemStack.takeDamageAndBreak(1, livingEntity);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public Item.Tier getTier() {
        return this.tier;
    }

    @Override
    public int getEnchantability() {
        return this.tier.getEnchantability();
    }

    public String getTierName() {
        return this.tier.toString();
    }

    @Override
    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return this.tier.getRepairIngredient() == itemStack2.getItem() ? true : super.isRepairable(itemStack, itemStack2);
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(EntityAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", this.attackDamage, 0));
            multimap.put(EntityAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Tool modifier", this.attackSpeed, 0));
        }

        return multimap;
    }
}

