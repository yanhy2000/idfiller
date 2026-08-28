package top.yanhy.idfiller.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import top.yanhy.idfiller.client.config.ConfigManager;

/**
 * 聊天草稿：复刻新版本的未发送草稿保留功能。
 * 关闭聊天框时保存输入内容，重新打开时以灰色斜体展示；
 * 退格键清空全部，输入任意内容或按右箭头则接受为正常可编辑文本。
 * 详见 {@link top.yanhy.idfiller.mixin.client.ChatScreenMixin} 的各注入点。
 */
public final class ChatDraft {
    private static String draft = "";
    /** 当前聊天框正在以灰斜体展示草稿 */
    private static boolean active;
    /** 恢复草稿时的程序性 setValue 保护，避免触发"接受"逻辑 */
    private static boolean restoring;
    private static EditBox input;

    private ChatDraft() {
    }

    public static boolean enabled() {
        return ConfigManager.get().enableChatDraft;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isRestoring() {
        return restoring;
    }

    /**
     * ChatScreen#init 尾部调用，尝试恢复草稿。
     *
     * @param initial 打开聊天框时的初始文本："" 表示按 T 打开，"/" 表示按 / 打开
     */
    public static void restore(EditBox inputField, String initial) {
        if (active) {
            return; // resize 重新走 init，维持现状
        }
        if (draft.isEmpty()) {
            return;
        }
        boolean slashOpen = initial.startsWith("/");
        if (slashOpen) {
            if (!initial.equals("/")) {
                return; // 带预填内容（如社交界面 /msg），不动草稿
            }
            if (!draft.startsWith("/")) {
                draft = ""; // 新版行为：普通文本草稿用 / 打开时直接丢弃
                return;
            }
        }
        input = inputField;
        restoring = true;
        inputField.setValue(draft);
        inputField.setFormatter((text, firstCharIndex) ->
                Component.literal(text).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC).getVisualOrderText());
        inputField.moveCursorToEnd();
        restoring = false;
        active = true;
    }

    /**
     * ChatScreen#removed 调用。
     * 1.20.1 的历史浏览标记：historyPos == 历史条数 表示停在"当前输入"位置（未在浏览历史），
     * 只有此时才保存草稿；浏览历史途中关闭则保留旧草稿。
     */
    public static void save(String currentValue, int historyPos) {
        int size = Minecraft.getInstance().gui.getChat().getRecentChat().size();
        if (historyPos >= size) {
            draft = currentValue;
        }
        active = false;
        input = null;
    }

    /** 草稿态下的任何编辑（打字/粘贴/浏览历史）都视为接受草稿，内容保留、恢复正常样式 */
    public static void onEdited() {
        if (active) {
            accept();
        }
    }

    /** 恢复正常白色样式，内容保留（右箭头/任意编辑后） */
    public static void accept() {
        active = false;
        if (input != null) {
            input.setFormatter((text, firstCharIndex) -> Component.literal(text).getVisualOrderText());
        }
    }

    /** 草稿态下按一次退格：清空全部内容 */
    public static void clearAll(EditBox inputField) {
        active = false;
        inputField.setFormatter((text, firstCharIndex) -> Component.literal(text).getVisualOrderText());
        inputField.setValue("");
    }
}
