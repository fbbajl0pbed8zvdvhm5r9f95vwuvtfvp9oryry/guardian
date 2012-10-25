package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Client player entity used by incoming mp players
 */
@Environment(EnvType.CLIENT)
public class OtherClientPlayerEntity extends PlayerEntity {
    private boolean field_1769 = false;
    private int field_1770;
    private double field_1771;
    private double field_1772;
    private double field_1773;
    private double field_1774;
    private double field_1775;

    public OtherClientPlayerEntity(World var1, String var2) {
        super(var1);
        this.username = var2;
        this.heightOffset = 0.0F;
        this.stepHeight = 0.0F;
        if (var2 != null && var2.length() > 0) {
            this.skinUrl = "http://skins.minecraft.net/MinecraftSkins/" + ChatUtil.stripTextFormat(var2) + ".png";
        }

        this.noClip = true;
        this.field_4009 = 0.25F;
        this.renderDistanceMultiplier = 10.0;
    }

    @Override
    protected void method_3203() {
        this.heightOffset = 0.0F;
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        return true;
    }

    @Override
    public void method_2488(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.field_1771 = var1;
        this.field_1772 = var3;
        this.field_1773 = var5;
        this.field_1774 = var7;
        this.field_1775 = var8;
        this.field_1770 = var9;
    }

    @Override
    public void method_2510() {
        this.field_4008 = "http://skins.minecraft.net/MinecraftCloaks/" + ChatUtil.stripTextFormat(this.username) + ".png";
        this.field_3236 = this.field_4008;
    }

    @Override
    public void tick() {
        this.field_4009 = 0.0F;
        super.tick();
        this.field_3308 = this.field_3309;
        double var1 = this.x - this.prevX;
        double var3 = this.z - this.prevZ;
        float var5 = MathHelper.sqrt(var1 * var1 + var3 * var3) * 4.0F;
        if (var5 > 1.0F) {
            var5 = 1.0F;
        }

        this.field_3309 = this.field_3309 + (var5 - this.field_3309) * 0.4F;
        this.field_3330 = this.field_3330 + this.field_3309;
        if (!this.field_1769 && this.isSwimming() && this.inventory.main[this.inventory.selectedSlot] != null) {
            ItemStack var6 = this.inventory.main[this.inventory.selectedSlot];
            this.setUseItem(this.inventory.main[this.inventory.selectedSlot], Item.ITEMS[var6.id].getMaxUseTime(var6));
            this.field_1769 = true;
        } else if (this.field_1769 && !this.isSwimming()) {
            this.resetUseItem();
            this.field_1769 = false;
        }
    }

    @Override
    public float method_2475() {
        return 0.0F;
    }

    @Override
    public void method_2651() {
        super.method_2635();
        if (this.field_1770 > 0) {
            double var1 = this.x + (this.field_1771 - this.x) / this.field_1770;
            double var3 = this.y + (this.field_1772 - this.y) / this.field_1770;
            double var5 = this.z + (this.field_1773 - this.z) / this.field_1770;
            double var7 = this.field_1774 - this.yaw;

            while (var7 < -180.0) {
                var7 += 360.0;
            }

            while (var7 >= 180.0) {
                var7 -= 360.0;
            }

            this.yaw = (float)(this.yaw + var7 / this.field_1770);
            this.pitch = (float)(this.pitch + (this.field_1775 - this.pitch) / this.field_1770);
            this.field_1770--;
            this.updatePosition(var1, var3, var5);
            this.setRotation(this.yaw, this.pitch);
        }

        this.prevStrideDistance = this.strideDistance;
        float var9 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float var2 = (float)Math.atan(-this.velocityY * 0.2F) * 15.0F;
        if (var9 > 0.1F) {
            var9 = 0.1F;
        }

        if (!this.onGround || this.method_2600() <= 0) {
            var9 = 0.0F;
        }

        if (this.onGround || this.method_2600() <= 0) {
            var2 = 0.0F;
        }

        this.strideDistance = this.strideDistance + (var9 - this.strideDistance) * 0.4F;
        this.field_3303 = this.field_3303 + (var2 - this.field_3303) * 0.8F;
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        if (var1 == 0) {
            this.inventory.main[this.inventory.selectedSlot] = var2;
        } else {
            this.inventory.armor[var1 - 1] = var2;
        }
    }

    @Override
    public float getEyeHeight() {
        return 1.82F;
    }

    @Override
    public void method_3331(String var1) {
        Minecraft.getMinecraft().inGameHud.getChatHud().addMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return false;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(MathHelper.floor(this.x + 0.5), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z + 0.5));
    }
}

