package pl.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.visuals.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

public class VisualsScreen extends Screen {
    private static final String[] TABS = {"Hit effects", "Crosshair", "Target HUD", "Kill effects", "General"};
    private static int selectedTab = 0;

    private final Screen parent;
    private final List<ClickableWidget> content = new ArrayList<>();
    private final List<Integer> rowY = new ArrayList<>();
    private ClickableWidget dragTarget;
    private double scroll;
    private int curY, contentHeight;
    private int wx, wy, ww, wh, cx0, cx1, cy0, cy1, cw, previewW;

    public VisualsScreen(Screen parent) {
        super(Text.literal("Hit Visuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        content.clear();
        rowY.clear();
        dragTarget = null;
        curY = 0;

        ww = Math.min(width - 16, 470);
        wh = Math.min(height - 16, 270);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        previewW = ww >= 400 ? 140 : 0;
        cx0 = wx + 96;
        cx1 = wx + ww - previewW - (previewW > 0 ? 10 : 6);
        cy0 = wy + 24;
        cy1 = wy + wh - 6;
        cw = cx1 - cx0 - 8;

        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            MutableText t = Text.literal(TABS[i]);
            if (i == selectedTab) t.formatted(Formatting.GREEN);
            addDrawableChild(ButtonWidget.builder(t, b -> {
                selectedTab = idx;
                scroll = 0;
                clearAndInit();
            }).dimensions(wx + 6, wy + 24 + i * 22, 78, 18).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(wx + 6, wy + wh - 24, 78, 18).build());

        buildTab(VisualsConfig.get());
        contentHeight = curY;
    }

    // ---------- zawartosc zakladek ----------
    private void buildTab(VisualsConfig cfg) {
        switch (selectedTab) {
            case 0 -> {
                header("Hit color");
                toggle("Enabled", () -> cfg.hitColor.enabled, v -> cfg.hitColor.enabled = v);
                color("Color", () -> cfg.hitColor.color, v -> cfg.hitColor.color = v);
                slider("Alpha", 0, 255, cfg.hitColor.alpha, true, "", v -> cfg.hitColor.alpha = (int) v);

                header("Hit sound");
                toggle("Enabled", () -> cfg.hitSound.enabled, v -> cfg.hitSound.enabled = v);
                cycle("Sound", Presets.SOUNDS, () -> cfg.hitSound.sound, v -> cfg.hitSound.sound = v, true,
                        () -> cfg.hitSound.volume, () -> cfg.hitSound.pitch);
                slider("Volume", 0, 2, cfg.hitSound.volume, false, "", v -> cfg.hitSound.volume = (float) v);
                slider("Pitch", 0.5, 2, cfg.hitSound.pitch, false, "", v -> cfg.hitSound.pitch = (float) v);
                slider("Pitch variation", 0, 0.5, cfg.hitSound.pitchVariation, false, "", v -> cfg.hitSound.pitchVariation = (float) v);

                header("Particles");
                toggle("Enabled", () -> cfg.particles.enabled, v -> cfg.particles.enabled = v);
                cycle("Particle", Presets.PARTICLES, () -> cfg.particles.particle, v -> cfg.particles.particle = v, false, null, null);
                slider("Count", 0, 40, cfg.particles.count, true, "", v -> cfg.particles.count = (int) v);
                slider("Spread", 0, 2, cfg.particles.spread, false, "", v -> cfg.particles.spread = (float) v);
                slider("Speed", 0, 0.5, cfg.particles.speed, false, "", v -> cfg.particles.speed = (float) v);

                header("Hit marker");
                toggle("Enabled", () -> cfg.hitMarker.enabled, v -> cfg.hitMarker.enabled = v);
                color("Color", () -> cfg.hitMarker.color, v -> cfg.hitMarker.color = v);
                slider("Alpha", 0, 255, cfg.hitMarker.alpha, true, "", v -> cfg.hitMarker.alpha = (int) v);
                slider("Size", 1, 12, cfg.hitMarker.size, true, "", v -> cfg.hitMarker.size = (int) v);
                slider("Gap", 0, 10, cfg.hitMarker.gap, true, "", v -> cfg.hitMarker.gap = (int) v);
                slider("Expand animation", 0, 12, cfg.hitMarker.expand, true, "", v -> cfg.hitMarker.expand = (int) v);
                slider("Thickness", 1, 3, cfg.hitMarker.thickness, true, "", v -> cfg.hitMarker.thickness = (int) v);
                slider("Duration", 50, 1000, cfg.hitMarker.durationMs, true, " ms", v -> cfg.hitMarker.durationMs = (int) v);

                header("Screen flash");
                toggle("Enabled", () -> cfg.screenFlash.enabled, v -> cfg.screenFlash.enabled = v);
                color("Color", () -> cfg.screenFlash.color, v -> cfg.screenFlash.color = v);
                slider("Alpha", 0, 255, cfg.screenFlash.alpha, true, "", v -> cfg.screenFlash.alpha = (int) v);
                slider("Duration", 50, 600, cfg.screenFlash.durationMs, true, " ms", v -> cfg.screenFlash.durationMs = (int) v);
            }
            case 1 -> {
                VisualsConfig.Crosshair c = cfg.crosshair;
                header("Crosshair");
                toggle("Custom crosshair", () -> c.enabled, v -> c.enabled = v);
                toggle("Hide vanilla crosshair", () -> c.hideVanilla, v -> c.hideVanilla = v);
                cycle("Style", Presets.CROSSHAIRS, () -> c.style, v -> c.style = v, false, null, null);
                color("Color", () -> c.color, v -> c.color = v);
                slider("Alpha", 0, 255, c.alpha, true, "", v -> c.alpha = (int) v);
                slider("Size", 1, 20, c.size, true, "", v -> c.size = (int) v);
                slider("Gap", 0, 15, c.gap, true, "", v -> c.gap = (int) v);
                slider("Thickness", 1, 4, c.thickness, true, "", v -> c.thickness = (int) v);

                header("Outline");
                toggle("Outline", () -> c.outline, v -> c.outline = v);
                color("Outline color", () -> c.outlineColor, v -> c.outlineColor = v);

                header("Dynamic");
                toggle("Spread when moving", () -> c.dynamic, v -> c.dynamic = v);
                slider("Spread amount", 0, 12, c.dynamicAmount, true, "", v -> c.dynamicAmount = (int) v);
                toggle("Change color on target", () -> c.colorOnTarget, v -> c.colorOnTarget = v);
                color("Target color", () -> c.targetColor, v -> c.targetColor = v);
            }
            case 2 -> {
                VisualsConfig.TargetHud c = cfg.targetHud;
                header("Target HUD");
                toggle("Enabled", () -> c.enabled, v -> c.enabled = v);
                toggle("Show when looking at mob/player", () -> c.showOnLook, v -> c.showOnLook = v);
                slider("Stay after hit", 500, 10000, c.timeoutMs, true, " ms", v -> c.timeoutMs = (int) v);

                header("Position");
                slider("X", 0, 100, c.xPercent, true, "%", v -> c.xPercent = (int) v);
                slider("Y", 0, 100, c.yPercent, true, "%", v -> c.yPercent = (int) v);
                slider("Scale", 50, 200, c.scale, true, "%", v -> c.scale = (int) v);

                header("Content");
                toggle("Show name", () -> c.showName, v -> c.showName = v);
                toggle("Show health text", () -> c.showHealthText, v -> c.showHealthText = v);
                toggle("Show armor", () -> c.showArmor, v -> c.showArmor = v);
                toggle("Animated health bar", () -> c.animateBar, v -> c.animateBar = v);

                header("Colors");
                toggle("Gradient bar (green to red)", () -> c.gradientBar, v -> c.gradientBar = v);
                color("Bar color", () -> c.barColor, v -> c.barColor = v);
                color("Background", () -> c.backgroundColor, v -> c.backgroundColor = v);
                slider("Background alpha", 0, 255, c.backgroundAlpha, true, "", v -> c.backgroundAlpha = (int) v);
                color("Text color", () -> c.textColor, v -> c.textColor = v);
            }
            case 3 -> {
                VisualsConfig.Kill c = cfg.kill;
                header("Kill effects");
                toggle("Enabled", () -> c.enabled, v -> c.enabled = v);
                color("Kill hit marker color", () -> c.markerColor, v -> c.markerColor = v);

                header("Kill sound");
                toggle("Enabled", () -> c.soundEnabled, v -> c.soundEnabled = v);
                cycle("Sound", Presets.SOUNDS, () -> c.sound, v -> c.sound = v, true, () -> c.volume, () -> c.pitch);
                slider("Volume", 0, 2, c.volume, false, "", v -> c.volume = (float) v);
                slider("Pitch", 0.5, 2, c.pitch, false, "", v -> c.pitch = (float) v);

                header("Kill particles");
                toggle("Enabled", () -> c.particlesEnabled, v -> c.particlesEnabled = v);
                cycle("Particle", Presets.PARTICLES, () -> c.particle, v -> c.particle = v, false, null, null);
                slider("Count", 0, 80, c.count, true, "", v -> c.count = (int) v);

                header("Kill flash");
                toggle("Enabled", () -> c.flashEnabled, v -> c.flashEnabled = v);
                color("Color", () -> c.flashColor, v -> c.flashColor = v);
                slider("Alpha", 0, 255, c.flashAlpha, true, "", v -> c.flashAlpha = (int) v);
                slider("Duration", 50, 800, c.flashDurationMs, true, " ms", v -> c.flashDurationMs = (int) v);
            }
            default -> {
                header("General");
                toggle("Mod enabled", () -> cfg.enabled, v -> cfg.enabled = v);
                button("Reload config from file", () -> {
                    VisualsConfig.reload();
                    HitEffects.reapplyOverlay();
                    clearAndInit();
                });
                button("Reset everything to default", () -> {
                    VisualsConfig.reset();
                    HitEffects.reapplyOverlay();
                    clearAndInit();
                });
                header("Info");
                info("Open menu: Right Shift (change in Controls).");
                info("Config file: .minecraft/config/visuals.json");
                info("Sound and particle lists are presets; any ID");
                info("from vanilla works if typed into the JSON file.");
            }
        }
    }

    // ---------- helpery do budowania widgetow ----------
    private void add(ClickableWidget w, int h) {
        w.setX(cx0);
        content.add(w);
        rowY.add(curY);
        curY += h + 4;
    }

    private void header(String text) {
        curY += 4;
        add(new HeaderWidget(cx0, 0, cw, Text.literal(text), 0xFF66FFAA, true), 12);
    }

    private void info(String text) {
        add(new HeaderWidget(cx0, 0, cw, Text.literal(text), 0xFF9999AA, false), 12);
    }

    private void onChanged() {
        HitEffects.reapplyOverlay();
    }

    private static Text onOff(String label, boolean on) {
        return Text.literal(label + ": ").append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        ButtonWidget b = ButtonWidget.builder(onOff(label, get.getAsBoolean()), btn -> {
            boolean now = !get.getAsBoolean();
            set.accept(now);
            btn.setMessage(onOff(label, now));
            onChanged();
        }).dimensions(cx0, 0, cw, 18).build();
        add(b, 18);
    }

    private void button(String label, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.literal(label), btn -> action.run())
                .dimensions(cx0, 0, cw, 18).build();
        add(b, 18);
    }

    private void slider(String label, double min, double max, double cur, boolean integer, String suffix, DoubleConsumer set) {
        add(new ValueSlider(cx0, 0, cw, 18, label, min, max, cur, integer, suffix, v -> {
            set.accept(v);
            onChanged();
        }), 18);
    }

    private void color(String label, Supplier<String> get, Consumer<String> set) {
        add(new ColorPickerWidget(cx0, 0, cw, Text.literal(label), get, v -> {
            set.accept(v);
            onChanged();
        }), ColorPickerWidget.HEIGHT);
    }

    private void cycle(String label, String[] list, Supplier<String> get, Consumer<String> set, boolean sound,
                       Supplier<Float> volume, Supplier<Float> pitch) {
        ButtonWidget b = ButtonWidget.builder(Text.literal(label + ": " + Presets.shortName(get.get())), btn -> {
            String next = Presets.next(list, get.get());
            set.accept(next);
            btn.setMessage(Text.literal(label + ": " + Presets.shortName(next)));
            if (sound) {
                Presets.playSound(next, volume != null ? volume.get() : 1f, pitch != null ? pitch.get() : 1f);
            }
            onChanged();
        }).dimensions(cx0, 0, cw, 18).build();
        add(b, 18);
    }

    // ---------- rysowanie ----------
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(wx, wy, wx + ww, wy + wh, 0xE0101018);
        ctx.drawBorder(wx, wy, ww, wh, 0xFF3A3A55);
        ctx.fill(wx, wy + 18, wx + ww, wy + 19, 0xFF3A3A55);
        ctx.fill(wx + 90, wy + 19, wx + 91, wy + wh, 0xFF2A2A40);
        ctx.drawText(textRenderer, "Hit Visuals", wx + 8, wy + 6, 0xFF66FFAA, true);
        if (previewW > 0) drawPreview(ctx);
    }

