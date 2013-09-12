package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.world.World;

public class ToolItem extends Item {
    private Block[] effectiveBlocks;
    protected float miningSpeed = 4.0F;
    private float attackDamage;
    protected Item__Tier tier;

    protected ToolItem(float var1, Item__Tier var2, Block[] var3) {
        this.tier = var2;
        this.effectiveBlocks = var3;
        this.maxStackSize = 1;
        this.setMaxDamage(var2.getDurability());
        this.miningSpeed = var2.getMiningSpeed();
        this.attackDamage = var1 + var2.getAttackDamage();
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        for (int var3 = 0; var3 < this.effectiveBlocks.length; var3++) {
            if (this.effectiveBlocks[var3] == var2) {
                return this.miningSpeed;
            }
        }

        return 1.0F;
    }

    @Override
    public boolean attack(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        var1.takeDamageAndBreak(2, var3);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack var1, World var2, Block var3, int var4, int var5, int var6, LivingEntity var7) {
        if (var3.getMiningTime(var2, var4, var5, var6) != 0.0) {
            var1.takeDamageAndBreak(1, var7);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public Item__Tier getTier() {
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
    public boolean isRepairable(ItemStack var1, ItemStack var2) {
        return this.tier.getRepairIngredient() == var2.getItem() ? true : super.isRepairable(var1, var2);
    }

    @Override
    public Multimap getDefaultAttributeModifiers() {
        Multimap var1 = super.getDefaultAttributeModifiers();
        var1.put(EntityAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", this.attackDamage, 0));
        return var1;
    }
}

