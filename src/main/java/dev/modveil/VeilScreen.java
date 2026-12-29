package dev.modveil;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class VeilScreen extends Screen {
    private final Screen parent;
    private final List<String> ids = FabricLoader.getInstance().getAllMods().stream()
            .map(m -> m.getMetadata().getId()).sorted().toList();
    private int index;
    private boolean hidden;
    private EditBox name;
    private EditBox description;

    public VeilScreen(Screen parent) {
        super(Component.literal("Mod Veil"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        VeilConfig.Entry e = VeilConfig.get(ids.get(index));
        hidden = e != null && e.hidden;

        addRenderableWidget(Button.builder(Component.literal("<"), b -> move(-1)).bounds(x, 40, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> move(1)).bounds(x + 180, 40, 20, 20).build());

        name = new EditBox(font, x, 80, 200, 20, Component.literal("Name"));
        name.setMaxLength(100);
        name.setHint(Component.literal("New name (blank = original)"));
        name.setValue(e != null && e.name != null ? e.name : "");
        addRenderableWidget(name);

        description = new EditBox(font, x, 105, 200, 20, Component.literal("Description"));
        description.setMaxLength(500);
        description.setHint(Component.literal("New description"));
        description.setValue(e != null && e.description != null ? e.description : "");
        addRenderableWidget(description);

        addRenderableWidget(Button.builder(hiddenLabel(), b -> {
            hidden = !hidden;
            b.setMessage(hiddenLabel());
        }).bounds(x, 130, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save()).bounds(x, 160, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x + 102, 160, 98, 20).build());
    }

    private Component hiddenLabel() {
        return Component.literal("Hidden: " + (hidden ? "YES" : "NO"));
    }

    private void move(int step) {
        index = Math.floorMod(index + step, ids.size());
        rebuildWidgets();
    }

    private void save() {
        VeilConfig.Entry e = new VeilConfig.Entry();
        e.hidden = hidden;
        e.name = name.getValue().isBlank() ? null : name.getValue();
        e.description = description.getValue().isBlank() ? null : description.getValue();
        VeilConfig.set(ids.get(index), e);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 20, 0xFFFFFFFF);
        g.drawCenteredString(font, ids.get(index), width / 2, 46, 0xFFFFFF55);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
