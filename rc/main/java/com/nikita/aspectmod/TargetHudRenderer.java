package com.nikita.aspectmod;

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

public class TargetHudRenderer {

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            // Проверяем, навёлся ли прицел на кого-то
            if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity target)) return;
            
            // Показываем только для игроков (для мобов не надо)
            if (!(target instanceof PlayerEntity)) return;
            
            // Себя не показываем
            if (target == mc.player) return;

            // Получаем позицию цели
            Vec3d camPos = context.camera().getPos();
            Vec3d targetPos = target.getLerpedPos(context.tickDelta());
            
            // Вычисляем координаты (чуть выше головы)
            double x = targetPos.x - camPos.x;
            double y = targetPos.y + target.getHeight() + 0.5 - camPos.y;
            double z = targetPos.z - camPos.z;

            MatrixStack matrices = context.matrixStack();
            matrices.push();
            
            // Двигаем матрицу к цели и поворачиваем к камере
            matrices.translate(x, y, z);
            matrices.multiply(context.camera().getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f); // Размер текста

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
            TextRenderer textRenderer = mc.textRenderer;

            String name = target.getName().getString();
            String hp = String.format("HP: %.1f", target.getHealth());
            int armor = target.getArmor();

            // Черный полупрозрачный фон (чтобы было "имбово" и читаемо)
            int backgroundColor = 0x80000000; 

            // Рисуем Имя (белым)
            textRenderer.draw(Text.literal(name), -textRenderer.getWidth(name) / 2f, -25, 0xFFFFFFFF, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            
            // Рисуем ХП (зеленым)
            textRenderer.draw(Text.literal(hp), -textRenderer.getWidth(hp) / 2f, -15, 0xFF55FF55, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            
            // Рисуем Броню (синим), если есть
            if (armor > 0) {
                String armorText = "ARM: " + armor;
                textRenderer.draw(Text.literal(armorText), -textRenderer.getWidth(armorText) / 2f, -5, 0xFF55AAFF, false, matrix, immediate, TextRenderer.TextLayerType.SEE_THROUGH, backgroundColor, 0xF000F0);
            }

            immediate.draw();
            matrices.pop();
        });
    }
}
