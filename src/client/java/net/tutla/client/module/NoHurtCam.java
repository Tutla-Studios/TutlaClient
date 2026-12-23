package net.tutla.client.module;

import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.config.ConfigType;

public class NoHurtCam extends Module {
    public NoHurtCam() {
        super("NoHurtCam", "Prevents shake when damaged", Category.RENDERING);
        setConfig("nohurtcam", ConfigType.BOOLEAN);
    }

}
