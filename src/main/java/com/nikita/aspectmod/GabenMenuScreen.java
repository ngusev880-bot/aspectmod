package com.nikita.aspectmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GabenMenuScreen extends Screen {
    public GabenMenuScreen() {
        super(Text.literal("GABEN CLIENT"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Режим 1:1: " + (AspectModClient.isSquare ? "§aВКЛ" : "§cВЫКЛ")),
            button -> {
                AspectModClient.isSquare = !AspectModClient.isSquare;
                button.setMessage(Text.literal("Режим 1:1: " + (AspectModClient.isSquare ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ).dimensions(centerX - 100, centerY - 40, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Оптимизация: " + (AspectModClient.disableParticles ? "§aВКЛ" : "§cВЫКЛ")),
            button -> {
                AspectModClient.setOptimization(!AspectModClient.disableParticles, MinecraftClient.getInstance());
                button.setMessage(Text.literal("Оптимизация: " + (AspectModClient.disableParticles ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ).dimensions(centerX - 100, centerY - 10, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Закрыть"),
            button -> this.close()
        ).dimensions(centerX - 100, centerY + 30, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xCC000000);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0x55FF55);
        super.render(context, mouseX, mouseY, delta);
    }
}
