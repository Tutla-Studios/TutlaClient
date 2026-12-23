package net.tutla.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.tutla.TutlaClient;
import net.tutla.client.Category;
import net.tutla.client.Module;
import net.tutla.client.TutlaClientInitializer;
import net.tutla.client.config.Config;
import net.tutla.craftytml.client.CTMLAPI;
import net.tutla.craftytml.client.dom.DOMContext;
import net.tutla.craftytml.client.dom.DOMTreeElement;
import net.tutla.craftytml.client.render.CTMLScreen;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The module menu. Its markup is in assets/tutlaclient/ctml: menu.ctml is the window, and tab.ctml and card.ctml are
 * repeated in it for every category and module, so a new module shows up here without touching the markup.
 */
public class MenuScreen extends CTMLScreen {
    private static final String ALL = "all";

    private final DOMContext ctx;
    private final Collection<Module> modules = TutlaClientInitializer.getModules().values();

    /** The category shown, or null for all of them. */
    private Category category;
    private String query = "";

    private MenuScreen(DOMTreeElement tree, Screen parent, DOMContext ctx){
        super("Tutla Client", tree, parent, ctx);
        this.ctx = ctx;

        for (Module module : modules) {
            String id = module.configName;
            ctx.putVariable("name_" + id, module.name);
            ctx.putVariable("description_" + id, module.description);
            ctx.putCallBack("toggle_" + id, callback -> {
                if (!callback.isPress()) return;
                module.setEnabled(!module.isEnabled());
                Config.saveAll();
                refresh();
            });
        }

        registerTab(ALL, null);
        for (Category each : Category.values()) registerTab(id(each), each);

        ctx.putCallBack("search", callback -> {
            Object typed = callback.getElement().getPropertyValue("value");
            String now = typed == null ? "" : typed.toString().strip().toLowerCase(Locale.ROOT);
            if (now.equals(query)) return; // also told about the cursor arriving
            query = now;
            refresh();
        });
        ctx.putCallBack("done", callback -> {
            if (callback.isPress()) onClose();
        });

        refresh();
    }

    public static void open(){
        Minecraft client = Minecraft.getInstance();
        String markup;
        try {
            markup = markup();
        } catch (IOException e) {
            TutlaClient.LOGGER.error("Could not read the menu", e);
            return;
        }

        DOMTreeElement tree = CTMLAPI.buildUI(markup, Map.of());
        if (tree == null) return; // ctml has already reported why
        client.gui.setScreen(new MenuScreen(tree, client.gui.screen(), new DOMContext(tree)));
    }

    /** Keeps the game running, so what a module does shows behind the menu. */
    @Override
    public boolean isPauseScreen(){
        return false;
    }

    private void registerTab(String id, Category shown){
        ctx.putCallBack("tab_" + id, callback -> {
            if (!callback.isPress()) return;
            category = shown;
            DOMTreeElement list = ctx.getElementById("modules");
            if (list != null) list.setScrollOffset(0, 0);
            refresh();
        });
    }

    /** Writes everything that depends on the modules, the tab or the search into the markup's variables. */
    private void refresh(){
        long enabled = modules.stream().filter(Module::isEnabled).count();
        ctx.putVariable("enabledCount", enabled + "/" + modules.size());

        refreshTab(ALL, "All", null);
        for (Category each : Category.values()) refreshTab(id(each), each.title, each);

        boolean empty = true;
        for (Module module : modules) {
            String id = module.configName;
            boolean on = module.isEnabled();
            boolean shown = isShown(module);
            empty &= !shown;

            ctx.putVariable("cardClass_" + id, (shown ? "" : "hidden ") + (on
                    ? "border-[#a8681c] bg-[#3a2410] hover:bg-[#472d14]"
                    : "border-[#38260f] bg-[#1f160e] hover:bg-[#2a1d12]"));
            ctx.putVariable("nameClass_" + id, on ? "text-[#ffbe6b]" : "text-[#e0cdb5]");
            ctx.putVariable("trackClass_" + id, on ? "justify-end bg-[#ff9b21]" : "justify-start bg-[#4a3a2a]");
            ctx.putVariable("knobClass_" + id, on ? "bg-white" : "bg-[#a58b6d]");
        }
        ctx.putVariable("emptyClass", empty ? "" : "hidden");
    }

    private void refreshTab(String id, String title, Category shown){
        long count = modules.stream().filter(module -> shown == null || module.category == shown).count();
        ctx.putVariable("tabTitle_" + id, title + " (" + count + ")");
        ctx.putVariable("tabClass_" + id, category == shown
                ? "border-[#a8681c] bg-[#ff9b21]/20 text-[#ffbe6b]"
                : "border-[#1b130c] text-[#a58b6d] hover:bg-[#2a1d12] hover:text-[#f3e3cf]");
    }

    private boolean isShown(Module module){
        if (category != null && module.category != category) return false;
        return module.name.toLowerCase(Locale.ROOT).contains(query)
                || module.description.toLowerCase(Locale.ROOT).contains(query);
    }

    private static String id(Category category){
        return category.name().toLowerCase(Locale.ROOT);
    }

    private static String markup() throws IOException {
        List<String> tabs = new ArrayList<>(List.of(ALL));
        for (Category each : Category.values()) tabs.add(id(each));
        List<String> cards = TutlaClientInitializer.getModules().values().stream().map(module -> module.configName).toList();

        return read("menu.ctml")
                .replace("@tabs@", repeat(read("tab.ctml"), tabs))
                .replace("@cards@", repeat(read("card.ctml"), cards));
    }

    private static String repeat(String template, List<String> ids){
        StringBuilder all = new StringBuilder();
        for (String id : ids) all.append(template.replace("@id@", id));
        return all.toString();
    }

    private static String read(String name) throws IOException {
        String path = "/assets/tutlaclient/ctml/" + name;
        try (InputStream in = MenuScreen.class.getResourceAsStream(path)) {
            if (in == null) throw new FileNotFoundException(path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
