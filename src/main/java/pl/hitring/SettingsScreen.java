package pl.hitring;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.Supplier;

public class SettingsScreen extends Screen {
    private static final String[] COLORS = {"Tęcza", "Czerwony", "Zielony", "Niebieski", "Fioletowy"};

    public SettingsScreen() {
        super(Text.literal("HitRing - ustawienia"));
    }

    @Override
    protected void init() {
        Config c = HitRing.config;
        option(0, () -> "Mod: " + onOff(c.enabled), () -> c.enabled = !c.enabled);
        option(1, () -> "Kolor: " + COLORS[Math.floorMod(c.color, COLORS.length)], () -> c.color = (c.color + 1) % COLORS.length);
        option(2, () -> String.format("Rozmiar: %.1f", c.radius), () -> c.radius = c.radius >= 1.55f ? 0.6f : c.radius + 0.2f);
        option(3, () -> "Czas: " + c.seconds + " s", () -> c.seconds = c.seconds % 6 + 1);
        option(4, () -> "Fala przy uderzeniu: " + onOff(c.wave), () -> c.wave = !c.wave);
        option(5, () -> "Gotowe", this::close);
    }

    private void option(int row, Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(width / 2 - 100, 50 + row * 24, 200, 20).build());
    }

    private static String onOff(boolean v) { return v ? "WŁ" : "WYŁ"; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 25, 0xFFFFFF);
    }

    @Override
    public void close() {
        HitRing.config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
