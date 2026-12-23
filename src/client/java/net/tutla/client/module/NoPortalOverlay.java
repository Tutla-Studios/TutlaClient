package net.tutla.client.module;

import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.config.ConfigType;

public class NoPortalOverlay extends Module {
    public NoPortalOverlay() {
        super("NoPortalOverlay", "Disables the portal overlay", Category.RENDERING);
        setConfig("noportaloverlay", ConfigType.BOOLEAN);
    }

}
