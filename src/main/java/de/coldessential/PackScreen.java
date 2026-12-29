package de.coldessential;

import java.util.*;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class PackScreen extends ListScreen {
    private static final String[] CATS = {"", "crystal", "obsidian", "pearl", "apple", "anchor", "glowstone",
            "mace", "totem", "fire", "sky", "hotbar", "font"};
    private static final String[] NAMES = {"Alle meine Packs", "End Crystal", "Obsidian", "Perle", "Gapple", "Anchor", "Glowstone",
            "Mace", "Totem", "Feuer", "Himmel", "Hotbar", "Schrift"};
    private int category;
    private boolean prepared;
    private final List<Preview> previews = new ArrayList<>();
    private record Preview(Identifier id, int w, int h) {}
    private static final Map<String, Preview> CACHE = new HashMap<>();

    // Passendstes Bild aus dem Pack laden: Item- oder Blockbild vor der Modell-Textur
    private Preview preview(String id) {
        return CACHE.computeIfAbsent(category + id, key -> {
            var file = client.getResourcePackDir().resolve(id.substring("file/".length()));
            try (var zip = new java.util.zip.ZipFile(file.toFile())) {
                var pattern = java.util.regex.Pattern.compile(category == 0 ? "end_crystal|totem" : MATCH[category]);
                var entry = zip.stream()
                        .filter(e -> e.getName().endsWith(".png") && pattern.matcher(e.getName()).find())
                        .min(Comparator.comparingInt(e -> e.getName().contains("/item/") ? 0 : e.getName().contains("/block/") ? 1 : 2));
                if (entry.isEmpty()) return null;
                try (var in = zip.getInputStream(entry.get())) {
                    var image = net.minecraft.client.texture.NativeImage.read(in);
                    var texture = Identifier.of("coldessential", "preview/" + CACHE.size());
                    client.getTextureManager().registerTexture(texture,
                            new net.minecraft.client.texture.NativeImageBackedTexture(() -> "cold_preview", image));
                    return new Preview(texture, image.getWidth(), image.getHeight());
                }
            } catch (Exception ex) {
                return null;
            }
        });
    }

    private void picture(net.minecraft.client.gui.DrawContext c, Preview p, int x, int y, int size) {
        // Bei animierten Streifen nur das erste Bild zeigen
        int rh = p.h() > p.w() && p.h() % p.w() == 0 ? p.w() : p.h();
        c.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, p.id(), x, y, 0f, 0f,
                size, Math.max(1, size * rh / p.w()), p.w(), rh, p.w(), p.h());
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int t = top();
        for (int i = 0; i < visibleRows() && scroll + i < previews.size(); i++) {
            Preview p = previews.get(scroll + i);
            if (p == null) continue;
            int y = t + 52 + i * 21;
            picture(c, p, 15, y, 18);
            if (mouseY >= y && mouseY < y + 18 && mouseX >= 36 && mouseX < width - 16) {
                c.fill(width - 130, height / 2 - 52, width - 22, height / 2 + 56, 0xF0101420);
                picture(c, p, width - 124, height / 2 - 46, 96);
            }
        }
    }
    public PackScreen() { super("Packs"); }
    PackScreen(int category) {
        this();
        this.category = category;
    }

    // Falls die Sammel-ZIP selbst im Ordner liegt: automatisch auspacken
    private void unpack() {
        var dir = client.getResourcePackDir();
        var bundle = dir.resolve("cold-packs-sortiert.zip");
        if (!java.nio.file.Files.exists(bundle)) return;
        try (var zip = new java.util.zip.ZipInputStream(java.nio.file.Files.newInputStream(bundle))) {
            for (var e = zip.getNextEntry(); e != null; e = zip.getNextEntry()) {
                if (!e.getName().startsWith("cold-") || e.getName().contains("/") || e.getName().contains("\\")) continue;
                var target = dir.resolve(e.getName());
                if (!java.nio.file.Files.exists(target)) java.nio.file.Files.copy(zip, target);
            }
        } catch (java.io.IOException ex) {
            System.err.println("Cold Essential: Packs nicht entpackt: " + ex);
        }
    }

    private static final String[] MATCH = {"", "end_crystal", "obsidian", "ender_pearl", "golden_apple", "respawn_anchor",
            "glowstone", "/mace", "totem", "fire_[01]|soul_fire", "/sky/|environment/", "hotbar", "/font/"};

    private void split() {
        var dir = client.getResourcePackDir();
        try (var files = java.nio.file.Files.list(dir)) {
            for (var file : files.filter(f -> f.toString().endsWith(".zip") && !f.getFileName().toString().startsWith("cold-")).toList()) {
                try (var zip = new java.util.zip.ZipFile(file.toFile())) {
                    String name = file.getFileName().toString().replace(".zip", "").toLowerCase().replaceAll("[^a-z0-9]+", "-");
                    for (int i = 1; i < CATS.length; i++) {
                        var target = dir.resolve("cold-" + CATS[i] + "__" + name + ".zip");
                        if (java.nio.file.Files.exists(target)) continue;
                        var pattern = java.util.regex.Pattern.compile(MATCH[i]);
                        var hits = zip.stream().filter(e -> !e.isDirectory() && e.getName().contains("assets/")
                                && pattern.matcher(e.getName()).find()).toList();
                        if (hits.isEmpty()) continue;
                        var all = new ArrayList<java.util.zip.ZipEntry>(hits);
                        for (String meta : new String[] {"pack.mcmeta", "pack.png"})
                            if (zip.getEntry(meta) != null) all.add(zip.getEntry(meta));
                        try (var out = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(target))) {
                            for (var e : all) {
                                out.putNextEntry(new java.util.zip.ZipEntry(e.getName()));
                                try (var in = zip.getInputStream(e)) { in.transferTo(out); }
                                out.closeEntry();
                            }
                        }
                    }
                } catch (java.io.IOException ex) {
                    System.err.println("Cold Essential: Pack nicht lesbar: " + file + " " + ex);
                }
            }
        } catch (java.io.IOException ex) {
            System.err.println("Cold Essential: " + ex);
        }
    }

    private void turn(int by) {
        category = (category + by) % CATS.length;
        scroll = 0;
        clearAndInit();
    }

    protected void header(int l, int t) {
        if (!prepared) {
            unpack();
            split();
            prepared = true;
        }
        button("Ordner öffnen", l + 90, height - 30, 110, () -> net.minecraft.util.Util.getOperatingSystem().open(client.getResourcePackDir()));
        button("◀", l + 24, t + 18, 24, () -> turn(CATS.length - 1));
        button("Kategorie: " + NAMES[category], l + 52, t + 18, 196, () -> turn(1));
        button("▶", l + 252, t + 18, 24, () -> turn(1));
        button("Alle abwählen", l + 210, height - 30, 96, () -> {
            var manager = client.getResourcePackManager();
            manager.getEnabledIds().stream().filter(o -> o.startsWith("file/")).toList().forEach(manager::disable);
            client.options.refreshResourcePacks(manager);
            clearAndInit();
        });
    }

    protected List<Row> rows() {
        var manager = client.getResourcePackManager();
        manager.scanPacks();
        // Alle eigenen Packs, beliebig kombinierbar; das zuletzt angeklickte liegt oben
        String prefix = category == 0 ? "file/" : "file/cold-" + CATS[category] + "__";
        var ids = manager.getIds().stream().filter(id -> id.startsWith(prefix) && (category != 0 || !id.startsWith("file/cold-"))).sorted().toList();
        List<Row> out = new ArrayList<>();
        previews.clear();
        for (String id : ids) {
            previews.add(preview(id));
            boolean on = manager.getEnabledIds().contains(id);
            String shown = id.substring("file/".length()).replace(".zip", "").replace("cold-", "").replace("__", ": ");
            out.add(new Row((on ? "§a✔ " : "") + shown, ItemStack.EMPTY, () -> client.setScreen(new PackDetailScreen(id, category, CATS, MATCH[category]))));
        }
        if (out.isEmpty()) out.add(new Row("Keine Packs: über Ordner öffnen hineinlegen", new ItemStack(Items.BARRIER), () -> {}));
        return out;
    }
}
