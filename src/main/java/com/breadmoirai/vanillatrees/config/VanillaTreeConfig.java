package com.breadmoirai.vanillatrees.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Server-wide settings, read once at startup from {@code config/vanilla-trees.json}. A missing file is
 * written with the defaults; a malformed one (bad JSON, unknown key, non-boolean value) throws.
 */
public final class VanillaTreeConfig {
   private static final String ALWAYS = "do_vanilla_tree_growth_always";
   private static final String DISPENSER_FORCED = "do_dispensers_force_vanilla_tree_growth";
   private static final Set<String> KEYS = Set.of(ALWAYS, DISPENSER_FORCED);

   private volatile boolean always = false;
   private volatile boolean dispenserForced = true;

   /** Every sapling and azalea grows a vanilla tree, ignoring datapack overrides. */
   public boolean isAlways() {
      return always;
   }

   /** A sapling or azalea next to a dispenser grows a vanilla tree. */
   public boolean isDispenserForced() {
      return dispenserForced;
   }

   public void setAlways(boolean value) {
      this.always = value;
   }

   public void setDispenserForced(boolean value) {
      this.dispenserForced = value;
   }

   public static VanillaTreeConfig load(Path file) {
      VanillaTreeConfig config = new VanillaTreeConfig();
      if (!Files.exists(file)) {
         config.save(file);
         return config;
      }
      JsonObject json;
      try {
         JsonElement root = JsonParser.parseString(Files.readString(file));
         if (!root.isJsonObject()) {
            throw new IllegalStateException("expected a JSON object");
         }
         json = root.getAsJsonObject();
      } catch (IOException | RuntimeException e) {
         throw new IllegalStateException("Invalid Vanilla Trees config " + file + ": " + e.getMessage(), e);
      }
      for (String key : json.keySet()) {
         if (!KEYS.contains(key)) {
            throw new IllegalStateException("Invalid Vanilla Trees config " + file + ": unknown key '" + key + "', expected " + KEYS);
         }
      }
      config.always = readBoolean(json, ALWAYS, config.always, file);
      config.dispenserForced = readBoolean(json, DISPENSER_FORCED, config.dispenserForced, file);
      return config;
   }

   private static boolean readBoolean(JsonObject json, String key, boolean defaultValue, Path file) {
      JsonElement value = json.get(key);
      if (value == null) {
         return defaultValue;
      }
      if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
         throw new IllegalStateException("Invalid Vanilla Trees config " + file + ": '" + key + "' must be true or false, got " + value);
      }
      return value.getAsBoolean();
   }

   private void save(Path file) {
      JsonObject json = new JsonObject();
      json.addProperty(ALWAYS, always);
      json.addProperty(DISPENSER_FORCED, dispenserForced);
      try {
         Files.createDirectories(file.getParent());
         Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json) + "\n");
      } catch (IOException e) {
         throw new IllegalStateException("Could not write Vanilla Trees config " + file + ": " + e.getMessage(), e);
      }
   }
}