    private void drawPreview(DrawContext ctx) {
        VisualsConfig cfg = VisualsConfig.get();
        int px = wx + ww - previewW - 6, py = wy + 24, pw = previewW;
        int total = wh - 32;
        int h1 = total / 2 - 2;
        int h2 = total - h1 - 4;
        long t = System.currentTimeMillis();

        ctx.fill(px, py, px + pw, py + h1, 0xFF1A1D24);
        ctx.drawBorder(px, py, pw, h1, 0xFF2A2A40);
        ctx.drawText(textRenderer, "Preview", px + 4, py + 3, 0xFF777788, false);

        int cxp = px + pw / 2, cyp = py + h1 / 2 + 4;
        ctx.enableScissor(px + 1, py + 1, px + pw - 1, py + h1 - 1);
        VisualsConfig.Crosshair c = cfg.crosshair;
        float spread = c.dynamic ? c.dynamicAmount * (float) (0.5 + 0.5 * Math.sin(t / 500.0)) : 0f;
        boolean onTarget = (t / 1500) % 2 == 1;
        CrosshairRenderer.draw(ctx, cxp, cyp, c, spread, onTarget);
        HitHud.drawMarker(ctx, cxp, cyp, t % 1200, cfg.hitMarker, cfg.hitMarker.color);
        ctx.disableScissor();

        int by = py + h1 + 4;
        ctx.fill(px, by, px + pw, by + h2, 0xFF1A1D24);
        ctx.drawBorder(px, by, pw, h2, 0xFF2A2A40);
        ctx.drawText(textRenderer, "Target HUD", px + 4, by + 3, 0xFF777788, false);

        float sc = Math.min(cfg.targetHud.scale / 100f, (pw - 8f) / TargetHudRenderer.W);
        sc = Math.min(sc, (h2 - 16f) / TargetHudRenderer.H);
        sc = Math.max(0.3f, sc);
        float hp = 12f + 8f * (float) (0.5 + 0.5 * Math.sin(t / 900.0));
        TargetHudRenderer.draw(ctx, textRenderer, px + 4, by + 14, sc, cfg.targetHud, "Steve", hp, 20f, 0f, 12);
    }

