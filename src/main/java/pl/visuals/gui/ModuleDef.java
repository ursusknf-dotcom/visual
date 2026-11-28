package pl.visuals.gui;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ModuleDef {
    public final String id, name, category, description;
    public final BooleanSupplier enabled;
    public final Consumer<Boolean> setEnabled;
    public final List<Rows.Row> rows;
    public final boolean alwaysOn;

    public ModuleDef(String id, String name, String category, String description,
                     BooleanSupplier enabled, Consumer<Boolean> setEnabled,
                     List<Rows.Row> rows, boolean alwaysOn) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.enabled = enabled;
        this.setEnabled = setEnabled;
        this.rows = rows;
        this.alwaysOn = alwaysOn;
    }
}
