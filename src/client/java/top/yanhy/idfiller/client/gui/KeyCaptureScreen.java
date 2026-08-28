package top.yanhy.idfiller.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.yanhy.idfiller.client.config.KeyCombo;

import java.util.Set;
import java.util.function.Consumer;

/**
 * 极简的组合键捕获界面：按下含 Ctrl/Alt 的组合即完成，Esc 取消。
 */
public class KeyCaptureScreen extends Screen {
    private static final Set<Integer> MODIFIER_KEYS = Set.of(
            GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL,
            GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT,
            GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT);

    private final Screen parent;
    private final Consumer<String> callback;
    private Component status;

    public KeyCaptureScreen(Screen parent, Component title, Consumer<String> callback) {
        super(title);
        this.parent = parent;
        this.callback = callback;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.minecraft.setScreen(parent);
            return true;
        }
        if (MODIFIER_KEYS.contains(keyCode)) {
            return true;
        }
        boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        boolean alt = (modifiers & GLFW.GLFW_MOD_ALT) != 0;
        boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if (!ctrl && !alt) {
            status = Component.translatable("idfiller.capture.invalid").withStyle(ChatFormatting.RED);
            return true;
        }
        callback.accept(KeyCombo.format(ctrl, alt, shift, keyCode, scanCode));
        this.minecraft.setScreen(parent);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        status = Component.translatable("idfiller.capture.mouse").withStyle(ChatFormatting.YELLOW);
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 30, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.translatable("idfiller.capture.hint"),
                this.width / 2, this.height / 2 - 5, 0xCCCCCC);
        if (status != null) {
            graphics.drawCenteredString(this.font, status, this.width / 2, this.height / 2 + 20, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
