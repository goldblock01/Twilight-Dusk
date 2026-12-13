package github.gold_block;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue TWILIGHT_LOOTR_ENABLED = BUILDER
            .define("twilight_lootr_enabled", true);

    public static final ForgeConfigSpec.BooleanValue FIX_WEATHER_COMMAND = BUILDER
            .define("fix_weather_command", true);

    public static final ForgeConfigSpec.BooleanValue PHANTOM_KNIGHT_TOOLS = BUILDER
            .define("phantom_knight_tools", true);

    public static final ForgeConfigSpec.BooleanValue PHANTOM_KNIGHT_SPEAR_RETEXTURE = BUILDER
            .comment("幻影骑士手里的骑士金属矛是否在视觉上显示为幻影骑士矛。",
                    "true（默认）＝ 外观是幻影骑士矛，实际物品不变；",
                    "false       ＝ 保持骑士金属矛的外观。")
            .define("phantom_knight_spear_retexture", true);

    public static final ForgeConfigSpec.BooleanValue PHANTOM_KNIGHT_SPEAR_UPGRADE = BUILDER
            .comment("幻影骑士手里的骑士金属矛是否直接替换成幻影骑士矛物品。",
                    "false（默认）＝ 只改外观（见 phantom_knight_spear_retexture），实物品仍是骑士金属矛；",
                    "true        ＝ 真正换成幻影骑士矛，掉落与拾取都是该物品。")
            .define("phantom_knight_spear_upgrade", false);

    public static final ForgeConfigSpec.BooleanValue SPEAR_VERTICAL_MODEL = BUILDER
            .comment("长矛在手持 / 第三人称 / 头戴场景是否使用矛尖朝上的竖直模型。",
                    "false（默认）＝ 使用原本的倾斜贴图与变换；",
                    "true        ＝ 使用矛尖朝上的竖直贴图与变换。",
                    "物品栏图标不受影响；改动需要重新启动游戏才会重新烘焙模型。")
            .define("spear_vertical_model", false);

    public static final ForgeConfigSpec.BooleanValue LICH_TOWER_RENOVATION = BUILDER
            .comment("是否用本模组翻新后的巫妖塔替换暮色森林原版的巫妖塔。",
                    "true（默认）＝ 生成翻新后的巫妖塔；",
                    "false       ＝ 保持暮色森林原版巫妖塔。",
                    "仅影响之后新生成的区块；已生成的塔不会改变，需重启游戏。")
            .define("lich_tower_renovation", true);

    public static final ForgeConfigSpec.BooleanValue SCEPTER_RETEXTURE = BUILDER
            .define("scepter_retexture", true);

    public static final ForgeConfigSpec.BooleanValue SCEPTER_3D_GUI = BUILDER
            .comment("权杖在物品栏（背包 / 快捷栏 / JEI 列表）里的图标是否使用 3D 模型。",
                    "false（默认）＝ 使用本包手绘的 2D 平面贴图，图标填满格子；",
                    "true        ＝ 使用 3D 模型，图标按模型投影显示（会比 2D 略小）。",
                    "本项与 scepter_3d_world 相互独立，可以「物品栏 2D ＋ 手持 3D」。")
            .define("scepter_3d_gui", false);

    public static final ForgeConfigSpec.BooleanValue SCEPTER_3D_WORLD = BUILDER
            .comment("权杖在手持、掉落物、物品展示框等非物品栏场景是否使用 3D 模型。",
                    "true（默认）＝ 使用 3D 模型；",
                    "false       ＝ 退回 2D 平面贴图。",
                    "本项与 scepter_3d_gui 相互独立。")
            .define("scepter_3d_world", true);

    public static final ForgeConfigSpec.DoubleValue DEGLUS_MAX_HEALTH = BUILDER
            .comment("德格卢斯的生命上限（默认 320）。",
                    "改动会应用到之后生成、或重新进入世界时加载的德格卢斯。")
            .defineInRange("deglus_max_health", 320.0D, 1.0D, 100000.0D);

    public static final ForgeConfigSpec.DoubleValue DEGLUS_ATTACK_DAMAGE = BUILDER
            .comment("德格卢斯二阶段的近战攻击力（默认 8.0）。")
            .defineInRange("deglus_attack_damage", 8.0D, 0.0D, 10000.0D);

    public static final ForgeConfigSpec.DoubleValue DEGLUS_SPELL_DAMAGE = BUILDER
            .comment("德格卢斯荒芜法术弹的直接伤害（默认 6.0）。")
            .defineInRange("deglus_spell_damage", 6.0D, 0.0D, 10000.0D);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private static final List<ForgeConfigSpec.ConfigValue<?>> OPTIONS =
            List.of(TWILIGHT_LOOTR_ENABLED, FIX_WEATHER_COMMAND, PHANTOM_KNIGHT_TOOLS, LICH_TOWER_RENOVATION,
                    SCEPTER_RETEXTURE, SCEPTER_3D_GUI, SCEPTER_3D_WORLD, PHANTOM_KNIGHT_SPEAR_RETEXTURE,
                    PHANTOM_KNIGHT_SPEAR_UPGRADE, SPEAR_VERTICAL_MODEL, DEGLUS_MAX_HEALTH,
                    DEGLUS_ATTACK_DAMAGE, DEGLUS_SPELL_DAMAGE);

    private static final Path FILE =
            FMLPaths.CONFIGDIR.get().resolve(TwilightDusk.MODID + "-common.toml");

    private static long lastModified = Long.MIN_VALUE;

    private Config() {
    }

    public static boolean twilightLootrEnabled() {
        return read(TWILIGHT_LOOTR_ENABLED);
    }

    public static boolean fixWeatherCommand() {
        return read(FIX_WEATHER_COMMAND);
    }

    public static boolean phantomKnightTools() {
        return read(PHANTOM_KNIGHT_TOOLS);
    }

    public static boolean lichTowerRenovation() {
        return read(LICH_TOWER_RENOVATION);
    }

    public static boolean phantomKnightSpearRetexture() {
        return read(PHANTOM_KNIGHT_SPEAR_RETEXTURE);
    }

    public static boolean phantomKnightSpearUpgrade() {
        return read(PHANTOM_KNIGHT_SPEAR_UPGRADE);
    }

    public static boolean spearVerticalModel() {
        return read(SPEAR_VERTICAL_MODEL);
    }

    public static boolean scepterRetexture() {
        return read(SCEPTER_RETEXTURE);
    }

    public static boolean scepter3dGui() {
        return read(SCEPTER_3D_GUI);
    }

    public static boolean scepter3dWorld() {
        return read(SCEPTER_3D_WORLD);
    }

    public static float deglusMaxHealth() {
        return (float) read(DEGLUS_MAX_HEALTH);
    }

    public static float deglusAttackDamage() {
        return (float) read(DEGLUS_ATTACK_DAMAGE);
    }

    public static float deglusSpellDamage() {
        return (float) read(DEGLUS_SPELL_DAMAGE);
    }

    public static void reloadIfFileChanged() {
        long modified = fileModifiedTime();
        if (modified == lastModified) {
            return;
        }
        lastModified = modified;
        reload();
    }

    private static void reload() {
        CommentedFileConfig file = CommentedFileConfig.builder(FILE).preserveInsertionOrder().build();
        try {
            file.load();
            if (!anyChanged(file)) {
                return;
            }
            SPEC.acceptConfig(file);
            SPEC.afterReload();
        } catch (Exception ignored) {
        }
    }

    private static boolean anyChanged(final CommentedFileConfig file) {
        return OPTIONS.stream().anyMatch(option -> {
            Object stored = file.get(String.join(".", option.getPath()));
            if (stored == null) {
                return false;
            }
            Object current = read(option);
            if (stored instanceof Number left && current instanceof Number right) {
                return Double.compare(left.doubleValue(), right.doubleValue()) != 0;
            }
            return !stored.equals(current);
        });
    }

    private static long fileModifiedTime() {
        try {
            return Files.getLastModifiedTime(FILE).toMillis();
        } catch (IOException | RuntimeException e) {
            return -1L;
        }
    }

    private static boolean read(final ForgeConfigSpec.BooleanValue option) {
        return (Boolean) read((ForgeConfigSpec.ConfigValue<?>) option);
    }

    private static double read(final ForgeConfigSpec.DoubleValue option) {
        return (Double) read((ForgeConfigSpec.ConfigValue<?>) option);
    }

    private static Object read(final ForgeConfigSpec.ConfigValue<?> option) {
        Object value = SPEC.isLoaded() ? option.get() : null;
        return value != null ? value : option.getDefault();
    }
}
