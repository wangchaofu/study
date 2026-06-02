package com.example.cloud.dms.upload.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * upload_large_data 表对应的数据库实体类。
 *
 * <p>字段和表结构一一对应：uploadBatchNo 对应 upload_batch_no，
 * varcharCol001 ~ varcharCol080 对应 80 个 varchar 字段，
 * decimalCol001 ~ decimalCol040 对应 40 个 decimal 字段。</p>
 */
@Data
@NoArgsConstructor
public class UploadLargeDataEntity {

    /**
     * 主键 ID。
     *
     * <p>导出优化时用于游标分页：每批按 id 升序查询，并记录上一批最后一条 id，
     * 下一批使用 id > lastId 继续查询，避免 offset 深分页越来越慢。</p>
     */
    private Long id;

    /**
     * 本次上传导入的批次号。
     */
    private String uploadBatchNo;

    /**
     * 字符字段 001，对应 upload_large_data.varchar_col_001。
     */
    private String varcharCol001;

    /**
     * 字符字段 002，对应 upload_large_data.varchar_col_002。
     */
    private String varcharCol002;

    /**
     * 字符字段 003，对应 upload_large_data.varchar_col_003。
     */
    private String varcharCol003;

    /**
     * 字符字段 004，对应 upload_large_data.varchar_col_004。
     */
    private String varcharCol004;

    /**
     * 字符字段 005，对应 upload_large_data.varchar_col_005。
     */
    private String varcharCol005;

    /**
     * 字符字段 006，对应 upload_large_data.varchar_col_006。
     */
    private String varcharCol006;

    /**
     * 字符字段 007，对应 upload_large_data.varchar_col_007。
     */
    private String varcharCol007;

    /**
     * 字符字段 008，对应 upload_large_data.varchar_col_008。
     */
    private String varcharCol008;

    /**
     * 字符字段 009，对应 upload_large_data.varchar_col_009。
     */
    private String varcharCol009;

    /**
     * 字符字段 010，对应 upload_large_data.varchar_col_010。
     */
    private String varcharCol010;

    /**
     * 字符字段 011，对应 upload_large_data.varchar_col_011。
     */
    private String varcharCol011;

    /**
     * 字符字段 012，对应 upload_large_data.varchar_col_012。
     */
    private String varcharCol012;

    /**
     * 字符字段 013，对应 upload_large_data.varchar_col_013。
     */
    private String varcharCol013;

    /**
     * 字符字段 014，对应 upload_large_data.varchar_col_014。
     */
    private String varcharCol014;

    /**
     * 字符字段 015，对应 upload_large_data.varchar_col_015。
     */
    private String varcharCol015;

    /**
     * 字符字段 016，对应 upload_large_data.varchar_col_016。
     */
    private String varcharCol016;

    /**
     * 字符字段 017，对应 upload_large_data.varchar_col_017。
     */
    private String varcharCol017;

    /**
     * 字符字段 018，对应 upload_large_data.varchar_col_018。
     */
    private String varcharCol018;

    /**
     * 字符字段 019，对应 upload_large_data.varchar_col_019。
     */
    private String varcharCol019;

    /**
     * 字符字段 020，对应 upload_large_data.varchar_col_020。
     */
    private String varcharCol020;

    /**
     * 字符字段 021，对应 upload_large_data.varchar_col_021。
     */
    private String varcharCol021;

    /**
     * 字符字段 022，对应 upload_large_data.varchar_col_022。
     */
    private String varcharCol022;

    /**
     * 字符字段 023，对应 upload_large_data.varchar_col_023。
     */
    private String varcharCol023;

    /**
     * 字符字段 024，对应 upload_large_data.varchar_col_024。
     */
    private String varcharCol024;

    /**
     * 字符字段 025，对应 upload_large_data.varchar_col_025。
     */
    private String varcharCol025;

    /**
     * 字符字段 026，对应 upload_large_data.varchar_col_026。
     */
    private String varcharCol026;

