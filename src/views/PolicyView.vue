<template>
  <div class="policy-page">
  <PageHeading />
  <div>
    <section class="ux-page-head">
      <div class="ux-head-copy">
        <div class="ux-crumb">政策与数据 <span>/</span> 依据与来源</div>
        <h2 class="ux-title">每条政策，<em>都能翻到原文</em>。</h2>
        <p class="ux-lede">
          查法规依据与数据来源：每条政策都标了文号、施行状态和原文链接，「待核实」条目请勿对外引用。办事清单和教程请去
          <router-link class="link-brand" to="/start">办事入口</router-link>。
        </p>
      </div>
      <div class="ux-head-tools">
        <span class="ux-pill"><i></i>{{ freshnessOverview.totals.total ? `官方 ${freshnessOverview.totals.official} / ${freshnessOverview.totals.total} 条来源` : '52 城 · 来源可追溯' }}</span>
      </div>
    </section>

    <n-tabs type="line" v-model:value="activeTab">
      <n-tab-pane name="policy" tab="政策原文">
        <!-- 一张小概览：几份文件、各状态多少，先用眼睛扫一遍再看长列表 -->
        <div class="policy-sum" role="group" aria-label="政策文件概览">
          <div class="ps-cell ps-total">
            <span class="ps-num">{{ policyTotal }}</span>
            <span class="ps-lab">份文件</span>
            <small>国家级 {{ policies.national.length }} · 广东地方 {{ policies.guangdong.length }}</small>
          </div>
          <div v-for="st in policyStatusStats" :key="st.status" class="ps-cell">
            <span class="ps-num">{{ st.count }}</span>
            <span class="ps-lab">{{ st.status }}</span>
          </div>
        </div>

        <h2 class="group-title">国家级</h2>
        <div class="policy-list is-grid">
          <FoldCard v-for="p in policies.national" :key="p.id">
            <template #header>
              <n-tag :type="statusType(p.status)" size="small" :bordered="false">{{ p.status }}</n-tag>
              <strong class="pi-title">{{ p.title }}</strong>
              <span v-if="p.docNo" class="pi-doc pi-doc-end">{{ p.docNo }}</span>
            </template>
            <div class="pi-meta">
              <span v-if="p.effectiveFrom">施行/报送：{{ p.effectiveFrom }}</span>
              <a v-if="p.url" :href="p.url" target="_blank" rel="noopener noreferrer" class="pi-link">原文</a>
            </div>
            <p class="pi-summary">{{ p.summary }}</p>
            <p v-if="p.caveat" class="pi-caveat">注意：{{ p.caveat }}</p>
          </FoldCard>
        </div>

        <h2 class="group-title">{{ provinceTabLabel }}</h2>
        <!-- 当前城市不在广东时，本页内容与用户所在省份无关，必须说明而不是默默展示 -->
        <n-alert v-if="currentProvince && currentProvince !== '广东'" type="info" :show-icon="true" style="margin-bottom: 10px">
          你当前测算城市是<b>{{ store.rule?.cityName }}</b>（{{ currentProvince }}）。
          本页收录的是<b>广东省</b>的地方性政策原文，与你所在省份的地区性规定不同，
          不能直接套用——请以{{ currentProvince }}人社/医保部门的现行文件为准。
          全国性政策见上方「国家级」。
        </n-alert>
        <div class="policy-list is-grid">
          <FoldCard v-for="p in policies.guangdong" :key="p.id">
            <template #header>
              <n-tag :type="statusType(p.status)" size="small" :bordered="false">{{ p.status }}</n-tag>
              <strong class="pi-title">{{ p.title }}</strong>
              <span v-if="p.docNo" class="pi-doc pi-doc-end">{{ p.docNo }}</span>
            </template>
            <div class="pi-meta">
              <span v-if="p.effectiveFrom">施行/报送：{{ p.effectiveFrom }}</span>
              <a v-if="p.url" :href="p.url" target="_blank" rel="noopener noreferrer" class="pi-link">原文</a>
            </div>
            <p class="pi-summary">{{ p.summary }}</p>
            <p v-if="p.caveat" class="pi-caveat">注意：{{ p.caveat }}</p>
          </FoldCard>
        </div>

        <h2 class="group-title">本省政策核查清单</h2>
        <n-card class="card" style="margin-top: 0" :title="`${currentProvince || '你所在省'}：该查哪几份文件`">
          <p class="desc" style="margin-bottom:10px">
            本产品逐条核验并收录了<b>广东省</b>的地方文件；其余省份不编造文号与数值，而是列出
            <b>决定测算结果的六类文件</b>与检索路径。拿到原文后，填进左侧「本省法定参数」即可让测算锚定本省口径。
          </p>
          <div class="policy-list">
            <FoldCard v-for="item in provinceChecklist" :key="item.key">
              <template #header>
                <span class="src-key">{{ item.title }}</span>
              </template>
              <p class="src-note">{{ item.why }}</p>
            </FoldCard>
          </div>
          <n-alert type="info" :show-icon="true" style="margin-top: 10px">
            <div><b>检索路径（任选其一）</b></div>
            <div style="margin-top:4px">
              ① <b>{{ resolvedChannel?.services.social.name ?? '本省人社厅' }}</b>官网「政策文件/规范性文件」栏目；
              ② 本省政务服务网（{{ resolvedChannel?.portalName ?? '省级政务服务平台' }}）搜索文件名；
              ③ 拨 <b>12333</b> 直接问「本省今年灵活就业养老/医保缴费基数上下限是多少」。
            </div>
            <div v-if="resolvedChannel?.services.social.url || resolvedChannel?.portalUrl" style="margin-top:6px">
              官网入口：
              <a v-if="resolvedChannel?.services.social.url" :href="resolvedChannel.services.social.url" target="_blank" rel="noopener noreferrer" class="pi-link">{{ resolvedChannel.services.social.name }}</a>
              <span v-if="resolvedChannel?.services.social.url && resolvedChannel?.portalUrl"> · </span>
              <a v-if="resolvedChannel?.portalUrl" :href="resolvedChannel.portalUrl" target="_blank" rel="noopener noreferrer" class="pi-link">{{ resolvedChannel.portalName }}</a>
            </div>
          </n-alert>
        </n-card>
      </n-tab-pane>

      <n-tab-pane name="sources" tab="数据溯源">
        <n-card class="card src-panel" style="margin-top: 0" title="城市数据可信度">
          <div v-if="freshnessLoading" class="df-loading">正在读取 52 城规则…</div>
          <n-alert v-else-if="freshnessError" type="warning" :show-icon="true" style="margin-bottom: 12px">{{ freshnessError }}</n-alert>
          <div v-if="!freshnessLoading && freshnessOverview.loaded" class="src-overview">
            <section class="src-col">
              <p class="src-kicker">城市完整度</p>
              <div class="src-headline">
                <b>{{ completeness.totals.complete }}<span>/ {{ completeness.totals.cities }}</span></b>
                <em>城政策参数已全部核完</em>
              </div>
              <p class="src-sub">
                广东 21 市全部核完；全国还有 <strong>{{ completeness.totals.incomplete }}</strong> 城待核 {{ completeness.totals.unverifiedParams }} 项。
              </p>
              <div
                class="cp-matrix"
                role="img"
                :aria-label="`52 城政策参数完整度：${completeness.totals.complete} 城已核完，${completeness.totals.incomplete} 城共待核 ${completeness.totals.unverifiedParams} 项`"
              >
                <span
                  v-for="row in completeness.rows"
                  :key="row.city"
                  class="cp-matrix-dot"
                  :class="{ 'is-gap': !row.complete, 'is-current': row.city === store.work.city }"
                  :title="row.complete ? `${row.name}：已核完` : `${row.name}：待核 ${row.gapLabels.join('、')}`"
                ></span>
              </div>
              <div class="cp-legend">
                <span><i class="cp-key cp-key-ok"></i>已核完 {{ completeness.totals.complete }} 城</span>
                <span><i class="cp-key cp-key-gap"></i>待核 {{ completeness.totals.incomplete }} 城</span>
                <span><i class="cp-key cp-key-current"></i>描边 = 当前城市</span>
              </div>
              <dl class="src-facts">
                <div><dt>政策参数已核</dt><dd>{{ completeness.totals.verifiedParams }}<span>/ {{ completeness.totals.totalParams }}</span></dd></div>
                <div><dt>官方原文</dt><dd>{{ completeness.totals.officialParams }}</dd></div>
                <div><dt>官方口径推算</dt><dd>{{ completeness.totals.derivedParams }}</dd></div>
                <div :class="{ 'is-warn': completeness.totals.unverifiedParams > 0 }"><dt>待核验</dt><dd>{{ completeness.totals.unverifiedParams }}</dd></div>
              </dl>
              <div class="src-badges">
                <span class="src-badge is-ok">广东 21 / 21 全核完</span>
                <span class="src-badge">本地官方入口 {{ channelCoveredCount }} / {{ completeness.totals.cities }} 城</span>
              </div>
              <details class="src-more">
                <summary>看 52 城明细（已核完 {{ completeness.totals.complete }} · 待核 {{ completeness.totals.incomplete }}）</summary>
                <div class="cp-groups">
                  <section class="cp-group">
                    <h4 class="cp-group-title"><span class="cp-group-dot cp-group-dot-ok"></span>已核完 · {{ completeRows.length }} 城</h4>
                    <div class="cp-grid">
                      <button
                        v-for="row in completeRows"
                        :key="row.city"
                        type="button"
                        class="cp-chip cp-ok"
                        :class="{ 'cp-current': row.city === store.work.city }"
                        :title="`${row.name}：${row.total} 项政策参数已核（官方 ${row.official} / 推算 ${row.derived}）；来源最早登记 ${oldestByCity[row.city] ?? '—'}；点击切换到${row.name}`"
                        @click="switchCity(row.city)"
                      >{{ row.name }}<template v-if="row.city === store.work.city">（当前）</template></button>
                    </div>
                  </section>
                  <section v-if="incompleteRows.length" class="cp-group">
                    <h4 class="cp-group-title"><span class="cp-group-dot cp-group-dot-gap"></span>待核 · {{ incompleteRows.length }} 城（共 {{ completeness.totals.unverifiedParams }} 项）</h4>
                    <p v-if="allGapsSoleItr" class="cp-group-note">
                      这 {{ incompleteRows.length }} 城缺的都是同一项：<b>个体户核定所得率</b>。其余城市已核到官方原文或按官方文件口径推算；这 {{ incompleteRows.length }} 城暂未检索到现行有效公告，不照搬别城数字，所以先留空、不编数。
                    </p>
                    <div class="cp-grid">
                      <button
                        v-for="row in incompleteRows"
                        :key="row.city"
                        type="button"
                        class="cp-chip cp-gap"
                        :class="{ 'cp-current': row.city === store.work.city }"
                        :title="`${row.name} 待核：${row.gapLabels.join('、')}；来源最早登记 ${oldestByCity[row.city] ?? '—'}；点击切换到${row.name}`"
                        @click="switchCity(row.city)"
                      >{{ row.name }}<template v-if="row.city === store.work.city">（当前）</template></button>
                    </div>
                  </section>
                </div>
              </details>
            </section>

            <section class="src-col src-col-sources">
              <p class="src-kicker">来源构成</p>
              <div class="src-headline">
                <b>{{ officialSharePct }}<span>%</span></b>
                <em>来源可回溯官方原文</em>
              </div>
              <p class="src-sub">已读取 {{ freshnessOverview.loaded }} / {{ CITY_REGISTRY.length }} 城，共 {{ freshnessOverview.totals.total }} 条来源。</p>
              <div class="src-donut">
                <div class="src-donut-chart">
                  <ChartBox :option="freshnessOption" :height="168" :label="freshnessLabel" />
                </div>
                <ul class="src-source-list">
                  <li><i class="src-dot src-dot-ok"></i><span>官方原文</span><b>{{ freshnessOverview.totals.official }}</b></li>
                  <li><i class="src-dot src-dot-derived"></i><span>按口径推算</span><b>{{ freshnessOverview.totals.derived }}</b></li>
                  <li><i class="src-dot src-dot-pending"></i><span>待核验</span><b>{{ freshnessOverview.totals.unverified }}</b></li>
                </ul>
              </div>
              <p v-if="unverifiedBreakdown" class="src-footnote">{{ unverifiedBreakdown }}</p>
            </section>
          </div>
          <n-empty v-else-if="!freshnessLoading" description="52 城规则均未读取，请检查网络后重试">
            <template #extra>
              <button type="button" class="df-switch" @click="reloadFreshness">重新读取</button>
            </template>
          </n-empty>
        </n-card>

        <n-card class="card src-panel" style="margin-top: 14px" title="数据更新与巡检">
          <div v-if="opsLoading" class="df-loading">正在读取更新日志与巡检状态…</div>
          <template v-else>
            <div v-if="watchStatus" class="src-patrol" :class="{ 'is-warn': watchStatus.changed > 0 }">
              <div class="src-patrol-status">
                <span class="ops-dot"></span>
                <div>
                  <b>最近巡检 {{ formatWatchTime(watchStatus.checkedAt) }}</b>
                  <span class="ops-src" :class="{ 'ops-src-live': opsSource === 'remote' }">{{ opsSource === 'remote' ? '已同步仓库最新' : '内置快照 · 联网自动更新' }}</span>
                  <p>
                    正常 <b>{{ watchStatus.ok }}</b> / {{ watchStatus.total }} 个来源页面 · 变化 <b>{{ watchStatus.changed }}</b> · 暂不可达 {{ watchStatus.unreachable }}
                  </p>
                </div>
              </div>
              <div class="src-patrol-links">
                <a class="pi-link" href="https://github.com/badhope/no-money/actions/workflows/source-watch.yml" target="_blank" rel="noopener noreferrer">手动巡检 ↗</a>
                <a class="pi-link" href="https://github.com/badhope/no-money/issues?q=is%3Aissue+is%3Aopen+%E6%95%B0%E6%8D%AE%E6%BA%90%E5%8F%98%E5%8C%96" target="_blank" rel="noopener noreferrer">变化记录 ↗</a>
              </div>
            </div>
            <p class="src-patrol-note">
              每天 09:00 自动比对 {{ watchStatus?.total || 232 }} 个政策原文 URL，发现变化会开 issue，人工复核后才改规则；不是秒级实时，也不把旧数据说成实时。
              AI 助手只依据本地知识库（最近更新 {{ updateLog?.updatedAt || '2026-12-25' }}），不联网查最新政策。
            </p>
            <div v-if="watchStatus?.changes?.length" class="ops-changes">
              <b>本次发现来源变化（待人工复核）：</b>
              <a v-for="c in watchStatus.changes" :key="c.url" :href="c.url" target="_blank" rel="noopener noreferrer" class="pi-link">{{ c.label }}</a>
            </div>
            <details v-if="updateLog?.entries?.length" class="ops-log-details">
              <summary>查看更新日志 · 最新 v{{ updateLog.entries[0].version }}（{{ updateLog.entries[0].date }}）</summary>
              <div class="ops-log">
                <div v-for="entry in updateLog.entries.slice(0, 4)" :key="entry.date + entry.version" class="ops-entry">
                  <div class="ops-entry-head">
                    <b>{{ entry.title }}</b>
                    <span>{{ entry.date }} · v{{ entry.version }}</span>
                  </div>
                  <ul>
                    <li v-for="(item, i) in entry.items" :key="i">{{ item }}</li>
                  </ul>
                </div>
              </div>
            </details>
            <p v-if="!watchStatus && !updateLog" class="desc">还没有巡检状态文件；下一次每日巡检后会出现在这里。</p>
          </template>
        </n-card>

        <n-card class="card" style="margin-top: 12px" title="当前城市参数逐条溯源">
          <p class="desc src-city-desc">
            {{ rule?.cityName || '当前城市' }}每项参数的出处与置信度：<strong>official</strong> 官方原文 · <strong>derived</strong> 据官方口径推算 · <strong>unverified</strong> 仅占位。
          </p>
          <n-alert
            v-if="rule"
            :type="sourceFreshness.unverified > 0 || sourceFreshness.staleCount > 0 ? 'warning' : 'success'"
            :show-icon="true"
            style="margin-bottom: 10px"
          >
            <div><b>本城数据状态：</b>共 {{ sourceFreshness.total }} 项参数，已核官方 {{ sourceFreshness.official }} / 推算口径 {{ sourceFreshness.derived }} / 待核验 {{ sourceFreshness.unverified }}。</div>
            <div v-if="sourceFreshness.oldestRetrievedAt" style="margin-top:3px">
              最早登记/核对日期：{{ sourceFreshness.oldestRetrievedAt }}<span v-if="sourceFreshness.staleCount">；{{ sourceFreshness.staleCount }} 项超过 12 个月未复核</span><span v-else>；暂无超过 12 个月的来源</span>。
            </div>
            <div v-if="unverifiedSourceLabels.length" style="margin-top:3px">
              待核验：{{ unverifiedSourceLabels.join('、') }}。这些只作占位，不能当官方口径引用。
            </div>
          </n-alert>
          <n-empty v-if="!rule" description="规则文件未加载" />
          <div v-else class="policy-list">
            <FoldCard v-for="(s, key) in rule.sources" :key="key">
              <template #header>
                <n-tag :type="confidenceType(s.confidence)"
                       size="small" :bordered="false">{{ confidenceLabel(s.confidence) }}</n-tag>
                <span class="src-key">{{ FIELD_LABELS[key] || key }}</span>
              </template>
              <div class="src-title">{{ s.title }}<span v-if="s.docNo" class="pi-doc">{{ s.docNo }}</span></div>
              <div class="src-meta">
                <span v-if="s.issuedBy">{{ s.issuedBy }} · </span>
                <span v-if="s.effectiveFrom">生效：{{ s.effectiveFrom }} · </span>
                <span>{{ retrievedDateVerb(s.confidence) }} {{ s.retrievedAt }}</span>
              </div>
              <p v-if="s.note" class="src-note">{{ s.note }}</p>
              <a v-if="s.url" :href="s.url" target="_blank" rel="noopener noreferrer" class="pi-link">查看原文 ↗</a>
            </FoldCard>
          </div>
        </n-card>
      </n-tab-pane>

      <n-tab-pane name="reality" tab="现实与救济">
        <h2 class="group-title">现实与口径</h2>
        <n-card class="card" style="margin-top: 0" title="这些差距，比文件本身更影响你的到手金额">
          <p class="desc">
            以下条目按证据等级标注：<b>法律条文 / 官方文件</b> ＞ <b>媒体报道</b> ＞ <b>经验·待自验</b>（无权威统计，给出自行核实的方法）。
            本项目不把「感觉」当事实——凡无法回溯到出处的量化断言一律不写；标「经验·待自验」的，请按给出的方法核实后再引用。
          </p>
        </n-card>
        <n-card
          v-for="g in realityGroups"
          :key="g.key"
          class="card"
          style="margin-top: 12px"
          :title="g.label"
        >
          <RealityList :facts="g.facts" />
        </n-card>

        <h2 class="group-title">权益救济</h2>
        <n-grid :x-gap="12" cols="1 s:2" responsive="screen" style="margin-top: 0">
          <n-gi v-for="(item, i) in reliefGuide" :key="i">
            <n-card class="card" style="height: 100%">
              <template #header>
                <span class="pi-title">{{ item.title }}</span>
              </template>
              <n-steps :current="item.steps.length" size="small" vertical>
                <n-step v-for="(step, j) in item.steps" :key="j" :title="`步骤 ${j+1}`">
                  <span class="step-text">{{ step }}</span>
                </n-step>
              </n-steps>
              <p v-if="item.note" class="step-note">{{ item.note }}</p>
            </n-card>
          </n-gi>
        </n-grid>
      </n-tab-pane>

      <n-tab-pane name="manual-kb" tab="手册与知识库">
        <h2 class="group-title">民生手册</h2>
        <n-card class="card" style="margin-top: 0" title="办事速查：社保 · 医保 · 养老 · 保险税优">
          <p class="desc">
            每条一个实际问题、一句人话结论、关键数字与办理步骤，并附
            <strong>官方原文链接</strong>（gov.cn 政策库 / 部委官网逐个核验，可点开对照）。
            数字若与参保地口径不同，以当地经办机构为准；拨 <strong>12333</strong> 能一次问清。
            正文只维护一份：能在「办事入口」或「怎么弄」直接照办的，这里不再复制全文。
          </p>
        </n-card>

        <n-card
          class="card"
          style="margin-top: 12px"
          :title="`手册入口：${manualLinks.length} 条正文已去重`"
        >
          <p class="desc manual-desc">
            这 {{ manualLinks.length }} 条的步骤、材料和官方原文已经只维护在「办事入口」或「怎么弄」；
            这里只给入口，点过去看全文。
          </p>
          <div class="manual-links">
            <router-link
              v-for="link in manualLinks"
              :key="link.item.id"
              class="manual-link"
              :to="link.to"
            >
              <b>{{ link.item.question }}</b>
              <span>{{ link.targetLabel }} →</span>
            </router-link>
          </div>
        </n-card>

        <n-card
          class="card"
          style="margin-top: 12px"
          :title="`手册正文：仅 ${manualFull.length} 条站内无入口`"
        >
          <p class="desc manual-desc">
            这 {{ manualFull.length }} 条是手册独有的概念，办事入口和教程页都没有对应卡片；
            正文继续留在这里，避免为了去重把内容删掉。
          </p>
          <GuideCard v-for="item in manualFull" :key="item.id" :item="item" />
        </n-card>

        <h2 class="group-title">知识库</h2>
        <n-card class="card" style="margin-top: 0" title="统一知识库 — 本地检索，AI 可直接摄取">
          <p class="desc">
            当前城市视图聚合成 <b>{{ kbTotal }} 条</b>结构化条目（政策 {{ kbCounts.policy }} / 手册 {{ kbCounts.guide }} / 现实 {{ kbCounts.reality }} / 本城溯源 {{ kbCounts.source }}）。
            <b>官方条目均带原文链接</b>；<code>unverified</code> 的占位条目没有公开来源，其说明里会写明「未回溯、不可引用」，不能当官方口径使用。
            检索在本地完成、不联网；AI 助手在离线模式下也会用它作答，在线模式下作为检索上下文注入。
            全量导出（52 城，供外部 Agent / RAG 摄取）：<a class="kb-file-link" :href="kbJsonUrl" target="_blank" rel="noopener noreferrer">/knowledge/kb.json</a>
            ·
            <a class="kb-file-link" :href="kbReadmeUrl" target="_blank" rel="noopener noreferrer">摄取说明</a>
          </p>
          <div class="kb-stats">
            <span v-for="(label, key) in KB_TYPE_LABELS" :key="key" class="kb-stat">
              {{ label }} <b>{{ kbCounts[key] }}</b>
            </span>
          </div>
          <div class="kb-search">
            <n-input
              v-model:value="kbQuery"
              clearable
              size="small"
              placeholder="搜索：个人养老金 / 医保断缴 / 延迟退休 / 工伤 / 专项附加扣除…"
            />
            <n-radio-group v-model:value="kbFilter" size="small">
              <n-radio-button value="all">全部</n-radio-button>
              <n-radio-button value="guide">手册</n-radio-button>
              <n-radio-button value="reality">现实</n-radio-button>
              <n-radio-button value="policy">政策</n-radio-button>
              <n-radio-button value="source">溯源</n-radio-button>
            </n-radio-group>
          </div>
          <div v-if="!kbQuery.trim()" class="kb-hot">
            <span class="kb-hot-label">试试：</span>
            <n-tag
              v-for="q in KB_HOT_QUERIES"
              :key="q"
              size="small"
              class="kb-hot-tag"
              @click="kbQuery = q"
            >{{ q }}</n-tag>
          </div>
          <template v-else>
            <p class="kb-count">命中 {{ kbHits.length }} 条{{ kbHits.length === 12 ? '（仅显示前 12 条）' : '' }}</p>
            <div class="kb-results">
              <KbResultCard v-for="h in kbHits" :key="h.entry.id" :hit="h" />
            </div>
            <n-empty v-if="!kbHits.length" description="没有命中：换个关键词，或看上方「民生手册」按分类浏览" style="padding: 16px 0" />
          </template>
        </n-card>
      </n-tab-pane>
    </n-tabs>
  </div>
  </div>
