package com.nikita.aspectmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

// Импорты для HUD
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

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

        // Слушаем нажатие кнопки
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

// ВТОРОЙ КЛАСС В ЭТОМ ЖЕ ФАЙЛЕ (для HUD)
class TargetHudRenderer {
    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity target)) return;
            
            if (!(target instanceof PlayerEntity)) return;
            if (target == mc.player) return;

            // ВОТ ТА САМАЯ ПРОПАВШАЯ СТРОЧКА (позиция камеры):
            Vec3d camPos = context.camera().getPos();
            
            // И вот эта, которую мы исправили в прошлый раз:
            Vec3d targetPos = target.getLerpedPos(context.tickCounter().getTickDelta(false));
            
            double x = targetPos.x - camPos.x;
            double y = targetPos.y + target.getHeight() + 0.5 - camPos.y;
            double z = targetPos.z - camPos.z;

            MatrixStack matrices = context.matrixStack();
            matrices.push();
            
            matrices.translate(x, y, z);
            matrices.multiply(context.camera().getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            TextRenderer textRenderer = mc.textRenderer;

            String name = target.getName().getString();
            String hp = String.format("HP: %.1f", target.getHealth());
            int armor = target.getArmor();

            int backgroundColor = 0x80000000; 

            textRenderer.draw(Text.literal(name), -textRenderer.getWidth(name) / 2f, -25, 0xFFFFFFFF, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            textRenderer.draw(Text.literal(hp), -textRenderer.getWidth(hp) / 2f, -15, 0xFF55FF55, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            
            if (armor > 0) {
                String armorText = "ARM: " + armor;
                textRenderer.draw(Text.literal(armorText), -textRenderer.getWidth(armorText) / 2f, -5, 0xFF55AAFF, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            }

            immediate.draw();
            matrices.pop();
        });
    }
}
