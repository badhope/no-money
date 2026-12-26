<template>
  <div class="tax-page">
    <div class="ld-grid">
      <!-- 对照账簿 -->
      <section class="ld-sheet ledger-sheet">
        <header class="ld-sheet-head">
          <div>
            <div class="ld-eyebrow">年度到手对照</div>
            <h2>同样一年做 ¥{{ soleIncome.toLocaleString() }} 的活</h2>
          </div>
          <div class="ld-legend">
            <span><i class="ld-dot gold"></i>劳务报酬</span>
            <span><i class="ld-dot teal"></i>个体工商户</span>
          </div>
        </header>

        <div class="ld-versus">
          <div class="ld-side">
            <div class="ld-side-label"><i class="ld-dot gold"></i>劳务报酬（当前）</div>
            <div class="ld-bignum gold"><small>¥</small>{{ afterLabor.toLocaleString() }}</div>
            <div class="ld-side-meta">个税 ¥{{ laborTax.toLocaleString() }} · 应纳税所得额 ¥{{ taxableLabor.toLocaleString() }}</div>
            <div class="ld-bar gold"><i :style="{ width: barPct(retainPct) + '%' }"></i></div>
            <div class="ld-bar-note"><span>实际税率 {{ laborRate }}%</span><b>到手占税前 {{ retainPct }}%</b></div>
          </div>
          <div class="ld-vs-mid"><span>VS</span></div>
          <div class="ld-side">
            <div class="ld-side-label">
              <i class="ld-dot teal"></i>个体工商户（测算）
              <span v-if="itrOverride" class="ld-tag teal">手填 {{ itrRatePct }}%</span>
              <span v-else-if="!itrOfficial && itrUsable" class="ld-tag teal">推算值</span>
            </div>
            <div v-if="itrUsable" class="ld-bignum teal"><small>¥</small>{{ afterSole.toLocaleString() }}</div>
            <div v-else class="ld-bignum teal pending">待核定</div>
            <div v-if="itrUsable" class="ld-side-meta">
              增值税 ¥{{ vatTax.toLocaleString() }} · 经营所得个税 ¥{{ itrTax.toLocaleString() }}
              <template v-if="soleTaxable > 0"> · 应纳税所得额 ¥{{ soleTaxable.toLocaleString() }}</template>
            </div>
            <div v-else class="ld-side-meta">增值税 ¥{{ vatTax.toLocaleString() }} · 经营所得个税待核定</div>
            <div class="ld-bar teal"><i :style="{ width: soleBarPct + '%' }"></i></div>
            <div class="ld-bar-note">
              <span>{{ itrUsable ? '到手占营业额' : '先问清本城所得率' }}</span>
              <b>{{ itrUsable ? soleBarPct + '%' : '待核验' }}</b>
            </div>
          </div>
        </div>

        <n-alert v-if="saving > 0" class="ld-verdict-alert" :type="itrOfficial ? 'success' : 'warning'" :show-icon="true">
          <div class="ld-verdict-copy">
            <div class="ld-verdict-k">
              {{ itrOverride ? '按手填所得率试算' : itrOfficial ? '按本城官方口径' : '按推算口径' }} · 年节税 ¥{{ saving.toLocaleString() }}
            </div>
            <div class="ld-verdict-v">比劳务报酬多到手 <b>¥{{ saving.toLocaleString() }}</b>，较劳务报酬省 {{ savingRate }}%</div>
          </div>
        </n-alert>
        <div v-else class="ld-verdict ld-verdict-warn">
          <div class="ld-stamp">试算</div>
          <div>
            <div class="ld-verdict-k">{{ !itrUsable ? '本城所得率待核，先别急着转' : '按当前参数' }}</div>
            <div class="ld-verdict-v">{{ !itrUsable ? '在右侧填入你问到的所得率，或拨打 12366 确认后再比较。' : '注册个体工商户并不省税，可能反而多缴增值税。' }}</div>
          </div>
        </div>

        <details class="tax-detail ld-detail">
          <summary>看计算过程（增值税 + 经营所得个税）</summary>
          <div class="ld-detail-grid">
            <div class="tax-block">
              <div class="t-row"><span>年收入总额 <SourceTag source-key="taxPlatform" /></span><b>¥{{ labor.toLocaleString() }}</b></div>
              <div class="t-row"><span>费用减除</span><span>-{{ laborExpense.toLocaleString() }}</span></div>
              <div class="t-row"><span>基本减除</span><span>-60,000</span></div>
              <div class="t-row"><span>专项附加扣除</span><span>-{{ (store.personal.specialDeductionMonth * 12).toLocaleString() }}</span></div>
              <div v-if="extraAnnual > 0" class="t-row"><span>个人养老金 + 税优健康险</span><span>-{{ extraAnnual.toLocaleString() }}</span></div>
              <div class="t-row"><span>应纳税所得额</span><b>¥{{ taxableLabor.toLocaleString() }}</b></div>
              <div class="t-row danger"><span>年度个人所得税 <SourceTag source-key="tax" /></span><b>¥{{ laborTax.toLocaleString() }}</b></div>
              <div class="t-row danger"><span>实际税率</span><b>{{ laborRate }}%</b></div>
              <div class="t-row total"><span>全年税后收入</span><b class="ok">¥{{ afterLabor.toLocaleString() }}</b></div>
            </div>
            <div class="tax-block">
              <div class="t-row"><span>年营业额</span><b>¥{{ soleIncome.toLocaleString() }}</b></div>
              <div class="t-row sub"><span><b>一、增值税</b></span><span></span></div>
              <div class="t-row"><span>征收率（小规模减按）</span><b>{{ vatRatePct }}%</b></div>
              <div class="t-row"><span>月均是否达起征点</span><span>{{ aboveVatThreshold ? '是' : '否（免征）' }}</span></div>
              <div class="t-row"><span>年度增值税 <SourceTag source-key="soleVat" /></span><b>¥{{ vatTax.toLocaleString() }}</b></div>
              <div class="t-row note"><span>增值税起征点：月 {{ soleRule?.vatThresholdMonthly?.toLocaleString() ?? '—' }} 元；未达则免征</span><span></span></div>
              <div class="t-row sub"><span><b>二、经营所得个人所得税</b></span><span></span></div>
              <div class="t-row">
                <span>{{ itrOverride ? '手填所得率（试算）' : '核定行业所得率' }} <SourceTag v-if="!itrOverride" source-key="soleItr" /></span>
                <b>{{ itrRatePct }}%<span v-if="itrOverride" class="warn-tag">手填试算</span><span v-else-if="!itrOfficial" class="warn-tag">{{ itrUsable ? '推算值' : '占位值' }}</span></b>
              </div>
              <template v-if="itrUsable">
                <div class="t-row"><span>核定应纳税所得额</span><b>¥{{ soleTaxable.toLocaleString() }}</b></div>
                <div class="t-row danger"><span>年度个人所得税</span><b>¥{{ itrTax.toLocaleString() }}</b></div>
                <div class="t-row total"><span>年度税费合计</span><b class="ok">¥{{ soleTotalTax.toLocaleString() }}</b></div>
                <div class="t-row total"><span>全年税后收入</span><b class="ok">¥{{ afterSole.toLocaleString() }}</b></div>
              </template>
              <div v-else class="t-row"><span>年度个人所得税</span><b class="text-warn">待核定，不可估算</b></div>
            </div>
          </div>
        </details>

        <p class="ld-footnote">
          按 {{ store.rule?.year || 2026 }} 年{{ store.rule?.cityName || '本城' }}口径估算，仅比较个税与增值税；不含社保、附加税费与账务成本。手填值仅供试算，以主管税务机关认定为准。
        </p>
        <p class="tax-guide-link">
          税优速查：个人养老金 <b>12,000 元/年</b>、税优健康险 <b>2,400 元/年</b>、七项专项附加扣除可税前扣除。前两项在左侧「税务与社保」填写后参与测算。
          <RouterLink :to="{ path: '/policy', query: { tab: 'manual' } }">去「民生手册 · 保险与税优」看原文 ↗</RouterLink>
        </p>
      </section>

      <!-- 所得率试算 -->
      <section class="ld-sheet rate-sheet">
        <header class="ld-sheet-head">
          <div>
            <div class="ld-eyebrow">关键变量</div>
            <h2>本城核定所得率</h2>
          </div>
          <span class="ld-badge" :class="itrStatusClass"><i></i>{{ store.rule?.cityName || '本城' }} · {{ itrStatusText }}</span>
        </header>
        <p class="ld-desc">{{ rateDesc }}</p>

        <div class="ld-range">
          <div class="ld-range-labels"><span>5%</span><span>10%</span><span>15%</span><span>20%</span></div>
          <div class="ld-range-track"><div class="ld-range-pin" :style="{ left: rangePinPct + '%' }"></div></div>
          <div class="ld-range-caption">全国参考幅度 5%–20% · 不是你的核定结果</div>
        </div>

        <div class="ld-input-row">
          <div class="ld-input-col">
            <label class="ld-input-label" for="itr-override-input">问到了自己的所得率？</label>
            <div class="ld-big-input">
              <input id="itr-override-input" v-model="manualItrInput" type="number" inputmode="decimal" min="0.1" max="50" step="0.1" placeholder="如 5" />
              <span>%</span>
            </div>
          </div>
          <div class="ld-chips" role="group" aria-label="常用所得率">
            <button
              v-for="n in QUICK_RATES"
              :key="n"
              type="button"
              :class="{ on: manualItrPct === n }"
              @click="manualItrInput = String(n)"
            >{{ n }}</button>
          </div>
        </div>
        <div class="ld-input-tail">
          <span>只在本机临时计算，不保存、不上传；切换城市自动清空。</span>
          <button v-if="manualItrRaw" type="button" class="ld-reset" @click="manualItrInput = ''">恢复本城口径</button>
        </div>
        <p v-if="manualItrError" class="ld-error">请填 0.1–50 之间的数字（单位：%）。</p>

        <div class="itr-howto">
          <div class="ld-howto-title">不知道自己的所得率？三步查到</div>
          <ol>
            <li><i>1</i><div><b>打开电子税务局</b> 登录后进「我的信息 / 纳税人信息」</div></li>
            <li><i>2</i><div>找 <b>「核定信息」</b>，看经营所得个人所得税的征收方式与所得率</div></li>
            <li><i>3</i><div>拨 <b>12366</b>，报「所在区 + 行业 + 个体工商户」</div></li>
          </ol>
          <p>全国幅度参考：财税〔2000〕91号规定工业、交通运输业、商业为 5%–20%，具体由主管税务机关逐户核定，不是固定税率。</p>
        </div>
      </section>
    </div>

    <!-- 差额曲线 -->
    <section class="ld-sheet ld-chart-sheet">
      <div class="ld-chart-main">
        <div class="ld-chart-head">
          <div>
            <div class="ld-eyebrow">收入越高，差得越多吗</div>
            <h2>一年能多到手多少？</h2>
          </div>
          <div class="ld-legend">
            <span><i class="ld-dot teal"></i>{{ itrUsable ? `按 ${itrRatePct}% 所得率试算的差额` : '填入所得率后显示' }}</span>
          </div>
        </div>
        <ChartBox
          v-if="itrUsable"
          :option="savingCurveOption"
          :height="176"
          label="不同年营业额下，个体工商户相对劳务报酬多到手的金额曲线"
        />
        <div v-else class="ld-chart-empty">
          <p>本城所得率还没核到，先不画一条「猜出来」的曲线。</p>
          <button type="button" @click="focusRateInput">去填我查到的所得率 ↑</button>
        </div>
      </div>
      <aside class="ld-chart-side">
        <h3>这页怎么读</h3>
        <div class="ld-read"><i>1</i><div><b>年营业额 12 万以内</b>两种身份的个税都很低，别为了「省税」去冒虚开发票的风险。</div></div>
        <div class="ld-read"><i>2</i><div><b>超过 12 万，差距开始拉开</b>但差距取决于本城所得率——先问清税率，再决定要不要转。</div></div>
        <div class="ld-read"><i>3</i><div><b>改右侧数字，曲线重画</b>这张图按{{ itrOverride ? '你手填的' : itrUsable ? '本城' : '你填的' }}所得率计算，不是承诺；正式申报以税务机关核定为准。</div></div>
      </aside>
    </section>

    <!-- 风险与口径 -->
    <details class="ld-sheet ld-caveats">
      <summary>注册前必须知道的两件事（风险与口径）</summary>
      <div class="ld-caveat-body">
        <n-alert type="warning" :show-icon="true">
          灵活就业者个人所得税按劳务报酬并入综合所得计税，适用税率表一（3%-45%）。注册个体工商户后会新增<strong>增值税</strong>与<strong>经营所得个税</strong>两个税种，不能只看税率差就决定转不转。
        </n-alert>
        <p class="ld-caveat-copy">
          核定征收率由主管税务机关按行业核定，<strong>不存在全国统一税率</strong>。注册前先确认两件事：① 你所属行业的实际核定率；② 你与平台的关系是否构成「经营」。多数骑手与平台被认定为「不完全符合确立劳动关系情形」，若仍按劳务报酬计税，转换主体并不产生节税效果，却要额外承担增值税与账务合规成本。
        </p>
        <p v-if="!itrUsable" class="ld-caveat-copy">
          本产品尚未核到{{ store.rule?.cityName || '本城' }}现行有效的行业所得率表，因此不拿占位值替你算「能省多少」——那样得到的数字不可靠，真实所得率更高时结论可能反转。可拨打 <strong>12366</strong> 或查看电子税务局「核定信息」，拿到所得率后填到上面的「所得率试算」里。
        </p>
        <p v-else-if="!itrOfficial" class="ld-caveat-copy">本城按公开文件口径推算，最终所得率以主管税务机关认定为准。</p>
      </div>
    </details>

    <!-- 第二口径：预扣 vs 汇算 -->
    <section class="ld-sheet ld-withhold">
      <div class="ld-more-head">
        <div>
          <div class="ld-eyebrow">第二口径 · 当月现金流</div>
          <h2>平台按次预扣，会先扣多少钱？</h2>
        </div>
        <div class="ld-inline-control">
          <span>结算频率</span>
          <n-select v-model:value="paymentsPerMonth" :options="PAYMENT_OPTIONS" size="small" style="width: 190px" />
        </div>
      </div>
      <p class="ld-note">上面是<strong>年度汇算清缴</strong>口径；平台打款通常按次<strong>预扣预缴</strong>（20%/30%/40%），当月到手更少、次年汇算再退。依据：国家税务总局公告2018年第61号附件2。</p>
      <div class="ld-withhold-chart">
        <ChartBox :option="withholdOption" :height="190" label="平台全年预扣与年度汇算应缴的对比" />
      </div>
      <details class="tax-detail">
        <summary>看逐项数字（月毛收入、每次结算、预扣、汇算差额）</summary>
        <div class="tax-block ld-withhold-rows">
          <div class="t-row"><span>月毛收入</span><b>¥{{ monthlyGross.toFixed(0) }}</b></div>
          <div class="t-row"><span>每次结算金额</span><span>¥{{ (monthlyGross / paymentsPerMonth).toFixed(0) }}</span></div>
          <div class="t-row danger"><span>当月预扣个税</span><b>¥{{ withholdingMonthlyCash.toFixed(0) }}</b></div>
          <div class="t-row"><span>预扣后当月到手（未扣社保）</span><b>¥{{ monthlyNetIfWithheld.toFixed(0) }}</b></div>
          <div class="t-row"><span>全年预扣合计</span><b>¥{{ withholdingAnnual.toFixed(0) }}</b></div>
          <div class="t-row"><span>年度汇算应缴</span><b>¥{{ laborTax.toFixed(0) }}</b></div>
          <div class="t-row total">
            <span>汇算后{{ refundOnSettlement >= 0 ? '可退' : '需补' }}</span>
            <b :class="refundOnSettlement >= 0 ? 'ok' : 'danger'">¥{{ Math.abs(refundOnSettlement).toFixed(0) }}</b>
          </div>
        </div>
      </details>
      <p class="ld-footnote">按日/按周结算时单笔更小，4000 元以下的 800 元定额减除可反复适用，总预扣反而更低——这正是「同样月入、结算方式不同、到手不同」的原因。预扣不是最终税负，次年 3-6 月汇算清缴多退少补。</p>
    </section>

    <div class="ld-more-grid">
      <section class="ld-sheet ld-steps">
        <div class="ld-eyebrow">如果决定注册</div>
        <h2>个体工商户注册步骤</h2>
        <n-steps :current="5" size="small" vertical>
          <n-step title="准备材料" description="身份证、经营场所证明（或电商网址）、手机号码" />
          <n-step title="线上申请" description="本省政务服务网 → 企业开办一网通办（如广东政务服务网、浙江政务服务网、上海一网通办）" />
          <n-step title="银行开户" description="选择银行预约个体户结算账户" />
          <n-step title="税务登记" description="电子税务局签三方协议，核定税种与实际经营行业" />
          <n-step title="定期申报" description="通过电子税务局按季度申报增值税与经营所得个税" />
        </n-steps>
      </section>
      <details class="ld-sheet ld-oldchart" @toggle="onMoreToggle">
        <summary>更多图表：不同收入下的税负对比</summary>
        <div v-if="moreOpen" class="ld-oldchart-body">
          <ChartBox :option="taxCompareOption" :height="320" label="不同年收入下劳务报酬与个体户税费的对比" />
        </div>
      </details>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { EChartsCoreOption } from 'echarts/core'