</template>


<script setup lang="ts">
import { createPageHeading } from '../components/PageHeading'
const PageHeading = createPageHeading('policy')

import { computed, ref, watch } from 'vue'
import { NCard, NTabs, NTabPane, NGrid, NGi, NTag, NSteps, NStep, NEmpty, NInput, NRadioGroup, NRadioButton, NAlert } from 'naive-ui'
import { useMainStore } from '../stores/main'
import { CITY_REGISTRY } from '../data/cities'
import { useTabQuery } from '../composables/useTabQuery'
import { useCityRules } from '../composables/useCityRules'
import { SOURCE_LABELS, sourceLabel, confidenceType, confidenceLabel, retrievedDateVerb } from '../utils/sources'
import { assetUrl } from '../utils/asset'
import FoldCard from '../components/FoldCard.vue'
import RealityList from '../components/RealityList.vue'
import ChartBox from '../components/ChartBox.vue'
import type { EChartsCoreOption } from 'echarts/core'
import { chartColors } from '../utils/chart'
import GuideCard from '../components/GuideCard.vue'
import KbResultCard from '../components/KbResultCard.vue'
import { REALITY_FACTS, REALITY_CATEGORY_ORDER, REALITY_CATEGORY_LABELS } from '../utils/reality'
import { splitManualGuides } from '../data/rights/manual'
import { POLICIES, RELIEF_GUIDE, PROVINCE_POLICY_CHECKLIST, type PolicyStatus } from '../data/policies'
import { resolveServiceChannel, cityChannelOf } from '../data/cityChannels'
import { summarizeCityFreshness, summarizeSourceFreshness } from '../utils/sourceFreshness'
import { summarizeCompleteness } from '../utils/completeness'
import {
  buildStaticKbEntries,
  citySourceEntries,
  searchKnowledge,
  KB_TYPE_LABELS,
  type KbEntryType,
} from '../utils/knowledge'

