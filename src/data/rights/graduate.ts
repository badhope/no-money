/**
 * 毕业第一课：给刚毕业、第一次上班的人。
 *
 * 只做两件事：
 * 1. 用大白话讲清「该懂的」——五险一金、劳动合同、社保、医保、公积金、工资条、个税、档案与防骗；
 * 2. 把「要办的」L2 教程按 6 个阶段排好，配上 52 城本地官方入口和顺手工具。
 *
 * 不写具体金额、比例；这些必须看当地最新文件。所有可办条目的 itemId 必须真实存在于
 * RIGHTS_CATALOG，单测会逐条校验，避免页面出现点不开的死路。
 */
import { RIGHTS_CATALOG } from './catalog'

export interface GraduateLesson {
  id: string
  index: string
  tag: string
  title: string
  /** 一句话先讲清：不超两行，手机上也能一眼读完 */
  plain: string
  /** 记住这一句，比背条文有用 */
  remember: string
  /** 点开「多知道一点」才展开的补充 */
  details: string[]
  /** 对应当前页里的哪条可办教程（滚到那个阶段） */
  itemId?: string
  /** 对应本地四类官方入口中的哪一类（滚到「城市办事路口」） */
  service?: 'social' | 'medical' | 'housing' | 'employment'
}

export interface GraduateStage {
  id: string
  index: string
  short: string
  kicker: string
  title: string
  lede: string
  tip: string
  itemIds: string[]
  /** 可选的顺手工具按钮 */
  tool?: { label: string; to: string }
}