import { NAlert, NSteps, NStep, NSelect } from 'naive-ui'
import { useMainStore } from '../../stores/main'
import { calcLaborAnnual, calcSoleProprietorship } from '../../domain/tax/calculator'
import type { TaxBreakdown as DomainTaxBreakdown } from '../../domain/tax/rules'
import { adaptLaborRule, adaptSoleProprietorshipRule, toCent, toYuan } from '../../application/adapters/ruleAdapters'
import { round2 } from '../../utils/number'
import { axisX, axisY, GRID, legend, chartColors } from '../../utils/chart'
import ChartBox from '../ChartBox.vue'
import SourceTag from '../SourceTag.vue'
import { calcMonthlyWithholding, settlementDelta } from '../../domain/tax/withholding'
import { yuanToCent } from '../../domain/shared/value-objects'

const store = useMainStore()

/** 个体户税负参数：增值税与个税是两个税种，取自规则文件而非页面硬编码 */
const soleRule = computed(() => store.rule?.soleProprietorship)

/** 手填所得率试算：未核到统一税率的城市，让用户拿到主管税务机关口径后能自己算。仅本机临时状态，不持久化。 */
const manualItrInput = ref<string | number>('')
const manualItrRaw = computed(() => String(manualItrInput.value ?? '').trim())
watch(() => store.work.city, () => { manualItrInput.value = '' })
const manualItrPct = computed(() => {
  const raw = manualItrRaw.value
  if (!raw) return null
  const n = Number(raw)
  return Number.isFinite(n) && n > 0 && n <= 50 ? n : null
})
const manualItrError = computed(() => manualItrRaw.value !== '' && manualItrPct.value === null)
const itrOverride = computed(() => manualItrPct.value !== null)
const itrRateUsed = computed(() => manualItrPct.value !== null ? manualItrPct.value / 100 : (soleRule.value?.itrIncomeRate ?? 0))

