/**
 * 城市补充条款（结构化、带来源）：公积金贷款最高额度 / 失业金标准。
 *
 * 纪律：
 * - 只收录已对照官方原文的数值；没核到的城市保持 `undefined`，原生端明确显示「未收录」并给官方入口与热线，不猜数。
 * - 广东 21 市失业金标准由 `export-android-native-data.ts` 按《广东省失业保险条例》第十九条
 *   （领取地最低工资标准 × 90%）与该市已核验的最低工资规则推导，并同时附上两份官方来源。
 * - 公积金贷款为阶段性政策，数值可能调整；每条都带 verifiedAt 与官方原文链接，办理前以当地中心为准。
 */

export interface BenefitSource {
  title: string
  url: string
  issuedBy: string
  date: string
  docNo?: string
}

export interface HousingFundRule {
  /** 单缴存人最高贷款额度（万元） */
  singleMax: number
  /** 双缴存人 / 家庭最高贷款额度（万元） */
  familyMax: number
  /** 最低首付比例（%，官方未写则省略） */
  minDownPaymentPct?: number
  /** 口径说明：是否含上浮、有效期、人才/多子女等例外 */
  note: string
  verifiedAt: string
  sources: BenefitSource[]
}

export interface CityBenefit {
  housingFund?: HousingFundRule
}

/** 广东省失业保险条例（2025-01-12 施行版）：第十九条 按最低工资标准的 90% 按月计发。 */
export const GD_UNEMPLOYMENT_SOURCE: BenefitSource = {
  title: '广东省失业保险条例（第十九条：按最低工资标准百分之九十按月计发）',
  url: 'https://hrss.gd.gov.cn/ztzl/yshj/shbz/content/mpost_4670427.html',
  issuedBy: '广东省人力资源和社会保障厅',
  date: '2025-02-19',
}

export const CITY_BENEFITS: Record<string, CityBenefit> = {
  guangzhou: {
    housingFund: {
      singleMax: 100,
      familyMax: 200,
      minDownPaymentPct: 20,
      note: '基础额度一人 100 万、两人及以上共同申请 200 万；育儿家庭（一孩 +10% / 二孩 +40% / 三孩及以上 +50%）与绿色建筑/装配式/「好房子」上浮可叠加，最高上浮 80%，即一人最高 180 万、两人及以上最高 360 万。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '广州住房公积金管理中心关于调整住房公积金贷款政策的通知',
        url: 'https://www.gz.gov.cn/gzzcwjk/gzdata/content/mpost_10796723.html',
        issuedBy: '广州住房公积金管理中心',
        date: '2026-04-30',
      }],
    },
  },
  shenzhen: {
    housingFund: {
      singleMax: 70,
      familyMax: 130,
      note: '个人申请最高 70 万、共同申请最高 130 万；可贷额度为账户余额之和 16 倍且月还贷不超过缴存基数之和 50%。首套 +60%、初婚初育 +50%、二孩及以上 +70%（二选一）、保障房 +40%，多种情形可叠加，最高上浮 170%，个人最高 189 万、家庭最高 351 万。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '深圳市住房和建设局关于进一步优化调整本市房地产相关政策的通知（深建字〔2026〕86号）',
        url: 'https://www.sz.gov.cn/cn/xxgk/zfxxgj/tzgg/content/post_12759894.html',
        issuedBy: '深圳市住房和建设局',
        date: '2026-04-29',
        docNo: '深建字〔2026〕86号',
      }],
    },
  },
  dongguan: {
    housingFund: {
      singleMax: 150,
      familyMax: 150,
      note: '不区分首套、二套，无上浮情形最高 150 万；人才、装配式、绿色建筑、二孩及以上多子女、连续 5 年未提取公积金等情形上浮 20%（不叠加）最高 180 万；配售型保障房上浮 50% 最高 225 万。2026-04-08 起施行，有效期至 2030-02-28。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '东莞市住房公积金管理中心关于提高住房公积金贷款可上浮情形最高贷款额度的通知（东公积金规〔2026〕1号）',
        url: 'https://dggjj.dg.gov.cn/zwgk/zfxxgkml/qt/tzgg/content/post_4521654.html',
        issuedBy: '东莞市住房公积金管理中心',
        date: '2026-03-31',
        docNo: '东公积金规〔2026〕1号',
      }],
    },
  },
  foshan: {
    housingFund: {
      singleMax: 70,
      familyMax: 120,
      minDownPaymentPct: 20,
      note: '按缴存时间分档（首套）：12≤缴存<24 月 单人 50 万/家庭 80 万；24≤缴存<36 月 60/100；≥36 月 70/120。二套对应档为 40/60、50/80、60/100。首付不低于 20%；绿色建筑（一星级及以上）、装配式、二孩及以上、以旧换新等可上浮 20%。2026-06-01 起施行。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '佛山市住房公积金管理中心关于明确个人住房公积金贷款有关事项的通知（佛房金管〔2026〕18号）',
        url: 'https://www.foshan.gov.cn/gfxwj/sbmgfxwj/fsszfgjjglzx/content/post_7148831.html',
        issuedBy: '佛山市住房公积金管理中心',
        date: '2026-04-30',
        docNo: '佛房金管〔2026〕18号',
      }],
    },
  },
  zhuhai: {
    housingFund: {
      singleMax: 100,
      familyMax: 150,
      note: '单缴存职工家庭最高 100 万、双缴存职工家庭最高 150 万；多子女家庭购二套可上浮 20%，购国标二星级绿色建筑或装配式商品住房上浮 20%、三星级绿色建筑上浮 30%（不超最高限额）。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '珠海市住房和城乡建设局等六部门关于优化调整本市房地产政策措施的通知（珠建〔2026〕57号）',
        url: 'https://zjj.zhuhai.gov.cn/zjj/zwgk/tzgg/content/post_3898416.html',
        issuedBy: '珠海市住房和城乡建设局等六部门',
        date: '2026-04-20',
        docNo: '珠建〔2026〕57号',
      }],
    },
  },
  zhongshan: {
    housingFund: {
      singleMax: 80,
      familyMax: 160,
      note: '一名缴存人最高 80 万、两名或以上共同申请最高 160 万；住房套数按镇街认定（拟购房屋所在镇街无房或仅 1 套且无未结清公积金贷款可申请）；「乡村新秀」参照特聘人才 D 档可上浮最高 5 倍；商转公额度不再扣首付提取金额。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '中山市住房公积金管理中心关于优化住房公积金政策的通知',
        url: 'https://www.zs.gov.cn/zwgk/gzdt/tzgg/content/post_2610832.html',
        issuedBy: '中山市住房公积金管理中心',
        date: '2026-04-30',
      }],
    },
  },
  huizhou: {
    housingFund: {
      singleMax: 100,
      familyMax: 150,
      note: '阶段性提高额度（有效期至 2027-06-30）：首套、二套统一，个人最高 100 万、夫妻双缴存人家庭最高 150 万；II 类人才个人 120 万、家庭 170 万；商转公仍按原标准执行。',
      verifiedAt: '2026-12-28',
      sources: [{
        title: '惠州市住房公积金管理中心关于优化住房公积金使用政策的通知',
        url: 'https://hzgjj.huizhou.gov.cn/zwgk/bmwj/bmxgwj/content/mpost_5763834.html',
        issuedBy: '惠州市住房公积金管理中心',
        date: '2026-05-06',
      }],
    },
  },
}
