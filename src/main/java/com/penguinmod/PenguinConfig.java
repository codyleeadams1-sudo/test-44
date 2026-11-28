package com.penguinmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Mod settings, stored in config/penguinmod.json (created on first start; restart the game or
 * server after editing it). Settings for ONE penguin (follow / fight / sit) are in the buttons of
 * its inventory screen instead: crouch + right-click your tamed penguin.
 */
public final class PenguinConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Tamed penguins with a sword in their mouth attack hostile mobs. */
    public static boolean penguinsAttackWithSword = true;
    /** How many tamed penguins one player can have (0 = no limit). */
    public static int maxTamedPerPlayer = 2;
    /** A tamed penguin falls asleep after sitting this many seconds (0 = never sleeps). */
    public static int sleepAfterSeconds = 30;
    /** Penguins belly-slide on ice. */
    public static boolean slideOnIce = true;
    /** Tamed penguins run when you get far ahead of them. */
    public static boolean runToOwner = true;
    /** Particles: smoke while running, drool, bubbles, hearts, splashes. */
    public static boolean particles = true;
    /** Little idle sounds (chirps, flaps). Sleeping, swimming and sliding sounds always play. */
    public static boolean idleSounds = true;

    private static class Data {
        boolean penguinsAttackWithSword = true;
        int maxTamedPerPlayer = 2;
        int sleepAfterSeconds = 30;
        boolean slideOnIce = true;
        boolean runToOwner = true;
        boolean particles = true;
        boolean idleSounds = true;
    }

    private PenguinConfig() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("penguinmod.json");
        Data data = new Data();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                Data read = GSON.fromJson(reader, Data.class);
                if (read != null) {
                    data = read;
                }
            } catch (Exception e) {
                PenguinMod.LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        penguinsAttackWithSword = data.penguinsAttackWithSword;
        maxTamedPerPlayer = Math.max(0, data.maxTamedPerPlayer);
        sleepAfterSeconds = Math.max(0, data.sleepAfterSeconds);
        slideOnIce = data.slideOnIce;
        runToOwner = data.runToOwner;
        particles = data.particles;
        idleSounds = data.idleSounds;
        // (re)write the file so new settings always show up in it
        try (Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(data, writer);
        } catch (IOException e) {
            PenguinMod.LOGGER.warn("Could not write {}", file, e);
        }
    }
}