// 税表来自城市规则文件；单位换算只发生在 adapter 边界，页面不碰分/元换算。
const laborRule = computed(() => store.rule ? adaptLaborRule(store.rule.tax.laborRemuneration) : null)
const soleDomainRule = computed(() => {
  if (!store.rule) return null
  return adaptSoleProprietorshipRule({ ...store.rule.soleProprietorship, itrIncomeRate: itrRateUsed.value })
})

/** 劳务报酬年度汇算。返回 domain 结果，税额/税率/税后收入都从同一结果派生。 */
function calcLabor(annualIncome: number): DomainTaxBreakdown | null {
  if (!laborRule.value) return null
  const result = calcLaborAnnual(toCent(annualIncome), toCent(monthlyDeduction.value), laborRule.value)
  return result.ok ? result.value : null
}

/** 个体户经营所得个税。返回 domain 结果，税额与应纳税所得额都从同一结果派生。 */
function calcSole(annualTurnover: number): DomainTaxBreakdown | null {
  if (!soleDomainRule.value) return null
  const result = calcSoleProprietorship(toCent(annualTurnover), soleDomainRule.value)
  return result.ok ? result.value : null
}

/**
 * 月度税前扣除 = 专项附加扣除 + 个人养老金（年缴/12）+ 税优健康险（年缴/12）。
 * 与 ScenarioService 同一口径：页面自己算税时若只扣专项附加，
 * 用户填了税优额度后本页税额会与总览/收支明细打架。
 */