const store = useMainStore()
const rule = computed(() => store.rule)
const sourceFreshness = computed(() => summarizeSourceFreshness(rule.value?.sources))
const unverifiedSourceLabels = computed(() => sourceFreshness.value.unverifiedKeys.map(sourceLabel))

/* ---------- 52 城总览 ---------- */
const {
  rules: freshnessRules,
  loading: freshnessLoading,
  notice: freshnessError,
  load: loadFreshnessOverview,
  reload: reloadFreshness,
} = useCityRules()
const freshnessByCity = computed(() =>
  Object.fromEntries(freshnessRules.value.map((rule) => [rule.city, rule])),
)

function switchCity(city: string) {
  void store.setCity(city)
}

const freshnessOverview = computed(() => summarizeCityFreshness(CITY_REGISTRY, freshnessByCity.value))
const kbJsonUrl = assetUrl('knowledge/kb.json')
const kbReadmeUrl = assetUrl('knowledge/README.md')

/**
 * 省级页签标题跟随当前城市：本页只收录了广东省地方政策，
 * 写死「广东省 / 广州」会让北京/上海用户以为这里的内容适用于自己。
 */
const currentProvince = computed(() => {
  const city = store.work.city
  return CITY_REGISTRY.find(c => c.value === city)?.province ?? ''
})
const resolvedChannel = computed(() => resolveServiceChannel(currentProvince.value))
const provinceChecklist = computed(() => PROVINCE_POLICY_CHECKLIST)
const provinceTabLabel = computed(() => {
  // 规则文件未加载时退回中性标题，避免用 work.city 猜出错误的省份
  if (!currentProvince.value) return '地方政策（广东）'
  if (currentProvince.value === '广东') {
    const name = store.rule?.cityName ?? '广州'
    return `广东省 / ${name}`
  }
  return `地方政策（广东，非你所在省）`
})

