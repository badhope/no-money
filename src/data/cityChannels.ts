/**
 * 29 城深核：社保、医保、公积金、就业服务的本地官方入口（广东 21 市全覆盖 + 北京/上海/成都/重庆/武汉/西安/郑州/杭州）。
 *
 * 为什么单独一层：省级入口只能告诉用户「去省里办」，但多数人实际要落在
 * 市级人社/医保/公积金中心。这里只放**官网首页或栏目页**，不放具体办件深链：
 * 具体入口会随网站改版失效，而首页不会。
 *
 * 内容纪律：
 * - 不写城市级金额、缴费基数、报销比例；这些必须看当地最新文件。
 * - 只收录实际核到官方域名的 29 城（广东 21 市于 2026-12-25 补齐）；其余城市回退省级入口。
 * - 同一城市人社与就业服务可能是同一官网，但必须明确告诉用户站内去哪里找。
 * - 成都等站点对机房 IP 可能返回 412，手机浏览器可正常访问；不因此改成非官方链接。
 */

import { provinceOf } from './provinces'
import { channelOf } from './provinceChannels'

export type CityServiceKey = 'social' | 'medical' | 'housing' | 'employment'

export const CITY_SERVICE_LABELS: Record<CityServiceKey, string> = {
  social: '社会保险',
  medical: '医疗保险',
  housing: '住房公积金',
  employment: '就业服务',
}

export const CITY_SERVICE_ORDER: CityServiceKey[] = ['social', 'medical', 'housing', 'employment']

export interface CityServiceLink {
  /** 官方机构名 */
  name: string
  /** 官网首页/栏目页；不放具体文件 */
  url: string
  /** 站内怎么找，减少用户在官网里迷路 */
  note?: string
}

export type ServiceChannelLevel = 'city' | 'province'

/** 统一后的办事入口：市级深核优先，未收录城市回退省级；UI 只认这一种结构。 */
export interface ResolvedServiceChannel {
  level: ServiceChannelLevel
  /** 城市名（未收录时仍保留用户所选城市，便于说明） */
  city: string | null
  /** 展示名：城市名或「广东省省级入口」 */
  label: string
  province: string
  lastVerified?: string
  hotlines: string
  /** 省级政务平台名称/地址（仅省级回退时有，市级入口不硬造） */
  portalName?: string
  portalUrl?: string
  services: Record<CityServiceKey, CityServiceLink>
}

export interface CityChannel {
  /** 城市 id，与 CITY_REGISTRY.value 一致 */
  city: string
  /** 城市显示名 */
  label: string
  /** 省级行政区短名 */
  province: string
  /** 四类本地官方入口 */
  services: Record<CityServiceKey, CityServiceLink>
  /** 本地/全国统一热线，多个用「/」分隔 */
  hotlines: string
  /** 核验日期（YYYY-MM-DD） */
  lastVerified: string
}

/**
 * 29 城：广东 21 市全覆盖（广州 / 深圳 / 东莞 / 珠海 / 汕头 / 佛山 / 韶关 / 河源 / 梅州 /
 * 惠州 / 汕尾 / 江门 / 阳江 / 湛江 / 茂名 / 肇庆 / 清远 / 中山 / 潮州 / 揭阳 / 云浮）
 * + 北京 / 上海 / 成都 / 重庆 / 武汉 / 西安 / 郑州 / 杭州。不是全国所有城市都已深核。
 */