const extraAnnual = computed(() =>
  (store.personal.personalPensionAnnual ?? 0) + (store.personal.taxHealthInsuranceAnnual ?? 0))
const monthlyDeduction = computed(() => store.personal.specialDeductionMonth + extraAnnual.value / 12)
const labor = computed(() => {
  const s = store.scenarios[0]
  return s ? s.income.grossIncome * 12 : 0
})
const laborTaxResult = computed(() => calcLabor(labor.value))
const laborTax = computed(() => laborTaxResult.value ? toYuan(laborTaxResult.value.annualTax) : 0)
const laborExpense = computed(() => laborTaxResult.value ? toYuan(laborTaxResult.value.expenseDeduction) : 0)
const taxableLabor = computed(() => laborTaxResult.value ? toYuan(laborTaxResult.value.taxableIncome) : 0)
const laborRate = computed(() => laborTaxResult.value ? (Number(laborTaxResult.value.effectiveRate) * 100).toFixed(1) : '0')
const afterLabor = computed(() => laborTaxResult.value ? toYuan(laborTaxResult.value.afterTaxIncome) : labor.value)

/** 每月发放/结算次数：平台按月合并结算为 1，按周约 4，按日约 26 */
const paymentsPerMonth = ref(1)
const PAYMENT_OPTIONS = [
  { label: '按月结算（1 次/月）', value: 1 },
  { label: '按周结算（4 次/月）', value: 4 },
  { label: '按日结算（26 次/月）', value: 26 },
]

/**
 * 预扣预缴 vs 年度汇算：这是「当月能不能拿到钱」与「全年到底缴多少」的差额。
 * 主口径仍是汇算清缴（laborTax），此处并列展示平台按次预扣会先扣多少、
 * 次年能退多少——只给汇算口径会让用户严重低估现金流压力。
 */
const monthlyGross = computed(() => labor.value / 12)
const withholding = computed(() =>
  calcMonthlyWithholding(yuanToCent(monthlyGross.value), paymentsPerMonth.value))
const withholdingAnnual = computed(() => Number(withholding.value.annualWithheld) / 100)
const refundOnSettlement = computed(() => Number(settlementDelta(
  withholding.value.annualWithheld,
  yuanToCent(laborTax.value),
)) / 100)
const withholdingMonthlyCash = computed(() => Number(withholding.value.monthlyWithheld) / 100)
const monthlyNetIfWithheld = computed(() => monthlyGross.value - withholdingMonthlyCash.value)

const soleIncome = computed(() => labor.value)
const monthlyTurnover = computed(() => soleIncome.value / 12)
const vatRatePct = computed(() => ((soleRule.value?.vatRate ?? 0) * 100).toFixed(2).replace(/\.?0+$/, ''))
const itrRatePct = computed(() => (itrRateUsed.value * 100).toFixed(2).replace(/\.?0+$/, ''))

/** 未达月起征点的免征增值税（财政部 税务总局公告2026年第10号第一条） */
const aboveVatThreshold = computed(() => monthlyTurnover.value >= (soleRule.value?.vatThresholdMonthly ?? Infinity))
const vatTax = computed(() => aboveVatThreshold.value ? round2(soleIncome.value * (soleRule.value?.vatRate ?? 0)) : 0)

/**
 * 核定征收：应纳税所得额由 domain 一次算出，页面不再手写
 * “经营额 × 行业所得率 − 费用减除”的第二个版本。
 */
const soleTaxResult = computed(() => calcSole(soleIncome.value))
const soleTaxable = computed(() => soleTaxResult.value ? toYuan(soleTaxResult.value.taxableIncome) : 0)
const itrTax = computed(() => soleTaxResult.value ? toYuan(soleTaxResult.value.annualTax) : 0)

const soleTotalTax = computed(() => round2(vatTax.value + itrTax.value))
const afterSole = computed(() => soleIncome.value - soleTotalTax.value)

/**
 * 行业所得率是 unverified 的占位值，不是你实际会被核定的税率。
 * 用占位数得出"省税多少"的结论是不成立的——真实所得率更高时结论会反转，
 * 因此未核到本城现行有效税率表之前，只展示增值税（该税率有国家层面统一文号），
 * 个税部分明确标注为不可估算，不参与节税比较。
 */
const itrOfficial = computed(() => !itrOverride.value && store.rule?.sources.soleItr?.confidence === 'official')
const itrUsable = computed(() => itrOverride.value || store.rule?.sources.soleItr?.confidence === 'official' || store.rule?.sources.soleItr?.confidence === 'derived')
const saving = computed(() => (itrUsable.value ? Math.max(0, laborTax.value - soleTotalTax.value) : 0))
const savingRate = computed(() => laborTax.value > 0 ? (saving.value / laborTax.value * 100).toFixed(0) : '0')

