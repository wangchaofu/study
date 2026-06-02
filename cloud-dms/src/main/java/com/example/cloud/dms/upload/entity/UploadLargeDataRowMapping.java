package com.example.cloud.dms.upload.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * upload_large_data 表的行字段映射对象。
 *
 * <p>这个对象用于描述一行 Excel 数据和数据库字段、Java 实体字段之间的对应关系。
 * Excel 第 1 列是 upload_batch_no，120 个业务字段从第 2 列开始映射。</p>
 *
 * <p>这里显式列出 120 个字段映射，并通过 setter 方法引用给实体赋值。
 * 这样导入时不需要反射，也能清楚看到每一列对应的实体字段。</p>
 */
@Data
@AllArgsConstructor
public class UploadLargeDataRowMapping {

    /**
     * Excel 列下标，从 0 开始。下标 0 是 upload_batch_no，业务字段从下标 1 开始。
     */
    private Integer excelColumnIndex;

    /**
     * 数据库列名，例如 varchar_col_001。
     */
    private String tableColumnName;

    /**
     * Java 实体字段名，例如 varcharCol001。
     */
    private String entityFieldName;

    /**
     * 字段类型：varchar 或 decimal。
     */
    private String fieldType;

    /**
     * 将 Excel 单元格字符串值写入 UploadLargeDataEntity 的 setter。
     */
    private BiConsumer<UploadLargeDataEntity, String> valueSetter;

    /**
     * 设置实体字段值。
     *
     * <p>varchar 字段直接写字符串，decimal 字段在各自映射中转换为 BigDecimal。
     * value 为 null 时写入 null。</p>
     */
    public void setEntityValue(UploadLargeDataEntity entity, String value) {
        valueSetter.accept(entity, value);
    }

