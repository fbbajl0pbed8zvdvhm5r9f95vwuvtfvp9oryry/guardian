package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_5031 extends class_5021 {
    public class_5031(class_5029 var1) {
        super(class_5029.method_22146(var1), var1.field_22535, var1.field_22536, 32, var1.field_22536 - 64, 36);
        this.field_22741 = var1;
    }

    @Override
    protected int method_22056() {
        return class_5029.method_22133(this.field_22741).size() + 1;
    }

    @Override
    protected void method_22063(int var1, boolean var2) {
        if (var1 < class_5029.method_22133(this.field_22741).size()) {
            class_5067 var3 = (class_5067)class_5029.method_22133(this.field_22741).get(var1);
            class_5029.method_22128(this.field_22741, var3.field_22850);
            if (var3.field_22854 == class_5070.UNINITIALIZED) {
                class_5029.method_22148(this.field_22741);
                class_5029.method_22150(this.field_22741).setScreen(new class_5012(var3.field_22850, this.field_22741));
            }

            class_5029.method_22152(this.field_22741).field_22511 = var3.field_22854 != class_5070.ADMIN_LOCK;
            class_5029.method_22153(this.field_22741).field_22511 = var3.field_22854 != class_5070.ADMIN_LOCK;
            if (!this.method_22180(var3)) {
                class_5029.method_22152(this.field_22741).field_22511 = false;
            } else {
                class_5029.method_22153(this.field_22741).field_22511 = false;
            }

            class_5029.method_22154(this.field_22741).field_22511 = var3.field_22854 == class_5070.OPEN && !var3.field_22858;
            if (var2 && class_5029.method_22154(this.field_22741).field_22511) {
                class_5029.method_22135(this.field_22741, class_5029.method_22118(this.field_22741));
            }
        }
    }

    @Override
    protected boolean method_22057(int var1) {
        return var1 == class_5029.method_22141(this.field_22741, class_5029.method_22118(this.field_22741));
    }

    @Override
    protected int method_22065() {
        return this.method_22056() * 36;
    }

    @Override
    protected void method_22068() {
        this.field_22741.method_21946();
    }

    @Override
    protected void method_22061(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (var1 < class_5029.method_22133(this.field_22741).size()) {
            this.method_22178(var1, var2, var3);
        }
    }

    private void method_22178(int var1, int var2, int var3) {
        class_5067 var4 = (class_5067)class_5029.method_22133(this.field_22741).get(var1);
        int var5 = -1;
        if (this.method_22180(var4)) {
            var5 = -8388737;
        }

        if (var4.field_22854 == class_5070.UNINITIALIZED) {
            class_5029.method_22155(this.field_22741).getTextureManager().bindTexture(class_5029.method_22160());
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3008);
            GL11.glPushMatrix();
            this.field_22741.method_21883(var2 + 10, var3 + 6, 0, 146, 40, 20);
            GL11.glPopMatrix();
            float var12 = 0.5F + (1.0F + MathHelper.sin(class_5029.method_22156(this.field_22741) * 0.25F)) * 0.25F;
            int var13 = 0xFF000000 | (int)(127.0F * var12) << 16 | (int)(255.0F * var12) << 8 | (int)(127.0F * var12);
            this.field_22741
                .method_21881(
                    class_5029.method_22157(this.field_22741), I18n.translate("mco.selectServer.uninitialized"), var2 + 10 + 40 + 75, var3 + 12, var13
                );
        } else {
            if (var4.method_22317(MinecraftClient.getTime())) {
                var4.field_22866 = MinecraftClient.getTime();
                class_5029.method_22164().submit(new class_5032(this, var4));
            }

            this.field_22741.method_21884(class_5029.method_22159(this.field_22741), var4.method_22322(), var2 + 2, var3 + 1, var5);
            short var6 = 207;
            byte var7 = 1;
            if (var4.field_22858) {
                class_5029.method_22119(this.field_22741, var2 + var6, var3 + var7, this.field_22667, this.field_22668);
            } else if (var4.field_22854 == class_5070.CLOSED) {
                class_5029.method_22127(this.field_22741, var2 + var6, var3 + var7, this.field_22667, this.field_22668);
            } else if (this.method_22180(var4) && var4.field_22862 < 7) {
                this.method_22179(var2 - 14, var3, var4);
                class_5029.method_22120(this.field_22741, var2 + var6, var3 + var7, this.field_22667, this.field_22668, var4.field_22862);
            } else if (var4.field_22854 == class_5070.OPEN) {
                class_5029.method_22134(this.field_22741, var2 + var6, var3 + var7, this.field_22667, this.field_22668);
                this.method_22179(var2 - 14, var3, var4);
            } else if (var4.field_22854 == class_5070.ADMIN_LOCK) {
                class_5029.method_22140(this.field_22741, var2 + var6, var3 + var7, this.field_22667, this.field_22668);
            }

            String var8 = "0";
            if (!var4.field_22865.equals(var8)) {
                String var9 = Formatting.GRAY + "" + var4.field_22865;
                this.field_22741
                    .method_21884(
                        class_5029.method_22161(this.field_22741),
                        var9,
                        var2 + 200 - class_5029.method_22163(this.field_22741).getStringWidth(var9),
                        var3 + 1,
                        8421504
                    );
            }

            if (var4.field_22859) {
                int var14 = 9206892;
                if (class_5029.method_22156(this.field_22741) % 10 < 5) {
                    var14 = 13413468;
                }

                String var10 = I18n.translate("mco.selectServer.minigame") + " ";
                int var11 = class_5029.method_22165(this.field_22741).getStringWidth(var10);
                this.field_22741.method_21884(class_5029.method_22167(this.field_22741), var10, var2 + 2, var3 + 12, var14);
                this.field_22741.method_21884(class_5029.method_22169(this.field_22741), var4.method_22316(), var2 + 2 + var11, var3 + 12, 7105644);
            } else {
                this.field_22741.method_21884(class_5029.method_22171(this.field_22741), var4.method_22316(), var2 + 2, var3 + 12, 7105644);
            }

            this.field_22741.method_21884(class_5029.method_22173(this.field_22741), var4.field_22855, var2 + 2, var3 + 12 + 11, 5000268);
            Identifier var15 = AbstractClientPlayerEntity.getSkinId(var4.field_22855);
            AbstractClientPlayerEntity.loadSkin(var15, var4.field_22855);
            class_5029.method_22175(this.field_22741).getTextureManager().bindTexture(var15);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            DrawableHelper.method_21876(var2 - 36, var3, 8.0F, 8.0F, 8, 8, 32, 32, 64.0F, 32.0F);
        }
    }

    private void method_22179(int var1, int var2, class_5067 var3) {
        if (var3.field_22857 != null) {
            if (var3.field_22864 != null) {
                this.field_22741
                    .method_21884(
                        class_5029.method_22176(this.field_22741),
                        var3.field_22864,
                        var1 + 215 - class_5029.method_22177(this.field_22741).getStringWidth(var3.field_22864),
                        var2 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            class_5029.method_22115(this.field_22741).getTextureManager().bindTexture(DrawableHelper.field_22505);
        }
    }

    private boolean method_22180(class_5067 var1) {
        return var1.field_22855.equals(class_5029.method_22116(this.field_22741).getSession().getUsername());
    }
}