const retainPct = computed(() => (labor.value > 0 ? ((afterLabor.value / labor.value) * 100).toFixed(1) : '0.0'))

/** 常用所得率快捷值（全国参考幅度内的四档；点击只是填入试算，不是本城税率） */
const QUICK_RATES = [5, 10, 15, 20]
const moreOpen = ref(false)
function onMoreToggle(event: Event) {
  moreOpen.value = (event.target as HTMLDetailsElement).open
}
function focusRateInput() {
  const el = document.getElementById('itr-override-input') as HTMLInputElement | null
  el?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  window.setTimeout(() => el?.focus(), 250)
}
function barPct(value: string | number) {
  return Math.min(100, Math.max(0, Number(value) || 0)).toFixed(1)
}
const soleBarPct = computed(() => {
  if (!itrUsable.value || soleIncome.value <= 0) return '0.0'
  return Math.min(100, Math.max(0, (afterSole.value / soleIncome.value) * 100)).toFixed(1)
})

const itrConfidence = computed(() => store.rule?.sources.soleItr?.confidence)
const itrStatusText = computed(() => {
  if (itrConfidence.value === 'official') return '已核官方'
  if (itrConfidence.value === 'derived') return '推算口径'
  return '待核验'
})
const itrStatusClass = computed(() => {
  if (itrConfidence.value === 'official') return 'ok'
  if (itrConfidence.value === 'derived') return 'mid'
  return 'warn'
})
const rateDesc = computed(() => {
  const city = store.rule?.cityName || '本城'
  if (itrConfidence.value === 'official') return `${city}按现行官方公告口径，交通运输业适用 ${itrRatePct.value}% 所得率。`
  if (itrConfidence.value === 'derived') return `${city}按官方文件口径推算为 ${itrRatePct.value}%，最终以主管税务机关认定为准。`
  return `${city}没有全市统一的固定所得率，按财税〔2000〕91号 5%–20% 幅度，由主管税务机关逐户核定。`
})
/** 把当前所用所得率映射到 5%–20% 参考条上；低于/高于都贴边显示，不暗示它是官方认定值 */
const rangePinPct = computed(() => {
  const pct = itrRateUsed.value * 100
  return Math.min(100, Math.max(0, ((Math.min(20, Math.max(5, pct)) - 5) / 15) * 100)).toFixed(1)
})

/** 差额曲线：不同年营业额下，个体户相对劳务报酬「多到手」多少 */
const SAVING_INCOMES = [36000, 60000, 90000, 120000, 180000, 240000, 300000]
const savingCurveOption = computed<EChartsCoreOption>(() => {
  void store.isDark
  if (!itrUsable.value) return {}
  const P = chartColors()
  const teal = P.series[2] ?? P.primary
  const data = SAVING_INCOMES.map(inc => {
    const laborRes = calcLabor(inc)
    const laborTaxValue = laborRes ? toYuan(laborRes.annualTax) : 0
    const vat = inc / 12 >= (soleRule.value?.vatThresholdMonthly ?? Infinity)
      ? round2(inc * (soleRule.value?.vatRate ?? 0))
      : 0
    const soleRes = calcSole(inc)
    const soleTaxValue = vat + (soleRes ? toYuan(soleRes.annualTax) : 0)
    return Math.max(0, Math.round(laborTaxValue - soleTaxValue))
  })
  return {
    tooltip: {
      trigger: 'axis',
      valueFormatter: (v: number) => `多到手 ¥${Math.round(Number(v)).toLocaleString()}`,
    },
    grid: { left: 8, right: 16, top: 18, bottom: 4, containLabel: true },
    xAxis: axisX(SAVING_INCOMES.map(v => `${(v / 10000).toFixed(v % 10000 === 0 ? 0 : 1)}万`), P),
    yAxis: axisY(P),
    series: [{
      name: '多到手',
      type: 'line',
      data,
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      showSymbol: false,
      emphasis: { focus: 'series' },
      lineStyle: { color: teal, width: 2.5 },
      itemStyle: { color: teal },
      areaStyle: { color: P.areaSoft },
    }],
  }
})

/** 预扣 vs 汇算：两根柱把「当月被扣了多少、最后到底缴多少」放在一起比 */
const withholdOption = computed<EChartsCoreOption>(() => {
  void store.isDark
  const P = chartColors()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, valueFormatter: (v: number) => `¥${Math.round(Number(v)).toLocaleString()}` },
    grid: { ...GRID, top: 24, bottom: 0 },
    xAxis: axisX(['平台全年预扣', '年度汇算应缴'], P),
    yAxis: axisY(P),
    series: [{
      type: 'bar', barWidth: '30%',
      data: [
        { value: Math.round(withholdingAnnual.value), itemStyle: { color: P.warn, borderRadius: [4, 4, 0, 0] } },
        { value: Math.round(laborTax.value), itemStyle: { color: P.primary, borderRadius: [4, 4, 0, 0] } },
      ],
      label: { show: true, position: 'top', fontSize: 11, color: P.axisLabel, formatter: (p: { value: number }) => `¥${Number(p.value).toLocaleString()}` },
    }],
  }
})

const taxCompareOption = computed<EChartsCoreOption>(() => {
  void store.isDark // 主题依赖：浅深切换后重算配色
  const incomes = [36000, 50000, 80000, 100000, 120000, 150000, 200000, 300000]
  if (!laborRule.value || !soleDomainRule.value) return {}
  const P = chartColors()
  const laborTaxes = incomes.map(inc => {
    const result = calcLabor(inc)
    return result ? Math.round(toYuan(result.annualTax)) : 0
  })
  // 个体户口径：增值税 + 核定个税，两者相加才与左侧的"劳务报酬个税"可比。
  // 核定所得率未核到本城有效税率表时，只画增值税，避免用占位数得出"省税"结论。
  const vatOnly = incomes.map(inc => (inc / 12 >= (soleRule.value?.vatThresholdMonthly ?? Infinity) ? Math.round(round2(inc * (soleRule.value?.vatRate ?? 0))) : 0))
  const soleTaxes = itrUsable.value
    ? incomes.map(inc => {
        const vat = inc / 12 >= (soleRule.value?.vatThresholdMonthly ?? Infinity) ? round2(inc * (soleRule.value?.vatRate ?? 0)) : 0
        const sole = calcSole(inc)
        return Math.round(vat + (sole ? toYuan(sole.annualTax) : 0))
      })
    : vatOnly
  return {
    tooltip: { trigger: 'axis' },
    legend: legend(['劳务报酬个税', itrUsable.value ? '个体户税费合计' : '个体户增值税（个税待核定）'], P),
    grid: GRID,
    xAxis: axisX(incomes.map(v => (v / 10000).toFixed(0) + '万'), P),
    yAxis: axisY(P),
    series: [
      { name: '劳务报酬个税', type: 'line', data: laborTaxes, smooth: true, lineStyle: { color: P.danger, width: 2 }, itemStyle: { color: P.danger } },
      { name: itrUsable.value ? '个体户税费合计' : '个体户增值税（个税待核定）', type: 'line', data: soleTaxes, smooth: true, lineStyle: { color: P.primary, width: 2, type: itrUsable.value ? 'solid' : 'dashed' }, itemStyle: { color: P.primary } }
    ]
  }
})
</script>

