package com.autoduel;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public class DuelMenuScreen extends Screen {

    public DuelMenuScreen() {
        super(new LiteralText("AutoDuel Menu"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addButton(new ButtonWidget(centerX - 100, centerY - 60, 200, 20, new LiteralText(getToggleStatus()), (button) -> {
            AutoDuelClient.isModEnabled = !AutoDuelClient.isModEnabled;
            button.setMessage(new LiteralText(getToggleStatus()));
        }));

        this.addButton(new ButtonWidget(centerX - 100, centerY - 30, 200, 20, new LiteralText("Режим: " + AutoDuelClient.currentMode.name), (button) -> {
            AutoDuelClient.DuelMode[] modes = AutoDuelClient.DuelMode.values();
            int next = (AutoDuelClient.currentMode.ordinal() + 1) % modes.length;
            AutoDuelClient.currentMode = modes[next];
            button.setMessage(new LiteralText("Режим: " + AutoDuelClient.currentMode.name));
        }));

        this.addButton(new ButtonWidget(centerX - 100, centerY + 10, 200, 20, new LiteralText("Закрыть"), (button) -> {
            this.client.openScreen(null);
        }));
    }

    private String getToggleStatus() {
        return "AutoDuel: " + (AutoDuelClient.isModEnabled ? "§aВКЛ" : "§cВЫКЛ");
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        drawCenteredText(matrices, this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
}