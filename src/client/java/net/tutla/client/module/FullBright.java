package net.tutla.client.module;

import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.config.ConfigType;

public class FullBright extends Module {
    public FullBright() {
        super("FullBright", "See in darkness", Category.RENDERING);
        setConfig("fullbright", ConfigType.BOOLEAN);
    }
}