<style scoped>
.tax-page { display: flex; flex-direction: column; gap: 18px; min-width: 0; }
.ld-grid { display: grid; grid-template-columns: minmax(0, 1.2fr) minmax(330px, .8fr); gap: 18px; align-items: stretch; }
.ld-sheet {
  position: relative; min-width: 0;
  border-radius: 18px; border: 1px solid var(--color-border-primary);
  background: var(--color-bg-primary);
  box-shadow: var(--shadow-card);
  padding: 22px 24px;
}
.ld-sheet-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
.ld-eyebrow { font-size: 11px; letter-spacing: 2px; color: var(--color-text-tertiary); font-weight: 700; }
.ld-sheet h2 {
  margin: 4px 0 0; font-family: var(--font-family-display);
  font-size: 20px; font-weight: 700; line-height: 1.35; letter-spacing: .2px; color: var(--color-text-primary);
}
.ld-legend { display: flex; align-items: center; gap: 16px; padding-top: 4px; font-size: 12px; color: var(--color-text-secondary); white-space: nowrap; }
.ld-legend span { display: inline-flex; align-items: center; gap: 6px; }
.ld-dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; flex: 0 0 auto; }
.ld-dot.gold { background: var(--accent-income); }
.ld-dot.teal { background: var(--accent-rights); }

/* 对照账簿 */
.ld-versus { display: grid; grid-template-columns: minmax(0, 1fr) 34px minmax(0, 1fr); gap: 6px; align-items: stretch; margin-top: 18px; }
.ld-side { min-width: 0; padding-top: 2px; }
.ld-side-label { display: flex; align-items: center; flex-wrap: wrap; gap: 6px; min-height: 24px; font-size: 13.5px; font-weight: 700; color: var(--color-text-secondary); }
.ld-tag {
  display: inline-flex; align-items: center; height: 21px; padding: 0 8px; border-radius: 6px;
  font-size: 11px; font-weight: 700; white-space: nowrap; letter-spacing: .2px;
  border: 1px solid transparent;
}
.ld-tag.teal { color: var(--color-alert-text-info); background: var(--color-alert-bg-info); border-color: var(--color-alert-border-info); }
.ld-bignum {
  display: flex; align-items: baseline; gap: 4px; margin-top: 10px;
  font-family: var(--font-family-display); font-size: clamp(32px, 3.3vw, 46px); font-weight: 700;
  line-height: 1; letter-spacing: -1px; font-variant-numeric: tabular-nums; white-space: nowrap;
}
.ld-bignum small { font-family: var(--font-family-sans); font-size: .5em; color: var(--color-text-tertiary); font-weight: 600; letter-spacing: 0; }
.ld-bignum.gold { color: var(--accent-income); }
.ld-bignum.teal { color: var(--accent-rights); }
.ld-bignum.pending { font-size: clamp(26px, 2.4vw, 34px); color: var(--color-text-warning); letter-spacing: 0; }
.ld-side-meta { margin-top: 10px; font-size: 12.5px; line-height: 1.55; color: var(--color-text-secondary); }
.ld-bar { margin-top: 13px; height: 8px; border-radius: 99px; background: var(--color-bg-tertiary); overflow: hidden; }
.ld-bar i { display: block; height: 100%; border-radius: 99px; transition: width .25s ease; }
.ld-bar.gold i { background: linear-gradient(90deg, color-mix(in srgb, var(--accent-income) 72%, transparent), var(--accent-income)); }
.ld-bar.teal i { background: linear-gradient(90deg, color-mix(in srgb, var(--accent-rights) 72%, transparent), var(--accent-rights)); }
.ld-bar-note { display: flex; justify-content: space-between; gap: 8px; margin-top: 6px; font-size: 11.5px; color: var(--color-text-tertiary); }
.ld-bar-note b { color: var(--color-text-secondary); font-weight: 700; }
.ld-vs-mid { display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; color: var(--color-text-tertiary); }
.ld-vs-mid::before, .ld-vs-mid::after { content: ""; width: 1px; flex: 1; background: var(--color-border-primary); }
.ld-vs-mid span {
  width: 32px; height: 32px; border-radius: 50%; display: grid; place-items: center;
  font-family: var(--font-family-display); font-size: 12px; font-weight: 700; letter-spacing: .5px;
  border: 1px solid var(--color-border-primary); background: var(--color-bg-secondary);
}

/* 结论纸条 */
.ld-verdict-alert {
  margin: 14px 0 0 !important; border-radius: 13px !important; padding: 0 !important;
  background: var(--color-alert-bg-warning) !important; border: 1px solid var(--color-alert-border-warning) !important;
}
.ld-verdict-alert :deep(.n-alert-body) { padding: 11px 15px; align-items: center; }
.ld-verdict-alert :deep(.n-alert__icon),
.ld-verdict-alert :deep(.n-alert-body > .n-base-icon) { display: none; }
.ld-verdict-copy { min-width: 0; }
.ld-verdict-k { font-size: 11.5px; font-weight: 700; color: var(--color-alert-title-warning); letter-spacing: .2px; }
.ld-verdict-v { margin-top: 2px; font-size: 13.5px; line-height: 1.55; color: var(--color-alert-text-warning); }
.ld-verdict-v b { font-family: var(--font-family-display); font-size: 19px; color: var(--color-seal-text); letter-spacing: 0; }
.ld-verdict {
  display: flex; align-items: center; gap: 12px; margin-top: 14px; padding: 11px 14px; border-radius: 13px;
  background: var(--color-alert-bg-warning); border: 1px solid var(--color-alert-border-warning);
}
.ld-verdict-warn .ld-verdict-v { color: var(--color-alert-text-warning); }
.ld-stamp {
  width: 40px; height: 40px; flex: 0 0 auto; border-radius: 7px; border: 2px solid var(--color-seal);
  color: var(--color-seal-text); font-family: var(--font-family-display); font-size: 13px; font-weight: 700;
  display: grid; place-items: center; transform: rotate(-4deg); background: var(--color-bg-primary);
}

