<template>
  <PageHeading />
  <div>
    <n-card title="政策百科 — 法规依据与维权指引" class="card">
      <p class="desc">
        四组内容：<b>政策原文</b>、<b>数据溯源</b>、<b>现实与救济</b>、<b>手册与知识库</b>。每条政策都标了文号、施行状态和原文链接；「待核实」条目请勿对外引用。
        办事清单和教程先看「<router-link class="link-brand" to="/start">办事入口</router-link>」，这里只查依据。
      </p>
    </n-card>

    <n-tabs type="line" v-model:value="activeTab" style="margin-top: 12px">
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
        <n-card class="card" style="margin-top: 0" title="城市完整度账本">
          <p class="desc" style="margin-bottom:10px">
            按 {{ POLICY_PARAM_KEYS.length }} 项<b>政策参数</b>统计（不含需你用自己 APP 流水自填的平台计价）。<b>0 项待核验 = 本城政策参数已核完</b>；「据官方口径推算」也计入已核。
          </p>
          <div class="cp-viz" aria-hidden="true">
            <div class="cp-bar-row">
              <span class="cp-bar-label">广东 21 市</span>
              <div class="cp-bar"><div class="cp-bar-fill cp-bar-gd" :style="{ width: gdCompletePct + '%' }"></div></div>
              <b class="cp-bar-num">{{ completeness.guangdong.complete }} / {{ completeness.guangdong.cities }} 城</b>
            </div>
            <div class="cp-bar-row">
              <span class="cp-bar-label">全国 {{ completeness.totals.cities }} 城</span>
              <div class="cp-bar"><div class="cp-bar-fill" :style="{ width: allCompletePct + '%' }"></div></div>
              <b class="cp-bar-num">{{ completeness.totals.complete }} / {{ completeness.totals.cities }} 城</b>
            </div>
          </div>
          <div class="cp-stats">
            <div class="cp-stat"><b>{{ completeness.totals.verifiedParams }}<span>/{{ completeness.totals.totalParams }}</span></b><em>政策参数已核</em></div>
            <div class="cp-stat"><b>{{ completeness.totals.officialParams }}</b><em>官方原文</em></div>
            <div class="cp-stat"><b>{{ completeness.totals.derivedParams }}</b><em>据官方推算</em></div>
            <div class="cp-stat" :class="{ 'cp-warn': completeness.totals.unverifiedParams > 0 }"><b>{{ completeness.totals.unverifiedParams }}</b><em>待核验</em></div>
          </div>
          <p v-if="completeness.guangdong.cities && completeness.guangdong.incomplete === 0" class="cp-note">
            <b>广东做透：</b>21 市 {{ completeness.guangdong.totalParams }} 项政策参数已全部核完（0 项待核验）。
          </p>
          <p v-else-if="completeness.guangdong.cities" class="cp-note cp-warn-text">
            广东还有 {{ completeness.guangdong.incomplete }} 市存在待核验参数，下拉明细可见具体缺项。
          </p>
          <p class="cp-note cp-channel-note">
            <b>本地官方入口：</b>已覆盖 {{ channelCoveredCount }} / {{ completeness.totals.cities }} 城（人社 / 医保 / 公积金 / 就业四类；广东 21 市 + 31 个省会 / 重点城市）。点开下方 52 城明细，点城市名就能直接切到该城查看本城入口。
          </p>
          <div class="cp-matrix-wrap">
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
              <span><i class="cp-key cp-key-gap"></i>待核 {{ completeness.totals.incomplete }} 城（共 {{ completeness.totals.unverifiedParams }} 项）</span>
              <span><i class="cp-key cp-key-current"></i>描边 = 当前城市</span>
            </div>
          </div>
          <details class="df-details">
            <summary>查看 {{ completeness.totals.cities }} 城完整度明细（已核完 {{ completeness.totals.complete }} · 待核 {{ completeness.totals.incomplete }}）</summary>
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
                  这 {{ incompleteRows.length }} 城缺的都是同一项：<b>个体户核定所得率</b>。各地核定口径不一样（成本费用率 / 附征率 / 5% 等），不能照搬一个数，所以先留空、不编数。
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
        </n-card>

        <n-card class="card" style="margin-top: 12px" title="数据更新与巡检">
          <div v-if="opsLoading" class="df-loading">正在读取更新日志与巡检状态…</div>
          <template v-else>
            <div v-if="watchStatus" class="ops-watch" :class="{ 'ops-watch-warn': watchStatus.changed > 0 }">
              <span class="ops-dot"></span>
              <div>
                <b>最近一次官方来源巡检：{{ formatWatchTime(watchStatus.checkedAt) }}</b>
                <span class="ops-src" :class="{ 'ops-src-live': opsSource === 'remote' }">{{ opsSource === 'remote' ? '已同步仓库最新' : '内置快照 · 联网自动更新' }}</span>
                <p>
                  正常 {{ watchStatus.ok }} / {{ watchStatus.total }} 个来源页面；内容变化 <b>{{ watchStatus.changed }}</b> 处；暂不可达 {{ watchStatus.unreachable }} 个（政府站点常拦机房 IP，不等于页面失效）。
                </p>
              </div>
            </div>
            <p class="desc ops-desc">
              每天 09:00（北京时间）比对 204 个政策原文 URL 的正文 hash（办事首页轮播不在巡检范围，避免误报）。发现变化自动开 GitHub issue，<b>人工复核原文后才改规则</b>——不是秒级实时，也不把旧数据假装成实时。
              <a class="pi-link" href="https://github.com/badhope/no-money/actions/workflows/source-watch.yml" target="_blank" rel="noopener noreferrer">手动触发一次巡检 ↗</a>
              <a class="pi-link" href="https://github.com/badhope/no-money/issues?q=is%3Aissue+is%3Aopen+%E6%95%B0%E6%8D%AE%E6%BA%90%E5%8F%98%E5%8C%96" target="_blank" rel="noopener noreferrer">查看数据变化 issue ↗</a>
            </p>
            <div class="ops-ai-note">
              <b>AI 助手口径：</b>只依据本地知识库与规则文件（最近更新 {{ updateLog?.updatedAt || '2026-12-25' }}），不联网查最新政策；要最新口径请直接点开本页官方原文。
            </div>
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

        <n-card class="card" style="margin-top: 12px" title="52 城数据新鲜度总览">
          <p class="desc" style="margin-bottom:10px">
            汇总 52 个城市规则文件的<b>全部来源条目</b>（含平台计价等非政策参数，所以数字比上方「9 项政策参数」账本大）。<b>只统计成功读取的城市</b>，读取失败的城市单独列出，不补 0、不冒充已核对；切城市在上方账本明细里点选，下方「本城数据状态」会随之刷新。
          </p>
          <div v-if="freshnessLoading" class="df-loading">正在读取 52 城规则…</div>
          <n-alert v-if="!freshnessLoading && freshnessError" type="warning" :show-icon="true" style="margin-bottom:8px">
            {{ freshnessError }}
          </n-alert>
          <template v-if="!freshnessLoading && freshnessOverview.loaded">
            <div class="df-viz">
              <div class="df-viz-chart">
                <ChartBox :option="freshnessOption" :height="204" :label="freshnessLabel" />
              </div>
              <div class="df-viz-main">
                <div class="df-summary">
                  <span>已读取 <b>{{ freshnessOverview.loaded }} / {{ CITY_REGISTRY.length }}</b> 城</span>
                  <span>来源条目 <b>{{ freshnessOverview.totals.total }}</b></span>
                  <span>官方 <b>{{ freshnessOverview.totals.official }}</b></span>
                  <span>推算 <b>{{ freshnessOverview.totals.derived }}</b></span>
                  <span>待核验 <b>{{ freshnessOverview.totals.unverified }}</b></span>
                  <span :class="{ 'df-warn': freshnessOverview.totals.staleCount > 0 }">超 12 个月 <b>{{ freshnessOverview.totals.staleCount }}</b></span>
                </div>
                <p class="df-insight">
                  官方口径占全部来源条目的 <b>{{ officialSharePct }}%</b>；
                  {{ freshnessOverview.totals.unverified > 0 ? `还有 ${freshnessOverview.totals.unverified} 项待核验，只作占位、不能当官方口径引用。` : '没有待核验占位项。' }}
                </p>
                <p v-if="unverifiedBreakdown" class="df-breakdown">{{ unverifiedBreakdown }}</p>
                <div v-if="freshnessOverview.missing.length" class="df-missing">
                  未读取城市已在上方提示中列出；总览只统计成功读取的城市，不补 0。
                </div>
              </div>
            </div>
          </template>
          <n-empty v-else-if="!freshnessLoading" description="52 城规则均未读取，请检查网络后重试">
            <template #extra>
              <button type="button" class="df-switch" @click="reloadFreshness">重新读取</button>
            </template>
          </n-empty>
        </n-card>

        <n-card class="card" style="margin-top: 12px" title="当前城市参数逐条溯源">
          <p class="desc" style="margin-bottom:10px">
            测算页的每个外部参数都来自左侧规则文件，此处展示其出处与置信度。
            <strong>official</strong>=已回溯官方原文；<strong>derived</strong>=据官方口径推算；<strong>unverified</strong>=无权威来源，仅作占位。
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
import { summarizeCompleteness, POLICY_PARAM_KEYS } from '../utils/completeness'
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
  if (income) parts.push(`平台计价 income ${income} 项（要你用自己 APP 流水自填，不是政府参数）`)
  if (sole) parts.push(`个体户核定所得率 ${sole} 项（非广东城市待核）`)
  return parts.length ? `这 ${total} 项待核验里：${parts.join('；')}。` : ''
})
const gdCompletePct = computed(() => completeness.value.guangdong.cities
  ? Math.round((completeness.value.guangdong.complete / completeness.value.guangdong.cities) * 100) : 0)
