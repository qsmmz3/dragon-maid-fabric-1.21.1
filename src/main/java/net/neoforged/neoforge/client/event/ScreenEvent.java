package net.neoforged.neoforge.client.event;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.Event;

public abstract class ScreenEvent extends Event {
    private final Screen screen;
    private boolean canceled;

    protected ScreenEvent(Screen screen) {
        this.screen = screen;
    }

    public Screen getScreen() {
        return this.screen;
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    public static abstract class MouseInput extends ScreenEvent {
        private final double mouseX;
        private final double mouseY;
        private final int button;

        protected MouseInput(Screen screen, double mouseX, double mouseY, int button) {
            super(screen);
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            this.button = button;
        }

        public double getMouseX() {
            return this.mouseX;
        }

        public double getMouseY() {
            return this.mouseY;
        }

        public int getButton() {
            return this.button;
        }

        public static class Pre extends MouseInput {
            public Pre(Screen screen, double mouseX, double mouseY, int button) {
                super(screen, mouseX, mouseY, button);
            }
        }
    }

    public static class MouseButtonPressed extends MouseInput {
        public MouseButtonPressed(Screen screen, double mouseX, double mouseY, int button) {
            super(screen, mouseX, mouseY, button);
        }

        public static class Pre extends MouseInput.Pre {
            public Pre(Screen screen, double mouseX, double mouseY, int button) {
                super(screen, mouseX, mouseY, button);
            }
        }
    }

    public static class MouseButtonReleased extends MouseInput {
        public MouseButtonReleased(Screen screen, double mouseX, double mouseY, int button) {
            super(screen, mouseX, mouseY, button);
        }

        public static class Pre extends MouseInput.Pre {
            public Pre(Screen screen, double mouseX, double mouseY, int button) {
                super(screen, mouseX, mouseY, button);
            }
        }
    }

    public static class Init extends ScreenEvent {
        public Init(Screen screen) {
            super(screen);
        }

        public static class Post extends Init {
            public Post(Screen screen) {
                super(screen);
            }

            @SuppressWarnings({"unchecked", "rawtypes"})
            public void addListener(GuiEventListener listener) {
                if (listener instanceof net.minecraft.client.gui.components.Renderable
                    && listener instanceof net.minecraft.client.gui.narration.NarratableEntry) {
                    addRenderableWidget(this.getScreen(), listener);
                } else {
                    ((java.util.List) this.getScreen().children()).add(listener);
                }
            }

            @SuppressWarnings("unchecked")
            private static <T extends net.minecraft.client.gui.components.events.GuiEventListener
                & net.minecraft.client.gui.components.Renderable
                & net.minecraft.client.gui.narration.NarratableEntry> void addRenderableWidget(
                    net.minecraft.client.gui.screens.Screen screen,
                    net.minecraft.client.gui.components.events.GuiEventListener listener) {
                ((com.example.dragonmaid.mixin.client.ScreenInvoker) screen)
                    .dragonmaid$addRenderableWidget((T) listener);
            }
        }
    }

    public static class Render extends ScreenEvent {
        private final GuiGraphics guiGraphics;
        private final int mouseX;
        private final int mouseY;

        public Render(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY) {
            super(screen);
            this.guiGraphics = guiGraphics;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        public GuiGraphics getGuiGraphics() {
            return this.guiGraphics;
        }

        public int getMouseX() {
            return this.mouseX;
        }

        public int getMouseY() {
            return this.mouseY;
        }

        public static class Post extends Render {
            public Post(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY) {
                super(screen, guiGraphics, mouseX, mouseY);
            }
        }
    }
}
