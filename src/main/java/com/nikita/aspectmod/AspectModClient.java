package com.nikita.aspectmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AspectModClient implements ClientModInitializer {
    public static boolean isSquare = false;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        // ВКЛЮЧАЕМ HUD:
        TargetHudRenderer.register();

        // Регистрируем кнопку B
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aspectmod.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.aspectmod"
        ));

        // Слушаем нажатие кнопки каждый тик
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                isSquare = !isSquare;
                if (client.player != null) {
                    client.player.sendMessage(net.minecraft.text.Text.literal("§a[Мод] Режим 1:1: " + (isSquare ? "ВКЛ" : "ВЫКЛ")), true);
                }
            }
        });
    }
}