export const GRADUATE_LESSONS: GraduateLesson[] = [
  {
    id: 'lesson-five-insurances',
    index: '01',
    tag: '五险一金',
    title: '五险一金，到底是哪几样？',
    plain: '五险是养老、医疗、失业、工伤、生育保险；一金是住房公积金。养老、医疗、失业由个人和单位一起交，工伤、生育由单位交，公积金个人和单位各交一份、都进你的账户。',
    remember: '不是“扣掉就没了”：养老进个人账户，医保看病用，公积金还是你的钱。',
    details: [
      '养老保险累计缴满最低年限，退休后按月领养老金；换城市工作可以转移接续。',
      '医疗保险参保后看病按目录报销，个人账户里的钱可用于定点药店/门诊（按当地规则）。',
      '失业保险缴满条件后，非本人意愿失业可申领失业金并代缴医保。',
      '工伤保险、生育保险由单位缴费，个人一般不扣；工伤保险覆盖工作时间和上下班途中符合条件的事故。',
      '各地缴费比例、缴费基数（按你的工资档）不同，以当地最新文件和工资条为准。',
    ],
    itemId: 'right-grad-social',
    service: 'social',
  },
  {
    id: 'lesson-contract',
    index: '02',
    tag: '劳动合同',
    title: '签劳动合同：签字前必须看清的 4 件事',
    plain: '岗位和工作地点、工资怎么算和哪天发、合同期限和试用期、社保和公积金怎么交。口头承诺不算数，写进合同才算。',
    remember: '空白合同不签、只签一份不签、扣押身份证/毕业证不签；自己一定留一份原件或照片。',
    details: [
      '建立劳动关系应当订立书面劳动合同，单位应当自用工之日起一个月内与你签订。',
      '试用期包含在劳动合同期限内：合同 3 个月以上不满 1 年最多 1 个月，1 年以上不满 3 年最多 2 个月，3 年以上或无固定期限最多 6 个月；同一单位同一人只能约定一次试用期。',
      '试用期工资不得低于本单位同岗位最低档工资或合同约定工资的 80%，且不得低于当地最低工资。',
      '三方协议是就业意向，报到后仍要签劳动合同；服务期、违约金、竞业限制条款要逐条看懂再签。',
    ],
    itemId: 'right-grad-contract',
  },
  {
    id: 'lesson-social-timing',
    index: '03',
    tag: '社保',
    title: '社保什么时候开始交？试用期也要交吗？',
    plain: '要。单位应当自用工之日起 30 日内为你办理社保登记；试用期是劳动合同的一部分，不是“转正才交”的理由。',
    remember: '入职第 2 个月就去查一次缴费记录；没记录就让单位补，别签“自愿放弃社保”。',
    details: [
      '查记录：国家社会保险公共服务平台、掌上12333、当地人社 APP 都能查养老、医疗、失业等缴费月份。',
      '单位漏缴：先和 HR 核对工资条与参保记录，要求补缴；沟通不成打 12333 或向当地社保经办机构反映。',
      '“自愿放弃社保”的约定通常无效，也保护不了你：出了工伤、生病住院时没有参保，损失要自己扛。',
      '电子社保卡可在掌上12333、国家社会保险公共服务平台或微信/支付宝申领，查记录、就医都方便。',
    ],
    itemId: 'right-grad-social',
    service: 'social',
  },
  {
    id: 'lesson-medical',
    index: '04',
    tag: '医保',
    title: '医保怎么用？先领医保电子凭证',
    plain: '参保后看病去定点医院，刷社保卡或医保电子凭证直接结算；自己只付报销后剩下的那部分。',
    remember: '医保电子凭证在国家医保服务平台 APP、微信、支付宝都能领；异地就医先备案。',
    details: [
      '社保卡金融账户和医保账户不是一回事：看病用医保功能，金融账户用来收养老金、补贴等。',
      '换工作医保断缴可能影响报销待遇，尽量接上；断缴后补缴能否追溯报销，按当地规则。',
      '异地就医备案：在国家医保服务平台 APP 或当地医保 APP 办，备案后可在异地定点医院直接结算。',
      '医保个人账户不能提现，别找“医保套现”；各地报销目录、起付线和比例不同，看当地医保局公告。',
    ],
    itemId: 'right-grad-medical',
    service: 'medical',
  },
  {
    id: 'lesson-housing-fund',
    index: '05',
    tag: '公积金',
    title: '公积金不是白扣，单位还会给你交一份',
    plain: '你交多少，单位一般也按同比例给你交多少，两笔都进你的个人公积金账户；租房、买房、装修等符合条件可以提取或贷款。',
    remember: '问清单位有没有给你开公积金账户；租房提取先查当地额度和材料，打 12329。',
    details: [
      '单位录用职工后应按规定办理公积金缴存登记；工资条上能看到个人扣款，账户里还有单位配的那一份。',
      '租房提取通常要身份证、本人银行卡、租赁合同或租金发票，按当地限额申请。',
      '购房、建房、翻建、大修、装修自住住房、物业费等按当地政策可提取；公积金贷款利率通常低于商业贷款。',
      '不要找收费代办；先打 12329 或走当地公积金 APP/小程序查资格和材料。',
    ],
    itemId: 'right-housing-fund',
    service: 'housing',
  },
  {
    id: 'lesson-paycheck',
    index: '06',
    tag: '工资条',
    title: '工资条上的“应发”和“到手”差在哪？',
    plain: '应发是你挣的工资；到手 = 应发 − 个人交的社保 − 个人交的公积金 − 预扣个税。单位交的那部分社保不扣你工资。',
    remember: '每次发工资后对三样：应发工资、社保公积金扣款、个税；看不懂就把工资条留好再问 HR。',
    details: [
      '社保和公积金个人扣款按工资档申报，不是 HR 随口定；拿到第一个月工资条就核对基数和金额。',
      '个税由单位按月预扣预缴，次年 3–6 月汇算多退少补；可在“个人所得税”APP 查收入纳税明细。',
      '发现少发、乱扣：保留工资条、银行流水、考勤和绩效记录，先书面问 HR，协商不成打 12333 或申请劳动仲裁。',
      '可用本站「工资条算到手」把税前工资、五险一金和个税拆开看，别只凭感觉觉得被扣多了。',
    ],
    itemId: 'right-grad-paycheck',
  },
  {
    id: 'lesson-tax-app',
    index: '07',
    tag: '个税',
    title: '个人所得税 App：租房、继续教育都能填',
    plain: '入职后下载“个人所得税”APP，查收入纳税明细；租房、继续教育、赡养老人等专项附加扣除按实际填报，次年汇算可能退税。',
    remember: '只填真实情况，不要买“代填退税”；住房租金和房贷利息不能同时扣。',
    details: [
      '每年 12 月确认次年专项附加扣除信息；次年 3 月 1 日–6 月 30 日办理年度汇算。',
      '住房租金需要租赁合同和租金支付记录；继续教育分学历（学位）继续教育和职业资格继续教育，按现行规定填报。',
      '如果发现单位“冒用”你的身份申报收入，可在 APP 内申诉，并联系 12366 税务热线。',
      '具体扣除标准、条件以现行规定和 APP 提示为准；不要相信收费代填、包退税。',
    ],
    itemId: 'right-grad-tax-app',
  },
  {
    id: 'lesson-archive',
    index: '08',
    tag: '档案与防骗',
    title: '毕业档案、三方协议、收费培训怎么看紧？',
    plain: '档案按学校就业中心通知转递，不能自己拆封；三方协议是就业意向，报到后仍要签劳动合同。任何“内推费、培训贷、押金”先停下来。',
    remember: '查公司用国家企业信用信息公示系统；交钱前问一句“为什么正规招聘要我先付钱？”',
    details: [
      '毕业去向登记、档案转递地址按学校通知确认；档案一般转到单位或公共就业人才服务机构，不能个人保管或拆封。',
      '离校后 1–2 个月向接收单位/人才中心确认档案是否收到；党团关系转接按学校通知在系统里办。',
      '应届生身份、就业补贴、见习补贴、落户和基层项目以当地人社/招考公告为准，不要信“付费保留应届生身份”。',
      '遇到收费内推、培训贷、押金：保留聊天记录、转账凭证和招聘页面，打 12345/12333 投诉。',
    ],
    itemId: 'right-grad-archive',
    service: 'employment',
  },
]

