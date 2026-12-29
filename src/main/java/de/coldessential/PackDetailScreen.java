package de.coldessential;

import java.util.*;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Zeigt die Bilder eines Packs und lässt es auswählen */
public class PackDetailScreen extends Screen {
    private record Picture(Identifier id, int w, int h, String name) {}
    private static int counter;
    private final String pack, match;
    private final int category;
    private final String[] cats;
    private final List<Picture> pictures = new ArrayList<>();
    private boolean loaded;

    PackDetailScreen(String pack, int category, String[] cats, String match) {
        super(Text.literal(pack.substring("file/".length()).replace(".zip", "").replace("cold-", "").replace("__", ": ")));
        this.pack = pack;
        this.category = category;
        this.cats = cats;
        this.match = match.isEmpty() ? "textures/" : match;
    }

    private void load() {
        var file = client.getResourcePackDir().resolve(pack.substring("file/".length()));
        try (var zip = new java.util.zip.ZipFile(file.toFile())) {
            var pattern = java.util.regex.Pattern.compile(match);
            var entries = zip.stream().filter(e -> e.getName().endsWith(".png") && pattern.matcher(e.getName()).find()).limit(12).toList();
            for (var e : entries) {
                try (var in = zip.getInputStream(e)) {
                    var image = NativeImage.read(in);
                    var id = Identifier.of("coldessential", "detail/" + counter++);
                    client.getTextureManager().registerTexture(id, new NativeImageBackedTexture(() -> "cold_detail", image));
                    String n = e.getName().substring(e.getName().lastIndexOf('/') + 1).replace(".png", "");
                    pictures.add(new Picture(id, image.getWidth(), image.getHeight(), n));
                }
            }
        } catch (Exception ex) {
            System.err.println("Cold Essential: Vorschau nicht möglich: " + ex);
        }
    }

    private String label() {
        return client.getResourcePackManager().getEnabledIds().contains(pack) ? "§a✔ Ausgewählt (abwählen)" : "Auswählen";
    }

    @Override
    protected void init() {
        if (!loaded) load();
        loaded = true;
        addDrawableChild(ButtonWidget.builder(Text.literal(label()), b -> {
            var manager = client.getResourcePackManager();
            if (manager.getEnabledIds().contains(pack)) manager.disable(pack);
            else {
                if (category != 0) manager.getIds().stream().filter(o -> o.startsWith("file/cold-" + cats[category] + "__"))
                        .toList().forEach(manager::disable);
                manager.enable(pack);
            }
            client.options.refreshResourcePacks(manager);
            b.setMessage(Text.literal(label()));
        }).dimensions(width / 2 - 154, height - 32, 180, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("◀ Zurück"), b -> client.setScreen(new PackScreen(category)))
                .dimensions(width / 2 + 34, height - 32, 120, 20).build());
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        Backgrounds.window(c, width, height, Config.data.theme);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, "§b§l" + title.getString(), width / 2, 12, 0xFFFFFFFF);
        if (pictures.isEmpty()) c.drawCenteredTextWithShadow(textRenderer, "Kein Bild in diesem Pack gefunden", width / 2, height / 2, 0xFFFFFFFF);
        int cols = Math.max(1, Math.min(4, pictures.size())), rows = (pictures.size() + 3) / 4;
        int size = Math.min(96, Math.min((width - 40) / cols, (height - 70) / Math.max(1, rows)) - 14);
        for (int i = 0; i < pictures.size(); i++) {
            Picture p = pictures.get(i);
            int x = width / 2 - cols * (size + 8) / 2 + (i % cols) * (size + 8), y = 28 + (i / 4) * (size + 14);
            int rh = p.h() > p.w() && p.h() % p.w() == 0 ? p.w() : p.h();
            c.drawTexture(RenderPipelines.GUI_TEXTURED, p.id(), x, y, 0f, 0f, size, Math.max(1, size * rh / p.w()), p.w(), rh, p.w(), p.h());
            c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(p.name(), size + 6), x + size / 2, y + size + 2, 0xFF9FB4D8);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
