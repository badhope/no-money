import { test, expect } from '@playwright/test'
import { dismissOnboarding } from './helpers'

test.describe('按身份分流的第一课', () => {
  test('首页先选身份：5 个快捷入口 + 5 张角色卡；点身份直接推对应第一课，还能切换', async ({ page }) => {
    await page.goto('/start')
    await dismissOnboarding(page)

    const quick = page.locator('.start-role-quick')
    await expect(quick).toBeVisible()
    await expect(quick.locator('button')).toHaveCount(5)
    for (const label of ['实习生', '刚毕业', '已就业', '灵活就业', '待业找工作']) {
      await expect(quick.getByRole('button', { name: label, exact: true })).toBeVisible()
    }
    await expect(page.locator('.start-roles')).toContainText('五种身份')
    await expect(page.locator('.start-role-card')).toHaveCount(5)

    await quick.getByRole('button', { name: '实习生', exact: true }).click()
    await expect(page).toHaveURL(/\/path\?role=intern/)
    await expect(page.locator('.role-switch-btn.active')).toHaveText('实习生')
    await expect(page.locator('.grad-hero .ux-crumb')).toContainText('实习生')
    await expect(page.locator('.grad-lesson')).toHaveCount(6)
    await expect(page.locator('.grad-stage')).toHaveCount(4)
    await expect(page.locator('.grad-stage .right-card')).toHaveCount(5)
    await expect(page.locator('.grad-faq')).toHaveCount(5)
    await expect(page.locator('.csl-card')).toHaveCount(4)

    // 页面顶部可随时切换身份：已就业 → 刚毕业走 /graduate
    await page.locator('.role-switch').getByRole('button', { name: '已就业', exact: true }).click()
    await expect(page).toHaveURL(/role=employed/)
    await expect(page.locator('.role-switch-btn.active')).toHaveText('已就业')
    await expect(page.locator('.grad-lesson')).toHaveCount(8)
    await expect(page.locator('.grad-stage')).toHaveCount(6)
    await expect(page.locator('.grad-stage .right-card')).toHaveCount(15)

    await page.locator('.role-switch').getByRole('button', { name: '刚毕业', exact: true }).click()
    await expect(page).toHaveURL(/\/graduate/)
    await expect(page.locator('.role-switch-btn.active')).toHaveText('刚毕业')
    await expect(page.locator('.grad-stage .right-card')).toHaveCount(13)

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)
    expect(overflow, '身份切换后不得横向溢出').toBeLessThanOrEqual(1)
  })

  test('实习生页：6 个常识、4 步清单、常见追问、可打勾/导出/问 AI', async ({ page }) => {
    await page.goto('/path?role=intern')
    await dismissOnboarding(page)

    await expect(page.getByText(/实习不是“打杂”/)).toBeVisible()
    await expect(page.locator('.grad-lesson').first()).toContainText('实习协议和劳动合同')
    await expect(page.locator('.grad-stage .right-card').first()).toContainText('实习协议怎么签')

    // 常识是闪卡：一次只展开一张，点第二张切换
    const lessonTiles = page.locator('.grad-lesson')
    await expect(lessonTiles.nth(1)).not.toHaveClass(/active/)
    await lessonTiles.nth(1).click()
    await expect(lessonTiles.nth(1)).toHaveClass(/active/)
    await expect(page.locator('.gl-detail h4')).toContainText('实习报酬怎么算')

    // 多知道一点能展开
    const more = page.locator('.gl-more').first()
    await more.locator('summary').click()
    await expect(more).toHaveAttribute('open', '')

    // 步骤一次只显示一个阶段，点第 2 步切换，底部的下一阶段可前进
    await expect(page.locator('.grad-stage:visible')).toHaveCount(1)
    await expect(page.locator('.grad-stage:visible')).toContainText('先查公司，再签协议')
    await page.locator('.gstep-chip').filter({ hasText: '实习中' }).click()
    await expect(page.locator('.grad-stage:visible')).toContainText('安全、报酬、证据')
    await expect(page.locator('.gstep-chip').filter({ hasText: '实习中' })).toHaveClass(/active/)
    await page.locator('.grad-stage:visible .gs-next').click()
    await expect(page.locator('.grad-stage:visible')).toContainText('转正要签劳动合同')

    // 回到第 1 步后再勾选
    await page.locator('.gstep-chip').filter({ hasText: '实习前' }).click()
    await expect(page.locator('.grad-stage:visible')).toContainText('先查公司，再签协议')

    // 常见追问
    const faq = page.locator('.grad-faq').first()
    await faq.locator('summary').click()
    await expect(faq).toHaveAttribute('open', '')

    // 选城市换本地官方入口
    await page.locator('#grad-city-select').selectOption('beijing')
    await expect(page.getByText('本地官方入口 · 北京')).toBeVisible()

    // 全部加入我的清单、标记已办、刷新保留、导出、分享
    await expect(page.getByRole('button', { name: '分享清单' })).toBeVisible()
    await page.getByRole('button', { name: '全部加入我的清单' }).click()
    await expect(page.locator('.gpc-note')).toContainText('已加入我的清单：5 条')
    const firstCard = page.locator('.grad-stage:visible .right-card').first()
    await firstCard.getByRole('button', { name: '标记已办' }).click()
    await expect(page.getByText('1 / 5 已办').first()).toBeVisible()

    await page.reload()
    await dismissOnboarding(page)
    await expect(page.getByText('1 / 5 已办').first()).toBeVisible()

    const downloadPromise = page.waitForEvent('download')
    await page.getByRole('button', { name: '导出清单' }).click()
    const download = await downloadPromise
    expect(download.suggestedFilename()).toContain('实习生')

    // 问 AI 带入身份与当前城市
    await page.locator('#grad-city-select').selectOption('beijing')
    await page.locator('.grad-tool-ai').click()
    await expect(page.locator('.chat-panel')).toBeVisible()
    await expect(page.locator('.chat-panel textarea')).toHaveValue(/北京/)
    await expect(page.locator('.chat-panel textarea')).toHaveValue(/我是实习生/)
  })

  test('已就业 / 灵活就业 / 待业找工作：各有专属常识、清单和追问，无横向溢出', async ({ page }) => {
    const cases = [
      ['employed', 8, 6, 15, '工资条每月对一次', '合同到期不续签'],
      ['flex', 6, 5, 11, '自己交的是养老', '没有单位，能交职工社保吗'],
      ['jobseeker', 6, 4, 9, '失业金不是自动到账', '主动辞职能领失业金吗'],
    ] as const
    for (const [role, lessons, stages, cards, lessonText, faqText] of cases) {
      await page.goto(`/path?role=${role}`)
      await dismissOnboarding(page)
      await expect(page.locator('.grad-lesson')).toHaveCount(lessons)
      await expect(page.locator('.grad-stage')).toHaveCount(stages)
      await expect(page.locator('.grad-stage .right-card')).toHaveCount(cards)
      await expect(page.locator('.grad-faq')).toHaveCount(5)
      await expect(page.getByText(lessonText).first()).toBeVisible()
      await expect(page.getByText(faqText).first()).toBeVisible()
      const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)
      expect(overflow, `${role} 不得横向溢出`).toBeLessThanOrEqual(1)
    }
  })

  test('三步向导新增「实习生 / 待业找工作」身份，选实习生会推实习协议教程', async ({ page }) => {
    await page.goto('/start')
    await dismissOnboarding(page)

    const wizard = page.getByRole('region', { name: '三步办事向导' })
    await wizard.getByRole('button', { name: '下一步' }).click()
    const identity = wizard.getByRole('group', { name: '选择身份' })
    await expect(identity.getByRole('button')).toHaveCount(6)
    for (const label of ['实习生', '待业/找工作']) {
      await expect(identity.getByRole('button', { name: new RegExp(label) })).toBeVisible()
    }
    await identity.getByRole('button', { name: /实习生/ }).click()
    await wizard.getByRole('button', { name: '下一步' }).click()
    await wizard.getByRole('button', { name: '生成我的清单', exact: true }).click()

    await expect(page.getByText('你的清单')).toBeVisible()
    const cards = page.locator('.rw-list .right-card')
    expect(await cards.count()).toBeGreaterThanOrEqual(3)
    expect(await cards.count()).toBeLessThanOrEqual(7)
    await expect(cards.first()).toContainText('实习协议')
    await expect(page.locator('.rw-list .right-card .rc-link').first()).toHaveAttribute('href', /^https:\/\//)
    await page.getByRole('button', { name: /看实习生第一课/ }).click()
    await expect(page).toHaveURL(/\/path\?role=intern/)
  })

  test('看过的身份会记住：首页出现「上次看的是…继续」', async ({ page }) => {
    await page.goto('/path?role=employed')
    await dismissOnboarding(page)
    await page.goto('/start')
    await dismissOnboarding(page)

    const cont = page.locator('.start-role-continue')
    await expect(cont).toBeVisible()
    await expect(cont).toContainText('已就业')
    await cont.click()
    await expect(page).toHaveURL(/role=employed/)
  })
})
