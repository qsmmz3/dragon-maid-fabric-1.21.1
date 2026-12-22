package com.example.dragonmaid.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

final class ManagedLayeredTexture extends AbstractTexture {
    private final List<Layer> layers;
    private PendingImage pending;
    private boolean closed;

    ManagedLayeredTexture(List<Layer> layers) {
        if (layers.isEmpty()) {
            throw new IllegalArgumentException("A layered texture needs a base image");
        } else {
            this.layers = List.copyOf(layers);
        }
    }

    public void load(ResourceManager resources) throws IOException {
        PendingImage next = new PendingImage(this.compose(resources));
        PendingImage previous;
        synchronized (this) {
            if (this.closed) {
                next.close();
                throw new IOException("Service layered texture already closed");
            }

            previous = this.pending;
            this.pending = next;
        }

        if (previous != null) {
            previous.close();
        }

        try {
            if (RenderSystem.isOnRenderThreadOrInit()) {
                this.upload(next);
            } else {
                RenderSystem.recordRenderCall(() -> this.upload(next));
            }
        } catch (Error | RuntimeException e) {
            synchronized (this) {
                if (this.pending == next) {
                    this.pending = null;
                }
            }

            next.close();
            throw e;
        }
    }

    private NativeImage compose(ResourceManager resources) throws IOException {
        NativeImage base = readLayer(resources, this.layers.get(0));
        boolean complete = false;

        try {
            for (int layer = 1; layer < this.layers.size(); layer++) {
                NativeImage overlay = readLayer(resources, this.layers.get(layer));
                try {
                    for (int y = 0; y < Math.min(overlay.getHeight(), base.getHeight()); y++) {
                        for (int x = 0; x < Math.min(overlay.getWidth(), base.getWidth()); x++) {
                            base.blendPixel(x, y, overlay.getPixelRGBA(x, y));
                        }
                    }
                } finally {
                    overlay.close();
                }
            }

            complete = true;
            return base;
        } finally {
            if (!complete) {
                base.close();
            }
        }
    }

    private static NativeImage readLayer(ResourceManager resources, Layer layer) throws IOException {
        NativeImage image = null;
        try {
            try (InputStream stream = resources.getResourceOrThrow(layer.texture()).open()) {
                image = NativeImage.read(stream);
                if (layer.color() != 16777215) {
                    tintCloth(image, layer.color());
                }
            }
            return image;
        } catch (RuntimeException | Error | IOException e) {
            if (image != null) {
                image.close();
            }
            throw e;
        }
    }

    private static void tintCloth(NativeImage image, int color) {
        int dyeRed = color >> 16 & 0xFF;
        int dyeGreen = color >> 8 & 0xFF;
        int dyeBlue = color & 0xFF;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixelRGBA(x, y);
                int alpha = pixel >>> 24;
                int red = pixel & 0xFF;
                int green = pixel >> 8 & 0xFF;
                int blue = pixel >> 16 & 0xFF;
                if (alpha != 0 && Math.min(red, Math.min(green, blue)) >= 112) {
                    int dyedRed = red * dyeRed / 255;
                    int dyedGreen = green * dyeGreen / 255;
                    int dyedBlue = blue * dyeBlue / 255;
                    image.setPixelRGBA(x, y, alpha << 24 | dyedBlue << 16 | dyedGreen << 8 | dyedRed);
                }
            }
        }
    }

    private void upload(PendingImage next) {
        NativeImage image = next.take();
        if (image != null) {
            synchronized (this) {
                try {
                    if (!this.closed && this.pending == next) {
                        this.pending = null;
                        RenderSystem.assertOnRenderThreadOrInit();
                        TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
                        image.upload(0, 0, 0, false);
                        return;
                    }
                } finally {
                    image.close();
                }
            }
        }
    }

    public void close() {
        PendingImage canceled;
        synchronized (this) {
            this.closed = true;
            canceled = this.pending;
            this.pending = null;
        }

        if (canceled != null) {
            canceled.close();
        }
    }

    record Layer(ResourceLocation texture, int color) {
    }

    private static final class PendingImage {
        private NativeImage image;

        PendingImage(NativeImage image) {
            this.image = image;
        }

        synchronized NativeImage take() {
            NativeImage result = this.image;
            this.image = null;
            return result;
        }

        void close() {
            NativeImage owned = this.take();
            if (owned != null) {
                owned.close();
            }
        }
    }
}