    /**
     * upload_large_data 的 120 个业务字段映射。
     *
     * <p>Excel 第 1 列是 upload_batch_no；
     * Excel 第 2 ~ 81 列映射 varchar_col_001 ~ varchar_col_080；
     * Excel 第 82 ~ 121 列映射 decimal_col_001 ~ decimal_col_040。</p>
     */
    public static List<UploadLargeDataRowMapping> allMappings() {
        return List.of(
                new UploadLargeDataRowMapping(1, "varchar_col_001", "varcharCol001", "varchar", UploadLargeDataEntity::setVarcharCol001),
                new UploadLargeDataRowMapping(2, "varchar_col_002", "varcharCol002", "varchar", UploadLargeDataEntity::setVarcharCol002),
                new UploadLargeDataRowMapping(3, "varchar_col_003", "varcharCol003", "varchar", UploadLargeDataEntity::setVarcharCol003),
                new UploadLargeDataRowMapping(4, "varchar_col_004", "varcharCol004", "varchar", UploadLargeDataEntity::setVarcharCol004),
                new UploadLargeDataRowMapping(5, "varchar_col_005", "varcharCol005", "varchar", UploadLargeDataEntity::setVarcharCol005),
                new UploadLargeDataRowMapping(6, "varchar_col_006", "varcharCol006", "varchar", UploadLargeDataEntity::setVarcharCol006),
                new UploadLargeDataRowMapping(7, "varchar_col_007", "varcharCol007", "varchar", UploadLargeDataEntity::setVarcharCol007),
                new UploadLargeDataRowMapping(8, "varchar_col_008", "varcharCol008", "varchar", UploadLargeDataEntity::setVarcharCol008),
                new UploadLargeDataRowMapping(9, "varchar_col_009", "varcharCol009", "varchar", UploadLargeDataEntity::setVarcharCol009),
                new UploadLargeDataRowMapping(10, "varchar_col_010", "varcharCol010", "varchar", UploadLargeDataEntity::setVarcharCol010),
                new UploadLargeDataRowMapping(11, "varchar_col_011", "varcharCol011", "varchar", UploadLargeDataEntity::setVarcharCol011),
                new UploadLargeDataRowMapping(12, "varchar_col_012", "varcharCol012", "varchar", UploadLargeDataEntity::setVarcharCol012),
                new UploadLargeDataRowMapping(13, "varchar_col_013", "varcharCol013", "varchar", UploadLargeDataEntity::setVarcharCol013),
                new UploadLargeDataRowMapping(14, "varchar_col_014", "varcharCol014", "varchar", UploadLargeDataEntity::setVarcharCol014),
                new UploadLargeDataRowMapping(15, "varchar_col_015", "varcharCol015", "varchar", UploadLargeDataEntity::setVarcharCol015),
                new UploadLargeDataRowMapping(16, "varchar_col_016", "varcharCol016", "varchar", UploadLargeDataEntity::setVarcharCol016),
                new UploadLargeDataRowMapping(17, "varchar_col_017", "varcharCol017", "varchar", UploadLargeDataEntity::setVarcharCol017),
                new UploadLargeDataRowMapping(18, "varchar_col_018", "varcharCol018", "varchar", UploadLargeDataEntity::setVarcharCol018),
                new UploadLargeDataRowMapping(19, "varchar_col_019", "varcharCol019", "varchar", UploadLargeDataEntity::setVarcharCol019),
                new UploadLargeDataRowMapping(20, "varchar_col_020", "varcharCol020", "varchar", UploadLargeDataEntity::setVarcharCol020),
                new UploadLargeDataRowMapping(21, "varchar_col_021", "varcharCol021", "varchar", UploadLargeDataEntity::setVarcharCol021),
                new UploadLargeDataRowMapping(22, "varchar_col_022", "varcharCol022", "varchar", UploadLargeDataEntity::setVarcharCol022),
                new UploadLargeDataRowMapping(23, "varchar_col_023", "varcharCol023", "varchar", UploadLargeDataEntity::setVarcharCol023),
                new UploadLargeDataRowMapping(24, "varchar_col_024", "varcharCol024", "varchar", UploadLargeDataEntity::setVarcharCol024),
                new UploadLargeDataRowMapping(25, "varchar_col_025", "varcharCol025", "varchar", UploadLargeDataEntity::setVarcharCol025),
                new UploadLargeDataRowMapping(26, "varchar_col_026", "varcharCol026", "varchar", UploadLargeDataEntity::setVarcharCol026),
                new UploadLargeDataRowMapping(27, "varchar_col_027", "varcharCol027", "varchar", UploadLargeDataEntity::setVarcharCol027),
                new UploadLargeDataRowMapping(28, "varchar_col_028", "varcharCol028", "varchar", UploadLargeDataEntity::setVarcharCol028),
                new UploadLargeDataRowMapping(29, "varchar_col_029", "varcharCol029", "varchar", UploadLargeDataEntity::setVarcharCol029),
                new UploadLargeDataRowMapping(30, "varchar_col_030", "varcharCol030", "varchar", UploadLargeDataEntity::setVarcharCol030),
                new UploadLargeDataRowMapping(31, "varchar_col_031", "varcharCol031", "varchar", UploadLargeDataEntity::setVarcharCol031),
                new UploadLargeDataRowMapping(32, "varchar_col_032", "varcharCol032", "varchar", UploadLargeDataEntity::setVarcharCol032),
                new UploadLargeDataRowMapping(33, "varchar_col_033", "varcharCol033", "varchar", UploadLargeDataEntity::setVarcharCol033),
                new UploadLargeDataRowMapping(34, "varchar_col_034", "varcharCol034", "varchar", UploadLargeDataEntity::setVarcharCol034),
                new UploadLargeDataRowMapping(35, "varchar_col_035", "varcharCol035", "varchar", UploadLargeDataEntity::setVarcharCol035),
                new UploadLargeDataRowMapping(36, "varchar_col_036", "varcharCol036", "varchar", UploadLargeDataEntity::setVarcharCol036),
                new UploadLargeDataRowMapping(37, "varchar_col_037", "varcharCol037", "varchar", UploadLargeDataEntity::setVarcharCol037),
                new UploadLargeDataRowMapping(38, "varchar_col_038", "varcharCol038", "varchar", UploadLargeDataEntity::setVarcharCol038),
                new UploadLargeDataRowMapping(39, "varchar_col_039", "varcharCol039", "varchar", UploadLargeDataEntity::setVarcharCol039),
                new UploadLargeDataRowMapping(40, "varchar_col_040", "varcharCol040", "varchar", UploadLargeDataEntity::setVarcharCol040),
                new UploadLargeDataRowMapping(41, "varchar_col_041", "varcharCol041", "varchar", UploadLargeDataEntity::setVarcharCol041),
                new UploadLargeDataRowMapping(42, "varchar_col_042", "varcharCol042", "varchar", UploadLargeDataEntity::setVarcharCol042),
                new UploadLargeDataRowMapping(43, "varchar_col_043", "varcharCol043", "varchar", UploadLargeDataEntity::setVarcharCol043),
                new UploadLargeDataRowMapping(44, "varchar_col_044", "varcharCol044", "varchar", UploadLargeDataEntity::setVarcharCol044),
                new UploadLargeDataRowMapping(45, "varchar_col_045", "varcharCol045", "varchar", UploadLargeDataEntity::setVarcharCol045),
                new UploadLargeDataRowMapping(46, "varchar_col_046", "varcharCol046", "varchar", UploadLargeDataEntity::setVarcharCol046),
                new UploadLargeDataRowMapping(47, "varchar_col_047", "varcharCol047", "varchar", UploadLargeDataEntity::setVarcharCol047),
                new UploadLargeDataRowMapping(48, "varchar_col_048", "varcharCol048", "varchar", UploadLargeDataEntity::setVarcharCol048),
                new UploadLargeDataRowMapping(49, "varchar_col_049", "varcharCol049", "varchar", UploadLargeDataEntity::setVarcharCol049),
                new UploadLargeDataRowMapping(50, "varchar_col_050", "varcharCol050", "varchar", UploadLargeDataEntity::setVarcharCol050),
                new UploadLargeDataRowMapping(51, "varchar_col_051", "varcharCol051", "varchar", UploadLargeDataEntity::setVarcharCol051),
                new UploadLargeDataRowMapping(52, "varchar_col_052", "varcharCol052", "varchar", UploadLargeDataEntity::setVarcharCol052),
                new UploadLargeDataRowMapping(53, "varchar_col_053", "varcharCol053", "varchar", UploadLargeDataEntity::setVarcharCol053),
                new UploadLargeDataRowMapping(54, "varchar_col_054", "varcharCol054", "varchar", UploadLargeDataEntity::setVarcharCol054),
                new UploadLargeDataRowMapping(55, "varchar_col_055", "varcharCol055", "varchar", UploadLargeDataEntity::setVarcharCol055),
                new UploadLargeDataRowMapping(56, "varchar_col_056", "varcharCol056", "varchar", UploadLargeDataEntity::setVarcharCol056),
                new UploadLargeDataRowMapping(57, "varchar_col_057", "varcharCol057", "varchar", UploadLargeDataEntity::setVarcharCol057),
                new UploadLargeDataRowMapping(58, "varchar_col_058", "varcharCol058", "varchar", UploadLargeDataEntity::setVarcharCol058),
                new UploadLargeDataRowMapping(59, "varchar_col_059", "varcharCol059", "varchar", UploadLargeDataEntity::setVarcharCol059),
                new UploadLargeDataRowMapping(60, "varchar_col_060", "varcharCol060", "varchar", UploadLargeDataEntity::setVarcharCol060),
                new UploadLargeDataRowMapping(61, "varchar_col_061", "varcharCol061", "varchar", UploadLargeDataEntity::setVarcharCol061),
                new UploadLargeDataRowMapping(62, "varchar_col_062", "varcharCol062", "varchar", UploadLargeDataEntity::setVarcharCol062),
                new UploadLargeDataRowMapping(63, "varchar_col_063", "varcharCol063", "varchar", UploadLargeDataEntity::setVarcharCol063),
                new UploadLargeDataRowMapping(64, "varchar_col_064", "varcharCol064", "varchar", UploadLargeDataEntity::setVarcharCol064),
                new UploadLargeDataRowMapping(65, "varchar_col_065", "varcharCol065", "varchar", UploadLargeDataEntity::setVarcharCol065),
                new UploadLargeDataRowMapping(66, "varchar_col_066", "varcharCol066", "varchar", UploadLargeDataEntity::setVarcharCol066),
                new UploadLargeDataRowMapping(67, "varchar_col_067", "varcharCol067", "varchar", UploadLargeDataEntity::setVarcharCol067),
                new UploadLargeDataRowMapping(68, "varchar_col_068", "varcharCol068", "varchar", UploadLargeDataEntity::setVarcharCol068),
                new UploadLargeDataRowMapping(69, "varchar_col_069", "varcharCol069", "varchar", UploadLargeDataEntity::setVarcharCol069),
                new UploadLargeDataRowMapping(70, "varchar_col_070", "varcharCol070", "varchar", UploadLargeDataEntity::setVarcharCol070),
                new UploadLargeDataRowMapping(71, "varchar_col_071", "varcharCol071", "varchar", UploadLargeDataEntity::setVarcharCol071),
                new UploadLargeDataRowMapping(72, "varchar_col_072", "varcharCol072", "varchar", UploadLargeDataEntity::setVarcharCol072),
                new UploadLargeDataRowMapping(73, "varchar_col_073", "varcharCol073", "varchar", UploadLargeDataEntity::setVarcharCol073),
                new UploadLargeDataRowMapping(74, "varchar_col_074", "varcharCol074", "varchar", UploadLargeDataEntity::setVarcharCol074),
                new UploadLargeDataRowMapping(75, "varchar_col_075", "varcharCol075", "varchar", UploadLargeDataEntity::setVarcharCol075),
                new UploadLargeDataRowMapping(76, "varchar_col_076", "varcharCol076", "varchar", UploadLargeDataEntity::setVarcharCol076),
                new UploadLargeDataRowMapping(77, "varchar_col_077", "varcharCol077", "varchar", UploadLargeDataEntity::setVarcharCol077),
                new UploadLargeDataRowMapping(78, "varchar_col_078", "varcharCol078", "varchar", UploadLargeDataEntity::setVarcharCol078),
                new UploadLargeDataRowMapping(79, "varchar_col_079", "varcharCol079", "varchar", UploadLargeDataEntity::setVarcharCol079),
                new UploadLargeDataRowMapping(80, "varchar_col_080", "varcharCol080", "varchar", UploadLargeDataEntity::setVarcharCol080),
                new UploadLargeDataRowMapping(81, "decimal_col_001", "decimalCol001", "decimal", (entity, value) -> entity.setDecimalCol001(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(82, "decimal_col_002", "decimalCol002", "decimal", (entity, value) -> entity.setDecimalCol002(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(83, "decimal_col_003", "decimalCol003", "decimal", (entity, value) -> entity.setDecimalCol003(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(84, "decimal_col_004", "decimalCol004", "decimal", (entity, value) -> entity.setDecimalCol004(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(85, "decimal_col_005", "decimalCol005", "decimal", (entity, value) -> entity.setDecimalCol005(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(86, "decimal_col_006", "decimalCol006", "decimal", (entity, value) -> entity.setDecimalCol006(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(87, "decimal_col_007", "decimalCol007", "decimal", (entity, value) -> entity.setDecimalCol007(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(88, "decimal_col_008", "decimalCol008", "decimal", (entity, value) -> entity.setDecimalCol008(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(89, "decimal_col_009", "decimalCol009", "decimal", (entity, value) -> entity.setDecimalCol009(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(90, "decimal_col_010", "decimalCol010", "decimal", (entity, value) -> entity.setDecimalCol010(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(91, "decimal_col_011", "decimalCol011", "decimal", (entity, value) -> entity.setDecimalCol011(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(92, "decimal_col_012", "decimalCol012", "decimal", (entity, value) -> entity.setDecimalCol012(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(93, "decimal_col_013", "decimalCol013", "decimal", (entity, value) -> entity.setDecimalCol013(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(94, "decimal_col_014", "decimalCol014", "decimal", (entity, value) -> entity.setDecimalCol014(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(95, "decimal_col_015", "decimalCol015", "decimal", (entity, value) -> entity.setDecimalCol015(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(96, "decimal_col_016", "decimalCol016", "decimal", (entity, value) -> entity.setDecimalCol016(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(97, "decimal_col_017", "decimalCol017", "decimal", (entity, value) -> entity.setDecimalCol017(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(98, "decimal_col_018", "decimalCol018", "decimal", (entity, value) -> entity.setDecimalCol018(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(99, "decimal_col_019", "decimalCol019", "decimal", (entity, value) -> entity.setDecimalCol019(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(100, "decimal_col_020", "decimalCol020", "decimal", (entity, value) -> entity.setDecimalCol020(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(101, "decimal_col_021", "decimalCol021", "decimal", (entity, value) -> entity.setDecimalCol021(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(102, "decimal_col_022", "decimalCol022", "decimal", (entity, value) -> entity.setDecimalCol022(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(103, "decimal_col_023", "decimalCol023", "decimal", (entity, value) -> entity.setDecimalCol023(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(104, "decimal_col_024", "decimalCol024", "decimal", (entity, value) -> entity.setDecimalCol024(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(105, "decimal_col_025", "decimalCol025", "decimal", (entity, value) -> entity.setDecimalCol025(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(106, "decimal_col_026", "decimalCol026", "decimal", (entity, value) -> entity.setDecimalCol026(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(107, "decimal_col_027", "decimalCol027", "decimal", (entity, value) -> entity.setDecimalCol027(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(108, "decimal_col_028", "decimalCol028", "decimal", (entity, value) -> entity.setDecimalCol028(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(109, "decimal_col_029", "decimalCol029", "decimal", (entity, value) -> entity.setDecimalCol029(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(110, "decimal_col_030", "decimalCol030", "decimal", (entity, value) -> entity.setDecimalCol030(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(111, "decimal_col_031", "decimalCol031", "decimal", (entity, value) -> entity.setDecimalCol031(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(112, "decimal_col_032", "decimalCol032", "decimal", (entity, value) -> entity.setDecimalCol032(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(113, "decimal_col_033", "decimalCol033", "decimal", (entity, value) -> entity.setDecimalCol033(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(114, "decimal_col_034", "decimalCol034", "decimal", (entity, value) -> entity.setDecimalCol034(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(115, "decimal_col_035", "decimalCol035", "decimal", (entity, value) -> entity.setDecimalCol035(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(116, "decimal_col_036", "decimalCol036", "decimal", (entity, value) -> entity.setDecimalCol036(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(117, "decimal_col_037", "decimalCol037", "decimal", (entity, value) -> entity.setDecimalCol037(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(118, "decimal_col_038", "decimalCol038", "decimal", (entity, value) -> entity.setDecimalCol038(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(119, "decimal_col_039", "decimalCol039", "decimal", (entity, value) -> entity.setDecimalCol039(value == null ? null : new BigDecimal(value))),
                new UploadLargeDataRowMapping(120, "decimal_col_040", "decimalCol040", "decimal", (entity, value) -> entity.setDecimalCol040(value == null ? null : new BigDecimal(value)))
        );
    }
}
