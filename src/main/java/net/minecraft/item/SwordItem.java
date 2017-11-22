package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwordItem extends Item {
    private final float attackDamage;
    private final Item.Tier tier;

    public SwordItem(Item.Tier tier) {
        this.tier = tier;
        this.maxStackSize = 1;
        this.setMaxDamage(tier.getDurability());
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        this.attackDamage = 3.0F + tier.getAttackDamage();
    }

    public float getAttackDamage() {
        return this.tier.getAttackDamage();
    }

    @Override
    public boolean canMineBlock(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        return !playerEntity.isCreative();
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.WEB) {
            return 15.0F;
        }

        Material material = blockState.getMaterial();
        return material != Material.PLANT
                && material != Material.REPLACEABLE_PLANT
                && material != Material.CORAL
                && material != Material.LEAVES
                && material != Material.PUMPKIN
            ? 1.0F
            : 1.5F;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(1, livingEntity2);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (blockState.getMiningSpeed(world, blockPos) != 0.0) {
            itemStack.takeDamageAndBreak(2, livingEntity);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Override
    public boolean canMineBlock(BlockState blockState) {
        return blockState.getBlock() == Blocks.WEB;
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
        return this.tier.getRepairIngredient().apply(itemStack2) || super.isRepairable(itemStack, itemStack2);
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(EntityAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", this.attackDamage, 0));
            multimap.put(EntityAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Weapon modifier", -2.4F, 0));
        }

        return multimap;
    }
}

