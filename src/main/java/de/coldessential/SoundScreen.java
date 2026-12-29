package de.coldessential;

import java.util.*;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class SoundScreen extends ListScreen {
    static final String[] IDS = {"", "plup", "rakete", "glocke", "laser", "muenze", "bass", "kristall", "zap", "herz", "sirene", "tropfen", "gong", "pfeife", "level", "boom", "harfe", "uhr", "blubb", "alarm", "fanfare", "wusch", "boing"};
    static final String[] NAMES = {"Kein Extra-Sound", "Plup", "Rakete", "Glocke", "Laser", "Münze", "Bass", "Kristall", "Zap", "Herzschlag", "Sirene", "Tropfen", "Gong", "Pfiff", "Aufstieg", "Explosion", "Harfe", "Ticken", "Blubb", "Alarm", "Fanfare", "Wusch", "Boing"};
    public SoundScreen() { super("Totem-Pop-Sound"); }

    static void play() {
        var player = net.minecraft.client.MinecraftClient.getInstance().player;
        if (player != null && !Config.data.popSound.isEmpty())
            player.playSound(SoundEvent.of(Identifier.of("coldessential", Config.data.popSound)), 1f, 1f);
    }

    private boolean loaded(String id) {
        return id.isEmpty() || client.getSoundManager().get(Identifier.of("coldessential", id)) != null;
    }

    protected void header(int l, int t) {
        var master = client.options.getSoundVolume(net.minecraft.sound.SoundCategory.MASTER);
        var players = client.options.getSoundVolume(net.minecraft.sound.SoundCategory.PLAYERS);
        if (master == 0 || players == 0)
            button("§cTon ist aus: Gesamt oder Spieler steht auf 0", l + 24, t + 18, 276, () -> {});
    }

    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        for (int i = 0; i < IDS.length; i++) {
            String id = IDS[i];
            out.add(new Row((Config.data.popSound.equals(id) ? "§a✔ " : "") + NAMES[i] + (loaded(id) ? "" : " §c(Datei nicht geladen)"), new ItemStack(Items.NOTE_BLOCK), () -> {
                Config.data.popSound = id;
                play();
            }));
        }
        return out;
    }
}
