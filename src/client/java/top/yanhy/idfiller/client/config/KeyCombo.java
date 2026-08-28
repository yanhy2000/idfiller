package top.yanhy.idfiller.client.config;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

/**
 * 组合键的解析与匹配。存储格式为 "ctrl+alt+shift+key.keyboard.u"，
 * 其中修饰键顺序任意，主键使用 InputConstants.Key#getName() 的名称。
 */
public final class KeyCombo {
    public static final String DEFAULT_ID = "ctrl+key.keyboard.u";
    public static final String DEFAULT_STATE = "ctrl+key.keyboard.y";

    /** 原版聊天输入框自己占用的 Ctrl 组合，改键时给出警告 */
    private static final Set<String> VANILLA_CHAT_CONFLICTS = Set.of(
            "key.keyboard.a", "key.keyboard.c", "key.keyboard.v", "key.keyboard.x");

    public final boolean ctrl;
    public final boolean alt;
    public final boolean shift;
    public final String keyName;

    private KeyCombo(boolean ctrl, boolean alt, boolean shift, String keyName) {
        this.ctrl = ctrl;
        this.alt = alt;
        this.shift = shift;
        this.keyName = keyName == null ? "" : keyName;
    }

    public static KeyCombo parse(String combo) {
        boolean ctrl = false;
        boolean alt = false;
        boolean shift = false;
        String key = "";
        if (combo != null) {
            for (String part : combo.toLowerCase().split("\\+")) {
                switch (part) {
                    case "ctrl" -> ctrl = true;
                    case "alt" -> alt = true;
                    case "shift" -> shift = true;
                    default -> key = part;
                }
            }
        }
        return new KeyCombo(ctrl, alt, shift, key);
    }

    /** 按捕获到的按键事件生成存储字符串 */
    public static String format(boolean ctrl, boolean alt, boolean shift, int keyCode, int scanCode) {
        StringBuilder sb = new StringBuilder();
        if (ctrl) {
            sb.append("ctrl+");
        }
        if (alt) {
            sb.append("alt+");
        }
        if (shift) {
            sb.append("shift+");
        }
        sb.append(InputConstants.getKey(keyCode, scanCode).getName());
        return sb.toString();
    }

    public boolean matches(int keyCode, int scanCode, int modifiers) {
        if (keyName.isEmpty()) {
            return false;
        }
        if (!keyName.equals(InputConstants.getKey(keyCode, scanCode).getName())) {
            return false;
        }
        return ctrl == ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0)
                && alt == ((modifiers & GLFW.GLFW_MOD_ALT) != 0)
                && shift == ((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
    }

    /** 合法组合必须包含 Ctrl 或 Alt，否则会与文字输入冲突 */
    public boolean isValid() {
        return !keyName.isEmpty() && (ctrl || alt);
    }

    public boolean conflictsVanillaChat() {
        return ctrl && !alt && VANILLA_CHAT_CONFLICTS.contains(keyName);
    }

    /** 显示用格式，如 "Ctrl + Shift + U" */
    public String pretty() {
        StringBuilder sb = new StringBuilder();
        if (ctrl) {
            sb.append("Ctrl + ");
        }
        if (alt) {
            sb.append("Alt + ");
        }
        if (shift) {
            sb.append("Shift + ");
        }
        sb.append(prettyKey(keyName));
        return sb.toString();
    }

    private static String prettyKey(String name) {
        if (name.startsWith("key.keyboard.")) {
            String key = name.substring("key.keyboard.".length());
            String[] parts = key.split("\\.");
            StringBuilder sb = new StringBuilder();
            for (String part : parts) {
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append(part.length() == 1 ? part.toUpperCase()
                        : Character.toUpperCase(part.charAt(0)) + part.substring(1));
            }
            return sb.toString();
        }
        return name;
    }
}
