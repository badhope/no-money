import { test, expect } from '@playwright/test'
import { dismissOnboarding } from './helpers'

test.describe('毕业第一课：大学生第一次上班', () => {
  test('首页横幅进入：8 个常识、6 步、13 条可办教程，无横向溢出', async ({ page }) => {
    await page.goto('/start')
    await dismissOnboarding(page)

    const quick = page.locator('.start-role-quick')
    await expect(quick).toBeVisible()
    await expect(quick.locator('button')).toHaveCount(5)
    const roles = page.locator('.start-roles')
    await expect(roles).toBeVisible()
    await expect(roles.locator('.start-role-card')).toHaveCount(5)
    const graduateCard = roles.locator('.start-role-card').filter({ hasText: '刚毕业' })
    await expect(graduateCard).toBeVisible()
    await graduateCard.click()

    await expect(page).toHaveURL(/\/graduate/)
    await expect(page.getByText(/第一次走进社会/)).toBeVisible()
    await expect(page.locator('.grad-lesson')).toHaveCount(8)
    await expect(page.locator('.grad-stage')).toHaveCount(6)
    await expect(page.locator('.grad-stage .right-card')).toHaveCount(13)
    await expect(page.locator('.grad-stage .right-card .rc-link').first()).toHaveAttribute('href', /^https:\/\//)
    await expect(page.getByText('先懂这 8 件事').first()).toBeVisible()
    await expect(page.locator('.grad-lesson').first()).toContainText('五险一金，到底是哪几样？')
    await expect(page.locator('.gl-detail')).toContainText('五险一金，到底是哪几样？')
    await expect(page.locator('.grad-nation-link')).toHaveCount(6)
    await expect(page.locator('.grad-faq')).toHaveCount(6)
    await expect(page.getByText('试用期被辞退怎么办？')).toBeVisible()
    await expect(page.getByRole('button', { name: '分享清单' })).toBeVisible()

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)
    expect(overflow, '毕业第一课不得横向溢出').toBeLessThanOrEqual(1)
  })

  test('选城市自动换本地四类官方入口，不改测算城市也能用', async ({ page }) => {
    await page.goto('/graduate')
    await dismissOnboarding(page)

    const select = page.locator('#grad-city-select')
    await expect(select).toBeVisible()
    await select.selectOption('beijing')
    await expect(page.getByText('本地官方入口 · 北京')).toBeVisible()
    await expect(page.locator('.csl-card')).toHaveCount(4)
    for (const label of ['社会保险', '医疗保险', '住房公积金', '就业服务']) {
      await expect(page.locator('.csl-card').filter({ hasText: label })).toHaveCount(1)
    }
    await expect(page.locator('.csl-card').first()).toHaveAttribute('href', /^https:\/\/rsj\.beijing\.gov\.cn/)

    await select.selectOption('chaozhou')
    await expect(page.getByText('本地官方入口 · 潮州')).toBeVisible()
    await expect(page.locator('.csl-card')).toHaveCount(4)
    await expect(page.locator('.csl-card').first()).toHaveAttribute('href', /^https:\/\//)
  })

  test('全部加入我的清单、标记已办、刷新还在、可导出', async ({ page }) => {
    await page.goto('/graduate')
    await dismissOnboarding(page)

    await page.getByRole('button', { name: '全部加入我的清单' }).click()
    await expect(page.locator('.gpc-note')).toContainText('已加入我的清单：13 条')
    await expect(page.getByText('0 / 13 已办').first()).toBeVisible()

    const firstCard = page.locator('.grad-stage .right-card').first()
    await firstCard.getByRole('button', { name: '标记已办' }).click()
    await expect(firstCard).toHaveClass(/is-done/)
    await expect(page.getByText('1 / 13 已办').first()).toBeVisible()
    await expect(page.locator('.grad-map-list li').first()).toHaveClass(/done/)

    const raw = await page.evaluate(() => localStorage.getItem('nomoney_rights_checklist_v1') || '')
    expect(raw).toContain('right-grad-archive')
    expect(raw).not.toContain('salary')

    await page.reload()
    await dismissOnboarding(page)
    await expect(page.getByText('1 / 13 已办').first()).toBeVisible()
    await expect(page.locator('.grad-stage .right-card').first()).toHaveClass(/is-done/)

    const downloadPromise = page.waitForEvent('download')
    await page.getByRole('button', { name: '导出清单' }).click()
    const download = await downloadPromise
    expect(download.suggestedFilename()).toContain('毕业第一课')
  })

  test('多知道一点和常见追问可展开；问 AI 会带入毕业生问题和当前城市', async ({ page }) => {
    await page.goto('/graduate')
    await dismissOnboarding(page)

    const more = page.locator('.gl-more').first()
    await more.locator('summary').click()
    await expect(more).toHaveAttribute('open', '')
    const faq = page.locator('.grad-faq').first()
    await faq.locator('summary').click()
    await expect(faq).toHaveAttribute('open', '')

    await page.locator('#grad-city-select').selectOption('chaozhou')
    await page.getByRole('button', { name: '问 AI：把情况说给它听' }).click()
    await expect(page.locator('.chat-panel')).toBeVisible()
    await expect(page.locator('.chat-panel textarea')).toHaveValue(/潮州/)
    await expect(page.locator('.chat-panel textarea')).toHaveValue(/刚毕业的大学生/)
  })

  test('怎么弄新增「入职」分类：10 条教程，可按原话搜到第一次交社保', async ({ page }) => {
    await page.goto('/guides')
    await dismissOnboarding(page)

    const onboard = page.locator('.guides-cat').filter({ hasText: /^入职/ })
    await expect(onboard).toBeVisible()
    await onboard.click()
    await expect(page).toHaveURL(/cat=onboard/)
    const cards = page.locator('.right-card')
    await expect(cards).toHaveCount(10)
    const cats = await cards.locator('.rc-cat').allTextContents()
    expect(cats.every((t) => t.includes('入职'))).toBe(true)

    await page.locator('.guides-cat').filter({ hasText: /^全部/ }).click()
    const search = page.locator('.guides-search input')
    await search.fill('第一次交社保怎么查')
    await expect(page.getByText('找到 1 条相关教程')).toBeVisible()
    await expect(page.locator('.right-card').first()).toContainText('第一次交社保')
    await expect(page.getByRole('link', { name: /毕业第一课/ })).toBeVisible()
  })
})
