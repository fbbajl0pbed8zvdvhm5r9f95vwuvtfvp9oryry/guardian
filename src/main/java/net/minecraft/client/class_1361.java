package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class class_1361 implements Tickable {
    private final SoundSystem field_5227;
    private final AbstractMinecartEntity field_5228;
    private final ClientPlayerEntity field_5229;
    private boolean field_5230 = false;
    private boolean field_5231 = false;
    private boolean field_5232 = false;
    private boolean field_5233 = false;
    private float field_5234 = 0.0F;
    private float field_5235 = 0.0F;
    private float field_5236 = 0.0F;
    private double field_5237 = 0.0;

    public class_1361(SoundSystem var1, AbstractMinecartEntity var2, ClientPlayerEntity var3) {
        this.field_5227 = var1;
        this.field_5228 = var2;
        this.field_5229 = var3;
    }

    @Override
    public void tick() {
        boolean var1 = false;
        boolean var2 = this.field_5230;
        boolean var3 = this.field_5231;
        boolean var4 = this.field_5232;
        float var5 = this.field_5235;
        float var6 = this.field_5234;
        float var7 = this.field_5236;
        double var8 = this.field_5237;
        this.field_5230 = this.field_5229 != null && this.field_5228.rider == this.field_5229;
        this.field_5231 = this.field_5228.removed;
        this.field_5237 = MathHelper.sqrt(this.field_5228.velocityX * this.field_5228.velocityX + this.field_5228.velocityZ * this.field_5228.velocityZ);
        this.field_5232 = this.field_5237 >= 0.01;
        if (var2 && !this.field_5230) {
            this.field_5227.method_4373(this.field_5229);
        }

        if (this.field_5231 || !this.field_5233 && this.field_5235 == 0.0F && this.field_5236 == 0.0F) {
            if (!var3) {
                this.field_5227.method_4373(this.field_5228);
                if (var2 || this.field_5230) {
                    this.field_5227.method_4373(this.field_5229);
                }
            }

            this.field_5233 = true;
            if (this.field_5231) {
                return;
            }
        }

        if (!this.field_5227.method_4371(this.field_5228) && this.field_5235 > 0.0F) {
            this.field_5227.method_4367("minecart.base", this.field_5228, this.field_5235, this.field_5234, false);
            this.field_5233 = false;
            var1 = true;
        }

        if (this.field_5230 && !this.field_5227.method_4371(this.field_5229) && this.field_5236 > 0.0F) {
            this.field_5227.method_4367("minecart.inside", this.field_5229, this.field_5236, 1.0F, true);
            this.field_5233 = false;
            var1 = true;
        }

        if (this.field_5232) {
            if (this.field_5234 < 1.0F) {
                this.field_5234 += 0.0025F;
            }

            if (this.field_5234 > 1.0F) {
                this.field_5234 = 1.0F;
            }

            float var10 = MathHelper.clamp((float)this.field_5237, 0.0F, 4.0F) / 4.0F;
            this.field_5236 = 0.0F + var10 * 0.75F;
            var10 = MathHelper.clamp(var10 * 2.0F, 0.0F, 1.0F);
            this.field_5235 = 0.0F + var10 * 0.7F;
        } else if (var4) {
            this.field_5235 = 0.0F;
            this.field_5234 = 0.0F;
            this.field_5236 = 0.0F;
        }

        if (!this.field_5233) {
            if (this.field_5234 != var6) {
                this.field_5227.method_4372(this.field_5228, this.field_5234);
            }

            if (this.field_5235 != var5) {
                this.field_5227.method_4369(this.field_5228, this.field_5235);
            }

            if (this.field_5236 != var7) {
                this.field_5227.method_4369(this.field_5229, this.field_5236);
            }
        }

        if (!var1 && (this.field_5235 > 0.0F || this.field_5236 > 0.0F)) {
            this.field_5227.method_4368(this.field_5228);
            if (this.field_5230) {
                this.field_5227.method_4370(this.field_5229, this.field_5228);
            }
        } else {
            if (this.field_5227.method_4371(this.field_5228)) {
                this.field_5227.method_4373(this.field_5228);
            }

            if (this.field_5230 && this.field_5227.method_4371(this.field_5229)) {
                this.field_5227.method_4373(this.field_5229);
            }
        }
    }
}