/**
 * 页签与 URL 双向同步：/policy?tab=manual 可深链进入，切换页签也会写回地址栏。
 * 具体 getter/setter 规则统一在 useTabQuery，避免三个页面各写一份后漂移。
 */
const TAB_NAMES = [
  'policy', 'sources', 'reality', 'manual-kb',
  // 旧深链别名：仍能打开，归到对应的四组，不破坏已发出去的链接
  'national', 'guangdong', 'province', 'manual', 'kb', 'relief',
] as const
type TabName = typeof TAB_NAMES[number]
type TabGroup = 'policy' | 'sources' | 'reality' | 'manual-kb'
const TAB_GROUP: Record<TabName, TabGroup> = {
  policy: 'policy', sources: 'sources', reality: 'reality', 'manual-kb': 'manual-kb',
  national: 'policy', guangdong: 'policy', province: 'policy',
  manual: 'manual-kb', kb: 'manual-kb', relief: 'reality',
}
const tab = useTabQuery(TAB_NAMES, 'policy')
/** 四个外层页签；旧 ?tab=manual / national 等深链归到对应组。 */
const activeTab = computed<TabGroup>({
  get: () => TAB_GROUP[tab.value] ?? 'policy',
  set: (value) => { tab.value = value },
})

interface UpdateLog { updatedAt: string; entries: Array<{ date: string; version: string; title: string; items: string[] }> }
interface WatchStatus {
  checkedAt: string
  total: number
  ok: number
  changed: number
  unreachable: number
  changes: Array<{ url: string; label: string; before: string; after: string }>
}
const updateLog = ref<UpdateLog | null>(null)
const watchStatus = ref<WatchStatus | null>(null)
const opsLoading = ref(false)
const opsSource = ref<'bundled' | 'remote'>('bundled')
let opsLoaded = false