export const GRADUATE_STAGES: GraduateStage[] = [
  {
    id: 'leave',
    index: '01',
    short: '离校前',
    kicker: '离校前',
    title: '档案和去向，先落稳',
    lede: '毕业前把档案转递去向、毕业去向登记和证件扫描件确认好，别等到入职后才发现档案“没地方去”。',
    tip: '档案不能自己拆封，也不要自己拿着；去向登记按学校就业中心通知办。',
    itemIds: ['right-grad-archive'],
  },
  {
    id: 'sign',
    index: '02',
    short: '签合同',
    kicker: '找工作 / 签合同',
    title: '合同和试用期，签字前看清',
    lede: '先查公司、再看合同：岗位、工资、试用期、社保条款写清楚再签；空白合同和收费入职直接拒绝。',
    tip: '试用期包含在劳动合同里，也要交社保；“转正再交”不合规。',
    itemIds: ['right-grad-contract', 'right-probation'],
  },
  {
    id: 'onboard',
    index: '03',
    short: '入职头月',
    kicker: '入职头一个月',
    title: '社保、医保、公积金，一样样办齐',
    lede: '入职 30 天内单位应办社保登记；你自己要申领社保卡/医保电子凭证，并确认公积金账户开立。',
    tip: '入职第 2 个月查一次社保缴费记录；没记录就找 HR 核对或打 12333。',
    itemIds: ['right-grad-social', 'right-grad-medical', 'right-housing-fund'],
  },
  {
    id: 'pay',
    index: '04',
    short: '第一笔工资',
    kicker: '第一笔工资',
    title: '工资条和个税，看明白再签字',
    lede: '核对“应发—社保公积金—个税—到手”，在个税 App 填好专项附加扣除，别让该退的税睡过去。',
    tip: '到手少不一定是被坑：先看社保、公积金、个税扣了多少；对不上再留证据问。',
    itemIds: ['right-grad-paycheck', 'right-grad-tax-app'],
    tool: { label: '把工资条算成到手', to: '/employee' },
  },
  {
    id: 'settle',
    index: '05',
    short: '安顿下来',
    kicker: '安顿下来',
    title: '补贴和证书，能领的先查本地目录',
    lede: '高校毕业生就业补贴、见习补贴、技能提升补贴各地不同，先查本城人社目录，收费代办一律不信。',
    tip: '补贴不是“人人都有”，先打 12333 问本城条件，再准备材料。',
    itemIds: ['right-new-grad', 'right-vocational-subsidy'],
  },
  {
    id: 'change',
    index: '06',
    short: '换工作 / 维权',
    kicker: '换工作 / 遇到麻烦',
    title: '社保转移、失业金、欠薪维权',
    lede: '换城市先在新城市参保再转关系；被欠薪、被辞退先留证据，再走监察、仲裁或法律援助。',
    tip: '离职前把合同、工资条、考勤、工作沟通记录备份好；劳动仲裁一般免费，时效通常 1 年。',
    itemIds: ['right-social-transfer', 'right-unemployment-claim', 'right-wage-arrears'],
    tool: { label: '遇到麻烦：打开维权准备单', to: '/rights?tab=prep' },
  },
]

/** 本页会展示的全部可办条目（顺序按阶段去重）。 */
export const GRADUATE_ITEM_IDS: string[] = Array.from(
  new Set(GRADUATE_STAGES.flatMap((stage) => stage.itemIds)),
)

export const GRADUATE_ITEMS = GRADUATE_ITEM_IDS
  .map((id) => RIGHTS_CATALOG.find((item) => item.id === id))
  .filter((item): item is NonNullable<typeof item> => Boolean(item))

