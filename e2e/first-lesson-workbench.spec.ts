import { test, expect } from '@playwright/test'
import { dismissOnboarding } from './helpers'

test.describe('第一课 3D 办事桌与动态背景', () => {
  // CI 软件渲染下 3D 首帧/交互较慢，3D 专项用例放宽到 120 秒，避免正常慢渲染被 45 秒总超时误杀
  test.describe.configure({ timeout: 120_000 })
  test('桌面渲染、点图例换常识、盖章、下一步与刷新保留', async ({ page }) => {
    await page.goto('/graduate')
    await dismissOnboarding(page)
    const flw = page.locator('.flw')
    await expect(flw).toBeVisible()
    await expect(page.locator('.pib')).toHaveCount(1)
    // WebGL2 可用时场景应就绪；若 CI 无 GPU 允许回退但必须给出说明（不把回退说成 3D）
    const mount = page.locator('.flw-mount')
    const ready = await page.waitForFunction(() => {
      const el = document.querySelector('.flw-mount') as HTMLElement | null
      return el?.dataset.scene === 'ready' || Boolean(document.querySelector('.flw-failed'))
    }, null, { timeout: 20000 }).then(() => true).catch(() => false)
    expect(ready).toBe(true)
    if (await page.locator('.flw-failed').count()) {
      await expect(page.locator('.flw-fallback')).toContainText('当前设备没开 3D')
    } else {
      await expect(mount).toHaveAttribute('data-scene', 'ready')
      await expect(page.locator('.flw-mount canvas')).toBeVisible()
    }

    await expect(page.locator('.flw-legend-item')).toHaveCount(5)

    // 点手册图例 → 切到「医保怎么用」，下方闪卡同步选中
    await page.locator('.flw-legend-item[data-prop="handbook"]').click()
    await expect(page.locator('.flw-panel h4')).toContainText('医保怎么用')
    await expect(page.locator('.grad-lesson.active .gl-title')).toContainText('医保怎么用')

    // 侧栏盖章 → 已懂 + 闪卡角标
    await page.locator('[data-testid="flw-stamp"]').click()
    await expect(page.locator('.flw-pill')).toContainText('1 / 5 已懂')
    await expect(page.locator('.flw-legend-item.understood')).toHaveCount(1)
    await expect(page.locator('.grad-lesson.active .gl-understood')).toBeVisible()

    // 下一步：按钮显示第一件未办，点击后只显示对应阶段
    const nextBtn = page.locator('[data-testid="grad-next"]')
    await expect(nextBtn).toBeVisible()
    await expect(nextBtn).toContainText('下一步')
    await nextBtn.click()
    await expect(page.locator('.grad-stage:visible')).toHaveCount(1)

    // 刷新后「已懂」仍在
    await page.reload()
    await dismissOnboarding(page)
    await expect(page.locator('.flw-pill')).toContainText('1 / 5 已懂')
    await expect(page.locator('.gl-understood')).toHaveCount(1)

    // 再次选中手册可撤销
    await page.locator('.flw-legend-item[data-prop="handbook"]').click()
    await page.locator('.flw-undo').click()
    await expect(page.locator('.flw-pill')).toContainText('0 / 5 已懂')
  })

  test('实习生第一课：桌面标签换成实习主题，详情侧栏盖章联动 3D 进度，无横向溢出', async ({ page }) => {
    await page.goto('/path?role=intern')
    await dismissOnboarding(page)
    await expect(page.locator('.flw')).toBeVisible()
    const legend = await page.locator('.flw-legend-copy b').allInnerTexts()
    expect(legend).toContain('实习协议')
    expect(legend).toContain('实习报酬')
    expect(legend).toHaveLength(5)

    await page.locator('.flw-legend-item[data-prop="folder"]').click()
    await expect(page.locator('.flw-panel h4')).toContainText('学校')
    await expect(page.locator('.grad-lesson.active .gl-title')).toContainText('三方')

    await page.locator('[data-testid="lesson-stamp"]').click()
    await expect(page.locator('.flw-pill')).toContainText('1 / 5 已懂')
    await expect(page.locator('.grad-lesson.active .gl-understood')).toBeVisible()

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
    expect(overflow).toBeLessThanOrEqual(0)
  })

  test('桌面端：拖印章到合同纸落纸盖章，纸张与印章有真实拖拽交互', async ({ page }, testInfo) => {
    test.skip(testInfo.project.name !== 'desktop-chromium', '只验证桌面 1440 布局的物理拖拽')
    await page.goto('/graduate')
    await dismissOnboarding(page)
    const status = await page.waitForFunction(() => {
      const el = document.querySelector('.flw-mount') as HTMLElement | null
      return el?.dataset.scene === 'ready' ? 'ready' : (document.querySelector('.flw-failed') ? 'failed' : '')
    }, null, { timeout: 20000 }).then((h) => h.jsonValue()).catch(() => 'failed')
    test.skip(status !== 'ready', '当前环境无 WebGL2，跳过 3D 拖拽用例')
    await page.locator('.flw').scrollIntoViewIfNeeded()
    await page.waitForTimeout(700)
    const box = await page.locator('.flw-mount canvas').boundingBox()
    expect(box).not.toBeNull()
    if (!box) return
    const sx = box.x + box.width * 0.908
    const sy = box.y + box.height * 0.575
    const tx = box.x + box.width * 0.47
    const ty = box.y + box.height * 0.37
    await page.mouse.move(sx, sy)
    await page.waitForTimeout(150)
    await page.mouse.down()
    await page.waitForTimeout(100)
    await page.mouse.move((sx + tx) / 2, sy - 20, { steps: 8 })
    await page.waitForTimeout(80)
    await page.mouse.move(tx, ty, { steps: 10 })
    await page.waitForTimeout(100)
    await page.mouse.up()
    // 落纸后印章自动盖到合同上：面板选中合同、已懂 1/5
    await expect(page.locator('.flw-panel h4')).toContainText('签劳动合同', { timeout: 12000 })
    await expect(page.locator('.flw-pill')).toContainText('1 / 5 已懂', { timeout: 12000 })
    await expect(page.locator('.flw-legend-item[data-prop="contract"].understood')).toHaveCount(1)
  })
})
