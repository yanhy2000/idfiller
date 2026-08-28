package top.yanhy.idfiller.client.config;

/**
 * 模组配置的纯数据类，由 Gson 直接读写 config/idfiller.json。
 * 键位用字符串存储，格式见 {@link KeyCombo}，如 "ctrl+key.keyboard.u"。
 */
public class ModConfig {
    /** 填充 ID 的组合键 */
    public String fillIdKey = KeyCombo.DEFAULT_ID;
    /** 填充方块状态的组合键 */
    public String fillStateKey = KeyCombo.DEFAULT_STATE;
    /** 状态只填充与默认值不同的属性 */
    public boolean stateOnlyChanged = true;
    /** 状态填充时带方括号，如 [facing=north] */
    public boolean stateWithBrackets = true;
    /** 填充时同时复制到剪贴板 */
    public boolean copyToClipboard = false;
    /** 指向处无目标（空气/实体无状态等）时播放提示音 */
    public boolean playSoundOnMiss = true;
    /** 保留未发送的聊天草稿（复刻新版原版行为） */
    public boolean enableChatDraft = true;
}
