package net.minecraft.client.gui.screens;

import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("narrator.screen.title");
    private static final Component COPYRIGHT_TEXT = Component.translatable("title.credits");
    private static final String DEMO_LEVEL_ID = "Demo_World";
    @Nullable
    private SplashRenderer splash;
    @Nullable
    private RealmsNotificationsScreen realmsNotificationsScreen;
    private boolean fading;
    private long fadeInStart;
    private final LogoRenderer logoRenderer;

    public TitleScreen() {
        this(false);
    }

    public TitleScreen(boolean bl) {
        this(bl, null);
    }

    public TitleScreen(boolean bl, @Nullable LogoRenderer logoRenderer) {
        super(TITLE);
        this.fading = bl;
        this.logoRenderer = Objects.requireNonNullElseGet(logoRenderer, () -> new LogoRenderer(false));
    }

    private boolean realmsNotificationsEnabled() {
        return this.realmsNotificationsScreen != null;
    }

    @Override
    public void tick() {
        if (this.realmsNotificationsEnabled()) {
            this.realmsNotificationsScreen.tick();
        }
    }

    public static void registerTextures(TextureManager textureManager) {
        textureManager.registerForNextReload(LogoRenderer.MINECRAFT_LOGO);
        textureManager.registerForNextReload(LogoRenderer.MINECRAFT_EDITION);
        textureManager.registerForNextReload(PanoramaRenderer.PANORAMA_OVERLAY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 000: aload 0
        // 001: getfield net/minecraft/client/gui/screens/TitleScreen.splash Lnet/minecraft/client/gui/components/SplashRenderer;
        // 004: ifnonnull 015
        // 007: aload 0
        // 008: aload 0
        // 009: getfield net/minecraft/client/gui/screens/TitleScreen.minecraft Lnet/minecraft/client/Minecraft;
        // 00c: invokevirtual net/minecraft/client/Minecraft.getSplashManager ()Lnet/minecraft/client/resources/SplashManager;
        // 00f: invokevirtual net/minecraft/client/resources/SplashManager.getSplash ()Lnet/minecraft/client/gui/components/SplashRenderer;
        // 012: putfield net/minecraft/client/gui/screens/TitleScreen.splash Lnet/minecraft/client/gui/components/SplashRenderer;
        // 015: aload 0
        // 016: getfield net/minecraft/client/gui/screens/TitleScreen.font Lnet/minecraft/client/gui/Font;
        // 019: getstatic net/minecraft/client/gui/screens/TitleScreen.COPYRIGHT_TEXT Lnet/minecraft/network/chat/Component;
        // 01c: invokevirtual net/minecraft/client/gui/Font.width (Lnet/minecraft/network/chat/FormattedText;)I
        // 01f: istore 1
        // 020: aload 0
        // 021: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 024: iload 1
        // 025: isub
        // 026: bipush 2
        // 027: isub
        // 028: istore 2
        // 029: bipush 24
        // 02b: istore 3
        // 02c: aload 0
        // 02d: getfield net/minecraft/client/gui/screens/TitleScreen.height I
        // 030: bipush 4
        // 031: idiv
        // 032: bipush 48
        // 034: iadd
        // 035: istore 4
        // 037: aload 0
        // 038: getfield net/minecraft/client/gui/screens/TitleScreen.minecraft Lnet/minecraft/client/Minecraft;
        // 03b: invokevirtual net/minecraft/client/Minecraft.isDemo ()Z
        // 03e: ifeq 04e
        // 041: aload 0
        // 042: iload 4
        // 044: bipush 24
        // 046: invokevirtual net/minecraft/client/gui/screens/TitleScreen.createDemoMenuOptions (II)I
        // 049: istore 4
        // 04b: goto 058
        // 04e: aload 0
        // 04f: iload 4
        // 051: bipush 24
        // 053: invokevirtual net/minecraft/client/gui/screens/TitleScreen.createNormalMenuOptions (II)I
        // 056: istore 4
        // 058: aload 0
        // 059: iload 4
        // 05b: bipush 24
        // 05d: invokevirtual net/minecraft/client/gui/screens/TitleScreen.createTestWorldButton (II)I
        // 060: istore 4
        // 062: aload 0
        // 063: bipush 20
        // 065: aload 0
        // 066: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$init$1 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 06b: bipush 1
        // 06c: invokestatic net/minecraft/client/gui/components/CommonButtons.language (ILnet/minecraft/client/gui/components/Button$OnPress;Z)Lnet/minecraft/client/gui/components/SpriteIconButton;
        // 06f: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 072: checkcast net/minecraft/client/gui/components/SpriteIconButton
        // 075: astore 5
        // 077: aload 5
        // 079: aload 0
        // 07a: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 07d: bipush 2
        // 07e: idiv
        // 07f: bipush 124
        // 081: isub
        // 082: iinc 4 36
        // 085: iload 4
        // 087: invokevirtual net/minecraft/client/gui/components/SpriteIconButton.setPosition (II)V
        // 08a: aload 0
        // 08b: ldc "menu.options"
        // 08d: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
        // 090: aload 0
        // 091: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$init$2 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 096: invokestatic net/minecraft/client/gui/components/Button.builder (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 099: aload 0
        // 09a: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 09d: bipush 2
        // 09e: idiv
        // 09f: bipush 100
        // 0a1: isub
        // 0a2: iload 4
        // 0a4: bipush 98
        // 0a6: bipush 20
        // 0a8: invokevirtual net/minecraft/client/gui/components/Button$Builder.bounds (IIII)Lnet/minecraft/client/gui/components/Button$Builder;
        // 0ab: invokevirtual net/minecraft/client/gui/components/Button$Builder.build ()Lnet/minecraft/client/gui/components/Button;
        // 0ae: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 0b1: pop
        // 0b2: aload 0
        // 0b3: ldc "menu.quit"
        // 0b5: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
        // 0b8: aload 0
        // 0b9: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$init$3 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 0be: invokestatic net/minecraft/client/gui/components/Button.builder (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 0c1: aload 0
        // 0c2: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 0c5: bipush 2
        // 0c6: idiv
        // 0c7: bipush 2
        // 0c8: iadd
        // 0c9: iload 4
        // 0cb: bipush 98
        // 0cd: bipush 20
        // 0cf: invokevirtual net/minecraft/client/gui/components/Button$Builder.bounds (IIII)Lnet/minecraft/client/gui/components/Button$Builder;
        // 0d2: invokevirtual net/minecraft/client/gui/components/Button$Builder.build ()Lnet/minecraft/client/gui/components/Button;
        // 0d5: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 0d8: pop
        // 0d9: aload 0
        // 0da: bipush 20
        // 0dc: aload 0
        // 0dd: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$init$4 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 0e2: bipush 1
        // 0e3: invokestatic net/minecraft/client/gui/components/CommonButtons.accessibility (ILnet/minecraft/client/gui/components/Button$OnPress;Z)Lnet/minecraft/client/gui/components/SpriteIconButton;
        // 0e6: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 0e9: checkcast net/minecraft/client/gui/components/SpriteIconButton
        // 0ec: astore 6
        // 0ee: aload 6
        // 0f0: aload 0
        // 0f1: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 0f4: bipush 2
        // 0f5: idiv
        // 0f6: bipush 104
        // 0f8: iadd
        // 0f9: iload 4
        // 0fb: invokevirtual net/minecraft/client/gui/components/SpriteIconButton.setPosition (II)V
        // 0fe: aload 0
        // 0ff: new net/minecraft/client/gui/components/PlainTextButton
        // 102: dup
        // 103: iload 2
        // 104: aload 0
        // 105: getfield net/minecraft/client/gui/screens/TitleScreen.height I
        // 108: bipush 10
        // 10a: isub
        // 10b: iload 1
        // 10c: bipush 10
        // 10e: getstatic net/minecraft/client/gui/screens/TitleScreen.COPYRIGHT_TEXT Lnet/minecraft/network/chat/Component;
        // 111: aload 0
        // 112: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$init$5 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 117: aload 0
        // 118: getfield net/minecraft/client/gui/screens/TitleScreen.font Lnet/minecraft/client/gui/Font;
        // 11b: invokespecial net/minecraft/client/gui/components/PlainTextButton.<init> (IIIILnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/client/gui/Font;)V
        // 11e: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 121: pop
        // 122: aload 0
        // 123: getfield net/minecraft/client/gui/screens/TitleScreen.realmsNotificationsScreen Lcom/mojang/realmsclient/gui/screens/RealmsNotificationsScreen;
        // 126: ifnonnull 134
        // 129: aload 0
        // 12a: new com/mojang/realmsclient/gui/screens/RealmsNotificationsScreen
        // 12d: dup
        // 12e: invokespecial com/mojang/realmsclient/gui/screens/RealmsNotificationsScreen.<init> ()V
        // 131: putfield net/minecraft/client/gui/screens/TitleScreen.realmsNotificationsScreen Lcom/mojang/realmsclient/gui/screens/RealmsNotificationsScreen;
        // 134: aload 0
        // 135: invokevirtual net/minecraft/client/gui/screens/TitleScreen.realmsNotificationsEnabled ()Z
        // 138: ifeq 14e
        // 13b: aload 0
        // 13c: getfield net/minecraft/client/gui/screens/TitleScreen.realmsNotificationsScreen Lcom/mojang/realmsclient/gui/screens/RealmsNotificationsScreen;
        // 13f: aload 0
        // 140: getfield net/minecraft/client/gui/screens/TitleScreen.minecraft Lnet/minecraft/client/Minecraft;
        // 143: aload 0
        // 144: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 147: aload 0
        // 148: getfield net/minecraft/client/gui/screens/TitleScreen.height I
        // 14b: invokevirtual com/mojang/realmsclient/gui/screens/RealmsNotificationsScreen.init (Lnet/minecraft/client/Minecraft;II)V
        // 14e: return
    }

    private int createTestWorldButton(int i, int j) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            this.addRenderableWidget(
                Button.builder(
                        Component.literal("Create Test World"), button -> CreateWorldScreen.testWorld(this.minecraft, () -> this.minecraft.setScreen(this))
                    )
                    .bounds(this.width / 2 - 100, i += j, 200, 20)
                    .build()
            );
        }

        return i;
    }

    private int createNormalMenuOptions(int i, int j) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 00: aload 0
        // 01: ldc_w "menu.singleplayer"
        // 04: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
        // 07: aload 0
        // 08: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$createNormalMenuOptions$8 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 0d: invokestatic net/minecraft/client/gui/components/Button.builder (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 10: aload 0
        // 11: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 14: bipush 2
        // 15: idiv
        // 16: bipush 100
        // 18: isub
        // 19: iload 1
        // 1a: sipush 200
        // 1d: bipush 20
        // 1f: invokevirtual net/minecraft/client/gui/components/Button$Builder.bounds (IIII)Lnet/minecraft/client/gui/components/Button$Builder;
        // 22: invokevirtual net/minecraft/client/gui/components/Button$Builder.build ()Lnet/minecraft/client/gui/components/Button;
        // 25: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 28: pop
        // 29: aload 0
        // 2a: invokevirtual net/minecraft/client/gui/screens/TitleScreen.getMultiplayerDisabledReason ()Lnet/minecraft/network/chat/Component;
        // 2d: astore 3
        // 2e: aload 3
        // 2f: ifnonnull 36
        // 32: bipush 1
        // 33: goto 37
        // 36: bipush 0
        // 37: istore 4
        // 39: aload 3
        // 3a: ifnull 44
        // 3d: aload 3
        // 3e: invokestatic net/minecraft/client/gui/components/Tooltip.create (Lnet/minecraft/network/chat/Component;)Lnet/minecraft/client/gui/components/Tooltip;
        // 41: goto 45
        // 44: aconst_null
        // 45: astore 5
        // 47: aload 0
        // 48: ldc_w "menu.multiplayer"
        // 4b: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
        // 4e: aload 0
        // 4f: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$createNormalMenuOptions$9 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 54: invokestatic net/minecraft/client/gui/components/Button.builder (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 57: aload 0
        // 58: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 5b: bipush 2
        // 5c: idiv
        // 5d: bipush 100
        // 5f: isub
        // 60: iload 1
        // 61: iload 2
        // 62: iadd
        // 63: dup
        // 64: istore 1
        // 65: sipush 200
        // 68: bipush 20
        // 6a: invokevirtual net/minecraft/client/gui/components/Button$Builder.bounds (IIII)Lnet/minecraft/client/gui/components/Button$Builder;
        // 6d: aload 5
        // 6f: invokevirtual net/minecraft/client/gui/components/Button$Builder.tooltip (Lnet/minecraft/client/gui/components/Tooltip;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 72: invokevirtual net/minecraft/client/gui/components/Button$Builder.build ()Lnet/minecraft/client/gui/components/Button;
        // 75: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // 78: checkcast net/minecraft/client/gui/components/Button
        // 7b: iload 4
        // 7d: putfield net/minecraft/client/gui/components/Button.active Z
        // 80: aload 0
        // 81: ldc_w "menu.online"
        // 84: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
        // 87: aload 0
        // 88: invokedynamic onPress (Lnet/minecraft/client/gui/screens/TitleScreen;)Lnet/minecraft/client/gui/components/Button$OnPress; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/client/gui/components/Button;)V, net/minecraft/client/gui/screens/TitleScreen.lambda$createNormalMenuOptions$10 (Lnet/minecraft/client/gui/components/Button;)V, (Lnet/minecraft/client/gui/components/Button;)V ]
        // 8d: invokestatic net/minecraft/client/gui/components/Button.builder (Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;
        // 90: aload 0
        // 91: getfield net/minecraft/client/gui/screens/TitleScreen.width I
        // 94: bipush 2
        // 95: idiv
        // 96: bipush 100
        // 98: isub
        // 99: iload 1
        // 9a: iload 2
        // 9b: iadd
        // 9c: dup
        // 9d: istore 1
        // 9e: sipush 200
        // a1: bipush 20
        // a3: invokevirtual net/minecraft/client/gui/components/Button$Builder.bounds (IIII)Lnet/minecraft/client/gui/components/Button$Builder;
        // a6: aload 5
        // a8: invokevirtual net/minecraft/client/gui/components/Button$Builder.tooltip (Lnet/minecraft/client/gui/components/Tooltip;)Lnet/minecraft/client/gui/components/Button$Builder;
        // ab: invokevirtual net/minecraft/client/gui/components/Button$Builder.build ()Lnet/minecraft/client/gui/components/Button;
        // ae: invokevirtual net/minecraft/client/gui/screens/TitleScreen.addRenderableWidget (Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;
        // b1: checkcast net/minecraft/client/gui/components/Button
        // b4: iload 4
        // b6: putfield net/minecraft/client/gui/components/Button.active Z
        // b9: iload 1
        // ba: ireturn
    }

    @Nullable
    private Component getMultiplayerDisabledReason() {
        if (this.minecraft.allowsMultiplayer()) {
            return null;
        } else if (this.minecraft.isNameBanned()) {
            return Component.translatable("title.multiplayer.disabled.banned.name");
        } else {
            BanDetails banDetails = this.minecraft.multiplayerBan();
            if (banDetails != null) {
                return banDetails.expires() != null
                    ? Component.translatable("title.multiplayer.disabled.banned.temporary")
                    : Component.translatable("title.multiplayer.disabled.banned.permanent");
            } else {
                return Component.translatable("title.multiplayer.disabled");
            }
        }
    }

    private int createDemoMenuOptions(int i, int j) {
        boolean bl = this.checkDemoWorldPresence();
        this.addRenderableWidget(
            Button.builder(
                    Component.translatable("menu.playdemo"),
                    buttonx -> {
                        if (bl) {
                            this.minecraft.createWorldOpenFlows().openWorld("Demo_World", () -> this.minecraft.setScreen(this));
                        } else {
                            this.minecraft
                                .createWorldOpenFlows()
                                .createFreshLevel(
                                    "Demo_World", MinecraftServer.DEMO_SETTINGS, WorldOptions.DEMO_OPTIONS, WorldPresets::createNormalWorldDimensions, this
                                );
                        }
                    }
                )
                .bounds(this.width / 2 - 100, i, 200, 20)
                .build()
        );
        int var5;
        Button button = this.addRenderableWidget(
            Button.builder(
                    Component.translatable("menu.resetdemo"),
                    buttonx -> {
                        LevelStorageSource levelStorageSource = this.minecraft.getLevelSource();

                        try (LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.createAccess("Demo_World")) {
                            if (levelStorageAccess.hasWorldData()) {
                                this.minecraft
                                    .setScreen(
                                        new ConfirmScreen(
                                            this::confirmDemo,
                                            Component.translatable("selectWorld.deleteQuestion"),
                                            Component.translatable("selectWorld.deleteWarning", MinecraftServer.DEMO_SETTINGS.levelName()),
                                            Component.translatable("selectWorld.deleteButton"),
                                            CommonComponents.GUI_CANCEL
                                        )
                                    );
                            }
                        } catch (IOException iOException) {
                            SystemToast.onWorldAccessFailure(this.minecraft, "Demo_World");
                            LOGGER.warn("Failed to access demo world", iOException);
                        }
                    }
                )
                .bounds(this.width / 2 - 100, var5 = i + j, 200, 20)
                .build()
        );
        button.active = bl;
        return var5;
    }

    private boolean checkDemoWorldPresence() {
        try (LevelStorageSource.LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess("Demo_World")) {
            return levelStorageAccess.hasWorldData();
        } catch (IOException iOException) {
            SystemToast.onWorldAccessFailure(this.minecraft, "Demo_World");
            LOGGER.warn("Failed to read demo world data", iOException);
            return false;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        if (this.fadeInStart == 0L && this.fading) {
            this.fadeInStart = Util.getMillis();
        }

        float g = 1.0F;
        if (this.fading) {
            float h = (float)(Util.getMillis() - this.fadeInStart) / 2000.0F;
            if (h > 1.0F) {
                this.fading = false;
            } else {
                h = Mth.clamp(h, 0.0F, 1.0F);
                g = Mth.clampedMap(h, 0.5F, 1.0F, 0.0F, 1.0F);
            }

            this.fadeWidgets(g);
        }

        this.renderPanorama(guiGraphics, f);
        super.render(guiGraphics, i, j, f);
        this.logoRenderer.renderLogo(guiGraphics, this.width, this.logoRenderer.keepLogoThroughFade() ? 1.0F : g);
        if (this.splash != null && !this.minecraft.options.hideSplashTexts().get()) {
            this.splash.render(guiGraphics, this.width, this.font, g);
        }

        String string = "Minecraft " + SharedConstants.getCurrentVersion().name();
        if (this.minecraft.isDemo()) {
            string = string + " Demo";
        } else {
            string = string + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
        }

        if (Minecraft.checkModStatus().shouldReportAsModified()) {
            string = string + I18n.get("menu.modded");
        }

        guiGraphics.drawString(this.font, string, 2, this.height - 10, ARGB.color(g, -1));
        if (this.realmsNotificationsEnabled() && g >= 1.0F) {
            this.realmsNotificationsScreen.render(guiGraphics, i, j, f);
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int i, int j, float f) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        return super.mouseClicked(mouseButtonEvent, bl)
            ? true
            : this.realmsNotificationsEnabled() && this.realmsNotificationsScreen.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public void removed() {
        if (this.realmsNotificationsScreen != null) {
            this.realmsNotificationsScreen.removed();
        }
    }

    @Override
    public void added() {
        super.added();
        if (this.realmsNotificationsScreen != null) {
            this.realmsNotificationsScreen.added();
        }
    }

    private void confirmDemo(boolean bl) {
        if (bl) {
            try (LevelStorageSource.LevelStorageAccess levelStorageAccess = this.minecraft.getLevelSource().createAccess("Demo_World")) {
                levelStorageAccess.deleteLevel();
            } catch (IOException iOException) {
                SystemToast.onWorldDeleteFailure(this.minecraft, "Demo_World");
                LOGGER.warn("Failed to delete demo world", iOException);
            }
        }

        this.minecraft.setScreen(this);
    }

    @Override
    public boolean canInterruptWithAnotherScreen() {
        return true;
    }
}

