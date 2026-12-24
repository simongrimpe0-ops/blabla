package de.kombimod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    public enum Page { HOME, GLOW, LOOT, DESIGN }
    private static final String[] MODES = {"3D normal", "2D zur Kamera", "3D zur Kamera", "Flach am Boden"};
    private static final String[] PATTERNS = {"Keins", "Stein", "Holz", "Bambus"};
    private static final String[] TEXTURES = {"stone", "oak_planks", "bamboo_block"};

    private final Page page;
    private String lootId;   // null = alle Items
    private int row;

    public MenuScreen(Page page) {
        super(Text.literal("Kombi Mod"));
        this.page = page;
    }

    private void button(Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(width / 2 - 100, 34 + row++ * 21, 200, 20).build());
    }

    private void toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        button(() -> name + ": " + (get.get() ? "AN" : "AUS"), () -> set.accept(!get.get()));
    }

    private void slider(Function<Float, String> label, float min, float max, float value, Consumer<Float> set) {
        addDrawableChild(new SliderWidget(width / 2 - 100, 34 + row++ * 21, 200, 20, Text.empty(), (value - min) / (max - min)) {
            { updateMessage(); }
            @Override protected void updateMessage() { setMessage(Text.literal(label.apply(current()))); }
            @Override protected void applyValue() { set.accept(current()); }
            private float current() { return min + (float) this.value * (max - min); }
        });
    }

    private void open(Page p) { client.setScreen(new MenuScreen(p)); }

    private Config.Loot loot() {
        return lootId == null ? Config.get.lootAll : Config.get.lootItems.computeIfAbsent(lootId, k -> new Config.Loot());
    }

    @Override
    protected void init() {
        row = 0;
        Config c = Config.get;
        switch (page) {
            case HOME -> {
                button(() -> "Player Glow …", () -> open(Page.GLOW));
                toggle("Totem verschieben", () -> c.totemEdit, v -> c.totemEdit = v);
                toggle("Hände verschieben", () -> c.hands, v -> c.hands = v);
                button(() -> "Totem + Hände anordnen …", () -> client.setScreen(new EditorScreen()));
                toggle("1.8-Schlagoptik", () -> c.oldHit, v -> c.oldHit = v);
                button(() -> "Dropped Loot …", () -> open(Page.LOOT));
                button(() -> "Design …", () -> open(Page.DESIGN));
            }
            case GLOW -> {
                toggle("Glow", () -> c.glow, v -> c.glow = v);
                toggle("Mich selbst (F5)", () -> c.glowSelf, v -> c.glowSelf = v);
                toggle("Nur Namensliste", () -> c.glowOnlyList, v -> c.glowOnlyList = v);
                slider(v -> "Farbton: " + Math.round(v * 360) + "°", 0, 1, c.hue, v -> c.hue = v);
                slider(v -> "Sättigung: " + Math.round(v * 100) + "%", 0, 1, c.sat, v -> c.sat = v);
                slider(v -> "Helligkeit: " + Math.round(v * 100) + "%", 0, 1, c.bright, v -> c.bright = v);
                slider(v -> "Reichweite: " + Math.round(v) + " Blöcke", 8, 128, c.range, v -> c.range = v);
                TextFieldWidget name = new TextFieldWidget(textRenderer, width / 2 - 100, 34 + row++ * 21, 200, 20, Text.literal("Name"));
                name.setPlaceholder(Text.literal("Spielername"));
                addDrawableChild(name);
                button(() -> "Name mit aktueller Farbe speichern", () -> {
                    if (!name.getText().isBlank()) c.names.put(name.getText().trim().toLowerCase(),
                            java.awt.Color.HSBtoRGB(c.hue, c.sat, c.bright));
                });
                button(() -> "Name entfernen", () -> c.names.remove(name.getText().trim().toLowerCase()));
            }
            case LOOT -> {
                toggle("Dropped Loot", () -> c.loot, v -> c.loot = v);
                button(() -> "Gilt für: " + (lootId == null ? "alle Items" : lootId), () -> {
                    var stack = client.player.getMainHandStack();
                    lootId = lootId == null && !stack.isEmpty() ? Registries.ITEM.getId(stack.getItem()).toString() : null;
                    clearAndInit();
                });
                button(() -> "Art: " + MODES[loot().mode], () -> loot().mode = (loot().mode + 1) % MODES.length);
                slider(v -> "Größe: " + Math.round(v * 100) + "%", 0.25f, 3, loot().scale, v -> loot().scale = v);
                button(() -> "Zurücksetzen", () -> {
                    if (lootId == null) c.lootAll = new Config.Loot(); else c.lootItems.remove(lootId);
                    lootId = null;
                    clearAndInit();
                });
            }
            case DESIGN -> {
                slider(v -> "Menüfarbe: " + Math.round(v * 360) + "°", 0, 1, c.menuHue, v -> c.menuHue = v);
                button(() -> "Muster: " + PATTERNS[c.pattern], () -> c.pattern = (c.pattern + 1) % PATTERNS.length);
            }
        }
        button(() -> page == Page.HOME ? "Fertig" : "Zurück", () -> {
            if (page == Page.HOME) close(); else open(Page.HOME);
        });
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = width / 2 - 110, y = 10, h = 30 + row * 21;
        int accent = java.awt.Color.HSBtoRGB(Config.get.menuHue, 0.5f, 1f);
        context.fill(x, y, x + 220, y + h, 0xD0151820);
        if (Config.get.pattern > 0) {
            Identifier texture = Identifier.ofVanilla("textures/block/" + TEXTURES[Config.get.pattern - 1] + ".png");
            context.drawTexture(texture, x, y, 0, 0, 220, h, 16, 16);
        }
        context.drawBorder(x, y, 220, h, accent);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 8, accent);
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
