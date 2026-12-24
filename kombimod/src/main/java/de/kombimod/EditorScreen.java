package de.kombimod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;

/** Kästen ziehen = verschieben, Ecken ziehen = Größe. Für Totem und beide Hände. */
public class EditorScreen extends Screen {
    private static final String[] LABELS = {"Totem", "Haupthand", "Zweithand"};
    private int active = -1;
    private boolean resizing;
    private double grabX, grabY, startDistance;
    private float startScale;

    public EditorScreen() { super(Text.literal("Anordnen")); }

    private Config.Box box(int i) {
        return i == 0 ? Config.get.totem : i == 1 ? Config.get.mainHand : Config.get.offHand;
    }

    private double baseX(int i) {
        if (i == 0) return width / 2.0;
        boolean right = (client.player.getMainArm() == Arm.RIGHT) == (i == 1);
        return width * (right ? 0.78 : 0.22);
    }

    private double baseY(int i) { return height * (i == 0 ? 0.5 : 0.75); }
    private double centerX(int i) { return baseX(i) + box(i).x * width; }
    private double centerY(int i) { return baseY(i) + box(i).y * height; }
    private double half(int i) { return height * 0.11 * box(i).scale; }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Zurücksetzen"), b -> {
            Config.get.totem = new Config.Box();
            Config.get.mainHand = new Config.Box();
            Config.get.offHand = new Config.Box();
        }).dimensions(width / 2 - 102, height - 50, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
                .dimensions(width / 2 + 2, height - 50, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(textRenderer,
                "Kasten ziehen = verschieben (Shift = frei) · Ecken = größer/kleiner", width / 2, 12, 0xFFFFFF);
        context.fill(width / 2, 0, width / 2 + 1, height, 0x40FFFFFF);
        context.fill(0, height / 2, width, height / 2 + 1, 0x40FFFFFF);
        for (int i = 0; i < 3; i++) {
            int h = (int) half(i), x = (int) centerX(i), y = (int) centerY(i);
            context.fill(x - h, y - h, x + h, y + h, 0x3060FF60);
            context.drawBorder(x - h, y - h, h * 2, h * 2, 0xFFFFFF55);
            for (int dx : new int[]{-h, h})
                for (int dy : new int[]{-h, h}) context.fill(x + dx - 2, y + dy - 2, x + dx + 2, y + dy + 2, 0xFFFFFF55);
            context.drawCenteredTextWithShadow(textRenderer,
                    LABELS[i] + " " + Math.round(box(i).scale * 100) + "%", x, y - h - 11, 0xFFFFFF);
            if (i == 0) {
                context.getMatrices().push();
                context.getMatrices().translate(x, y, 0);
                float s = h / 9f;
                context.getMatrices().scale(s, s, 1);
                context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), -8, -8);
                context.getMatrices().pop();
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        for (int i = 2; i >= 0; i--) {
            double dx = Math.abs(mx - centerX(i)), dy = Math.abs(my - centerY(i)), h = half(i);
            if (dx > h + 4 || dy > h + 4) continue;
            active = i;
            resizing = dx > h - 6 && dy > h - 6;
            grabX = mx - centerX(i);
            grabY = my - centerY(i);
            startDistance = Math.max(1, Math.hypot(grabX, grabY));
            startScale = box(i).scale;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (active < 0) return super.mouseDragged(mx, my, button, dx, dy);
        Config.Box box = box(active);
        if (resizing) {
            double distance = Math.hypot(mx - centerX(active), my - centerY(active));
            box.scale = (float) Math.max(0.1, Math.min(3, startScale * distance / startDistance));
        } else {
            double x = mx - grabX, y = my - grabY;
            if (!hasShiftDown()) {
                x = Math.round(x / 10) * 10;
                y = Math.round(y / 10) * 10;
            }
            box.x = (float) ((x - baseX(active)) / width);
            box.y = (float) ((y - baseY(active)) / height);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        active = -1;
        return super.mouseReleased(mx, my, button);
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
