package com.example.cloud.dms.fnData.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 组合信息表(DmsCombinationInfo)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:35:13
 */
public class DmsCombinationInfoEntity implements Serializable {
    private static final long serialVersionUID = 129770883836748661L;
/**
     * 主键ID
     */
    private Long idDmsCombinationInfo;
/**
     * 标签代码
     */
    private String tagCode;
/**
     * 组合编号
     */
    private String cmbno;
/**
     * 组合名称
     */
    private String cmbName;
/**
     * 描述
     */
    private String description;
/**
     * 层级
     */
    private String arrangement;
/**
     * 境内境外标示：0境内，1境外
     */
    private String realmFlag;
/**
     * 组合英文名
     */
    private String englishName;
/**
     * 来源
     */
    private String source;
/**
     * 组合类型：1真实组合，2虚拟组合，3组合群
     */
    private String cmbType;
/**
     * 公司代码
     */
    private String companyNo;
/**
     * 系列代码
     */
    private String seriesType;
/**
     * 组合财务类别
     */
    private String cmbFinancialType;
/**
     * 考核排名组
     */
    private String rankGroupId;
/**
     * 回报类型：0不含现金，1含现金
     */
    private String investType;
/**
     * 虚拟组合类型
     */
    private String dcmbType;
/**
     * 开始时间
     */
    private Date dateStart;
/**
     * 结束时间
     */
    private Date dateEnd;
/**
     * 考核开始时间
     */
    private Date dateStartRank;
/**
     * 组合运作日
     */
    private Date dateFund;
/**
     * 年金类型
     */
    private String annuityType;
/**
     * 公司段值
     */
    private String dno;
/**
     * 业务段值
     */
    private String tno;
/**
     * 考核币种（虚拟组合用）
     */
    private String vCurno;
/**
     * 计划类型
     */
    private String planType;
/**
     * 投资管理费率
     */
    private Double investFeeRate;
/**
     * 投资经理名
     */
    private String investManagerName;
/**
     * 回报类型：1相对回报，2绝对回报
     */
    private String returnType;
/**
     * 构成类型：1单纯构成，2复合构成
     */
    private String structureType;
/**
     * 组合标识：1委外组合
     */
    private String momFlag;
/**
     * IAP创建人
     */
    private String createdByIap;
/**
     * IAP创建时间
     */
    private Date dateCreatedIap;
/**
     * IAP修改人
     */
    private String updatedByIap;
/**
     * IAP修改时间
     */
    private Date dateUpdatedIap;
/**
     * 来源系统：资管idw；养老险egis；寿险dms；寿险ncms
     */
    private String sourceSys;
/**
     * 上游创建人
     */
    private String createdByOrg;
/**
     * 上游创建时间
     */
    private Date dateCreatedOrg;
/**
     * 上游修改人
     */
    private String updatedByOrg;
/**
     * 上游修改时间
     */
    private Date dateUpdatedOrg;
/**
     * 资管上游创建时间
     */
    private Date dateCreatedOrgs;
/**
     * 资管上游修改人
     */
    private String updatedByOrgs;
/**
     * 资管上游修改时间
     */
    private Date dateUpdatedOrgs;
/**
     * 期初单位净值
     */
    private Double initUnitNet;
/**
     * （废弃）收益率算法类型默认1
     */
    private String calType;
/**
     * 组合资金属性
     */
    private String capitalNatureCmb;
/**
     * 组合投资管理人
     */
    private String managerCmb;
/**
     * 基础组合群标志：1基础组合群
     */
    private String baseNodeFlag;
/**
     * 创建人
     */
    private String createdBy;
/**
     * 修改人
     */
    private String updatedBy;
/**
     * 创建时间
     */
    private Date dateCreated;
/**
     * 修改时间
     */
    private Date dateUpdated;
/**
     * 账户币种
     */
    private String cyyName;
/**
     * 账户性质
     */
    private String accNat;
/**
     * 备注
     */
    private String remark;


