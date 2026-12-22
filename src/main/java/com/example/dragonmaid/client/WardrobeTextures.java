package com.example.dragonmaid.client;

import com.example.dragonmaid.appearance.Appearance;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;

final class WardrobeTextures implements ResourceManagerReloadListener {
    static final WardrobeTextures INSTANCE = new WardrobeTextures();
    private static final Logger LOG = LoggerFactory.getLogger("DragonMaidWardrobe");
    private final Map<WardrobeTextures.Key, WardrobeTextures.Skin> skins = new LinkedHashMap<>(32, 0.75F, true);
    private final Map<Appearance.Variant, ResourceLocation> wingTextures = new HashMap<>();

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        this.skins.forEach(WardrobeTextures::release);
        this.skins.clear();
        this.wingTextures.forEach((part, id) -> {
            if (part.pattern() != null && !id.toString().equals(part.texture())) {
                Minecraft.getInstance().getTextureManager().release(id);
            }
        });
        this.wingTextures.clear();
    }

    ResourceLocation wingTexture(Appearance.Variant part) {
        return this.wingTextures.computeIfAbsent(part, v -> {
            ResourceLocation original = ResourceLocation.tryParse(v.texture());
            if (v.pattern() == null) {
                return original;
            } else {
                NativeImage image = null;

                ResourceLocation id;
                try {
                    NativeImage pattern = read(v.pattern());

                    try {
                        image = read(v.texture());

                        for (int y = 0; y < 128; y++) {
                            for (int x = 0; x < 128; x++) {
                                int color = pattern.getPixelRGBA(x, y);
                                if (color >>> 24 != 0 && image.getPixelRGBA(x, y) >>> 24 != 0) {
                                    image.setPixelRGBA(x, y, color);
                                }
                            }
                        }

                        id = Minecraft.getInstance().getTextureManager().register("dragonmaid_wing", new DynamicTexture(image));
                        image = null;
                    } finally {
                        if (pattern != null) {
                            pattern.close();
                        }
                    }

                    return id;
                } catch (RuntimeException | IOException var14) {
                    LOG.warn("Cannot apply wing pattern {}: {}", v.pattern(), var14.toString());
                    id = original;
                } finally {
                    if (image != null) {
                        image.close();
                    }
                }

                return id;
            }
        });
    }

    private static void release(WardrobeTextures.Key key, WardrobeTextures.Skin skin) {
        if (skin != null && !key.worn.equals(skin.texture)) {
            Minecraft.getInstance().getTextureManager().release(skin.texture);
        }
    }

    WardrobeTextures.Skin resolve(FemaleDragonAssets assets, int stage, int color, Appearance look, ResourceLocation worn) {
        if (look.parts().isEmpty()) {
            return null;
        } else {
            int species = switch (assets.species) {
                case "fire" -> 0;
                case "ice" -> 1;
                default -> 2;
            };
            WardrobeTextures.Key k = new WardrobeTextures.Key(
                Appearance.key(species, assets.male, stage, color), look, assets.texture(stage, color), worn
            );
            WardrobeTextures.Skin cached = this.skins.get(k);
            if (cached != null) {
                return cached;
            } else {
                WardrobeTextures.Skin skin = build(k);
                if (this.skins.size() >= 128) {
                    WardrobeTextures.Key oldest = this.skins.keySet().iterator().next();
                    release(oldest, this.skins.remove(oldest));
                }

                this.skins.put(k, skin);
                return skin;
            }
        }
    }

    private static NativeImage read(String file) throws IOException {
        ResourceLocation id = ResourceLocation.tryParse(file);
        Optional<Resource> resource = id == null ? Optional.empty() : Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            throw new IOException("Missing texture " + file);
        }

        try (InputStream stream = resource.get().open()) {
            NativeImage image = NativeImage.read(NativeImage.Format.RGBA, stream);
            if (image.getWidth() != 128 || image.getHeight() != 128) {
                image.close();
                throw new IOException("Expected 128x128: " + file);
            }

            return image;
        }
    }

    private static void overlay(NativeImage dst, String path, String mask) throws IOException {
        NativeImage layer = read(path);

        try {
            NativeImage clear = mask == null ? null : read(mask);

            try {
                for (int y = 0; y < 128; y++) {
                    for (int x = 0; x < 128; x++) {
                        int p = layer.getPixelRGBA(x, y);
                        if (p >>> 24 != 0) {
                            dst.setPixelRGBA(x, y, p);
                        } else if (clear != null && (clear.getPixelRGBA(x, y) & 16777215) == 16777215) {
                            dst.setPixelRGBA(x, y, 0);
                        }
                    }
                }
            } finally {
                if (clear != null) {
                    clear.close();
                }
            }
        } finally {
            if (layer != null) {
                layer.close();
            }
        }
    }

    private static BakedGeoModel model(String path, String... required) {
        if (path == null) {
            return null;
        } else {
            BakedGeoModel geo = GeckoLibCache.getBakedModels().get(ResourceLocation.tryParse(path));
            if (geo == null) {
                return null;
            } else {
                for (String bone : required) {
                    if (geo.getBone(bone).filter(b -> !b.getCubes().isEmpty()).isEmpty()) {
                        return null;
                    }
                }

                return geo;
            }
        }
    }

    private static boolean isolate(Appearance.Variant part) {
        return part != null && part.isolate();
    }

    private static boolean sheet(Appearance.Variant part) {
        return part != null && part.sheetLabel() != null;
    }

    private static void applySheet(NativeImage dst, Appearance.Variant part, Appearance.Slot slot, boolean scarfUV) throws IOException {
        NativeImage src = read(part.texture());

        try {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 64; x++) {
                    boolean face = x >= 8 && x < 16 && y >= 10;
                    if (scarfUV && (x >= 48 && x < 56 && y < 8 || x >= 32 && y >= 13)) {
                        face = true;
                    }

                    if (face == (slot == Appearance.Slot.FACE)) {
                        dst.setPixelRGBA(x, y, src.getPixelRGBA(x, y));
                    }
                }
            }

            if (slot == Appearance.Slot.FACE) {
                for (int y = 96; y < 100; y++) {
                    for (int x = 64; x < 72; x++) {
                        dst.setPixelRGBA(x, y, src.getPixelRGBA(x, y));
                    }
                }
            }
        } finally {
            if (src != null) {
                src.close();
            }
        }
    }

    private static WardrobeTextures.Skin build(WardrobeTextures.Key k) {
        Appearance.Target target = Appearance.target(k.target);
        Appearance look = k.look.resolved(k.target);
        if (target != null && !look.parts().isEmpty()) {
            Appearance.Variant wing = Appearance.variant(look.id(Appearance.Slot.WING), k.target);
            if (wing != null && wing.membrane() != null && look.parts().size() == 1) {
                return new WardrobeTextures.Skin(k.worn, null, null, null);
            } else {
                for (int retry = 0; retry <= Appearance.Slot.values().length; retry++) {
                    EnumMap<Appearance.Slot, Appearance.Variant> layers = new EnumMap<>(Appearance.Slot.class);

                    for (Entry<Appearance.Slot, String> part : look.parts().entrySet()) {
                        layers.put(part.getKey(), Appearance.variant(part.getValue(), k.target));
                    }

                    Appearance.Style hair = Appearance.style(look.id(Appearance.Slot.HAIR));
                    Appearance.Variant ear = hair == null ? null : Appearance.variant(hair.ear(), k.target);
                    Appearance.Variant horn = hair == null ? null : Appearance.variant(hair.horn(), k.target);
                    Appearance.Variant face = layers.get(Appearance.Slot.FACE);
                    Appearance.Variant tail = layers.get(Appearance.Slot.TAIL);
                    boolean separate = horn != null || isolate(tail);
                    Appearance.Slot loading = null;
                    NativeImage result = null;

                    try {
                        NativeImage original = read(k.original.toString());

                        try {
                            boolean nativeParts = layers.values().stream().allMatch(v -> v == null || sheet(v) || v.membrane() != null);
                            result = read(nativeParts ? k.original.toString() : target.base());
                            Appearance.Variant outfit = layers.get(Appearance.Slot.OUTFIT);
                            Appearance.Variant chest = layers.get(Appearance.Slot.CHEST);
                            BakedGeoModel shape = null;
                            if (chest != null) {
                                loading = Appearance.Slot.CHEST;
                                shape = k.target.startsWith("ice_female_5_") ? model(chest.model(), "Chest", "Chest2") : model(chest.model(), "Chest");
                                if (shape == null) {
                                    throw new IOException("Missing chest geometry");
                                }

                                if (outfit == null) {
                                    overlay(result, chest.texture(), null);
                                }
                            }

                            for (Appearance.Slot slot : List.of(Appearance.Slot.OUTFIT, Appearance.Slot.LEGS)) {
                                Appearance.Variant part = layers.get(slot);
                                loading = part == null ? null : slot;
                                if (part != null) {
                                    overlay(result, part.texture(), part.mask());
                                } else if (!nativeParts) {
                                    String fallback = slot == Appearance.Slot.OUTFIT ? target.outfit() : target.legs();
                                    if (fallback != null) {
                                        overlay(result, fallback, null);
                                    }
                                }
                            }

                            boolean scarfUV = k.target.equals("fire_male_5_red");

                            for (Appearance.Slot slotx : List.of(Appearance.Slot.HAIR, Appearance.Slot.WING, Appearance.Slot.TAIL)) {
                                loading = slotx;
                                Appearance.Variant piece = layers.get(slotx);
                                if (sheet(piece)) {
                                    applySheet(result, piece, slotx, scarfUV);
                                } else if (piece != null && piece.membrane() == null) {
                                    overlay(result, piece.texture(), piece.mask());
                                }
                            }

                            loading = Appearance.Slot.HAIR;
                            if (ear != null) {
                                overlay(result, ear.texture(), null);
                            }

                            BakedGeoModel horns = null;
                            BakedGeoModel eyes = null;
                            if (separate) {
                                loading = horn != null ? Appearance.Slot.HAIR : Appearance.Slot.TAIL;
                                horns = model(target.hornModel(), "horn_left", "horn_right");
                                if (horns == null) {
                                    throw new IOException("Missing isolated horn bones");
                                }

                                overlay(result, horn == null ? target.horn() : horn.texture(), null);
                            }

                            if (sheet(face)) {
                                loading = Appearance.Slot.FACE;
                                applySheet(result, face, Appearance.Slot.FACE, scarfUV);
                            } else if (face != null) {
                                loading = Appearance.Slot.FACE;
                                eyes = model(face.model(), "appearance_face_front", "sleep_eyelids");
                                if (eyes == null) {
                                    throw new IOException("Missing face or eyelid bones");
                                }

                                int[][] corners = new int[2][face.caps()];

                                for (int x = 0; x < 2; x++) {
                                    for (int y = 0; y < face.caps(); y++) {
                                        corners[x][y] = result.getPixelRGBA(8 + 7 * x, 13 + y);
                                    }
                                }

                                overlay(result, face.texture(), null);

                                for (int x = 0; x < 2; x++) {
                                    for (int y = 0; y < face.caps(); y++) {
                                        result.setPixelRGBA(72 + x, 96 + y, corners[x][y]);
                                    }

                                    int u = 10 + 3 * x;

                                    for (int v = 12; v <= 14; v++) {
                                        result.setPixelRGBA(u, v, original.getPixelRGBA(u, Math.min(v, 13)));
                                    }
                                }
                            }

                            loading = null;
                            if (!k.original.equals(k.worn)) {
                                NativeImage equipped = read(k.worn.toString());

                                try {
                                    for (int y = 0; y < 128; y++) {
                                        for (int x = 0; x < 128; x++) {
                                            int pixel = equipped.getPixelRGBA(x, y);
                                            if (pixel != original.getPixelRGBA(x, y)) {
                                                result.setPixelRGBA(x, y, pixel);
                                            }
                                        }
                                    }
                                } finally {
                                    if (equipped != null) {
                                        equipped.close();
                                    }
                                }
                            }

                            ResourceLocation id = Minecraft.getInstance().getTextureManager().register("dragonmaid_wardrobe", new DynamicTexture(result));
                            result = null;
                            return new WardrobeTextures.Skin(id, eyes, horns, shape);
                        } finally {
                            if (original != null) {
                                original.close();
                            }
                        }
                    } catch (RuntimeException | IOException var37) {
                        LOG.warn("Cannot compose {} slot {}: {}", k.target, loading, var37.toString());
                        if (loading == null || look.id(loading).isEmpty()) {
                            break;
                        }

                        look = look.with(loading, "");
                    } finally {
                        if (result != null) {
                            result.close();
                        }
                    }
                }

                return new WardrobeTextures.Skin(k.worn, null, null, null);
            }
        } else {
            return new WardrobeTextures.Skin(k.worn, null, null, null);
        }
    }

    private record Key(String target, Appearance look, ResourceLocation original, ResourceLocation worn) {
    }

    static final class Skin {
        final ResourceLocation texture;
        final BakedGeoModel face;
        final BakedGeoModel horns;
        final BakedGeoModel chest;
        private GeoCube headSource;
        private List<GeoCube> head;

        Skin(ResourceLocation texture, BakedGeoModel face, BakedGeoModel horns, BakedGeoModel chest) {
            this.texture = texture;
            this.face = face;
            this.horns = horns;
            this.chest = chest;
        }

        List<GeoCube> cubes(GeoBone bone) {
            String name = bone.getName();
            if (this.chest == null || !name.equals("Chest") && !name.equals("Chest2")) {
                if (this.horns == null || !name.equals("horn_left") && !name.equals("horn_right")) {
                    if (this.face != null) {
                        if (name.equals("sleep_eyelids")) {
                            return this.face.getBone(name).orElseThrow().getCubes();
                        }

                        if (name.equals("Head") && !bone.getCubes().isEmpty()) {
                            GeoCube original = bone.getCubes().get(0);
                            if (original != this.headSource) {
                                GeoQuad[] quads = original.quads().clone();

                                for (int i = 0; i < quads.length; i++) {
                                    if (quads[i] != null && quads[i].direction() == Direction.NORTH) {
                                        quads[i] = null;
                                    }
                                }

                                ArrayList<GeoCube> parts = new ArrayList<>(bone.getCubes());
                                parts.set(0, new GeoCube(quads, original.pivot(), original.rotation(), original.size(), original.inflate(), original.mirror()));
                                parts.addAll(this.face.getBone("appearance_face_front").orElseThrow().getCubes());
                                this.head = parts;
                                this.headSource = original;
                            }

                            return this.head;
                        }
                    }

                    return bone.getCubes();
                } else {
                    return this.horns.getBone(name).orElseThrow().getCubes();
                }
            } else {
                return this.chest.getBone(name).map(GeoBone::getCubes).orElse(bone.getCubes());
            }
        }
    }
}