export const CITY_CHANNELS: CityChannel[] = [
  {
    city: 'beijing',
    label: '北京',
    province: '北京',
    services: {
      social: { name: '北京市人力资源和社会保障局', url: 'https://rsj.beijing.gov.cn/', note: '站内「个人服务 / 社会保险」' },
      medical: { name: '北京市医疗保障局', url: 'https://ybj.beijing.gov.cn/', note: '站内「医保服务 / 个人办事」' },
      housing: { name: '北京住房公积金管理中心', url: 'https://gjj.beijing.gov.cn/', note: '个人网上业务平台 / 公积金 APP' },
      employment: { name: '北京市人社局就业创业服务', url: 'https://rsj.beijing.gov.cn/', note: '站内「就业创业」栏目' },
    },
    hotlines: '12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'shanghai',
    label: '上海',
    province: '上海',
    services: {
      social: { name: '上海市人力资源和社会保障局', url: 'https://rsj.sh.gov.cn/', note: '随申办 → 社保 / 灵活就业参保' },
      medical: { name: '上海市医疗保障局', url: 'https://ybj.sh.gov.cn/', note: '随申办 → 医保 / 医保服务' },
      housing: { name: '上海住房公积金网', url: 'https://www.shzfgjj.cn/', note: '个人网上业务 / 公积金查询' },
      employment: { name: '上海市人社局「乐业上海」', url: 'https://rsj.sh.gov.cn/', note: '站内「乐业上海」栏目' },
    },
    hotlines: '12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'guangzhou',
    label: '广州',
    province: '广东',
    services: {
      social: { name: '广州市人力资源和社会保障局', url: 'https://rsj.gz.gov.cn/', note: '站内「灵活就业人员社会保险」' },
      medical: { name: '广州市医疗保障局', url: 'https://www.gz.gov.cn/gzsylbzj/', note: '广州市政府门户 → 市医保局专页' },
      housing: { name: '广州住房公积金管理中心', url: 'https://gjj.gz.gov.cn/', note: '网上办事 / 提取审批 / 贷款' },
      employment: { name: '广州市人社局就业服务', url: 'https://rsj.gz.gov.cn/', note: '站内「就业服务 / 公共就业」' },
    },
    hotlines: '12345 / 12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'shenzhen',
    label: '深圳',
    province: '广东',
    services: {
      social: { name: '深圳市人力资源和社会保障局', url: 'https://hrss.sz.gov.cn/', note: '站内「社保服务 / 个人服务」' },
      medical: { name: '深圳市医疗保障局', url: 'https://hsa.sz.gov.cn/', note: '站内「医保服务 / 个人办事」' },
      housing: { name: '深圳市住房公积金管理中心', url: 'https://zjj.sz.gov.cn/ztfw/zfgjj/', note: '深圳市住建局 → 住房公积金服务' },
      employment: { name: '深圳市人社局就业服务', url: 'https://hrss.sz.gov.cn/', note: '站内「就业创业 / 公共就业服务」' },
    },
    hotlines: '12333 / 12345 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'chengdu',
    label: '成都',
    province: '四川',
    services: {
      social: { name: '成都市人力资源和社会保障局', url: 'https://cdhrss.chengdu.gov.cn/', note: '「蓉e人社」网上服务大厅' },
      medical: { name: '成都市医疗保障局', url: 'https://cdyb.chengdu.gov.cn/ylbzj/', note: '站内「政务服务 / 办理事项资料」' },
      housing: { name: '成都住房公积金管理中心', url: 'https://cdzfgjj.chengdu.gov.cn/', note: '官网 / 成都住房公积金 APP / 小程序' },
      employment: { name: '成都市人社局就业网上经办', url: 'https://cdhrss.chengdu.gov.cn/', note: '站内「个人就业网上经办」' },
    },
    hotlines: '12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'chongqing',
    label: '重庆',
    province: '重庆',
    services: {
      social: { name: '重庆市人力资源和社会保障局', url: 'https://rlsbj.cq.gov.cn/', note: '站内「办理社保 / 个人服务」' },
      medical: { name: '重庆市医疗保障局', url: 'https://ylbzj.cq.gov.cn/', note: '站内「医保服务 / 个人办事」' },
      housing: { name: '重庆市住房公积金管理中心', url: 'https://www.cqgjj.cn/', note: '网上服务大厅 / 公积金查询' },
      employment: { name: '重庆市人社局就业服务', url: 'https://rlsbj.cq.gov.cn/', note: '站内「就业创业 / 就业服务」' },
    },
    hotlines: '023-12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'wuhan',
    label: '武汉',
    province: '湖北',
    services: {
      social: { name: '武汉市人力资源和社会保障局', url: 'https://rsj.wuhan.gov.cn/', note: '站内「办事服务 / 社保」' },
      medical: { name: '武汉市医疗保障局', url: 'https://ybj.wuhan.gov.cn/', note: '站内「医保服务 / 个人办事」' },
      housing: { name: '武汉住房公积金管理中心', url: 'https://gjj.wuhan.gov.cn/', note: '站内「办事服务 / 提取 / 贷款」' },
      employment: { name: '武汉市人社局就业服务', url: 'https://rsj.wuhan.gov.cn/', note: '站内「就业创业 / 技能提升补贴」' },
    },
    hotlines: '027-12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'xian',
    label: '西安',
    province: '陕西',
    services: {
      social: { name: '西安市人力资源和社会保障局', url: 'http://xahrss.xa.gov.cn/', note: '站内「社会保险 / 个人服务」' },
      medical: { name: '西安市医疗保障局', url: 'http://ybj.xa.gov.cn/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '西安住房公积金管理中心', url: 'http://zfgjj.xa.gov.cn/', note: '公积金查询 / 办事指南' },
      employment: { name: '西安市人社局就业服务', url: 'http://xahrss.xa.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '029-12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'zhengzhou',
    label: '郑州',
    province: '河南',
    services: {
      social: { name: '郑州市人力资源和社会保障局', url: 'https://zzrs.zhengzhou.gov.cn/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '郑州市医疗保障局', url: 'https://chs.zhengzhou.gov.cn/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '郑州住房公积金管理中心', url: 'https://zzgjj.zhengzhou.gov.cn/', note: '个人网厅 / 公积金查询' },
      employment: { name: '郑州市人社局就业服务', url: 'https://zzrs.zhengzhou.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0371-12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'hangzhou',
    label: '杭州',
    province: '浙江',
    services: {
      social: { name: '杭州市人力资源和社会保障局', url: 'https://hrss.hangzhou.gov.cn/', note: '站内「网上办事 / 社保」' },
      medical: { name: '杭州市医疗保障局', url: 'https://www.hangzhou.gov.cn/col/col1229460765/index.html', note: '杭州市政府门户 → 市医保局专页' },
      housing: { name: '杭州住房公积金管理中心', url: 'https://gjj.hangzhou.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '杭州市人社局就业创业服务', url: 'https://hrss.hangzhou.gov.cn/', note: '站内「就业创业 / 招聘公告」' },
    },
    hotlines: '0571-12333 / 12393 / 12329',
    lastVerified: '2026-11-19',
  },
  {
    city: 'dongguan',
    label: '东莞',
    province: '广东',
    services: {
      social: { name: '东莞市人力资源和社会保障局', url: 'http://dghrss.dg.gov.cn/', note: '站内「政务服务 / 社保业务」' },
      medical: { name: '东莞市医疗保障局', url: 'https://www.dg.gov.cn/ylbzj/index.html', note: '东莞市政府门户 → 市医保局专页' },
      housing: { name: '东莞市住房公积金管理中心', url: 'http://dggjj.dg.gov.cn/', note: '网上办事大厅 / 公积金业务' },
      employment: { name: '东莞市人社局就业服务', url: 'http://dghrss.dg.gov.cn/', note: '站内「就业创业 / 公共就业服务」' },
    },
    hotlines: '0769-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'zhuhai',
    label: '珠海',
    province: '广东',
    services: {
      social: { name: '珠海市人力资源和社会保障局', url: 'https://zhrsj.zhuhai.gov.cn/', note: '站内「政务服务 / 社会保险」' },
      medical: { name: '珠海市医疗保障局', url: 'https://www.zhuhai.gov.cn/ylbzj/', note: '珠海市政府门户 → 市医保局专页' },
      housing: { name: '珠海市住房公积金管理中心', url: 'https://gjj.zhuhai.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '珠海市人社局就业服务', url: 'https://zhrsj.zhuhai.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0756-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'shantou',
    label: '汕头',
    province: '广东',
    services: {
      social: { name: '汕头市人力资源和社会保障局', url: 'https://www.shantou.gov.cn/hrss/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '汕头市医疗保障局', url: 'https://www.shantou.gov.cn/ylbzj/index.html', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '汕头市住房和城乡建设局（住房公积金）', url: 'https://www.shantou.gov.cn/stszjj/', note: '市住建局站内「住房公积金」栏目' },
      employment: { name: '汕头市人社局就业服务', url: 'https://www.shantou.gov.cn/hrss/', note: '站内「就业服务 / 公共就业」' },
    },
    hotlines: '0754-12345 / 12333 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'foshan',
    label: '佛山',
    province: '广东',
    services: {
      social: { name: '佛山市人力资源和社会保障局', url: 'https://hrss.foshan.gov.cn/', note: '站内「政务服务 / 社保」' },
      medical: { name: '佛山市医疗保障局', url: 'https://www.foshan.gov.cn/gzjg/fsylbzj/', note: '佛山市政府门户 → 市医保局专页' },
      housing: { name: '佛山市住房公积金管理中心', url: 'https://fsgjj.foshan.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '佛山市人社局就业服务', url: 'https://hrss.foshan.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0757-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'shaoguan',
    label: '韶关',
    province: '广东',
    services: {
      social: { name: '韶关市人力资源和社会保障局', url: 'https://www.sg.gov.cn/bmpdlm/rlzyhshbzj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '韶关市医疗保障局', url: 'https://www.sg.gov.cn/sgylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '韶关市住房公积金管理中心', url: 'http://gjj.sg.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '韶关市人社局就业服务', url: 'https://www.sg.gov.cn/bmpdlm/rlzyhshbzj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0751-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'heyuan',
    label: '河源',
    province: '广东',
    services: {
      social: { name: '河源市人力资源和社会保障局', url: 'http://www.heyuan.gov.cn/hysrsj/', note: '站内「政务服务 / 社保」' },
      medical: { name: '河源市医疗保障局', url: 'http://www.heyuan.gov.cn/hysylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '河源市住房公积金管理中心', url: 'http://www.heyuan.gov.cn/bmjy/hyszfgjjglzx/', note: '站内「住房公积金」栏目' },
      employment: { name: '河源市人社局就业服务', url: 'http://www.heyuan.gov.cn/hysrsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0762-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'meizhou',
    label: '梅州',
    province: '广东',
    services: {
      social: { name: '梅州市人力资源和社会保障局', url: 'https://www.meizhou.gov.cn/zwgk/zfjg/srlzyhshbzj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '梅州市医疗保障局', url: 'https://www.meizhou.gov.cn/zwgk/zfjg/sylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '梅州市住房公积金管理中心', url: 'https://www.meizhou.gov.cn/zwgk/zfjg/sgjjzx/', note: '站内「住房公积金」栏目' },
      employment: { name: '梅州市人社局就业服务', url: 'https://www.meizhou.gov.cn/zwgk/zfjg/srlzyhshbzj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0753-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'huizhou',
    label: '惠州',
    province: '广东',
    services: {
      social: { name: '惠州市人力资源和社会保障局', url: 'http://rsj.huizhou.gov.cn/', note: '站内「政务服务 / 社保」' },
      medical: { name: '惠州市医疗保障局', url: 'https://www.huizhou.gov.cn/bmpd/hzsylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '惠州市住房公积金管理中心', url: 'http://hzgjj.huizhou.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '惠州市人社局就业服务', url: 'http://rsj.huizhou.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0752-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'shanwei',
    label: '汕尾',
    province: '广东',
    services: {
      social: { name: '汕尾市人力资源和社会保障局', url: 'http://www.shanwei.gov.cn/swrsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '汕尾市医疗保障局', url: 'https://www.shanwei.gov.cn/swybj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '汕尾市住房和城乡建设局（住房公积金）', url: 'https://www.shanwei.gov.cn/swzfjs/', note: '市住建局站内「住房公积金」栏目' },
      employment: { name: '汕尾市人社局就业服务', url: 'http://www.shanwei.gov.cn/swrsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0660-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'jiangmen',
    label: '江门',
    province: '广东',
    services: {
      social: { name: '江门市人力资源和社会保障局', url: 'https://www.jiangmen.gov.cn/bmpd/jmsrlzyhshbzj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '江门市医疗保障局', url: 'https://www.jiangmen.gov.cn/bmpd/jmsylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '江门市住房和城乡建设局（住房公积金）', url: 'https://www.jiangmen.gov.cn/bmpd/jmszfhcxjsj/', note: '市住建局站内「住房公积金」栏目' },
      employment: { name: '江门市人社局就业服务', url: 'https://www.jiangmen.gov.cn/bmpd/jmsrlzyhshbzj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0750-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'yangjiang',
    label: '阳江',
    province: '广东',
    services: {
      social: { name: '阳江市人力资源和社会保障局', url: 'http://www.yangjiang.gov.cn/yjrsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '阳江市医疗保障局', url: 'http://www.yangjiang.gov.cn/yjylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '阳江市住房公积金管理中心', url: 'http://www.yjgjj.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '阳江市人社局就业服务', url: 'http://www.yangjiang.gov.cn/yjrsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0662-12333 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'zhanjiang',
    label: '湛江',
    province: '广东',
    services: {
      social: { name: '湛江市人力资源和社会保障局', url: 'https://www.zhanjiang.gov.cn/rsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '湛江市医疗保障局', url: 'https://www.zhanjiang.gov.cn/zjsylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '湛江市住房和城乡建设局（住房公积金）', url: 'https://www.zhanjiang.gov.cn/zfgjj/', note: '站内「住房公积金」栏目' },
      employment: { name: '湛江市人社局就业服务', url: 'https://www.zhanjiang.gov.cn/rsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0759-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'maoming',
    label: '茂名',
    province: '广东',
    services: {
      social: { name: '茂名市人力资源和社会保障局', url: 'http://mmrs.maoming.gov.cn/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '茂名市医疗保障局', url: 'http://www.maoming.gov.cn/mmylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '茂名市住房公积金管理中心', url: 'http://www.maoming.gov.cn/mmzfgjj/', note: '网上办事 / 公积金查询' },
      employment: { name: '茂名市人社局就业服务', url: 'http://mmrs.maoming.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0668-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'zhaoqing',
    label: '肇庆',
    province: '广东',
    services: {
      social: { name: '肇庆市人力资源和社会保障局', url: 'https://www.zhaoqing.gov.cn/zqrsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '肇庆市医疗保障局', url: 'https://www.zhaoqing.gov.cn/zqylj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '肇庆市住房公积金管理中心', url: 'https://zqgjj.net/ish/', note: '网上办事 / 公积金查询' },
      employment: { name: '肇庆市人社局就业服务', url: 'https://www.zhaoqing.gov.cn/zqrsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0758-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'qingyuan',
    label: '清远',
    province: '广东',
    services: {
      social: { name: '清远市人力资源和社会保障局', url: 'http://www.gdqy.gov.cn/channel/srlzyhshbz/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '清远市医疗保障局', url: 'http://www.gdqy.gov.cn/qyylbzj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '清远市住房公积金管理中心', url: 'http://www.gdqy.gov.cn/channel/qysgjj/', note: '网上办事 / 公积金查询' },
      employment: { name: '清远市人社局就业服务', url: 'http://www.gdqy.gov.cn/channel/srlzyhshbz/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0763-12345 / 12333 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'zhongshan',
    label: '中山',
    province: '广东',
    services: {
      social: { name: '中山市人力资源和社会保障局', url: 'http://hrss.zs.gov.cn/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '中山市医疗保障局', url: 'https://hsa.zs.gov.cn/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '中山市住房公积金管理中心', url: 'http://zszfgjj.zs.gov.cn/', note: '网上办事 / 公积金查询' },
      employment: { name: '中山市人社局就业服务', url: 'http://hrss.zs.gov.cn/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0760-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'chaozhou',
    label: '潮州',
    province: '广东',
    services: {
      social: { name: '潮州市人力资源和社会保障局', url: 'https://www.chaozhou.gov.cn/zwgk/szfgz/srlzy/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '潮州市医疗保障局', url: 'https://www.chaozhou.gov.cn/zwgk/szfgz/sylbz/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '潮州市住房公积金管理中心', url: 'https://www.chaozhou.gov.cn/zwgk/szsydw/szfgjj/index.html', note: '网上办事 / 公积金查询' },
      employment: { name: '潮州市人社局就业服务', url: 'https://www.chaozhou.gov.cn/zwgk/szfgz/srlzy/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0768-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'jieyang',
    label: '揭阳',
    province: '广东',
    services: {
      social: { name: '揭阳市人力资源和社会保障局', url: 'http://www.jieyang.gov.cn/rsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '揭阳市医疗保障局', url: 'http://www.jieyang.gov.cn/ylbz/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '揭阳市住房公积金管理中心', url: 'https://www.jygjj.cn/jyweb/website/index.html', note: '网上办事 / 公积金查询' },
      employment: { name: '揭阳市人社局就业服务', url: 'http://www.jieyang.gov.cn/rsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0663-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
  {
    city: 'yunfu',
    label: '云浮',
    province: '广东',
    services: {
      social: { name: '云浮市人力资源和社会保障局', url: 'https://www.yunfu.gov.cn/rsj/', note: '站内「社保服务 / 个人办事」' },
      medical: { name: '云浮市医疗保障局', url: 'https://www.yunfu.gov.cn/yfybj/', note: '站内「医保服务 / 办事指南」' },
      housing: { name: '云浮市住房公积金管理中心', url: 'https://www.yunfu.gov.cn/yfgjj/', note: '网上办事 / 公积金查询' },
      employment: { name: '云浮市人社局就业服务', url: 'https://www.yunfu.gov.cn/rsj/', note: '站内「就业创业 / 公共就业」' },
    },
    hotlines: '0766-12333 / 12345 / 12329',
    lastVerified: '2026-12-25',
  },
]

const BY_CITY = new Map<string, CityChannel>()
for (const channel of CITY_CHANNELS) {
  BY_CITY.set(channel.city, channel)
  BY_CITY.set(channel.label, channel)
}

/** 查 29 城深核入口；未收录返回 null，调用方回退省级入口。 */
export function cityChannelOf(city?: string | null): CityChannel | null {
  if (!city) return null
  const key = city.trim()
  if (!key) return null
  return BY_CITY.get(key) ?? BY_CITY.get(key.replace(/市$/, '')) ?? null
}

/** 按固定顺序返回四类入口，方便 UI 遍历。市级/省级统一结构都可传。 */
export function cityServiceEntries(channel: { services: Record<CityServiceKey, CityServiceLink> }): Array<{ key: CityServiceKey; label: string; link: CityServiceLink }> {
  return CITY_SERVICE_ORDER.map((key) => ({
    key,
    label: CITY_SERVICE_LABELS[key],
    link: channel.services[key],
  }))
}

/**
 * 统一解析用户城市的四类办事入口。
 *
 * - 10 个深核城市：返回市级四类官网；
 * - 其余已收录省份的城市：回退省级人社/政务入口，医保给站内路径，公积金/就业不编链接；
 * - 完全未知城市：返回 null，由页面提示拨 12333，不猜。
 */
export function resolveServiceChannel(city?: string | null): ResolvedServiceChannel | null {
  const key = city?.trim()
  if (!key) return null

  const cityChannel = cityChannelOf(key)
  if (cityChannel) {
    return {
      level: 'city',
      city: cityChannel.label,
      label: `${cityChannel.label}本地入口`,
      province: cityChannel.province,
      lastVerified: cityChannel.lastVerified,
      hotlines: cityChannel.hotlines,
      services: cityChannel.services,
    }
  }

  // 允许直接传省级行政区名（政策页按省查入口），也允许传城市名
  const province = provinceOf(key) ?? key
  const provinceChannel = channelOf(province)
  if (!provinceChannel) return null

  const portalUrl = provinceChannel.portalUrl ?? provinceChannel.hrssUrl ?? ''
  return {
    level: 'province',
    city: key,
    label: `${provinceChannel.province}省级入口`,
    province: provinceChannel.province,
    lastVerified: undefined,
    hotlines: '12333 / 12393 / 12329',
    portalName: provinceChannel.portalName,
    portalUrl: provinceChannel.portalUrl,
    services: {
      social: {
        name: provinceChannel.hrssName,
        url: provinceChannel.hrssUrl ?? '',
        note: '站内「个人服务 / 社会保险」',
      },
      medical: {
        name: `${provinceChannel.province}医保经办入口`,
        url: portalUrl,
        note: provinceChannel.medicalChannel,
      },
      housing: {
        name: '当地住房公积金管理中心',
        url: '',
        note: '省级入口未收录，拨 12329 问当地中心',
      },
      employment: {
        name: `${provinceChannel.hrssName} · 就业服务`,
        url: provinceChannel.hrssUrl ?? '',
        note: '站内「就业创业 / 公共就业」',
      },
    },
  }
}