/**
 * 联网时优先读取仓库 main 上的最新数据状态；离线、本地预览（localhost）或读取失败时
 * 回退到安装包内置快照。每日巡检 workflow 会把最新 status 提交回仓库，所以已安装
 * 的桌面端不需要重新发版也能看到最近一次巡检时间与更新日志。
 */
const REMOTE_RAW = 'https://raw.githubusercontent.com/badhope/no-money'
const REMOTE_PATHS: Record<string, string> = {
  // 巡检状态由每日 workflow 写到不受保护的 data-status 分支
  'source-watch-status.json': `${REMOTE_RAW}/data-status/source-watch-status.json`,
  // 更新日志随版本发布在 main
  'update-log.json': `${REMOTE_RAW}/main/public/data/update-log.json`,
}

async function loadJsonWithFallback<T>(name: string): Promise<{ data: T | null; remote: boolean }> {
  let local: T | null = null
  try {
    const res = await fetch(assetUrl(`data/${name}`))
    if (res.ok) local = await res.json() as T
  } catch { /* 内置快照缺失不阻塞 */ }
  const host = typeof location !== 'undefined' ? location.hostname : ''
  const online = typeof navigator === 'undefined' || navigator.onLine
  const remotePath = REMOTE_PATHS[name]
  if (remotePath && host && host !== 'localhost' && host !== '127.0.0.1' && online) {
    try {
      const ctrl = new AbortController()
      const timer = setTimeout(() => ctrl.abort(), 3500)
      const res = await fetch(`${remotePath}?t=${Date.now()}`, { signal: ctrl.signal, cache: 'no-store' })
      clearTimeout(timer)
      if (res.ok) return { data: await res.json() as T, remote: true }
    } catch { /* 网络不可达时静默回退内置快照 */ }
  }
  return { data: local, remote: false }
}

