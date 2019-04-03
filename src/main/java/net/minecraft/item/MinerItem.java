package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MinerItem extends ToolItem {
    private final Set<Block> effectiveBlocks;
    protected final float miningSpeed;
    protected final float attackDamage;
    protected final float attackSpeed;

    protected MinerItem(float f, float g, Tier tier, Set<Block> set, Item.Properties properties) {
        super(tier, properties);
        this.effectiveBlocks = set;
        this.miningSpeed = tier.getMiningSpeed();
        this.attackDamage = f + tier.getAttackDamage();
        this.attackSpeed = g;
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        return this.effectiveBlocks.contains(blockState.getBlock()) ? this.miningSpeed : 1.0F;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(2, livingEntity2, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (!world.isClient && blockState.getMiningSpeed(world, blockPos) != 0.0F) {
            itemStack.takeDamageAndBreak(1, livingEntity, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        }

        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(
                EntityAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", this.attackDamage, AttributeModifier.C_61314145.ADDITION)
            );
            multimap.put(
                EntityAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Tool modifier", this.attackSpeed, AttributeModifier.C_61314145.ADDITION)
            );
        }

        return multimap;
    }
}

