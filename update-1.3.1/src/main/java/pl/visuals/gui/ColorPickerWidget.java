package pl.visuals.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import pl.visuals.VisualsConfig;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ColorPickerWidget extends ClickableWidget {
    public static final int HEIGHT = 46;
    private static final int BAR_H = 8;
    private static final int GAP = 3;
    private static final int TOP = 12;

    private final Consumer<String> setter;
    private float h, s, v;
    private int activeBar = -1;

    public ColorPickerWidget(int x, int y, int w, Text label, Supplier<String> getter, Consumer<String> setter) {
        super(x, y, w, HEIGHT, label);
        this.setter = setter;
        float[] hsv = VisualsConfig.rgbToHsv(VisualsConfig.rgb(getter.get(), 0xFFFFFF));
        this.h = hsv[0];
        this.s = hsv[1];
        this.v = hsv[2];
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        var tr = MinecraftClient.getInstance().textRenderer;
        int x = getX(), y = getY(), w = getWidth();

        ctx.drawText(tr, getMessage(), x, y + 1, 0xFFFFFFFF, true);
        int rgb = VisualsConfig.hsvToRgb(h, s, v);
        String hex = String.format("#%06X", rgb);
        int hw = tr.getWidth(hex);
        ctx.fill(x + w - hw - 22, y, x + w - hw - 6, y + 10, 0xFF000000);
        ctx.fill(x + w - hw - 21, y + 1, x + w - hw - 7, y + 9, 0xFF000000 | rgb);
        ctx.drawText(tr, hex, x + w - hw, y + 1, 0xFFAAAAAA, true);

        for (int bar = 0; bar < 3; bar++) {
            int by = y + TOP + bar * (BAR_H + GAP);
            for (int i = 0; i < w; i += 2) {
                float f = i / (float) (w - 1);
                int c;
                if (bar == 0) c = VisualsConfig.hsvToRgb(f, 1f, 1f);
                else if (bar == 1) c = VisualsConfig.hsvToRgb(h, f, v);
                else c = VisualsConfig.hsvToRgb(h, s, f);
                ctx.fill(x + i, by, x + Math.min(i + 2, w), by + BAR_H, 0xFF000000 | c);
            }
            float val = bar == 0 ? h : bar == 1 ? s : v;
            int mx = x + Math.round(val * (w - 1));
            ctx.fill(mx - 2, by - 1, mx + 2, by + BAR_H + 1, 0xFF000000);
            ctx.fill(mx - 1, by, mx + 1, by + BAR_H, 0xFFFFFFFF);
        }
    }

    private int barAt(double my) {
        double rel = my - getY() - TOP;
        if (rel < 0) return -1;
        int bar = (int) (rel / (BAR_H + GAP));
        return bar > 2 ? -1 : bar;
    }

    private void apply(double mx) {
        if (activeBar < 0) return;
        float f = (float) Math.max(0, Math.min(1, (mx - getX()) / (getWidth() - 1)));
        if (activeBar == 0) h = f;
        else if (activeBar == 1) s = f;
        else v = f;
        setter.accept(String.format("#%06X", VisualsConfig.hsvToRgb(h, s, v)));
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        activeBar = barAt(mouseY);
        apply(mouseX);
    }

    @Override
    public void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        apply(mouseX);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        activeBar = -1;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
    }
}
