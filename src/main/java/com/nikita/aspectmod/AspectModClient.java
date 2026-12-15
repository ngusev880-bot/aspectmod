package com.nikita.aspectmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class AspectModClient implements ClientModInitializer {
    public static boolean isSquare = false;
    public static boolean disableParticles = false;
    private static KeyBinding toggleKey;
    private static KeyBinding particleKey;
    private static KeyBinding menuKey;

    public static void setOptimization(boolean value, MinecraftClient client) {
        disableParticles = value;
        if (client != null) {
            if (value) {
                client.options.getViewDistance().setValue(3);
                client.options.getGraphicsMode().setValue(GraphicsMode.FAST);
                client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            } else {
                client.options.getViewDistance().setValue(8);
                client.options.getGraphicsMode().setValue(GraphicsMode.FANCY);
                client.options.getCloudRenderMode().setValue(CloudRenderMode.FANCY);
            }
        }
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aspectmod.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.aspectmod"
        ));

        particleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aspectmod.particles", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.aspectmod"
        ));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aspectmod.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.aspectmod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                isSquare = !isSquare;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("§a[Мод] Режим 1:1: " + (isSquare ? "ВКЛ" : "ВЫКЛ")), true);
                }
            }
            while (particleKey.wasPressed()) {
                setOptimization(!disableParticles, client);
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("§a[Мод] Оптимизация: " + (disableParticles ? "ВКЛ" : "ВЫКЛ")), true);
                }
            }
            while (menuKey.wasPressed()) {
                client.setScreen(new GabenMenuScreen());
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity target && target != mc.player) {
                int screenWidth = drawContext.getScaledWindowWidth();
                int screenHeight = drawContext.getScaledWindowHeight();
                int x = screenWidth / 2 + 15;
                int y = screenHeight / 2 - 20;

                drawContext.fill(x - 2, y - 2, x + 80, y + 28, 0x80000000);
                drawContext.drawText(mc.textRenderer, Text.literal(target.getName().getString()), x, y, 0xFFFFFF, true);
                drawContext.drawText(mc.textRenderer, Text.literal("HP: " + Math.round(target.getHealth())), x, y + 10, 0x55FF55, true);
                if (target.getArmor() > 0) {
                    drawContext.drawText(mc.textRenderer, Text.literal("ARM: " + target.getArmor()), x, y + 20, 0x55AAFF, true);
                }
            }
        });
    }
}
