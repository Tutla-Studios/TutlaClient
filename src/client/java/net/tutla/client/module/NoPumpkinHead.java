package net.tutla.client.module;

import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.config.ConfigType;

public class NoPumpkinHead extends Module {
    public NoPumpkinHead() {
        super("NoPumpkinHead", "No more annoying pumpkin overlays!", Category.RENDERING);
        setConfig("nopumpkinhead", ConfigType.BOOLEAN);
    }

}
