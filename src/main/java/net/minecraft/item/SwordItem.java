package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SwordItem extends Item {
    private float attackMultiplier;
    private final ToolMaterial field_4411;

    public SwordItem(ToolMaterial var1) {
        this.field_4411 = var1;
        this.maxCount = 1;
        this.setMaxDamage(var1.method_3399());
        this.setItemGroup(ItemGroup.COMBAT);
        this.attackMultiplier = 4.0F + var1.method_3401();
    }

    public float getAttackDamage() {
        return this.field_4411.method_3401();
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        if (var2 == Blocks.COBWEB) {
            return 15.0F;
        }

        Material var3 = var2.getMaterial();
        return var3 != Material.PLANT && var3 != Material.REPLACEABLE_PLANT && var3 != Material.SWORD && var3 != Material.FOLIAGE && var3 != Material.PUMPKIN
            ? 1.0F
            : 1.5F;
    }

    @Override
    public boolean onEntityHit(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        var1.damage(1, var3);
        return true;
    }

    @Override
    public boolean onBlockBroken(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        if (var3.getStrength(var2, var4) != 0.0) {
            var1.damage(2, var5);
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
    public int getMaxUseTime(ItemStack var1) {
        return 72000;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        var3.setUseItem(var1, this.getMaxUseTime(var1));
        return var1;
    }

    @Override
    public boolean isEffectiveOn(Block var1) {
        return var1 == Blocks.COBWEB;
    }

    @Override
    public int getEnchantability() {
        return this.field_4411.method_3403();
    }

    public String getToolMaterial() {
        return this.field_4411.toString();
    }

    @Override
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return this.field_4411.method_6370() == var2.getItem() ? true : super.canRepair(var1, var2);
    }

    @Override
    public Multimap getAttributeModifierMap() {
        Multimap var1 = super.getAttributeModifierMap();
        var1.put(
            EntityAttributes.GENERIC_ATTACK_DAMAGE.getId(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", this.attackMultiplier, 0)
        );
        return var1;
    }
}

