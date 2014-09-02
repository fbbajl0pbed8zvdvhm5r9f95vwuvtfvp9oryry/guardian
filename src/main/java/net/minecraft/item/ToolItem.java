package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ToolItem extends Item {
    private Set effectiveBlocks;
    protected float miningSpeed = 4.0F;
    private float attackDamage;
    protected ToolMaterial field_4192;

    protected ToolItem(float var1, ToolMaterial var2, Set var3) {
        this.field_4192 = var2;
        this.effectiveBlocks = var3;
        this.maxCount = 1;
        this.setMaxDamage(var2.method_3399());
        this.miningSpeed = var2.method_3400();
        this.attackDamage = var1 + var2.method_3401();
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        return this.effectiveBlocks.contains(var2) ? this.miningSpeed : 1.0F;
    }

    @Override
    public boolean onEntityHit(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        var1.damage(2, var3);
        return true;
    }

    @Override
    public boolean onBlockBroken(ItemStack var1, World var2, Block var3, BlockPos var4, LivingEntity var5) {
        if (var3.getStrength(var2, var4) != 0.0) {
            var1.damage(1, var5);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public ToolMaterial method_6345() {
        return this.field_4192;
    }

    @Override
    public int getEnchantability() {
        return this.field_4192.method_3403();
    }

    public String getMaterialAsString() {
        return this.field_4192.toString();
    }

    @Override
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return this.field_4192.method_6370() == var2.getItem() ? true : super.canRepair(var1, var2);
    }

    @Override
    public Multimap getAttributeModifierMap() {
        Multimap var1 = super.getAttributeModifierMap();
        var1.put(EntityAttributes.GENERIC_ATTACK_DAMAGE.getId(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", this.attackDamage, 0));
        return var1;
    }
}