    /**
     * 字符字段 027，对应 upload_large_data.varchar_col_027。
     */
    private String varcharCol027;

    /**
     * 字符字段 028，对应 upload_large_data.varchar_col_028。
     */
    private String varcharCol028;

    /**
     * 字符字段 029，对应 upload_large_data.varchar_col_029。
     */
    private String varcharCol029;

    /**
     * 字符字段 030，对应 upload_large_data.varchar_col_030。
     */
    private String varcharCol030;

    /**
     * 字符字段 031，对应 upload_large_data.varchar_col_031。
     */
    private String varcharCol031;

    /**
     * 字符字段 032，对应 upload_large_data.varchar_col_032。
     */
    private String varcharCol032;

    /**
     * 字符字段 033，对应 upload_large_data.varchar_col_033。
     */
    private String varcharCol033;

    /**
     * 字符字段 034，对应 upload_large_data.varchar_col_034。
     */
    private String varcharCol034;

    /**
     * 字符字段 035，对应 upload_large_data.varchar_col_035。
     */
    private String varcharCol035;

    /**
     * 字符字段 036，对应 upload_large_data.varchar_col_036。
     */
    private String varcharCol036;

    /**
     * 字符字段 037，对应 upload_large_data.varchar_col_037。
     */
    private String varcharCol037;

    /**
     * 字符字段 038，对应 upload_large_data.varchar_col_038。
     */
    private String varcharCol038;

    /**
     * 字符字段 039，对应 upload_large_data.varchar_col_039。
     */
    private String varcharCol039;

    /**
     * 字符字段 040，对应 upload_large_data.varchar_col_040。
     */
    private String varcharCol040;

    /**
     * 字符字段 041，对应 upload_large_data.varchar_col_041。
     */
    private String varcharCol041;

    /**
     * 字符字段 042，对应 upload_large_data.varchar_col_042。
     */
    private String varcharCol042;

    /**
     * 字符字段 043，对应 upload_large_data.varchar_col_043。
     */
    private String varcharCol043;

    /**
     * 字符字段 044，对应 upload_large_data.varchar_col_044。
     */
    private String varcharCol044;

    /**
     * 字符字段 045，对应 upload_large_data.varchar_col_045。
     */
    private String varcharCol045;

    /**
     * 字符字段 046，对应 upload_large_data.varchar_col_046。
     */
    private String varcharCol046;

    /**
     * 字符字段 047，对应 upload_large_data.varchar_col_047。
     */
    private String varcharCol047;

    /**
     * 字符字段 048，对应 upload_large_data.varchar_col_048。
     */
    private String varcharCol048;

    /**
     * 字符字段 049，对应 upload_large_data.varchar_col_049。
     */
    private String varcharCol049;

    /**
     * 字符字段 050，对应 upload_large_data.varchar_col_050。
     */
    private String varcharCol050;

    /**
     * 字符字段 051，对应 upload_large_data.varchar_col_051。
     */
    private String varcharCol051;

    /**
     * 字符字段 052，对应 upload_large_data.varchar_col_052。
     */
    private String varcharCol052;

    /**
     * 字符字段 053，对应 upload_large_data.varchar_col_053。
     */
    private String varcharCol053;

    /**
     * 字符字段 054，对应 upload_large_data.varchar_col_054。
     */
    private String varcharCol054;

    /**
     * 字符字段 055，对应 upload_large_data.varchar_col_055。
     */
    private String varcharCol055;

    /**
     * 字符字段 056，对应 upload_large_data.varchar_col_056。
     */
    private String varcharCol056;

    /**
     * 字符字段 057，对应 upload_large_data.varchar_col_057。
     */
    private String varcharCol057;

    /**
     * 字符字段 058，对应 upload_large_data.varchar_col_058。
     */
    private String varcharCol058;

