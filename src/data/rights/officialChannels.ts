/**
 * 劳动争议官方渠道（2026-12-26 核对）。
 *
 * 只放已核实可访问的官方入口；地方仲裁委不硬编链接，留给 12333 / 当地人社官网查地址。
 */
export interface OfficialChannel {
  key: string
  name: string
  how: string
  url?: string
  phone?: string
  app?: string
}

export type OfficialChannelKey = 'union' | 'onlineMediation' | 'arbitration' | 'legalAid' | 'gdCalc'

export const OFFICIAL_CHANNELS: Record<OfficialChannelKey, OfficialChannel> = {
  union: {
    key: 'union',
    name: '全国工会职工争议调解服务平台',
    how: '在线申请劳动争议调解或法律援助；2026-11-16 全国上线，不限工会会员',
    url: 'https://web.zytjfw.12351.cn/',
    phone: '12351',
    app: '职工之家 App',
  },
  onlineMediation: {
    key: 'onlineMediation',
    name: '全国人社政务服务平台 · 劳动人事争议调解',
    how: '进入「劳动关系 → 劳动人事争议调解申请」；也可在 12333 App / 电子社保卡小程序搜「劳动人事争议调解申请」',
    url: 'https://www.12333.gov.cn/',
    phone: '12333',
  },
  arbitration: {
    key: 'arbitration',
    name: '当地劳动人事争议仲裁委员会',
    how: '协商 / 调解不成，向劳动合同履行地或单位所在地仲裁委申请；仲裁不收费，一般时效 1 年',
  },
  legalAid: {
    key: 'legalAid',
    name: '12348 公共法律服务热线',
    how: '免费法律咨询；符合条件的可申请法律援助，农民工讨薪 / 工伤可走绿色通道',
    url: 'https://www.12348.gov.cn/',
    phone: '12348',
  },
  gdCalc: {
    key: 'gdCalc',
    name: '广东劳动维权计算器',
    how: '广东高院 × 省人社厅官方工具，可复核加班工资、未休年休假、经济补偿、工伤待遇等 7 项',
    url: 'https://ggfw.hrss.gd.gov.cn/LWPQ/#/wssqzc/',
    app: '粤省事 / 粤公正小程序',
  },
}