const allCompletePct = computed(() => completeness.value.totals.cities
  ? Math.round((completeness.value.totals.complete / completeness.value.totals.cities) * 100) : 0)
const channelCoveredCount = computed(() => CITY_REGISTRY.filter(c => cityChannelOf(c.value)).length)
const completeRows = computed(() => completeness.value.rows.filter(r => r.complete))
const incompleteRows = computed(() => completeness.value.rows.filter(r => !r.complete))
/** 当前唯一的系统性缺口：非广东城市的个体户核定所得率尚未逐省核定 */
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
    tooltip: { trigger: 'item', formatter: '{b}：{c} 项（{d}%）' },
    legend: { bottom: 0, itemWidth: 10, itemHeight: 10, itemGap: 12, textStyle: { fontSize: 11, color: P.legendText } },
    series: [{
      type: 'pie', radius: ['50%', '76%'], center: ['50%', '44%'],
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
  return `52 城参数来源构成环形图：官方原文 ${t.official} 项，按口径推算 ${t.derived} 项，待核验 ${t.unverified} 项，共 ${t.total} 项`
})

</script>

<style scoped>

.policy-list { display: flex; flex-direction: column; gap: 8px; }
/* 政策原文两列：一列 18 行像药房价目表，两列一屏能扫完 */
.policy-list.is-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; align-items: start; }
@media (max-width: 980px) { .policy-list.is-grid { grid-template-columns: 1fr; } }