async function loadDataOps() {
  if (opsLoaded || opsLoading.value) return
  opsLoading.value = true
  try {
    const [log, watch] = await Promise.all([
      loadJsonWithFallback<UpdateLog>('update-log.json'),
      loadJsonWithFallback<WatchStatus>('source-watch-status.json'),
    ])
    updateLog.value = log.data
    watchStatus.value = watch.data
    opsSource.value = (log.remote || watch.remote) ? 'remote' : 'bundled'
    if (log.data || watch.data) opsLoaded = true
  } finally {
    opsLoading.value = false
  }
}
function formatWatchTime(iso: string): string {
  const d = new Date(iso)
  if (Number.isNaN(d.getTime())) return iso
  return d.toLocaleString('zh-CN', { timeZone: 'Asia/Shanghai', hour12: false, year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

watch(activeTab, (tab) => {
  if (tab === 'sources') {
    void loadFreshnessOverview()
    void loadDataOps()
  }
}, { immediate: true })

const completeness = computed(() => summarizeCompleteness(CITY_REGISTRY, freshnessByCity.value))
const oldestByCity = computed(() => Object.fromEntries(
  freshnessOverview.value.rows.map((row) => [row.city, row.oldestRetrievedAt ?? '—']),
))
const unverifiedKeyCounts = computed(() => {
  const counts: Record<string, number> = {}
  for (const r of freshnessRules.value) {
    const sources = (r.sources ?? {}) as Record<string, { confidence?: string } | undefined>
    for (const [key, src] of Object.entries(sources)) {
      if (src?.confidence === 'unverified') counts[key] = (counts[key] ?? 0) + 1
    }
  }
  return counts
})
const unverifiedBreakdown = computed(() => {
  const total = freshnessOverview.value.totals.unverified
  if (total === 0) return ''
  const income = unverifiedKeyCounts.value.income ?? 0
  const sole = unverifiedKeyCounts.value.soleItr ?? 0
  const parts: string[] = []
  if (income) parts.push(`平台计价 income ${income} 项（用自己 APP 流水自填）`)
  if (sole) parts.push(`个体户核定所得率 ${sole} 项（其余城市暂未检索到现行有效公告）`)
  return parts.length ? `待核 ${total} 项：${parts.join('；')}。` : ''
})
const channelCoveredCount = computed(() => CITY_REGISTRY.filter(c => cityChannelOf(c.value)).length)
const completeRows = computed(() => completeness.value.rows.filter(r => r.complete))
const incompleteRows = computed(() => completeness.value.rows.filter(r => !r.complete))
/** 剩余缺口仍是同一项：部分城市尚未检索到现行有效的个体户核定所得率公告 */
const allGapsSoleItr = computed(() => {
  const rows = incompleteRows.value
  return rows.length > 0
    && completeness.value.totals.unverifiedParams === rows.length
    && rows.every(r => r.gaps.length === 1 && r.gaps[0] === 'soleItr')
})

/* ---------- 知识库 ---------- */
const STATIC_KB = buildStaticKbEntries()
const KB_HOT_QUERIES = ['个人养老金', '医保断缴', '延迟退休', '灵活就业参保', '专项附加扣除', '工伤认定']
const kbQuery = ref('')
const kbFilter = ref<'all' | KbEntryType>('all')

const kbEntries = computed(() => [...STATIC_KB, ...citySourceEntries(store.rule)])
const kbCounts = computed(() => {
  const counts: Record<KbEntryType, number> = { policy: 0, guide: 0, reality: 0, source: 0 }
  for (const e of kbEntries.value) counts[e.type]++
  return counts
})
const kbTotal = computed(() => kbEntries.value.length)
const kbHits = computed(() =>
  searchKnowledge(kbQuery.value, {
    entries: kbEntries.value,
    limit: 12,
    type: kbFilter.value === 'all' ? undefined : kbFilter.value,
  }),
)

const realityGroups = REALITY_CATEGORY_ORDER.map(key => ({
  key,
  label: REALITY_CATEGORY_LABELS[key],
  facts: REALITY_FACTS.filter(f => f.category === key),
}))

const { links: manualLinks, full: manualFull } = splitManualGuides()

// 与面板上的「依据」chip 共用一份映射，避免两处漂移
const FIELD_LABELS = SOURCE_LABELS

type Status = PolicyStatus
const statusType = (s: Status) => s === '已施行' ? 'success' : s === '待核实' ? 'error' : 'warning'

// 数据层已抽到 src/data/policies.ts，由知识库与页面共用
const policies = POLICIES
const reliefGuide = RELIEF_GUIDE

/* ---------- 政策原文概览与数据全景 ---------- */
const POLICY_STATUS_ORDER: Status[] = ['已施行', '试点扩围', '待核实', '企业披露']
const policyTotal = computed(() => policies.national.length + policies.guangdong.length)
const policyStatusStats = computed(() => POLICY_STATUS_ORDER
  .map(status => ({ status, count: [...policies.national, ...policies.guangdong].filter(p => p.status === status).length }))
  .filter(item => item.count > 0))

const officialSharePct = computed(() => {
  const t = freshnessOverview.value.totals
  return t.total > 0 ? Math.round((t.official / t.total) * 100) : 0
})
const freshnessOption = computed<EChartsCoreOption>(() => {
  void store.isDark
  const t = freshnessOverview.value.totals
  const P = chartColors()
  return {
    toolbox: { show: false },
    tooltip: { trigger: 'item', formatter: '{b}：{c} 项（{d}%）' },
    series: [{
      type: 'pie', radius: ['56%', '82%'], center: ['50%', '50%'],
      label: { show: false }, labelLine: { show: false },
      emphasis: { scale: true, scaleSize: 4 },
      data: [
        { value: t.official, name: '官方原文', itemStyle: { color: P.primary } },
        { value: t.derived, name: '按口径推算', itemStyle: { color: P.warn } },
        { value: t.unverified, name: '待核验', itemStyle: { color: P.light } },
      ].filter(d => d.value > 0),
    }],
  }
})
const freshnessLabel = computed(() => {
  const t = freshnessOverview.value.totals
  return `52 城规则来源构成环形图：官方原文 ${t.official} 条，按口径推算 ${t.derived} 条，待核验 ${t.unverified} 条，共 ${t.total} 条`
})

</script>

<style scoped>

.policy-page { max-width: 1240px; margin: 0 auto; }
.policy-lead { margin: 4px 0 2px; font-size: 14.5px; line-height: 1.75; color: var(--color-text-secondary); }

.policy-list { display: flex; flex-direction: column; gap: 8px; }
/* 政策原文两列：一列 18 行像药房价目表，两列一屏能扫完 */
.policy-list.is-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; align-items: start; }
@media (max-width: 980px) { .policy-list.is-grid { grid-template-columns: 1fr; } }

.policy-sum { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 4px; }
.ps-cell {
  display: flex; flex-direction: column; align-items: flex-start; gap: 2px;
  min-width: 118px; padding: 12px 16px;
  border: 1px solid var(--color-border-primary); border-radius: 14px;
  background: var(--color-bg-primary); box-shadow: var(--shadow-card);
}
.ps-total { background: linear-gradient(155deg, var(--color-bg-primary), var(--color-bg-secondary)); border-color: var(--color-seal); flex: 0 1 280px; }
.ps-num { font-family: var(--font-family-display); font-size: 28px; font-weight: 700; line-height: 1.15; color: var(--color-text-primary); font-variant-numeric: tabular-nums; }
.ps-total .ps-num { color: var(--color-seal-text); }
.ps-lab { font-size: var(--font-size-xs); color: var(--color-text-secondary); }
.ps-total small { font-size: 11px; color: var(--color-text-tertiary); margin-top: 2px; }
.group-title { margin: 20px 0 10px; font-family: var(--font-family-display); font-size: 19px; font-weight: 700; color: var(--color-text-primary); }
.group-title:first-child { margin-top: 0; }
.pi-title { font-size: 14px; color: var(--color-text-primary); font-weight: 600; }
.pi-doc-end { margin-left: auto; }
.pi-summary { color: var(--color-text-secondary); font-size: 13px; line-height: 1.6; margin-bottom: 4px; }
.pi-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; font-size: 11px; color: var(--color-text-tertiary); margin-bottom: 5px; }
.pi-doc { color: var(--color-text-brand); background: rgba(13,148,136,0.07); border-radius: 3px; padding: 1px 6px; font-weight: 600; }
.pi-link { color: var(--color-text-brand); text-decoration: none; border-bottom: 1px solid rgba(13,148,136,0.3); }
.pi-link:hover { border-bottom-color: var(--color-text-brand); }
.pi-caveat { font-size: 12px; color: var(--color-text-warning); background: var(--color-warning-50); border-left: 2px solid var(--color-text-warning); padding: 6px 8px; border-radius: 0 3px 3px 0; margin: 6px 0 0; line-height: 1.5; }

.src-key { font-size: 12px; font-weight: 600; color: var(--color-text-primary); }
.src-title { font-size: 12px; color: var(--color-text-primary); margin-bottom: 3px; }
.src-meta { font-size: 11px; color: var(--color-text-tertiary); margin-bottom: 3px; }
.src-note { font-size: 11px; color: var(--color-text-secondary); line-height: 1.5; margin: 0 0 6px; }

.step-text { color: var(--color-text-secondary); font-size: 12px; }
.step-note {
  margin: 10px 0 0;
  font-size: 11px;
  line-height: 1.6;
  color: var(--color-text-warning);
  background: var(--color-warning-50);
  border-left: 2px solid var(--color-text-warning);
  padding: 6px 8px;
  border-radius: 0 3px 3px 0;
}

/* ---------- 手册入口 ---------- */
.manual-desc { margin-bottom: 10px; }
.manual-links { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.manual-link {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 3px;
  padding: 10px 12px;
  border: 1px solid var(--color-border-primary);
  border-radius: var(--radius-md);
  background: var(--color-bg-primary);
  text-decoration: none;
}
.manual-link:hover { border-color: var(--color-primary-400); background: var(--color-bg-brand-light); }
.manual-link b { font-size: var(--font-size-sm); line-height: 1.5; color: var(--color-text-primary); overflow-wrap: anywhere; }
.manual-link span { font-size: var(--font-size-xs); color: var(--color-text-brand); }
@media (max-width: 700px) {
  .manual-links { grid-template-columns: 1fr; }
}

/* ---------- 数据溯源：舒舒服服读一页 ---------- */
.src-panel :deep(.n-card-header) { padding-bottom: 4px; }
.src-panel :deep(.n-card-header__main) { font-size: 19px; font-weight: 700; letter-spacing: -.01em; }
.src-panel :deep(.n-card__content) { padding-top: 8px; }
.src-overview { display: grid; grid-template-columns: minmax(0, 1.12fr) minmax(0, .88fr); gap: 36px; align-items: start; }
.src-col { min-width: 0; }
.src-col-sources { border-left: 1px solid var(--color-border-primary); padding-left: 32px; }
.src-kicker { margin: 0 0 6px; font-size: 13px; color: var(--color-text-tertiary); letter-spacing: .02em; }
.src-headline { display: flex; align-items: baseline; flex-wrap: wrap; gap: 4px 10px; margin-bottom: 5px; }
.src-headline b { font-family: var(--font-family-num); font-size: 38px; line-height: 1.15; font-weight: 700; color: var(--color-text-primary); letter-spacing: -.02em; }
.src-headline b span { margin-left: 2px; font-size: 20px; font-weight: 500; color: var(--color-text-tertiary); letter-spacing: 0; }
.src-headline em { font-style: normal; font-size: 15px; color: var(--color-text-secondary); }
.src-sub { margin: 0 0 16px; font-size: 14.5px; line-height: 1.7; color: var(--color-text-secondary); }
.src-sub strong { color: var(--color-text-warning); font-weight: 700; }
.cp-matrix { display: flex; flex-wrap: wrap; gap: 6px; }
.cp-matrix-dot { width: 18px; height: 18px; border-radius: 5px; background: var(--color-success-600, #16a34a); }
.cp-matrix-dot.is-gap { background: var(--color-warning-500, #f59e0b); }
.cp-matrix-dot.is-current { outline: 2px solid var(--color-text-primary); outline-offset: 2px; }
.cp-legend { display: flex; flex-wrap: wrap; gap: 4px 16px; margin: 10px 0 18px; font-size: 13px; color: var(--color-text-tertiary); }
.cp-legend span { display: inline-flex; align-items: center; gap: 6px; }
.cp-key { display: inline-block; width: 10px; height: 10px; border-radius: 3px; flex: none; }
.cp-key-ok { background: var(--color-success-600, #16a34a); }
.cp-key-gap { background: var(--color-warning-500, #f59e0b); }
.cp-key-current { border: 2px solid var(--color-text-primary); background: transparent; }
.src-facts { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); margin: 0; padding: 14px 0; border-top: 1px solid var(--color-border-primary); border-bottom: 1px solid var(--color-border-primary); }
.src-facts > div { padding: 0 12px; border-left: 1px solid var(--color-border-primary); }
.src-facts > div:first-child { padding-left: 0; border-left: 0; }
.src-facts dt { margin-bottom: 3px; font-size: 12.5px; color: var(--color-text-tertiary); }
.src-facts dd { margin: 0; font-family: var(--font-family-num); font-size: 22px; font-weight: 700; line-height: 1.2; color: var(--color-text-primary); }
.src-facts dd span { font-size: 13px; font-weight: 500; color: var(--color-text-tertiary); }
.src-facts .is-warn dd { color: var(--color-text-warning); }
.src-badges { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 14px; }
.src-badge { display: inline-flex; align-items: center; padding: 5px 12px; border-radius: 999px; font-size: 13px; line-height: 1.5; color: var(--color-text-secondary); background: var(--color-bg-secondary, rgba(0,0,0,.035)); }
.src-badge.is-ok { color: var(--color-text-success); background: var(--color-success-50, #f0fdf4); }
.src-more { margin-top: 14px; border-top: 1px solid var(--color-border-primary); }
.src-more > summary { cursor: pointer; padding: 12px 0 2px; font-size: 14px; font-weight: 600; color: var(--color-text-brand); }
.cp-groups { display: flex; flex-direction: column; gap: 18px; padding: 10px 0 4px; }
.cp-group-title { display: flex; align-items: center; gap: 7px; margin: 0 0 6px; font-size: 14px; font-weight: 600; color: var(--color-text-primary); }
.cp-group-dot { width: 9px; height: 9px; border-radius: 50%; flex: none; }
.cp-group-dot-ok { background: var(--color-success-600, #16a34a); }
.cp-group-dot-gap { background: var(--color-warning-500, #f59e0b); }
.cp-group-note { margin: 2px 0 10px; font-size: 13.5px; line-height: 1.75; color: var(--color-text-secondary); }
.cp-group-note b { color: var(--color-text-primary); }
.cp-grid { display: flex; flex-wrap: wrap; gap: 8px; }
.cp-chip { font: inherit; font-size: 14px; line-height: 1.5; padding: 6px 13px; border-radius: 999px; border: 1px solid transparent; cursor: pointer; transition: transform .12s ease, box-shadow .12s ease; }
.cp-chip:hover { transform: translateY(-1px); box-shadow: 0 2px 6px rgba(0,0,0,.08); }
.cp-chip.cp-current { outline: 2px solid var(--color-primary-500, #14b8a6); outline-offset: 1px; }
.cp-ok { color: var(--color-text-success); background: var(--color-success-50, #f0fdf4); border-color: var(--color-success-200, #bbf7d0); }
.cp-gap { color: var(--color-text-warning); background: var(--color-warning-50, #fffbeb); border-color: var(--color-warning-200, #fde68a); }
.src-donut { display: grid; grid-template-columns: 168px minmax(0, 1fr); gap: 16px; align-items: center; margin: 4px 0 12px; }
.src-donut-chart { width: 168px; min-width: 0; }
.src-source-list { list-style: none; margin: 0; padding: 0; display: flex; flex-direction: column; gap: 14px; }
.src-source-list li { display: flex; align-items: center; gap: 8px; font-size: 14px; line-height: 1.5; color: var(--color-text-secondary); }
.src-source-list li b { margin-left: auto; font-family: var(--font-family-num); font-size: 19px; color: var(--color-text-primary); }
.src-dot { width: 10px; height: 10px; border-radius: 50%; flex: none; }
.src-dot-ok { background: var(--color-primary-500, #14b8a6); }
.src-dot-derived { background: var(--color-warning-500, #f59e0b); }
.src-dot-pending { background: #94a3b8; }
.src-footnote { margin: 0; font-size: 13.5px; line-height: 1.75; color: var(--color-text-tertiary); }
.df-loading { font-size: 14px; color: var(--color-text-tertiary); padding: 10px 0; }
.df-switch { border: 0; background: transparent; padding: 0; color: var(--color-text-brand); font: inherit; cursor: pointer; text-decoration: underline; text-underline-offset: 2px; }
.src-city-desc { margin-bottom: 12px; font-size: 14px; }

/* 巡检条 */
.src-patrol { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; flex-wrap: wrap; padding: 14px 16px; border-radius: var(--radius-md); background: var(--color-success-50, #f0fdf4); }
.src-patrol.is-warn { background: var(--color-warning-50, #fffbeb); }
.src-patrol-status { display: flex; align-items: flex-start; gap: 10px; min-width: 0; }
.src-patrol-status b { font-size: 15px; color: var(--color-text-primary); }
.src-patrol-status p { margin: 5px 0 0; font-size: 14px; line-height: 1.6; color: var(--color-text-secondary); }
.src-patrol-status p b { font-family: var(--font-family-num); font-size: 14px; color: var(--color-text-primary); }
.src-patrol-links { display: flex; flex-wrap: wrap; gap: 6px 16px; font-size: 14px; }
.src-patrol-note { margin: 14px 0 0; font-size: 13.5px; line-height: 1.8; color: var(--color-text-secondary); }
.ops-dot { flex: none; width: 9px; height: 9px; border-radius: 50%; margin-top: 7px; background: var(--color-success-600, #16a34a); box-shadow: 0 0 0 3px rgba(22,163,74,.14); }
.src-patrol.is-warn .ops-dot { background: var(--color-warning-500, #f59e0b); box-shadow: 0 0 0 3px rgba(245,158,11,.16); }
.ops-src { display: inline-block; margin-left: 8px; padding: 1px 8px; border-radius: 999px; font-size: 12px; line-height: 1.7; color: var(--color-text-tertiary); background: rgba(0,0,0,.05); vertical-align: 2px; }
.ops-src-live { color: var(--color-text-success); background: var(--color-success-50, #f0fdf4); }
.ops-changes { margin-top: 12px; font-size: 13.5px; line-height: 1.8; }
.ops-changes a { margin-right: 10px; }
.ops-log-details { margin-top: 12px; border-top: 1px solid var(--color-border-primary); }
.ops-log-details > summary { cursor: pointer; padding: 12px 0 4px; font-size: 14px; font-weight: 600; color: var(--color-text-brand); }
.ops-log { padding-top: 4px; }
.ops-entry { padding: 12px 0; border-bottom: 1px solid var(--color-border-primary); }
.ops-entry:last-child { border-bottom: 0; }
.ops-entry-head { display: flex; flex-wrap: wrap; align-items: baseline; gap: 4px 10px; }
.ops-entry-head b { font-size: 14px; color: var(--color-text-primary); }
.ops-entry-head span { font-size: 12px; color: var(--color-text-tertiary); margin-left: auto; font-family: var(--font-family-num); }
.ops-entry ul { margin: 6px 0 0; padding-left: 18px; font-size: 13.5px; line-height: 1.8; color: var(--color-text-secondary); }
.ops-entry li { margin-bottom: 3px; }
@media (max-width: 900px) {
  .src-overview { grid-template-columns: 1fr; gap: 26px; }
  .src-col-sources { border-left: 0; border-top: 1px solid var(--color-border-primary); padding-left: 0; padding-top: 24px; }
}
@media (max-width: 560px) {
  .src-headline b { font-size: 32px; }
  .src-facts { grid-template-columns: repeat(2, minmax(0, 1fr)); row-gap: 14px; }
  .src-facts > div:nth-child(odd) { padding-left: 0; border-left: 0; }
  .src-donut { grid-template-columns: 1fr; justify-items: center; gap: 8px; }
  .src-source-list { width: 100%; max-width: 260px; }
  .src-patrol { padding: 12px 14px; }
}

/* ---------- 知识库 ---------- */
.kb-file-link { color: var(--color-text-brand); }
.kb-stats { display: flex; flex-wrap: wrap; gap: 10px; margin: 8px 0 10px; }
.kb-stat { font-size: 11px; color: var(--color-text-tertiary); }
.kb-stat b { color: var(--color-text-primary); font-weight: 600; }
.kb-search { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
.kb-search .n-input { max-width: 460px; }
.kb-hot { display: flex; align-items: center; flex-wrap: wrap; gap: 6px; margin-top: 10px; }
.kb-hot-label { font-size: 11px; color: var(--color-text-tertiary); }
.kb-hot-tag { cursor: pointer; }
.kb-count { font-size: 11px; color: var(--color-text-tertiary); margin: 10px 0 2px; }
.kb-results { display: flex; flex-direction: column; }
</style>