    /**
     * 字符字段 059，对应 upload_large_data.varchar_col_059。
     */
    private String varcharCol059;

    /**
     * 字符字段 060，对应 upload_large_data.varchar_col_060。
     */
    private String varcharCol060;

    /**
     * 字符字段 061，对应 upload_large_data.varchar_col_061。
     */
    private String varcharCol061;

    /**
     * 字符字段 062，对应 upload_large_data.varchar_col_062。
     */
    private String varcharCol062;

    /**
     * 字符字段 063，对应 upload_large_data.varchar_col_063。
     */
    private String varcharCol063;

    /**
     * 字符字段 064，对应 upload_large_data.varchar_col_064。
     */
    private String varcharCol064;

    /**
     * 字符字段 065，对应 upload_large_data.varchar_col_065。
     */
    private String varcharCol065;

    /**
     * 字符字段 066，对应 upload_large_data.varchar_col_066。
     */
    private String varcharCol066;

    /**
     * 字符字段 067，对应 upload_large_data.varchar_col_067。
     */
    private String varcharCol067;

    /**
     * 字符字段 068，对应 upload_large_data.varchar_col_068。
     */
    private String varcharCol068;

    /**
     * 字符字段 069，对应 upload_large_data.varchar_col_069。
     */
    private String varcharCol069;

    /**
     * 字符字段 070，对应 upload_large_data.varchar_col_070。
     */
    private String varcharCol070;

    /**
     * 字符字段 071，对应 upload_large_data.varchar_col_071。
     */
    private String varcharCol071;

    /**
     * 字符字段 072，对应 upload_large_data.varchar_col_072。
     */
    private String varcharCol072;

    /**
     * 字符字段 073，对应 upload_large_data.varchar_col_073。
     */
    private String varcharCol073;

    /**
     * 字符字段 074，对应 upload_large_data.varchar_col_074。
     */
    private String varcharCol074;

    /**
     * 字符字段 075，对应 upload_large_data.varchar_col_075。
     */
    private String varcharCol075;

    /**
     * 字符字段 076，对应 upload_large_data.varchar_col_076。
     */
    private String varcharCol076;

    /**
     * 字符字段 077，对应 upload_large_data.varchar_col_077。
     */
    private String varcharCol077;

    /**
     * 字符字段 078，对应 upload_large_data.varchar_col_078。
     */
    private String varcharCol078;

    /**
     * 字符字段 079，对应 upload_large_data.varchar_col_079。
     */
    private String varcharCol079;

    /**
     * 字符字段 080，对应 upload_large_data.varchar_col_080。
     */
    private String varcharCol080;

    /**
     * 数字字段 001，对应 upload_large_data.decimal_col_001。
     */
    private BigDecimal decimalCol001;

    /**
     * 数字字段 002，对应 upload_large_data.decimal_col_002。
     */
    private BigDecimal decimalCol002;

    /**
     * 数字字段 003，对应 upload_large_data.decimal_col_003。
     */
    private BigDecimal decimalCol003;

    /**
     * 数字字段 004，对应 upload_large_data.decimal_col_004。
     */
    private BigDecimal decimalCol004;

    /**
     * 数字字段 005，对应 upload_large_data.decimal_col_005。
     */
    private BigDecimal decimalCol005;

    /**
     * 数字字段 006，对应 upload_large_data.decimal_col_006。
     */
    private BigDecimal decimalCol006;

    /**
     * 数字字段 007，对应 upload_large_data.decimal_col_007。
     */
    private BigDecimal decimalCol007;

    /**
     * 数字字段 008，对应 upload_large_data.decimal_col_008。
     */
    private BigDecimal decimalCol008;

    /**
     * 数字字段 009，对应 upload_large_data.decimal_col_009。
     */
    private BigDecimal decimalCol009;

    /**
     * 数字字段 010，对应 upload_large_data.decimal_col_010。
     */
    private BigDecimal decimalCol010;