.policy-sum { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 4px; }
.ps-cell {
  display: flex; flex-direction: column; align-items: flex-start; gap: 0;
  min-width: 108px; padding: 8px 14px;
  border: 1px solid var(--color-border-primary); border-radius: var(--radius-md);
  background: var(--color-bg-primary);
}
.ps-total { background: var(--color-bg-brand-light); border-color: var(--color-primary-300, var(--color-border-primary)); flex: 0 1 260px; }
.ps-num { font-size: 24px; font-weight: 700; line-height: 1.15; color: var(--color-text-brand); font-variant-numeric: tabular-nums; }
.ps-lab { font-size: var(--font-size-xs); color: var(--color-text-secondary); }
.ps-total small { font-size: 11px; color: var(--color-text-tertiary); margin-top: 2px; }
.group-title { margin: 18px 0 8px; font-size: var(--font-size-lg); color: var(--color-text-primary); }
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

/* ---------- 城市完整度账本 ---------- */
.cp-viz { display: flex; flex-direction: column; gap: 10px; margin: 6px 0 14px; }
.cp-bar-row { display: grid; grid-template-columns: 92px minmax(0, 1fr) 88px; align-items: center; gap: 10px; font-size: 12px; color: var(--color-text-secondary); }
.cp-bar-label { white-space: nowrap; }
.cp-bar { height: 12px; border-radius: 999px; background: var(--color-bg-secondary, rgba(0,0,0,.05)); overflow: hidden; }
.cp-bar-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, #5fb8ae, #1f8a72); transition: width .3s ease; }
.cp-bar-gd { background: linear-gradient(90deg, #36b37e, #1f8a5b); }
.cp-bar-num { text-align: right; font-family: var(--font-family-num); color: var(--color-text-primary); }
.cp-stats { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 8px; }
.cp-stat { padding: 10px 10px 9px; border-radius: var(--radius-md); background: var(--color-bg-secondary, rgba(0,0,0,.03)); text-align: center; }
.cp-stat b { display: block; font-size: 20px; line-height: 1.2; font-family: var(--font-family-num); color: var(--color-text-primary); }
.cp-stat b span { font-size: 12px; font-weight: 500; color: var(--color-text-tertiary); }
.cp-stat em { display: block; margin-top: 3px; font-style: normal; font-size: 11px; color: var(--color-text-tertiary); }
.cp-stat.cp-warn b { color: var(--color-text-warning); }
.cp-note { margin: 12px 0 0; font-size: 12.5px; line-height: 1.75; color: var(--color-text-secondary); }
.cp-note b { color: #1f8a5b; }
.cp-warn-text { color: var(--color-text-warning); }
.cp-grid { display: flex; flex-wrap: wrap; gap: 7px; padding: 4px 0 2px; }
.cp-chip { font: inherit; font-size: 13px; line-height: 1.5; padding: 5px 11px; border-radius: 999px; border: 1px solid transparent; cursor: pointer; transition: transform .12s ease, box-shadow .12s ease; }
.cp-chip:hover { transform: translateY(-1px); box-shadow: 0 2px 6px rgba(0,0,0,.08); }
.cp-chip.cp-current { outline: 2px solid var(--color-primary-400, #5fb8ae); outline-offset: 1px; }
.cp-channel-note { margin-top: 4px; }
.cp-ok { color: #1f8a5b; background: rgba(31,138,91,.09); border-color: rgba(31,138,91,.18); }
.cp-gap { color: #755711; background: rgba(232,195,106,.18); border-color: rgba(196,150,40,.42); }
.cp-matrix-wrap { margin: 6px 0 12px; }
.cp-matrix { display: flex; flex-wrap: wrap; gap: 5px; }
.cp-matrix-dot { width: 15px; height: 15px; border-radius: 4px; background: #2f9e72; box-shadow: inset 0 0 0 1px rgba(0,0,0,.04); }
.cp-matrix-dot.is-gap { background: #e3b856; }
.cp-matrix-dot.is-current { outline: 2px solid var(--color-text-primary, #1f2937); outline-offset: 1px; }
.cp-legend { display: flex; flex-wrap: wrap; align-items: center; gap: 4px 16px; margin-top: 7px; font-size: 12px; line-height: 1.6; color: var(--color-text-secondary); }
.cp-legend span { display: inline-flex; align-items: center; gap: 5px; }
.cp-key { width: 10px; height: 10px; border-radius: 3px; display: inline-block; flex: none; }
.cp-key-ok { background: #2f9e72; }
.cp-key-gap { background: #e3b856; }
.cp-key-current { background: transparent; border: 2px solid var(--color-text-primary, #1f2937); }
.cp-groups { display: flex; flex-direction: column; gap: 14px; padding: 6px 0 4px; }
.cp-group-title { display: flex; align-items: center; gap: 6px; margin: 0 0 4px; font-size: 13px; font-weight: 600; color: var(--color-text-primary); }
.cp-group-dot { width: 9px; height: 9px; border-radius: 50%; flex: none; }
.cp-group-dot-ok { background: #2f9e72; }
.cp-group-dot-gap { background: #e3b856; }
.cp-group-note { margin: 2px 0 6px; max-width: 68em; font-size: 12px; line-height: 1.7; color: var(--color-text-secondary); }
.cp-group-note b { color: var(--color-text-primary); }
@media (max-width: 640px) {
  .cp-stats { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .cp-bar-row { grid-template-columns: 78px minmax(0, 1fr) 80px; gap: 6px; }
}

/* ---------- 数据更新与巡检 ---------- */
.ops-watch { display: flex; align-items: flex-start; gap: 9px; padding: 10px 12px; border-radius: var(--radius-md); background: rgba(31,138,91,.07); }
.ops-watch-warn { background: rgba(208,140,0,.1); }
.ops-src { display: inline-block; margin-left: 8px; padding: 1px 7px; border-radius: 999px; font-size: 10.5px; line-height: 1.7; color: var(--color-text-tertiary); background: rgba(0,0,0,.05); vertical-align: 1px; }
.ops-src-live { color: #1f8a5b; background: rgba(31,138,91,.1); }
.ops-dot { flex: none; width: 8px; height: 8px; border-radius: 50%; margin-top: 6px; background: #1f8a5b; box-shadow: 0 0 0 3px rgba(31,138,91,.16); }
.ops-watch-warn .ops-dot { background: #d08c00; box-shadow: 0 0 0 3px rgba(208,140,0,.18); }
.ops-watch b { font-size: 13px; color: var(--color-text-primary); }
.ops-watch p { margin: 3px 0 0; font-size: 12px; line-height: 1.7; color: var(--color-text-secondary); }
.ops-desc { margin: 10px 0 8px; }
.ops-ai-note { padding: 9px 11px; border-left: 3px solid var(--color-primary-400); background: var(--color-bg-brand-light, rgba(45,106,79,.06)); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; font-size: 12px; line-height: 1.7; color: var(--color-text-secondary); }
.ops-ai-note b { color: var(--color-text-primary); }
.ops-changes { margin-top: 10px; font-size: 12px; line-height: 1.8; }
.ops-changes a { margin-right: 10px; }
.ops-log-details { margin-top: 10px; border-top: 1px solid var(--color-border-primary); }
.ops-log-details > summary { cursor: pointer; padding: 9px 0 4px; font-size: 12.5px; font-weight: 600; color: var(--color-text-brand); }
.ops-log { padding-top: 2px; }
.ops-entry { padding: 10px 0; border-bottom: 1px solid var(--color-border-primary); }
.ops-entry:last-child { border-bottom: 0; }
.ops-entry-head { display: flex; flex-wrap: wrap; align-items: baseline; gap: 4px 10px; }
.ops-entry-head b { font-size: 13px; color: var(--color-text-primary); }
.ops-entry-head span { font-size: 11px; color: var(--color-text-tertiary); margin-left: auto; font-family: var(--font-family-num); }
.ops-entry ul { margin: 6px 0 0; padding-left: 18px; font-size: 12px; line-height: 1.75; color: var(--color-text-secondary); }
.ops-entry li { margin-bottom: 2px; }

/* ---------- 52 城数据新鲜度 ---------- */
.df-loading { font-size: 12px; color: var(--color-text-tertiary); padding: 8px 0; }
.df-viz { display: grid; grid-template-columns: minmax(200px, 260px) minmax(0, 1fr); gap: 18px; align-items: center; }
.df-viz-chart { min-width: 0; }
.df-viz-main { min-width: 0; }
.df-insight { margin: 8px 0 0; font-size: 13px; line-height: 1.7; color: var(--color-text-secondary); }
.df-insight b { color: var(--color-text-brand); }
@media (max-width: 760px) { .df-viz { grid-template-columns: 1fr; gap: 8px; } }
.df-summary { display: flex; flex-wrap: wrap; gap: 6px 16px; font-size: 12px; color: var(--color-text-secondary); line-height: 1.7; }
.df-summary b { color: var(--color-text-primary); font-family: var(--font-family-num); }
.df-warn { color: var(--color-text-warning); }
.df-breakdown { margin: 6px 0 0; font-size: 12px; line-height: 1.7; color: var(--color-text-tertiary); }
.df-missing { margin-top: 8px; font-size: 11px; color: var(--color-text-warning); line-height: 1.7; }
.df-switch { border: 0; background: transparent; padding: 0; color: var(--color-text-brand); font: inherit; cursor: pointer; text-decoration: underline; text-underline-offset: 2px; }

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
