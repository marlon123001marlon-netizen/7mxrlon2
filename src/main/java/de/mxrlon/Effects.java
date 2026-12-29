package de.mxrlon;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Effects {
    public static final List<String> NAMES = List.of("Schockwelle", "Seelenaufstieg", "Funkenfontäne",
            "Lichtsäule", "Schwarzes Loch");

    private static final class Running {
        final String name;
        final Vec3 pos;
        final ClientLevel level;
        int age;
        Running(String name, Vec3 pos, ClientLevel level) { this.name = name; this.pos = pos; this.level = level; }
    }

    private static final List<Running> ACTIVE = new ArrayList<>();

    static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (Config.data.enabled && Config.data.effects && world instanceof ClientLevel level
                    && entity instanceof Player && !player.isSpectator()
                    && player.getItemInHand(hand).is(Items.MACE)) {
                for (String name : NAMES) {
                    if (Config.data.maceEffects.contains(name)) ACTIVE.add(new Running(name, entity.position(), level));
                }
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> ACTIVE.removeIf(effect -> {
            if (effect.level != mc.level) return true;
            if (!mc.isPaused()) tick(effect);
            return effect.age >= 16;
        }));
    }

    private static void add(Running e, ParticleOptions type, double x, double y, double z,
                            double vx, double vy, double vz) {
        e.level.addParticle(type, e.pos.x + x, e.pos.y + y, e.pos.z + z, vx, vy, vz);
    }

    private static void tick(Running e) {
        int age = e.age++;
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16 + age * 0.3;
            double cos = Math.cos(a), sin = Math.sin(a);
            switch (e.name) {
                case "Schockwelle" -> {
                    if (age < 6) add(e, ParticleTypes.END_ROD, cos * 0.5, 0.1, sin * 0.5, cos * 0.25, 0, sin * 0.25);
                }
                case "Seelenaufstieg" -> {
                    if (i % 4 == 0) add(e, ParticleTypes.SOUL, cos * 0.6, age * 0.12, sin * 0.6, 0, 0.05, 0);
                }
                case "Funkenfontäne" -> {
                    if (age < 8 && i % 2 == 0) add(e, ParticleTypes.FIREWORK, 0, 1, 0, cos * 0.15, 0.35, sin * 0.15);
                }
                case "Lichtsäule" -> {
                    if (age < 10) add(e, ParticleTypes.END_ROD, cos * 0.15, i * 0.3, sin * 0.15, 0, 0.02, 0);
                }
                case "Schwarzes Loch" -> {
                    double r = 2.0 * (1 - age / 16.0);
                    add(e, ParticleTypes.PORTAL, cos * r, 1, sin * r, 0, 0, 0);
                    if (i % 4 == 0) add(e, ParticleTypes.SMOKE, cos * r * 0.3, 1, sin * r * 0.3, 0, 0, 0);
                }
                default -> { }
            }
        }
    }
}
