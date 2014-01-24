package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwordItem extends Item {
    private float attackDamage;
    private final Item__Tier tier;

    public SwordItem(Item__Tier var1) {
        this.tier = var1;
        this.maxStackSize = 1;
        this.setMaxDamage(var1.getDurability());
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
        this.attackDamage = 4.0F + var1.getAttackDamage();
    }

    public float getAttackDamage() {
        return this.tier.getAttackDamage();
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        if (var2 == Blocks.WEB) {
            return 15.0F;
        }

        Material var3 = var2.getMaterial();
        return var3 != Material.PLANT && var3 != Material.REPLACEABLE_PLANT && var3 != Material.CORAL && var3 != Material.LEAVES && var3 != Material.PUMPKIN
            ? 1.0F
            : 1.5F;
    }

    @Override
    public boolean attack(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        var1.takeDamageAndBreak(1, var3);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        if (var3.getMiningTime(var2, var4) != 0.0) {
            var1.takeDamageAndBreak(2, var5);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Override
    public UseAction getUseAction(ItemStack var1) {
        return UseAction.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack var1) {
        return 72000;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        var3.setItemInUse(var1, this.getUseDuration(var1));
        return var1;
    }

    @Override
    public boolean canMineBlock(Block var1) {
        return var1 == Blocks.WEB;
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
        var1.put(EntityAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", this.attackDamage, 0));
        return var1;
    }
}

