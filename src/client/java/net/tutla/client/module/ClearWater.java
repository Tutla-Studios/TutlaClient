package net.tutla.client.module;

import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.config.ConfigType;

public class ClearWater extends Module {
    public ClearWater() {
        super("Clear Water", "See clearly in water", Category.RENDERING);
        setConfig("clearwater", ConfigType.BOOLEAN);
    }
}
