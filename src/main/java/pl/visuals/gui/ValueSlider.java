package pl.visuals.gui;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.DoubleConsumer;

public class ValueSlider extends SliderWidget {
    private final String label;
    private final double min, max;
    private final boolean integer;
    private final String suffix;
    private final DoubleConsumer setter;

    public ValueSlider(int x, int y, int w, int h, String label, double min, double max, double cur,
                       boolean integer, String suffix, DoubleConsumer setter) {
        super(x, y, w, h, Text.empty(), Math.max(0, Math.min(1, (cur - min) / (max - min))));
        this.label = label;
        this.min = min;
        this.max = max;
        this.integer = integer;
        this.suffix = suffix;
        this.setter = setter;
        updateMessage();
    }

    private double real() {
        double v = min + value * (max - min);
        return integer ? Math.round(v) : Math.round(v * 100.0) / 100.0;
    }

    @Override
    protected void updateMessage() {
        double r = real();
        String s = integer ? String.valueOf((long) r) : String.format(Locale.ROOT, "%.2f", r);
        setMessage(Text.literal(label + ": " + s + suffix));
    }

    @Override
    protected void applyValue() {
        if (integer) {
            value = (Math.round(min + value * (max - min)) - min) / (max - min);
        }
        setter.accept(real());
    }
}
