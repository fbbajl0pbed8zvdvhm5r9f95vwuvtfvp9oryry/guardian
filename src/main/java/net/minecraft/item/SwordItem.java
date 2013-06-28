package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class SwordItem extends Item {
    private float attackMultiplier;
    private final ToolMaterial field_4411;

    public SwordItem(int var1, ToolMaterial var2) {
        super(var1);
        this.field_4411 = var2;
        this.maxCount = 1;
        this.setMaxDamage(var2.method_3399());
        this.setItemGroup(ItemGroup.COMBAT);
        this.attackMultiplier = 4.0F + var2.method_3401();
    }

    public float getAttackDamage() {
        return this.field_4411.method_3401();
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        if (var2.id == Block.COBWEB.id) {
            return 15.0F;
        }

        Material var3 = var2.material;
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
    public boolean method_3356(ItemStack var1, World var2, int var3, int var4, int var5, int var6, LivingEntity var7) {
        if (Block.BLOCKS[var3].getHardness(var2, var4, var5, var6) != 0.0) {
            var1.damage(2, var7);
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
        return var1.id == Block.COBWEB.id;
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
        return this.field_4411.method_4617() == var2.id ? true : super.canRepair(var1, var2);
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

