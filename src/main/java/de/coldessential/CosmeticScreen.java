package de.coldessential;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public class CosmeticScreen extends ListScreen {
    static final String[] NAMES = {"Keins", "Heiligenschein", "Herz-Aura", "Flammen-Spur", "Schnee-Aura", "Sternen-Flügel", "Krone", "Teufelshörner", "Engelsflügel", "Dämonenflügel",
            "Regenbogen-Ring", "Regenwolke", "Noten", "Seelen-Spur", "Portal-Aura", "Kirschblüten", "Funkenschlag"};

    public CosmeticScreen() { super("Cosmetics"); }

    private static boolean pets;

    private void tab(boolean value) {
        pets = value;
        scroll = 0;
        clearAndInit();
    }

    protected void header(int l, int t) {
        button(pets ? "Kleidung & Effekte" : "§b§lKleidung & Effekte", l + 90, height - 30, 110, () -> tab(false));
        button(pets ? "§b§lHaustiere" : "Haustiere", l + 204, height - 30, 100, () -> tab(true));
        if (!pets) {
            var hint = "Mehrere gleichzeitig möglich, sichtbar mit F5";
            button(hint, l + 24, t + 20, 276, () -> {});
            return;
        }
        var field = new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer, l + 24, t + 20, 160, 18, net.minecraft.text.Text.literal("Tiername"));
        field.setMaxLength(20);
        field.setText(Config.data.petName);
        field.setPlaceholder(net.minecraft.text.Text.literal("Name fürs Haustier"));
        field.setChangedListener(v -> {
            Config.data.petName = v;
            Config.save();
        });
        addDrawableChild(field);
        button(Config.data.babyPet ? "Baby: AN" : "Baby: AUS", l + 190, t + 20, 110, () -> {
            Config.data.babyPet = !Config.data.babyPet;
            Config.save();
            clearAndInit();
        });
    }

    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        if (pets) {
            for (int i = 0; i < Pets.NAMES.length; i++) {
                int n = i;
                out.add(new Row((Config.data.pet == n ? "§a✔ " : "") + Pets.NAMES[n], new ItemStack(Items.BONE), () -> Config.data.pet = n));
            }
        } else {
            out.add(new Row("§cAlle Cosmetics ausziehen", new ItemStack(Items.BARRIER), () -> Config.data.cosmetics.clear()));
            for (int i = 1; i < NAMES.length; i++) {
                int n = i;
                out.add(new Row((Config.data.cosmetics.contains(n) ? "§a✔ " : "") + NAMES[n], new ItemStack(Items.ELYTRA), () -> {
                    if (!Config.data.cosmetics.remove(n)) Config.data.cosmetics.add(n);
                }));
            }
        }
        return out;
    }

    private static void spawn(MinecraftClient client, ParticleEffect type, double x, double y, double z) {
        client.particleManager.addParticle(type, x, y, z, 0, 0, 0);
    }

    // Wird jeden Tick aufgerufen; in der Ich-Perspektive ausgeblendet, damit nichts die Sicht stört
    static void tick(MinecraftClient client) {
        var p = client.player;
        if (!Config.data.enabled || p == null || client.isPaused() || client.options.getPerspective().isFirstPerson()) return;
        double a = p.age * 0.35, x = p.getX(), y = p.getY(), z = p.getZ(), h = p.getHeight();
        for (int c : Config.data.cosmetics) {
        var gold = new net.minecraft.particle.DustParticleEffect(0xFFD860, 0.6f);
        var ice = new net.minecraft.particle.DustParticleEffect(0x9FE4FF, 0.7f);
        if (c == 1 && p.age % 3 == 0)
            for (int k = 0; k < 18; k++) spawn(client, gold, x + Math.cos(k * 0.349) * 0.32, y + h + 0.3, z + Math.sin(k * 0.349) * 0.32);
        if (c == 2 && p.age % 5 == 0) spawn(client, ParticleTypes.HEART, x + Math.cos(a) * 0.7, y + 1, z + Math.sin(a) * 0.7);
        if (c == 3) for (int k = 0; k < 2; k++)
            spawn(client, ParticleTypes.FLAME, x + Math.cos(a + k * Math.PI) * 0.45, y + (p.age % 30) / 15.0, z + Math.sin(a + k * Math.PI) * 0.45);
        if (c == 4) for (int k = 0; k < 3; k++)
            spawn(client, ParticleTypes.SNOWFLAKE, x + Math.cos(a + k * 2.1) * 0.8, y + h, z + Math.sin(a + k * 2.1) * 0.8);
        if (c == 5 && p.age % 3 == 0) {
            double yaw = Math.toRadians(p.bodyYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw), flap = Math.sin(p.age * 0.25) * 0.12;
            for (int side = -1; side <= 1; side += 2) for (int k = 1; k <= 8; k++) for (int f = 0; f < 3; f++) {
                double out = side * k * 0.12, back = 0.3 + k * flap * 0.3;
                double up = 1.15 + Math.sin(k * 0.38) * 0.55 - f * (0.1 + k * 0.025);
                spawn(client, ice, x - fx * back + fz * out, y + up, z - fz * back - fx * out);
            }
        }
        double by = Math.toRadians(p.bodyYaw), fx = -Math.sin(by), fz = Math.cos(by);
        if (c == 6 && p.age % 3 == 0) for (int k = 0; k < 16; k++) {
            double r = k * 0.393;
            double up = k % 4 == 0 ? 0.22 : k % 2 == 0 ? 0.12 : 0.05;
            for (double v = 0.02; v <= up; v += 0.06) spawn(client, gold, x + Math.cos(r) * 0.28, y + h + v, z + Math.sin(r) * 0.28);
        }
        if (c == 7 && p.age % 3 == 0) {
            var red = new net.minecraft.particle.DustParticleEffect(0xC01020, 0.6f);
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 6; k++) {
                double out = side * (0.18 + k * 0.035);
                spawn(client, red, x + fz * out, y + h - 0.05 + k * 0.06, z - fx * out);
            }
        }
        if ((c == 8 || c == 9) && p.age % 3 == 0) {
            var wing = new net.minecraft.particle.DustParticleEffect(c == 8 ? 0xFFFFFF : 0x8A0F1E, 0.8f);
            double flap = Math.sin(p.age * 0.2) * 0.14;
            for (int side = -1; side <= 1; side += 2) for (int k = 1; k <= 9; k++) for (int f = 0; f < 4; f++) {
                double out = side * k * 0.13, back = 0.3 + k * flap * 0.3;
                double up = 1.2 + Math.sin(k * 0.34) * 0.6 - f * (0.09 + (c == 9 && k % 3 == 0 ? 0.08 : k * 0.02));
                spawn(client, wing, x - fx * back + fz * out, y + up, z - fz * back - fx * out);
            }
        }
        if (c == 10 && p.age % 2 == 0) {
            int[] rainbow = {0xFF4040, 0xFF9930, 0xFFE840, 0x50E060, 0x40B0FF, 0xA060FF};
            for (int k = 0; k < 6; k++) spawn(client, new net.minecraft.particle.DustParticleEffect(rainbow[k], 0.8f),
                    x + Math.cos(a + k * 1.047) * 0.8, y + 0.9, z + Math.sin(a + k * 1.047) * 0.8);
        }
        if (c == 11) {
            var cloud = new net.minecraft.particle.DustParticleEffect(0xB8C0D0, 1.5f);
            if (p.age % 4 == 0) for (int k = 0; k < 6; k++) spawn(client, cloud, x + Math.cos(k) * 0.35, y + h + 0.7, z + Math.sin(k) * 0.35);
            spawn(client, ParticleTypes.FALLING_WATER, x + Math.cos(a * 3) * 0.3, y + h + 0.65, z + Math.sin(a * 5) * 0.3);
        }
        if (c == 12 && p.age % 6 == 0) spawn(client, ParticleTypes.NOTE, x + Math.cos(a) * 0.6, y + h, z + Math.sin(a) * 0.6);
        if (c == 13) spawn(client, ParticleTypes.SOUL, x - fx * 0.3, y + 0.2, z - fz * 0.3);
        if (c == 14) for (int k = 0; k < 3; k++) spawn(client, ParticleTypes.PORTAL, x, y + k * 0.6, z);
        if (c == 15 && p.age % 2 == 0) spawn(client, ParticleTypes.CHERRY_LEAVES, x + Math.cos(a) * 0.9, y + h + 0.4, z + Math.sin(a) * 0.9);
        if (c == 16 && p.age % 2 == 0) spawn(client, ParticleTypes.ELECTRIC_SPARK, x + Math.cos(a * 3) * 0.5, y + (p.age % 20) / 10.0, z + Math.sin(a * 3) * 0.5);
        }
    }
}
