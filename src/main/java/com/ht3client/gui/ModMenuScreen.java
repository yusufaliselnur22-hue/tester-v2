package com.ht3client.gui;

import com.ht3client.HT3Client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ModMenuScreen extends Screen {

    private final Screen parent;
    private ButtonWidget cheatDetectorBtn;
    private ButtonWidget customNametagBtn;
    private TextFieldWidget nameField;

    public ModMenuScreen(Screen parent) {
        super(Text.literal("§6§lHT3 Client §7- Menü"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 80;
        int btnWidth = 220;
        int btnHeight = 20;

        cheatDetectorBtn = ButtonWidget.builder(
                getCheatDetectorText(),
                btn -> {
                    HT3Client.CONFIG.cheatDetectorEnabled = !HT3Client.CONFIG.cheatDetectorEnabled;
                    btn.setMessage(getCheatDetectorText());
                }
        ).dimensions(centerX - btnWidth / 2, startY, btnWidth, btnHeight).build();
        this.addDrawableChild(cheatDetectorBtn);

        customNametagBtn = ButtonWidget.builder(
                getNametagText(),
                btn -> {
                    HT3Client.CONFIG.customNametagEnabled = !HT3Client.CONFIG.customNametagEnabled;
                    btn.setMessage(getNametagText());
                }
        ).dimensions(centerX - btnWidth / 2, startY + 26, btnWidth, btnHeight).build();
        this.addDrawableChild(customNametagBtn);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§7Tespit Mesafesi: §e" + (int) HT3Client.CONFIG.detectionRange + "m"),
                btn -> {
                    HT3Client.CONFIG.detectionRange = HT3Client.CONFIG.detectionRange >= 50 ? 10 : HT3Client.CONFIG.detectionRange + 10;
                    btn.setMessage(Text.literal("§7Tespit Mesafesi: §e" + (int) HT3Client.CONFIG.detectionRange + "m"));
                }
        ).dimensions(centerX - btnWidth / 2, startY + 52, btnWidth, btnHeight).build());

        nameField = new TextFieldWidget(
                this.textRenderer,
                centerX - btnWidth / 2,
                startY + 90,
                btnWidth,
                20,
                Text.literal("İsim")
        );
        nameField.setPlaceholder(Text.literal("§7Özel isim (boş = Minecraft ismin)"));
        nameField.setText(HT3Client.CONFIG.playerName);
        nameField.setChangedListener(text -> HT3Client.CONFIG.playerName = text);
        this.addDrawableChild(nameField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("§cKapat"),
                btn -> this.close()
        ).dimensions(centerX - 50, startY + 130, 100, 20).build());
    }

    private Text getCheatDetectorText() {
        boolean on = HT3Client.CONFIG.cheatDetectorEnabled;
        return Text.literal("§7Hile Tespiti: " + (on ? "§aAÇIK" : "§cKAPALI"));
    }

    private Text getNametagText() {
        boolean on = HT3Client.CONFIG.customNametagEnabled;
        return Text.literal("§7Özel Nametag: " + (on ? "§aAÇIK" : "§cKAPALI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int sy = this.height / 2 - 80;

        context.fill(cx - 120, sy - 30, cx + 120, sy + 160, 0xBB000000);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§6§lHT3 §7Client"),
                cx, sy - 22, 0xFFFFFF
        );

        String preview = "§d✦ §8HT3 §7| §f" + (
                HT3Client.CONFIG.playerName.isEmpty()
                        ? (this.client != null && this.client.player != null ? this.client.player.getName().getString() : "ismin")
                        : HT3Client.CONFIG.playerName
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(preview),
                cx, sy + 78, 0xFFFFFF
        );

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("§7Önizleme:"),
                cx - 109, sy + 68, 0xAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
