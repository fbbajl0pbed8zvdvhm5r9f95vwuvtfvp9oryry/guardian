package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwordItem extends ToolItem {
    private final float attackDamage;
    private final float attackSpeed;

    public SwordItem(Tier tier, int i, float f, Item.Properties properties) {
        super(tier, properties);
        this.attackSpeed = f;
        this.attackDamage = i + tier.getAttackDamage();
    }

    public float getAttackDamage() {
        return this.attackDamage;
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
                && !blockState.is(BlockTags.LEAVES)
                && material != Material.PUMPKIN
            ? 1.0F
            : 1.5F;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(1, livingEntity2, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (blockState.getMiningSpeed(world, blockPos) != 0.0F) {
            itemStack.takeDamageAndBreak(2, livingEntity, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        }

        return true;
    }

    @Override
    public boolean canMineBlock(BlockState blockState) {
        return blockState.getBlock() == Blocks.WEB;
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(
                EntityAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", this.attackDamage, AttributeModifier.C_61314145.ADDITION)
            );
            multimap.put(
                EntityAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Weapon modifier", this.attackSpeed, AttributeModifier.C_61314145.ADDITION)
            );
        }

        return multimap;
    }
}

