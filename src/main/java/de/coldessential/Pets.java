package de.coldessential;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.ActionResult;

/** Haustiere, die nur auf deinem PC existieren */
public class Pets {
    static final String[] NAMES = {"Kein Tier", "Hund", "Katze", "Fuchs", "Papagei", "Panda", "Hase", "Huhn", "Schwein",
            "Biene", "Frosch", "Axolotl", "Schildkröte", "Eisbär", "Allay", "Pinguin"};
    private static final EntityType<?>[] TYPES = {null, EntityType.WOLF, EntityType.CAT, EntityType.FOX, EntityType.PARROT,
            EntityType.PANDA, EntityType.RABBIT, EntityType.CHICKEN, EntityType.PIG, EntityType.BEE, EntityType.FROG,
            EntityType.AXOLOTL, EntityType.TURTLE, EntityType.POLAR_BEAR, EntityType.ALLAY, null};
    private static final java.util.List<Entity> penguin = new java.util.ArrayList<>();
    private static final int ID = -77123;
    private static Entity pet;

    static void register() {
        // Klicks auf das eigene Tier nie an den Server schicken
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> entity == pet ? ActionResult.FAIL : ActionResult.PASS);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> entity == pet ? ActionResult.FAIL : ActionResult.PASS);
    }

    private static void remove() {
        if (pet != null && pet.getEntityWorld() instanceof net.minecraft.client.world.ClientWorld w)
            w.removeEntity(ID, Entity.RemovalReason.DISCARDED);
        pet = null;
    }

    // Eigener Pinguin aus Block-Teilen
    private static final String[] PARTS = {
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[-0.22f,0.08f,-0.17f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.44f,0.6f,0.34f]}}",
            "{block_state:{Name:\"minecraft:white_concrete\"},transformation:{translation:[-0.15f,0.1f,0.14f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.3f,0.46f,0.05f]}}",
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[-0.17f,0.68f,-0.15f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.34f,0.3f,0.3f]}}",
            "{block_state:{Name:\"minecraft:white_concrete\"},transformation:{translation:[-0.12f,0.8f,0.14f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.08f,0.08f,0.02f]}}",
            "{block_state:{Name:\"minecraft:white_concrete\"},transformation:{translation:[0.04f,0.8f,0.14f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.08f,0.08f,0.02f]}}",
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[-0.1f,0.82f,0.155f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.04f,0.04f,0.02f]}}",
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[0.06f,0.82f,0.155f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.04f,0.04f,0.02f]}}",
            "{block_state:{Name:\"minecraft:orange_concrete\"},transformation:{translation:[-0.06f,0.72f,0.15f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.12f,0.07f,0.13f]}}",
            "{block_state:{Name:\"minecraft:orange_concrete\"},transformation:{translation:[-0.2f,0f,-0.05f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.16f,0.08f,0.3f]}}",
            "{block_state:{Name:\"minecraft:orange_concrete\"},transformation:{translation:[0.04f,0f,-0.05f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.16f,0.08f,0.3f]}}",
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[-0.3f,0.22f,-0.1f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.08f,0.4f,0.2f]}}",
            "{block_state:{Name:\"minecraft:black_concrete\"},transformation:{translation:[0.22f,0.22f,-0.1f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[0.08f,0.4f,0.2f]}}"};

    private static void removePenguin() {
        for (Entity e : penguin)
            if (e.getEntityWorld() instanceof net.minecraft.client.world.ClientWorld w)
                w.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
        penguin.clear();
    }

    private static void penguin(MinecraftClient client) {
        var p = client.player;
        double yaw = Math.toRadians(p.bodyYaw);
        double x = p.getX() + Math.sin(yaw) * 1.3 + Math.cos(yaw) * 0.8;
        double z = p.getZ() - Math.cos(yaw) * 1.3 + Math.sin(yaw) * 0.8;
        if (!penguin.isEmpty() && (penguin.get(0).getEntityWorld() != client.world || penguin.get(0).isRemoved())) removePenguin();
        if (penguin.isEmpty()) {
            for (int i = 0; i < PARTS.length; i++) {
                Entity e = EntityType.BLOCK_DISPLAY.create(client.world, SpawnReason.COMMAND);
                if (e == null) return;
                try {
                    e.readData(net.minecraft.storage.NbtReadView.create(net.minecraft.util.ErrorReporter.EMPTY,
                            client.world.getRegistryManager(), net.minecraft.nbt.StringNbtReader.readCompound(PARTS[i])));
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ex) {
                    throw new IllegalStateException(ex);
                }
                e.setId(ID - 1 - i);
                e.setPosition(x, p.getY(), z);
                client.world.addEntity(e);
                penguin.add(e);
            }
        }
        for (Entity e : penguin) {
            double f = e.squaredDistanceTo(x, p.getY(), z) > 100 ? 1 : 0.2;
            e.setPosition(e.getX() + (x - e.getX()) * f, e.getY() + (p.getY() - e.getY()) * f, e.getZ() + (z - e.getZ()) * f);
            boolean walking = Math.hypot(x - e.getX(), z - e.getZ()) > 0.05;
            e.setYaw(p.bodyYaw + (walking ? (float) Math.sin(p.age * 0.9) * 14 : 0));
        }
    }

    static void tick(MinecraftClient client) {
        var p = client.player;
        int n = Config.data.enabled ? Config.data.pet : 0;
        if (n == TYPES.length - 1 && p != null) {
            remove();
            penguin(client);
            return;
        }
        removePenguin();
        if (p == null || n <= 0 || n >= TYPES.length) {
            remove();
            return;
        }
        if (pet != null && (pet.getType() != TYPES[n] || pet.getEntityWorld() != client.world || pet.isRemoved())) remove();
        // Ziel: schräg hinter dem Spieler
        double yaw = Math.toRadians(p.bodyYaw);
        double x = p.getX() + Math.sin(yaw) * 1.4 + Math.cos(yaw) * 0.9;
        double z = p.getZ() - Math.cos(yaw) * 1.4 + Math.sin(yaw) * 0.9;
        boolean flies = n == 4 || n == 9 || n == 14;
        double y = p.getY() + (flies ? 1.4 + Math.sin(p.age * 0.15) * 0.15 : 0);
        if (pet == null) {
            pet = TYPES[n].create(client.world, SpawnReason.COMMAND);
            if (pet == null) return;
            pet.setId(ID);
            pet.setPosition(x, y, z);
            pet.setSilent(true);
            pet.setNoGravity(true);
            pet.noClip = true;
            client.world.addEntity(pet);
        }
        boolean far = pet.squaredDistanceTo(x, y, z) > 100;
        double f = far ? 1 : 0.2;
        double nx = pet.getX() + (x - pet.getX()) * f, ny = pet.getY() + (y - pet.getY()) * f, nz = pet.getZ() + (z - pet.getZ()) * f;
        double moved = Math.hypot(nx - pet.getX(), nz - pet.getZ());
        pet.setPosition(nx, ny, nz);
        if (pet instanceof net.minecraft.entity.mob.MobEntity mob) mob.setBaby(Config.data.babyPet);
        if (pet instanceof net.minecraft.entity.passive.TameableEntity tame) tame.setInSittingPose(moved < 0.01 && !flies);
        if (pet instanceof LivingEntity walker) walker.limbAnimator.updateLimbs((float) Math.min(1, moved * 6), 0.4f, 1f);
        pet.setCustomName(Config.data.petName.isBlank() ? null : net.minecraft.text.Text.literal(Config.data.petName));
        pet.setCustomNameVisible(!Config.data.petName.isBlank());
        pet.setYaw(p.bodyYaw);
        if (pet instanceof LivingEntity living) {
            living.setBodyYaw(p.bodyYaw);
            living.setHeadYaw(p.bodyYaw);
        }
    }
}
