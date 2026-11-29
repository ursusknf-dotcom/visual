package pl.visuals.gui;

import pl.visuals.VisualsConfig;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class Rows {
    public static abstract class Row {
    }

    public static class Header extends Row {
        public final String text;

        public Header(String text) {
            this.text = text;
        }
    }

    public static class Info extends Row {
        public final String text;

        public Info(String text) {
            this.text = text;
        }
    }

    public static class Toggle extends Row {
        public final String label;
        public final BooleanSupplier get;
        public final Consumer<Boolean> set;

        public Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
            this.label = label;
            this.get = get;
            this.set = set;
        }
    }

    public static class Slider extends Row {
        public final String label, suffix;
        public final double min, max;
        public final boolean integer;
        public final DoubleSupplier get;
        public final DoubleConsumer set;

        public Slider(String label, double min, double max, boolean integer, String suffix,
                      DoubleSupplier get, DoubleConsumer set) {
            this.label = label;
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.suffix = suffix;
            this.get = get;
            this.set = set;
        }
    }

    public static class ColorRow extends Row {
        public final String label;
        public final Supplier<String> get;
        public final Consumer<String> set;
        public float h, s, v;

        public ColorRow(String label, Supplier<String> get, Consumer<String> set) {
            this.label = label;
            this.get = get;
            this.set = set;
            float[] hsv = VisualsConfig.rgbToHsv(VisualsConfig.rgb(get.get(), 0xFFFFFF));
            this.h = hsv[0];
            this.s = hsv[1];
            this.v = hsv[2];
        }
    }

    public static class Cycle extends Row {
        public final String label;
        public final String[] list;
        public final Supplier<String> get;
        public final Consumer<String> set;
        public final Consumer<String> after;

        public Cycle(String label, String[] list, Supplier<String> get, Consumer<String> set, Consumer<String> after) {
            this.label = label;
            this.list = list;
            this.get = get;
            this.set = set;
            this.after = after;
        }
    }

    public static class Action extends Row {
        public final String label;
        public final Runnable run;

        public Action(String label, Runnable run) {
            this.label = label;
            this.run = run;
        }
    }
}
