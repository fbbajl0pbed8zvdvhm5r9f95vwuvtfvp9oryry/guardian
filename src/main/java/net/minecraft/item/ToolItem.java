package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class ToolItem extends Item {
    private Block[] field_4194;
    protected float miningSpeed = 4.0F;
    private float attackDamage;
    protected ToolMaterial field_4192;

    protected ToolItem(int var1, float var2, ToolMaterial var3, Block[] var4) {
        super(var1);
        this.field_4192 = var3;
        this.field_4194 = var4;
        this.maxCount = 1;
        this.setMaxDamage(var3.method_3399());
        this.miningSpeed = var3.method_3400();
        this.attackDamage = var2 + var3.method_3401();
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        for (int var3 = 0; var3 < this.field_4194.length; var3++) {
            if (this.field_4194[var3] == var2) {
                return this.miningSpeed;
            }
        }

        return 1.0F;
    }

    @Override
    public boolean onEntityHit(ItemStack var1, LivingEntity var2, LivingEntity var3) {
        var1.damage(2, var3);
        return true;
    }

    @Override
    public boolean method_3356(ItemStack var1, World var2, int var3, int var4, int var5, int var6, LivingEntity var7) {
        if (Block.BLOCKS[var3].getHardness(var2, var4, var5, var6) != 0.0) {
            var1.damage(1, var7);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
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
        return this.field_4192.method_4617() == var2.id ? true : super.canRepair(var1, var2);
    }

    @Override
    public Multimap getAttributeModifierMap() {
        Multimap var1 = super.getAttributeModifierMap();
        var1.put(EntityAttributes.GENERIC_ATTACK_DAMAGE.getId(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Tool modifier", this.attackDamage, 0));
        return var1;
    }
}