/* 计算明细 */
.tax-detail { margin-top: 10px; }
.tax-detail summary {
  cursor: pointer; min-height: 32px; display: flex; align-items: center; gap: 6px;
  font-size: 12.5px; font-weight: 700; color: var(--color-text-brand);
}
.tax-detail summary:hover { text-decoration: underline; text-underline-offset: 3px; }
.ld-detail { margin-top: 6px; border-top: 1px solid var(--color-border-primary); padding-top: 6px; }
.ld-detail-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px 26px; margin-top: 4px; }
.ld-detail-grid .t-row { padding: 6px 0; font-size: 12px; }
.ld-detail-grid .t-row.sub { margin-top: 4px; color: var(--color-text-primary); }
.ld-detail-grid .t-row.note { font-size: 11px; }
.ld-footnote { margin: 10px 0 0; font-size: 11.5px; line-height: 1.65; color: var(--color-text-tertiary); }
.tax-guide-link { margin: 6px 0 0; font-size: 11.5px; line-height: 1.7; color: var(--color-text-tertiary); }
.tax-guide-link b { color: var(--color-text-secondary); }
.tax-guide-link a { color: var(--color-text-brand); text-decoration: underline; text-underline-offset: 2px; }

/* 所得率试算 */
.ld-badge {
  display: inline-flex; align-items: center; gap: 6px; height: 25px; padding: 0 10px; border-radius: 7px;
  font-size: 11px; font-weight: 700; white-space: nowrap; border: 1px solid transparent;
}
.ld-badge i { width: 6px; height: 6px; border-radius: 50%; display: block; background: currentColor; }
.ld-badge.warn { color: var(--color-alert-title-warning); background: var(--color-alert-bg-warning); border-color: var(--color-alert-border-warning); }
.ld-badge.mid { color: var(--color-alert-title-info); background: var(--color-alert-bg-info); border-color: var(--color-alert-border-info); }
.ld-badge.ok { color: var(--color-alert-title-success); background: var(--color-alert-bg-success); border-color: var(--color-alert-border-success); }
.ld-desc { margin: 9px 0 0; font-size: 13px; line-height: 1.68; color: var(--color-text-secondary); }
.ld-range { margin-top: 12px; padding: 11px 13px 10px; border-radius: 12px; background: var(--color-bg-secondary); border: 1px solid var(--color-border-primary); }
.ld-range-labels { display: flex; justify-content: space-between; margin-bottom: 7px; font-size: 10.5px; color: var(--color-text-tertiary); font-variant-numeric: tabular-nums; }
.ld-range-track {
  position: relative; height: 7px; border-radius: 99px;
  background: linear-gradient(90deg, var(--color-bg-tertiary), var(--accent-income));
}
.ld-range-track::before {
  content: ""; position: absolute; inset: 0; border-radius: 99px;
  background: repeating-linear-gradient(90deg, transparent 0 calc(25% - 1px), color-mix(in srgb, var(--color-bg-primary) 70%, transparent) calc(25% - 1px) 25%);
}
.ld-range-pin {
  position: absolute; top: 50%; width: 16px; height: 16px; border-radius: 50%;
  background: var(--color-seal); border: 3px solid var(--color-bg-primary);
  box-shadow: 0 2px 6px rgba(120, 45, 25, .35); transform: translate(-50%, -50%);
  transition: left .2s ease; z-index: 1;
}
.ld-range-caption { margin-top: 7px; font-size: 10.5px; color: var(--color-text-tertiary); }
.ld-input-row { display: flex; align-items: flex-end; gap: 12px; margin-top: 12px; }
.ld-input-col { flex: 0 0 auto; }
.ld-input-label { display: block; font-size: 11.5px; font-weight: 700; color: var(--color-text-secondary); }
.ld-big-input {
  display: flex; align-items: center; gap: 4px; width: 104px; height: 46px; padding: 0 11px; margin-top: 5px;
  border-radius: 12px; border: 1.5px solid var(--color-seal); background: var(--color-bg-primary);
  box-shadow: 0 0 0 3px var(--color-seal-soft);
}
.ld-big-input input {
  width: 100%; min-width: 0; border: 0; outline: 0; background: transparent;
  font-family: var(--font-family-display); font-size: 26px; font-weight: 700; color: var(--color-seal-text);
  font-variant-numeric: tabular-nums; text-align: left; padding: 0;
  appearance: textfield; -moz-appearance: textfield;
}
.ld-big-input input::-webkit-outer-spin-button,
.ld-big-input input::-webkit-inner-spin-button { -webkit-appearance: none; margin: 0; }
.ld-big-input input::placeholder { font-family: var(--font-family-sans); font-size: 14px; font-weight: 500; color: var(--color-text-tertiary); }
.ld-big-input span { flex: 0 0 auto; font-size: 14px; font-weight: 600; color: var(--color-text-tertiary); }
.ld-chips { display: flex; gap: 5px; flex: 1; padding-bottom: 1px; }
.ld-chips button {
  flex: 1; height: 31px; border-radius: 8px; border: 1px solid var(--color-border-primary);
  background: var(--color-bg-secondary); color: var(--color-text-secondary);
  font: inherit; font-size: 12px; font-weight: 700; cursor: pointer; font-variant-numeric: tabular-nums;
  transition: background var(--transition-fast), color var(--transition-fast), border-color var(--transition-fast);
}
.ld-chips button:hover { border-color: var(--color-primary-700); color: var(--color-text-primary); }
.ld-chips button.on { background: var(--color-text-primary); color: var(--color-bg-primary); border-color: var(--color-text-primary); }
.ld-input-tail { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-top: 7px; font-size: 10.5px; line-height: 1.5; color: var(--color-text-tertiary); }
.ld-reset {
  flex: 0 0 auto; min-height: 28px; padding: 0 9px; border-radius: 7px; cursor: pointer;
  border: 1px solid var(--color-border-primary); background: transparent; color: var(--color-text-secondary);
  font: inherit; font-size: 11px; font-weight: 600;
}
.ld-reset:hover { border-color: var(--color-seal); color: var(--color-seal-text); }
.ld-error { margin: 5px 0 0; font-size: 11px; color: var(--color-text-danger); }
.itr-howto { margin-top: 11px; padding-top: 10px; border-top: 1px dashed var(--color-border-secondary); }
.ld-howto-title { margin-bottom: 6px; font-size: 11.5px; font-weight: 700; color: var(--color-text-secondary); }
.itr-howto ol { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 5px; }
.itr-howto li { display: flex; align-items: flex-start; gap: 7px; font-size: 11.5px; line-height: 1.55; color: var(--color-text-secondary); }
.itr-howto li i {
  flex: 0 0 auto; width: 16px; height: 16px; margin-top: 1px; border-radius: 50%;
  background: var(--color-bg-tertiary); color: var(--color-text-secondary);
  font-style: normal; font-size: 10px; font-weight: 700; display: grid; place-items: center;
}
.itr-howto li b { color: var(--color-text-primary); }
.itr-howto p { margin: 6px 0 0; font-size: 10.5px; line-height: 1.6; color: var(--color-text-tertiary); }