    public Long getIdDmsCombinationInfo() {
        return idDmsCombinationInfo;
    }

    public void setIdDmsCombinationInfo(Long idDmsCombinationInfo) {
        this.idDmsCombinationInfo = idDmsCombinationInfo;
    }

    public String getTagCode() {
        return tagCode;
    }

    public void setTagCode(String tagCode) {
        this.tagCode = tagCode;
    }

    public String getCmbno() {
        return cmbno;
    }

    public void setCmbno(String cmbno) {
        this.cmbno = cmbno;
    }

    public String getCmbName() {
        return cmbName;
    }

    public void setCmbName(String cmbName) {
        this.cmbName = cmbName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getArrangement() {
        return arrangement;
    }

    public void setArrangement(String arrangement) {
        this.arrangement = arrangement;
    }

    public String getRealmFlag() {
        return realmFlag;
    }

    public void setRealmFlag(String realmFlag) {
        this.realmFlag = realmFlag;
    }

    public String getEnglishName() {
        return englishName;
    }

    public void setEnglishName(String englishName) {
        this.englishName = englishName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCmbType() {
        return cmbType;
    }

    public void setCmbType(String cmbType) {
        this.cmbType = cmbType;
    }

    public String getCompanyNo() {
        return companyNo;
    }

    public void setCompanyNo(String companyNo) {
        this.companyNo = companyNo;
    }

    public String getSeriesType() {
        return seriesType;
    }

    public void setSeriesType(String seriesType) {
        this.seriesType = seriesType;
    }

    public String getCmbFinancialType() {
        return cmbFinancialType;
    }

    public void setCmbFinancialType(String cmbFinancialType) {
        this.cmbFinancialType = cmbFinancialType;
    }

    public String getRankGroupId() {
        return rankGroupId;
    }

    public void setRankGroupId(String rankGroupId) {
        this.rankGroupId = rankGroupId;
    }

    public String getInvestType() {
        return investType;
    }

    public void setInvestType(String investType) {
        this.investType = investType;
    }

    public String getDcmbType() {
        return dcmbType;
    }

    public void setDcmbType(String dcmbType) {
        this.dcmbType = dcmbType;
    }

    public Date getDateStart() {
        return dateStart;
    }

    public void setDateStart(Date dateStart) {
        this.dateStart = dateStart;
    }

    public Date getDateEnd() {
        return dateEnd;
    }

    public void setDateEnd(Date dateEnd) {
        this.dateEnd = dateEnd;
    }

    public Date getDateStartRank() {
        return dateStartRank;
    }

    public void setDateStartRank(Date dateStartRank) {
        this.dateStartRank = dateStartRank;
    }

    public Date getDateFund() {
        return dateFund;
    }

    public void setDateFund(Date dateFund) {
        this.dateFund = dateFund;
    }

    public String getAnnuityType() {
        return annuityType;
    }

    public void setAnnuityType(String annuityType) {
        this.annuityType = annuityType;
    }

    public String getDno() {
        return dno;
    }

    public void setDno(String dno) {
        this.dno = dno;
    }

    public String getTno() {
        return tno;
    }

    public void setTno(String tno) {
        this.tno = tno;
    }

    public String getVCurno() {
        return vCurno;
    }

    public void setVCurno(String vCurno) {
        this.vCurno = vCurno;
    }

    public String getPlanType() {
        return planType;
    }

    public void setPlanType(String planType) {
        this.planType = planType;
    }

    public Double getInvestFeeRate() {
        return investFeeRate;
    }

    public void setInvestFeeRate(Double investFeeRate) {
        this.investFeeRate = investFeeRate;
    }

    public String getInvestManagerName() {
        return investManagerName;
    }

    public void setInvestManagerName(String investManagerName) {
        this.investManagerName = investManagerName;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }

    public String getStructureType() {
        return structureType;
    }

    public void setStructureType(String structureType) {
        this.structureType = structureType;
    }

    public String getMomFlag() {
        return momFlag;
    }

    public void setMomFlag(String momFlag) {
        this.momFlag = momFlag;
    }

    public String getCreatedByIap() {
        return createdByIap;
    }

    public void setCreatedByIap(String createdByIap) {
        this.createdByIap = createdByIap;
    }

    public Date getDateCreatedIap() {
        return dateCreatedIap;
    }

    public void setDateCreatedIap(Date dateCreatedIap) {
        this.dateCreatedIap = dateCreatedIap;
    }

    public String getUpdatedByIap() {
        return updatedByIap;
    }

    public void setUpdatedByIap(String updatedByIap) {
        this.updatedByIap = updatedByIap;
    }

    public Date getDateUpdatedIap() {
        return dateUpdatedIap;
    }

    public void setDateUpdatedIap(Date dateUpdatedIap) {
        this.dateUpdatedIap = dateUpdatedIap;
    }

    public String getSourceSys() {
        return sourceSys;
    }

    public void setSourceSys(String sourceSys) {
        this.sourceSys = sourceSys;
    }

    public String getCreatedByOrg() {
        return createdByOrg;
    }

    public void setCreatedByOrg(String createdByOrg) {
        this.createdByOrg = createdByOrg;
    }

    public Date getDateCreatedOrg() {
        return dateCreatedOrg;
    }

    public void setDateCreatedOrg(Date dateCreatedOrg) {
        this.dateCreatedOrg = dateCreatedOrg;
    }

    public String getUpdatedByOrg() {
        return updatedByOrg;
    }

    public void setUpdatedByOrg(String updatedByOrg) {
        this.updatedByOrg = updatedByOrg;
    }

    public Date getDateUpdatedOrg() {
        return dateUpdatedOrg;
    }

    public void setDateUpdatedOrg(Date dateUpdatedOrg) {
        this.dateUpdatedOrg = dateUpdatedOrg;
    }

    public Date getDateCreatedOrgs() {
        return dateCreatedOrgs;
    }

    public void setDateCreatedOrgs(Date dateCreatedOrgs) {
        this.dateCreatedOrgs = dateCreatedOrgs;
    }

    public String getUpdatedByOrgs() {
        return updatedByOrgs;
    }

    public void setUpdatedByOrgs(String updatedByOrgs) {
        this.updatedByOrgs = updatedByOrgs;
    }

    public Date getDateUpdatedOrgs() {
        return dateUpdatedOrgs;
    }

    public void setDateUpdatedOrgs(Date dateUpdatedOrgs) {
        this.dateUpdatedOrgs = dateUpdatedOrgs;
    }

    public Double getInitUnitNet() {
        return initUnitNet;
    }

    public void setInitUnitNet(Double initUnitNet) {
        this.initUnitNet = initUnitNet;
    }

    public String getCalType() {
        return calType;
    }

    public void setCalType(String calType) {
        this.calType = calType;
    }

    public String getCapitalNatureCmb() {
        return capitalNatureCmb;
    }

    public void setCapitalNatureCmb(String capitalNatureCmb) {
        this.capitalNatureCmb = capitalNatureCmb;
    }

    public String getManagerCmb() {
        return managerCmb;
    }

    public void setManagerCmb(String managerCmb) {
        this.managerCmb = managerCmb;
    }

    public String getBaseNodeFlag() {
        return baseNodeFlag;
    }

    public void setBaseNodeFlag(String baseNodeFlag) {
        this.baseNodeFlag = baseNodeFlag;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Date dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Date getDateUpdated() {
        return dateUpdated;
    }

    public void setDateUpdated(Date dateUpdated) {
        this.dateUpdated = dateUpdated;
    }

    public String getCyyName() {
        return cyyName;
    }

    public void setCyyName(String cyyName) {
        this.cyyName = cyyName;
    }

    public String getAccNat() {
        return accNat;
    }

    public void setAccNat(String accNat) {
        this.accNat = accNat;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}

