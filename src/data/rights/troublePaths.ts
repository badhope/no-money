import type { OfficialChannelKey } from './officialChannels'

/**
 * 「遇到麻烦怎么办」五条常见路径。
 *
 * 每条只回答：先做哪几件事、能走哪些官方渠道、时限和坑；
 * 金额测算与文书另跳补偿计算 / 情况梳理页，不在这里重复展开长文。
 */
export type TroublePathId = 'wage' | 'dismissed' | 'injury' | 'no-contract' | 'overtime'
export type TroubleCalcScene = 'wage' | 'dismiss' | 'injury' | 'overwork'

export interface TroublePath {
  id: TroublePathId
  /** 场景按钮上的短标签 */
  short: string
  /** 完整场景名 */
  label: string
  intro: string
  firstSteps: string[]
  channels: OfficialChannelKey[]
  deadline: string
  caution: string
  rightsItemId: string
  calcScene?: TroubleCalcScene
  calcLabel?: string
}

export const TROUBLE_PATHS: TroublePath[] = [
  {
    id: 'wage',
    short: '被欠薪 / 克扣',
    label: '被欠薪 / 克扣工资',
    intro: '先固定证据，再投诉或仲裁；不要只等口头承诺。',
    firstSteps: [
      '保存劳动合同或平台协议、工牌、工资条、银行流水、考勤与催薪聊天记录；截图要带时间和对方身份。',
      '算清欠薪月份与月均应发工资（把提成、加班费、补贴算进去），写成一页清单。',
      '用微信、邮件或 EMS 书面催告单位限期支付并留底；不要先签「已结清」再收部分钱。',
    ],
    channels: ['union', 'onlineMediation', 'arbitration', 'legalAid', 'gdCalc'],
    deadline: '在职期间追欠薪不受 1 年仲裁时效限制；离职后 1 年内提出。劳动监察投诉一般在违法行为发生 2 年内。',
    caution: '不要用堵门、跳楼等过激方式；先投诉 / 仲裁，保留受理回执，必要时申请法律援助。',
    rightsItemId: 'right-wage-arrears',
    calcScene: 'wage',
    calcLabel: '算欠薪',
  },
  {
    id: 'dismissed',
    short: '突然被辞退',
    label: '突然被辞退 / 逼签离职',
    intro: '先拿到书面解除通知，再谈补偿；别在慌乱里签「个人原因」。',
    firstSteps: [
      '不要签空白纸或「个人原因离职」；要求单位出具书面解除通知，写明理由和日期。',
      '保存劳动合同、工资流水、考勤、工牌、工作群通知，以及与你有关的谈话录音。',
      '正常出勤到最后一刻；交接留清单，拒绝被扣证件、工资或押金。',
    ],
    channels: ['union', 'arbitration', 'legalAid', 'gdCalc'],
    deadline: '离职后 1 年内申请仲裁；违法解除可主张 2N 赔偿金，符合条件的可主张代通知金。',
    caution: '公司口头说「明天不用来了」也要继续打卡或书面询问，避免被认定旷工；签任何协议前先看清金额和放弃权利条款。',
    rightsItemId: 'right-resignation',
    calcScene: 'dismiss',
    calcLabel: '算补偿',
  },
  {
    id: 'injury',
    short: '工伤 / 职业病',
    label: '工伤 / 职业病',
    intro: '先治疗和留证，再走工伤认定；单位不申报，个人也能在 1 年内申请。',
    firstSteps: [
      '及时就医并写明受伤经过；保存病历、诊断证明、费用票据和复查记录。',
      '尽快通知单位并要求申报工伤；单位 30 日内不申报，个人或近亲属 1 年内向人社局申请工伤认定。',
      '保存事故现场照片、排班表、同事联系方式、工牌和工作群记录；伤情稳定后申请劳动能力鉴定。',
    ],
    channels: ['union', 'arbitration', 'legalAid', 'gdCalc'],
    deadline: '单位应在事故伤害发生之日起 30 日内申请工伤认定；单位不申请，个人 1 年内申请。',
    caution: '不要先签「私了」放弃工伤认定；单位没缴工伤保险，待遇仍由单位按《工伤保险条例》标准支付。',
    rightsItemId: 'right-injury-report',
    calcScene: 'injury',
    calcLabel: '算工伤待遇',
  },
  {
    id: 'no-contract',
    short: '没签合同 / 没社保',
    label: '上班没签合同 / 不缴社保',
    intro: '先证明你在这里上过班，再要求补签、补缴；「自愿放弃社保」承诺书无效。',
    firstSteps: [
      '保存工资流水、考勤、工牌、工作群、派单或排班记录等能证明用工关系的证据。',
      '用微信或 EMS 书面要求单位补签合同、补缴社保，并保留发送记录。',
      '向 12333 / 当地劳动监察投诉；必要时可提出被迫解除并主张经济补偿，先咨询 12348。',
    ],
    channels: ['union', 'onlineMediation', 'arbitration', 'legalAid'],
    deadline: '未签书面合同二倍工资从用工满 1 个月起算，仲裁时效一般 1 年；社保补缴向社保稽核或劳动监察投诉。',
    caution: '不要签「自愿放弃社保」「挂靠第三方」文件；二倍工资有上限和时效，离职前先咨询当地口径。',
    rightsItemId: 'right-written-contract',
  },
  {
    id: 'overtime',
    short: '加班不给钱',
    label: '长期加班 / 不给加班费',
    intro: '先确认工时制，再留加班证据；不同工时制算法完全不同。',
    firstSteps: [
      '确认自己属于标准工时、综合计算工时还是不定时工时（看合同、审批文件和岗位）。',
      '保存考勤、排班表、打卡记录、加班审批、工作群任务安排和工作成果。',
      '按 21.75 天折算小时工资：工作日 150%、休息日 200%、法定节假日 300%；先书面主张，协商不成投诉或仲裁。',
    ],
    channels: ['union', 'onlineMediation', 'arbitration', 'legalAid'],
    deadline: '在职期间追劳动报酬不受 1 年时效限制；离职后 1 年内申请仲裁。',
    caution: '未经审批的自愿加班也可能主张，但需要证据证明是单位安排；考勤与工资条要尽早导出。',
    rightsItemId: 'right-overtime-pay',
    calcScene: 'overwork',
    calcLabel: '算加班费',
  },
]