    /**
     * 数字字段 011，对应 upload_large_data.decimal_col_011。
     */
    private BigDecimal decimalCol011;

    /**
     * 数字字段 012，对应 upload_large_data.decimal_col_012。
     */
    private BigDecimal decimalCol012;

    /**
     * 数字字段 013，对应 upload_large_data.decimal_col_013。
     */
    private BigDecimal decimalCol013;

    /**
     * 数字字段 014，对应 upload_large_data.decimal_col_014。
     */
    private BigDecimal decimalCol014;

    /**
     * 数字字段 015，对应 upload_large_data.decimal_col_015。
     */
    private BigDecimal decimalCol015;

    /**
     * 数字字段 016，对应 upload_large_data.decimal_col_016。
     */
    private BigDecimal decimalCol016;

    /**
     * 数字字段 017，对应 upload_large_data.decimal_col_017。
     */
    private BigDecimal decimalCol017;

    /**
     * 数字字段 018，对应 upload_large_data.decimal_col_018。
     */
    private BigDecimal decimalCol018;

    /**
     * 数字字段 019，对应 upload_large_data.decimal_col_019。
     */
    private BigDecimal decimalCol019;

    /**
     * 数字字段 020，对应 upload_large_data.decimal_col_020。
     */
    private BigDecimal decimalCol020;

    /**
     * 数字字段 021，对应 upload_large_data.decimal_col_021。
     */
    private BigDecimal decimalCol021;

    /**
     * 数字字段 022，对应 upload_large_data.decimal_col_022。
     */
    private BigDecimal decimalCol022;

    /**
     * 数字字段 023，对应 upload_large_data.decimal_col_023。
     */
    private BigDecimal decimalCol023;

    /**
     * 数字字段 024，对应 upload_large_data.decimal_col_024。
     */
    private BigDecimal decimalCol024;

    /**
     * 数字字段 025，对应 upload_large_data.decimal_col_025。
     */
    private BigDecimal decimalCol025;

    /**
     * 数字字段 026，对应 upload_large_data.decimal_col_026。
     */
    private BigDecimal decimalCol026;

    /**
     * 数字字段 027，对应 upload_large_data.decimal_col_027。
     */
    private BigDecimal decimalCol027;

    /**
     * 数字字段 028，对应 upload_large_data.decimal_col_028。
     */
    private BigDecimal decimalCol028;

    /**
     * 数字字段 029，对应 upload_large_data.decimal_col_029。
     */
    private BigDecimal decimalCol029;

    /**
     * 数字字段 030，对应 upload_large_data.decimal_col_030。
     */
    private BigDecimal decimalCol030;

    /**
     * 数字字段 031，对应 upload_large_data.decimal_col_031。
     */
    private BigDecimal decimalCol031;

    /**
     * 数字字段 032，对应 upload_large_data.decimal_col_032。
     */
    private BigDecimal decimalCol032;

    /**
     * 数字字段 033，对应 upload_large_data.decimal_col_033。
     */
    private BigDecimal decimalCol033;

    /**
     * 数字字段 034，对应 upload_large_data.decimal_col_034。
     */
    private BigDecimal decimalCol034;

    /**
     * 数字字段 035，对应 upload_large_data.decimal_col_035。
     */
    private BigDecimal decimalCol035;

    /**
     * 数字字段 036，对应 upload_large_data.decimal_col_036。
     */
    private BigDecimal decimalCol036;

    /**
     * 数字字段 037，对应 upload_large_data.decimal_col_037。
     */
    private BigDecimal decimalCol037;

    /**
     * 数字字段 038，对应 upload_large_data.decimal_col_038。
     */
    private BigDecimal decimalCol038;

    /**
     * 数字字段 039，对应 upload_large_data.decimal_col_039。
     */
    private BigDecimal decimalCol039;

    /**
     * 数字字段 040，对应 upload_large_data.decimal_col_040。
     */
    private BigDecimal decimalCol040;

}