/** 全国通用官方路口：不在本地官网里迷路时用。 */
export const GRADUATE_NATIONAL_LINKS: Array<{ name: string; url: string; for: string }> = [
  { name: '国家社会保险公共服务平台', url: 'https://si.12333.gov.cn/', for: '查社保记录、关系转移、社保卡' },
  { name: '国家医保服务平台', url: 'https://www.nhsa.gov.cn/', for: '查医保、医保电子凭证、异地就医备案' },
  { name: '国家大学生就业服务平台', url: 'https://www.ncss.cn/', for: '毕业去向登记、岗位与就业政策' },
  { name: '学信网', url: 'https://www.chsi.com.cn/', for: '学历/学籍查询、电子注册备案表' },
  { name: '国家企业信用信息公示系统', url: 'https://www.gsxt.gov.cn/', for: '签合同前查招聘公司' },
  { name: '国家税务总局', url: 'https://www.chinatax.gov.cn/', for: '个税政策、个人所得税 APP 入口' },
]

export const GRADUATE_HOTLINES: string[] = [
  '12333 人社',
  '12393 医保',
  '12329 公积金',
  '12366 税务',
  '12348 法律援助',
  '12351 工会',
]

export const GRADUATE_TOOLS: Array<{ title: string; desc: string; cta: string; to: string }> = [
  {
    title: '工资条算到手',
    desc: '输入税前工资、五险一金和专项扣除，看看第一份工资对不对。',
    cta: '去算一算',
    to: '/employee',
  },
  {
    title: '税务对照与养老规划',
    desc: '工资/劳务个税对照，顺手估一下养老金要交多少年。',
    cta: '打开算一算',
    to: '/planning',
  },
  {
    title: '维权准备单',
    desc: '欠薪、试用期辞退、不交社保：3 分钟生成能打印的准备单。',
    cta: '去准备',
    to: '/rights?tab=prep',
  },
  {
    title: '全部可办教程',
    desc: '按入职、社保、医保、公积金分类的 L2 教程，每条都有材料、步骤和入口。',
    cta: '看全部教程',
    to: '/guides',
  },
]

export function graduateStageOfItem(itemId: string): GraduateStage | undefined {
  return GRADUATE_STAGES.find((stage) => stage.itemIds.includes(itemId))
}

export function graduateItemsOfStage(stage: GraduateStage): NonNullable<(typeof GRADUATE_ITEMS)[number]>[] {
  return stage.itemIds
    .map((id) => GRADUATE_ITEMS.find((item) => item.id === id))
    .filter((item): item is NonNullable<typeof item> => Boolean(item))
}

/** 毕业第一课「常见追问」：比常识卡再细一层的条件、例外和办理顺序。 */
export const GRADUATE_FAQS: { q: string; a: string }[] = [
  {
    q: '三方协议签了不想去，要赔违约金吗？',
    a: '三方就业协议是就业意向，违约金看协议怎么约定；一般以实际损失为基础，约定过高可以请求调整。报到后建立劳动关系按劳动合同法处理。签之前看清违约金、服务期条款；有争议先问学校就业中心或打 12348 咨询。',
  },
  {
    q: '试用期被辞退怎么办？',
    a: '试用期不是“随便辞退”：单位要说明你不符合录用条件的理由，并拿出考核标准、考勤或工作事实作依据。保留合同、考勤、工作成果和沟通记录；要求书面解除通知；协商不成 1 年内申请劳动仲裁（一般免费）。',
  },
  {
    q: '公司说“转正再交社保”，怎么办？',
    a: '不合规。单位应当自用工之日起 30 日内办理社保登记，试用期包含在劳动合同里也要交。先保留合同、工资条和聊天记录；书面要求 HR 补缴，不处理就打 12333 或向当地社保经办反映。',
  },
  {
    q: '毕业档案能自己拿吗？',
    a: '不能自己拆封，也不要长期自己拿着。档案由学校按毕业去向转递到单位或公共就业人才服务机构；离校后 1–2 个月向接收单位查是否收到。转递地址按学校就业指导中心通知填，收费“包转档”不要找。',
  },
  {
    q: '第一份工作想辞职，要注意什么？',
    a: '试用期提前 3 日、转正后提前 30 日书面通知，保留送达记录；结清工资、未休年假和报销，要求解除劳动合同证明。换城市先在新城市参保再转社保；被迫解除（欠薪、不交社保）先固定证据并写清理由，别随手签“个人原因”。',
  },
  {
    q: '刚毕业租房，怎么防中介/房东坑押金？',
    a: '先核对房东身份证和房产证/授权委托，签约前确认对方有权出租；合同写清租金、押金金额与退还条件、水电物业承担、维修责任和退租提前通知。押金要收据和转账备注，别向个人交“看房费/定金”。有纠纷打 12345 或 12348。',
  },
]
