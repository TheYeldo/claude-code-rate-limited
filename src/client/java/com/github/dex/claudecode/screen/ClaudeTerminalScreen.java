package com.github.dex.claudecode.screen;

import com.github.dex.claudecode.screenhandler.ClaudeTerminalScreenHandler;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ClaudeTerminalScreen extends HandledScreen<ClaudeTerminalScreenHandler> {
    private static final int WIDTH = 196;
    private static final int HEIGHT = 244;
    private static final int BACKGROUND = 0xF0141110;
    private static final int PANEL = 0xFF211C19;
    private static final int PANEL_DARK = 0xFF171412;
    private static final int ORANGE = 0xFFE48A3A;
    private static final int ORANGE_DARK = 0xFF8F4A20;
    private static final int TEXT = 0xFFEAE4DC;
    private static final int MUTED = 0xFFB6AAA0;
    private static final int ACTIVE = 0xFF65D48A;
    private static final int RATE_LIMITED = 0xFFFF625B;

    private ButtonWidget runButton;

    public ClaudeTerminalScreen(ClaudeTerminalScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = WIDTH;
        backgroundHeight = HEIGHT;
        playerInventoryTitleY = 150;
    }

    @Override
    protected void init() {
        super.init();
        runButton = ButtonWidget.builder(Text.translatable("screen.claudecode.terminal.run_recovery"), button -> {
            if (client != null && client.interactionManager != null) {
                client.interactionManager.clickButton(handler.syncId, ClaudeTerminalScreenHandler.RUN_RECOVERY_BUTTON);
            }
        }).dimensions(x + 34, y + 98, 128, 20).build();
        addDrawableChild(runButton);
        updateButtonState();
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        updateButtonState();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int pulse = pulseColor(delta);
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, BACKGROUND);
        context.drawBorder(x, y, backgroundWidth, backgroundHeight, pulse);
        context.fill(x + 8, y + 24, x + backgroundWidth - 8, y + 90, PANEL);
        context.fill(x + 8, y + 94, x + backgroundWidth - 8, y + 150, PANEL_DARK);
        context.fill(x + 8, y + 154, x + backgroundWidth - 8, y + backgroundHeight - 8, 0xCC181514);

        drawSlotFrame(context);
        drawProgressBar(context);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.claudecode.terminal.title"),
                backgroundWidth / 2, 8, TEXT);

        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.item_slot"), 18, 31, MUTED, false);
        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.status"), 18, 60, MUTED, false);
        context.drawText(textRenderer, statusText(), 70, 60, statusColor(), false);

        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.tokens",
                handler.getTokens(), handler.getMaxTokens()), 18, 72, TEXT, false);
        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.recovery",
                handler.getProgressPermille() / 10), 18, 122, MUTED, false);
        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.estimated",
                formatTicks(handler.getRemainingTicks())), 18, 134, MUTED, false);
        context.drawText(textRenderer, Text.translatable("screen.claudecode.terminal.xp_cost",
                handler.getXpCost()), 18, 144, MUTED, false);

        if (handler.isCompleteDisplayed()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("screen.claudecode.terminal.complete").formatted(Formatting.GOLD),
                    backgroundWidth / 2, 84, ORANGE);
        } else if (handler.isRecovering()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("screen.claudecode.terminal.recovering").formatted(Formatting.GOLD),
                    backgroundWidth / 2, 84, ORANGE);
        }
    }

    private void drawSlotFrame(DrawContext context) {
        int slotX = ClaudeTerminalScreenHandler.INPUT_SLOT_X - 2;
        int slotY = ClaudeTerminalScreenHandler.INPUT_SLOT_Y - 2;
        context.fill(x + slotX - 2, y + slotY - 2, x + slotX + 24, y + slotY + 24, ORANGE_DARK);
        context.fill(x + slotX, y + slotY, x + slotX + 20, y + slotY + 20, 0xFF0F0D0C);
    }

    private void drawProgressBar(DrawContext context) {
        int barX = x + 18;
        int barY = y + 74;
        int barWidth = 160;
        int barHeight = 8;
        int filled = Math.max(0, Math.min(barWidth, (barWidth * handler.getProgressPermille()) / 1000));
        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF0E0C0B);
        context.fill(barX, barY, barX + filled, barY + barHeight, ORANGE);
        context.drawBorder(barX, barY, barWidth, barHeight, ORANGE_DARK);
    }

    private void updateButtonState() {
        if (runButton != null) {
            runButton.active = handler.canRunRecovery();
        }
    }

    private Text statusText() {
        if (handler.isRecovering()) {
            return Text.translatable("screen.claudecode.terminal.status.recovering");
        }
        if (handler.isRateLimited()) {
            return Text.translatable("screen.claudecode.terminal.status.rate_limited");
        }
        return Text.translatable("screen.claudecode.terminal.status.active");
    }

    private int statusColor() {
        if (handler.isRateLimited()) {
            return RATE_LIMITED;
        }
        return ACTIVE;
    }

    private int pulseColor(float delta) {
        float ticks = client == null || client.player == null ? delta : client.player.age + delta;
        float wave = (float) ((Math.sin(ticks / 10.0F) + 1.0D) * 0.5D);
        int red = 188 + (int) (40 * wave);
        int green = 93 + (int) (42 * wave);
        int blue = 32 + (int) (12 * wave);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static String formatTicks(int ticks) {
        if (ticks <= 0) {
            return "0:00";
        }
        int seconds = (ticks + 19) / 20;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }
}