/* 差额曲线 */
.ld-chart-sheet { display: flex; gap: 22px; padding: 18px 24px 14px; }
.ld-chart-main { flex: 1 1 auto; min-width: 0; }
.ld-chart-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 2px; }
.ld-chart-side { flex: 0 0 286px; border-left: 1px solid var(--color-border-primary); padding-left: 22px; display: flex; flex-direction: column; justify-content: center; }
.ld-chart-side h3 { margin: 0 0 6px; font-family: var(--font-family-display); font-size: 16px; font-weight: 700; color: var(--color-text-primary); }
.ld-read { display: flex; gap: 9px; padding: 6px 0; border-bottom: 1px solid var(--color-border-primary); font-size: 11.5px; line-height: 1.6; color: var(--color-text-secondary); }
.ld-read:last-child { border-bottom: 0; padding-bottom: 0; }
.ld-read i { flex: 0 0 auto; width: 15px; font-style: normal; font-family: var(--font-family-display); font-size: 12px; font-weight: 700; color: var(--color-seal-text); padding-top: 1px; }
.ld-read b { display: block; margin-bottom: 1px; font-size: 12px; color: var(--color-text-primary); }
.ld-chart-empty {
  min-height: 176px; margin-top: 8px; border-radius: 13px; border: 1px dashed var(--color-border-secondary);
  background: var(--color-bg-secondary); display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px;
  padding: 18px; text-align: center;
}
.ld-chart-empty p { margin: 0; font-size: 13px; color: var(--color-text-secondary); }
.ld-chart-empty button {
  min-height: 34px; padding: 0 14px; border-radius: 9px; border: 1px solid var(--color-seal);
  background: var(--color-seal-soft); color: var(--color-seal-text); font: inherit; font-size: 12px; font-weight: 700; cursor: pointer;
}

/* 风险与口径折叠 */
.ld-caveats { padding: 14px 20px; }
.ld-caveats summary { cursor: pointer; font-size: 13px; font-weight: 700; color: var(--color-text-secondary); }
.ld-caveats summary:hover { color: var(--color-text-primary); }
.ld-caveat-body { display: flex; flex-direction: column; gap: 9px; margin-top: 12px; }
.ld-caveat-copy { margin: 0; font-size: 12px; line-height: 1.75; color: var(--color-text-secondary); }
.ld-caveat-copy strong { color: var(--color-text-primary); }

/* 预扣与注册步骤 */
.ld-more-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; }
.ld-inline-control { display: flex; align-items: center; gap: 8px; font-size: 12px; color: var(--color-text-secondary); white-space: nowrap; }
.ld-note { margin: 8px 0 0; font-size: 12px; line-height: 1.65; color: var(--color-text-secondary); }
.ld-withhold-chart { margin: 8px 0 2px; max-width: 820px; }
.ld-withhold-rows { max-width: 640px; margin-top: 4px; }
.ld-withhold .ld-footnote { margin-top: 6px; }
.ld-more-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 18px; align-items: start; }
.ld-steps h2 { margin-bottom: 12px; }
.ld-steps :deep(.n-steps) { font-size: 12px; }
.ld-oldchart summary { cursor: pointer; font-family: var(--font-family-display); font-size: 17px; font-weight: 700; color: var(--color-text-primary); }
.ld-oldchart-body { margin-top: 12px; }

@media (max-width: 1120px) {
  .ld-grid { grid-template-columns: 1fr; }
}
@media (max-width: 860px) {
  .ld-chart-sheet { flex-direction: column; gap: 14px; }
  .ld-chart-side { flex-basis: auto; border-left: 0; border-top: 1px solid var(--color-border-primary); padding-left: 0; padding-top: 12px; }
  .ld-more-grid { grid-template-columns: 1fr; }
}
@media (max-width: 640px) {
  .tax-page { gap: 14px; }
  .ld-sheet { padding: 16px 14px; border-radius: 16px; }
  .ld-sheet h2 { font-size: 18px; }
  .ld-sheet-head { flex-wrap: wrap; gap: 8px; }
  .ld-versus { grid-template-columns: 1fr; gap: 14px; margin-top: 14px; }
  .ld-vs-mid { display: none; }
  .ld-side + .ld-side { padding-top: 13px; border-top: 1px solid var(--color-border-primary); }
  .ld-bignum { font-size: 36px; margin-top: 8px; }
  .ld-bignum.pending { font-size: 27px; }
  .ld-side-meta { margin-top: 7px; font-size: 12px; }
  .ld-bar { margin-top: 10px; }
  .ld-detail-grid { grid-template-columns: 1fr; gap: 0 18px; }
  .ld-detail-grid .tax-block + .tax-block { margin-top: 8px; padding-top: 8px; border-top: 1px dashed var(--color-border-primary); }
  .ld-input-row { flex-direction: column; align-items: stretch; gap: 9px; }
  .ld-big-input { width: 100%; }
  .ld-chips { padding-bottom: 0; }
  .ld-chips button { height: 38px; }
  .ld-chart-head { align-items: flex-start; flex-direction: column; gap: 4px; }
  .ld-more-head { flex-direction: column; align-items: flex-start; gap: 9px; }
  .ld-inline-control { width: 100%; justify-content: space-between; }
  .ld-caveats { padding: 13px 14px; }
  .ld-verdict-v b { font-size: 17px; }
}
</style>