    private boolean inContent(double mx, double my) {
        return mx >= cx0 - 2 && mx <= cx1 && my >= cy0 && my <= cy1;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        int view = cy1 - cy0;
        int maxScroll = Math.max(0, contentHeight - view);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        int mx = inContent(mouseX, mouseY) ? mouseX : -10000;
        int my = inContent(mouseX, mouseY) ? mouseY : -10000;

        ctx.enableScissor(cx0 - 2, cy0, cx1, cy1);
        for (int i = 0; i < content.size(); i++) {
            ClickableWidget w = content.get(i);
            int y = cy0 + rowY.get(i) - (int) scroll;
            w.setY(y);
            if (y + w.getHeight() < cy0 || y > cy1) continue;
            w.render(ctx, mx, my, delta);
        }
        ctx.disableScissor();

        if (maxScroll > 0) {
            int barX = cx1 - 3;
            ctx.fill(barX, cy0, barX + 2, cy1, 0xFF22222F);
            int thumbH = Math.max(14, (int) ((long) view * view / contentHeight));
            int thumbY = cy0 + (int) ((view - thumbH) * (scroll / maxScroll));
            ctx.fill(barX, thumbY, barX + 2, thumbY + thumbH, 0xFF66FFAA);
        }
    }

    // ---------- wejscie ----------
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inContent(mx, my)) {
            for (ClickableWidget w : content) {
                if (w.mouseClicked(mx, my, button)) {
                    dragTarget = w;
                    return true;
                }
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragTarget != null) return dragTarget.mouseDragged(mx, my, button, dx, dy);
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragTarget != null) {
            dragTarget.mouseReleased(mx, my, button);
            dragTarget = null;
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (inContent(mx, my)) {
            scroll -= vertical * 16;
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VisualsClient.openKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        VisualsConfig.save();
        HitEffects.reapplyOverlay();
    }
}
