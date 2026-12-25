/**
 * 企业职工工资条到手指南：
 * 只使用用户填写的「税前月薪 + 个人五险一金 + 专项附加扣除」，
 * 不推断企业缴费比例、不补地方社保费率、不把灵活就业费率套到职工身上。
 */
import type { CityRule } from '../../types'
import { adaptLaborRule, toCent, toYuan } from '../adapters/ruleAdapters'
import { calcWageAnnual } from '../../domain/tax/wage'
import { ok, err, type Result } from '../../domain/shared/result'
import { AppError } from '../errors'
import { round2 } from '../../utils/number'

export interface EmployeePayInput {
  monthlyGross: number
  monthlySocialFund: number
  monthlySpecialDeduction: number
}

export interface EmployeePayResult {
  monthlyGross: number
  monthlySocialFund: number
  monthlySpecialDeduction: number
  annualGross: number
  annualTaxable: number
  annualTax: number
  monthlyTaxAverage: number
  annualNet: number
  monthlyNet: number
  effectiveRate: number
  /** 用户填的个人扣款合计是否超过税前工资；为 true 时 UI 必须提示核对 */
  deductionsExceedGross: boolean
}

export function calcEmployeePay(
  input: EmployeePayInput,
  rule: CityRule,
): Result<EmployeePayResult, AppError> {
  const values = [input.monthlyGross, input.monthlySocialFund, input.monthlySpecialDeduction]
  if (!values.every(Number.isFinite) || values.some(v => v < 0)) {
    return err(AppError.validation('税前工资、个人五险一金和专项附加扣除都必须是 0 或正数'))
  }

  const wage = calcWageAnnual(
    toCent(input.monthlyGross),
    toCent(input.monthlySocialFund),
    toCent(input.monthlySpecialDeduction),
    adaptLaborRule(rule.tax.laborRemuneration),
  )
  if (!wage.ok) return err(AppError.validation(wage.error.message))

  return ok({
    // 这三个是用户输入的「元」，不是分；只有 domain 输出才需要 toYuan
    monthlyGross: round2(input.monthlyGross),
    monthlySocialFund: round2(input.monthlySocialFund),
    monthlySpecialDeduction: round2(input.monthlySpecialDeduction),
    annualGross: toYuan(wage.value.annualGross),
    annualTaxable: toYuan(wage.value.annualTaxable),
    annualTax: toYuan(wage.value.annualTax),
    monthlyTaxAverage: toYuan(wage.value.monthlyTaxAverage),
    annualNet: toYuan(wage.value.annualNet),
    monthlyNet: toYuan(wage.value.monthlyNet),
    effectiveRate: Math.round(Number(wage.value.effectiveRate) * 100 * 100) / 100,
    deductionsExceedGross: input.monthlySocialFund > input.monthlyGross,
  })
}


export interface ReverseGrossResult {
  /** 使月到手达到目标所需的最低税前月薪（元，向上取到分） */
  monthlyGross: number
  monthlyNet: number
  monthlyTaxAverage: number
  annualTax: number
  effectiveRate: number
}

/**
 * 反推税前：想拿到 targetMonthlyNet 的月到手，税前月薪至少要开多少。
 *
 * 口径与 calcEmployeePay 完全一致（年度综合所得、年度税后 ÷ 12），
 * 个人五险一金与专项附加扣除按用户填的值固定，不随税前自动缩放——不替用户假设缴费费率。
 * 单调性：税前越高月到手越高，因此用二分查找找「月到手 ≥ 目标」的最小税前（精确到 0.01 元）。
 */
export function reverseEmployeeGross(
  targetMonthlyNet: number,
  monthlySocialFund: number,
  monthlySpecialDeduction: number,
  rule: CityRule,
): Result<ReverseGrossResult, AppError> {
  if (!Number.isFinite(targetMonthlyNet) || targetMonthlyNet <= 0) {
    return err(AppError.validation('想拿到的月到手必须是正数'))
  }
  if (!Number.isFinite(monthlySocialFund) || monthlySocialFund < 0
    || !Number.isFinite(monthlySpecialDeduction) || monthlySpecialDeduction < 0) {
    return err(AppError.validation('个人五险一金和专项附加扣除都必须是 0 或正数'))
  }
  if (monthlySocialFund > targetMonthlyNet) {
    return err(AppError.validation('个人五险一金已经高于想拿到的月到手，税前再高也追不上'))
  }
  const evaluate = (gross: number): EmployeePayResult | null => {
    const r = calcEmployeePay({ monthlyGross: gross, monthlySocialFund, monthlySpecialDeduction }, rule)
    return r.ok ? r.value : null
  }
  let lo = 0
  let hi = Math.max(targetMonthlyNet + monthlySocialFund, 1000)
  let hiValue = evaluate(hi)
  // 上限逐次翻倍，直到月到手达到目标（极端扣除下也能收敛）
  for (let i = 0; i < 24 && (!hiValue || hiValue.monthlyNet < targetMonthlyNet); i++) {
    hi *= 2
    hiValue = evaluate(hi)
  }
  if (!hiValue || hiValue.monthlyNet < targetMonthlyNet) {
    return err(AppError.validation('目标月到手过高，超出可反推范围'))
  }
  for (let i = 0; i < 60; i++) {
    const mid = (lo + hi) / 2
    const value = evaluate(mid)
    if (value && value.monthlyNet >= targetMonthlyNet) hi = mid
    else lo = mid
  }
  const gross = Math.ceil(hi * 100) / 100
  const final = evaluate(gross)
  if (!final) return err(AppError.validation('反推失败，请检查输入'))
  return ok({
    monthlyGross: gross,
    monthlyNet: final.monthlyNet,
    monthlyTaxAverage: final.monthlyTaxAverage,
    annualTax: final.annualTax,
    effectiveRate: final.effectiveRate,
  })
}
