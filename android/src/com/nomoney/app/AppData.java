package com.nomoney.app;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 原生端只读数据包：由 scripts/export-android-native-data.ts 从 Web 同一份数据导出。 */
public class AppData {
    public static class RoleCard {
        public String id = "", index = "", badge = "", quickLabel = "", cardTitle = "", cardHint = "", route = "";
    }

    public static class Lesson {
        public String id = "", index = "", tag = "", title = "", plain = "", remember = "";
        public List<String> details = new ArrayList<>();
        public String itemId = "", service = "";
    }

    public static class Stage {
        public String id = "", index = "", shortLabel = "", kicker = "", title = "", lede = "", tip = "";
        public List<String> itemIds = new ArrayList<>();
        public String toolLabel = "", toolTo = "";
    }

    public static class Faq {
        public String q = "", a = "";
    }

    public static class Tool {
        public String title = "", desc = "", cta = "", to = "";
    }

    public static class Guide {
        public String id = "", quickLabel = "", badge = "", crumb = "", kicker = "";
        public String titleLead = "", titleEm = "", titleTail = "", lede = "";
        public String mapTitle = "", mapFoot = "", lessonsKicker = "", lessonsTitleEm = "", lessonsLede = "";
        public String stepsTitleLead = "", stepsTitleEm = "", stepsLede = "", checklistTitle = "", aiPrompt = "";
        public List<Lesson> lessons = new ArrayList<>();
        public List<Stage> stages = new ArrayList<>();
        public List<Faq> faqs = new ArrayList<>();
        public List<Tool> tools = new ArrayList<>();
        public List<String> itemIds = new ArrayList<>();

        public Lesson lesson(String id) {
            for (Lesson l : lessons) if (l.id.equals(id)) return l;
            return null;
        }

        public Stage stage(String id) {
            for (Stage s : stages) if (s.id.equals(id)) return s;
            return null;
        }

        public Stage stageOfItem(String itemId) {
            for (Stage s : stages) if (s.itemIds.contains(itemId)) return s;
            return null;
        }
    }

    public static class CatalogItem {
        public String id = "", title = "", oneLiner = "", whereToGo = "", officialUrl = "", deadline = "", caution = "", lastVerified = "", level = "";
        public List<String> whatToDo = new ArrayList<>();
        public List<String> whatToGet = new ArrayList<>();
        public List<String> materials = new ArrayList<>();
    }

    public static class ServiceLink {
        public String name = "", url = "", note = "";
    }

    public static class City {
        public String city = "", label = "", province = "", hotlines = "", lastVerified = "";
        public Map<String, ServiceLink> services = new LinkedHashMap<>();
    }

    public static class NationalLink {
        public String name = "", url = "", forWho = "";
    }

    public static class ScenarioItem {
        public String id = "", when = "";
    }

    public static class Scenario {
        public String id = "", kicker = "", title = "", subtitle = "", roles = "";
        public List<ScenarioItem> items = new ArrayList<>();
    }

    public static class ChangelogEntry {
        public String version = "", date = "";
        public List<String> changes = new ArrayList<>();
    }

    public static class CityCalc {
        public String city = "", name = "", lastCheckedAt = "";
        public int year = 0;
        public double pensionMin = 0, pensionMax = 0, pensionRate = 0;
        public double medicalMin = 0, medicalMax = 0, medicalRate = 0;
        public double minWage = 0;
        public String pensionSourceTitle = "", pensionSourceUrl = "", pensionSourceConfidence = "";
        public String medicalSourceTitle = "", medicalSourceUrl = "", medicalSourceConfidence = "";
        public double hourlyWage = 0, retirementBase = 0;
        public int retirementBaseYear = 0;
        public List<CitySource> quickSources = new ArrayList<>();
    }

    public static class CitySource {
        public String key = "", label = "", title = "", url = "", date = "", confidence = "", issuedBy = "";
    }

    public String version = "";
    public String dataVersion = "", publishedAt = "";
    public int schema = 1;
    public int statCities = 0, statCatalog = 0, statL2 = 0;
    public List<RoleCard> cards = new ArrayList<>();
    public Map<String, Guide> guides = new LinkedHashMap<>();
    public Map<String, Map<String, String>> workbench = new LinkedHashMap<>();
    public Map<String, CatalogItem> catalog = new LinkedHashMap<>();
    public List<City> cities = new ArrayList<>();
    public List<NationalLink> nationalLinks = new ArrayList<>();
    public List<String> hotlines = new ArrayList<>();
    public List<Scenario> scenarios = new ArrayList<>();
    public List<ChangelogEntry> changelog = new ArrayList<>();
    public Map<String, CityCalc> cityCalc = new LinkedHashMap<>();

    public static AppData load(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        JSONObject root = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
        AppData d = new AppData();
        d.version = root.optString("version");
        d.dataVersion = root.optString("dataVersion", d.version);
        d.publishedAt = root.optString("publishedAt", "");
        d.schema = root.optInt("schema", 1);
        JSONObject stats = root.optJSONObject("stats");
        if (stats != null) {
            d.statCities = stats.optInt("cities");
            d.statCatalog = stats.optInt("catalog");
            d.statL2 = stats.optInt("l2");
        }
        JSONArray cards = root.optJSONArray("cards");
        if (cards != null) {
            for (int i = 0; i < cards.length(); i++) {
                JSONObject o = cards.getJSONObject(i);
                RoleCard c = new RoleCard();
                c.id = o.optString("id");
                c.index = o.optString("index");
                c.badge = o.optString("badge");
                c.quickLabel = o.optString("quickLabel");
                c.cardTitle = o.optString("cardTitle");
                c.cardHint = o.optString("cardHint");
                c.route = o.optString("route");
                d.cards.add(c);
            }
        }
        JSONObject guides = root.optJSONObject("guides");
        if (guides != null) {
            for (java.util.Iterator<String> it = guides.keys(); it.hasNext(); ) {
                String key = it.next();
                d.guides.put(key, parseGuide(guides.getJSONObject(key)));
            }
        }
        JSONObject wb = root.optJSONObject("workbench");
        if (wb != null) {
            for (java.util.Iterator<String> it = wb.keys(); it.hasNext(); ) {
                String role = it.next();
                JSONObject map = wb.getJSONObject(role);
                Map<String, String> m = new LinkedHashMap<>();
                for (java.util.Iterator<String> kit = map.keys(); kit.hasNext(); ) {
                    String k = kit.next();
                    m.put(k, map.optString(k));
                }
                d.workbench.put(role, m);
            }
        }
        JSONArray cat = root.optJSONArray("catalog");
        if (cat != null) {
            for (int i = 0; i < cat.length(); i++) {
                JSONObject o = cat.getJSONObject(i);
                CatalogItem c = new CatalogItem();
                c.id = o.optString("id");
                c.title = o.optString("title");
                c.oneLiner = o.optString("oneLiner");
                c.whatToDo = strList(o.optJSONArray("whatToDo"));
                c.whatToGet = strList(o.optJSONArray("whatToGet"));
                c.whereToGo = o.optString("whereToGo");
                c.officialUrl = o.isNull("officialUrl") ? "" : o.optString("officialUrl", "");
                c.deadline = o.isNull("deadline") ? "" : o.optString("deadline", "");
                c.materials = strList(o.optJSONArray("materials"));
                c.caution = o.isNull("caution") ? "" : o.optString("caution", "");
                c.lastVerified = o.optString("lastVerified");
                c.level = o.optString("level");
                d.catalog.put(c.id, c);
            }
        }
        JSONArray cities = root.optJSONArray("cities");
        if (cities != null) {
            for (int i = 0; i < cities.length(); i++) {
                JSONObject o = cities.getJSONObject(i);
                City c = new City();
                c.city = o.optString("city");
                c.label = o.optString("label");
                c.province = o.optString("province");
                c.hotlines = o.optString("hotlines");
                c.lastVerified = o.optString("lastVerified");
                JSONObject sv = o.optJSONObject("services");
                if (sv != null) {
                    for (String k : new String[]{"social", "medical", "housing", "employment"}) {
                        JSONObject so = sv.optJSONObject(k);
                        if (so == null) continue;
                        ServiceLink l = new ServiceLink();
                        l.name = so.optString("name");
                        l.url = so.optString("url");
                        l.note = so.optString("note");
                        c.services.put(k, l);
                    }
                }
                d.cities.add(c);
            }
        }
        JSONArray links = root.optJSONArray("nationalLinks");
        if (links != null) {
            for (int i = 0; i < links.length(); i++) {
                JSONObject o = links.getJSONObject(i);
                NationalLink l = new NationalLink();
                l.name = o.optString("name");
                l.url = o.optString("url");
                l.forWho = o.optString("for");
                d.nationalLinks.add(l);
            }
        }
        d.hotlines = strList(root.optJSONArray("hotlines"));
        JSONArray scs = root.optJSONArray("scenarios");
        if (scs != null) {
            for (int i = 0; i < scs.length(); i++) {
                JSONObject o = scs.getJSONObject(i);
                Scenario sc = new Scenario();
                sc.id = o.optString("id");
                sc.kicker = o.optString("kicker");
                sc.title = o.optString("title");
                sc.subtitle = o.optString("subtitle");
                sc.roles = o.optString("roles");
                JSONArray its = o.optJSONArray("items");
                if (its != null) {
                    for (int j = 0; j < its.length(); j++) {
                        JSONObject io = its.getJSONObject(j);
                        ScenarioItem si = new ScenarioItem();
                        si.id = io.optString("id");
                        si.when = io.optString("when");
                        sc.items.add(si);
                    }
                }
                d.scenarios.add(sc);
            }
        }
        JSONArray logs = root.optJSONArray("changelog");
        if (logs != null) {
            for (int i = 0; i < logs.length(); i++) {
                JSONObject o = logs.getJSONObject(i);
                ChangelogEntry ce = new ChangelogEntry();
                ce.version = o.optString("version");
                ce.date = o.optString("date");
                ce.changes = strList(o.optJSONArray("changes"));
                d.changelog.add(ce);
            }
        }
        JSONObject cc = root.optJSONObject("cityCalc");
        if (cc != null) {
            for (java.util.Iterator<String> it = cc.keys(); it.hasNext(); ) {
                String key = it.next();
                JSONObject o = cc.optJSONObject(key);
                if (o == null) continue;
                CityCalc c = new CityCalc();
                c.city = o.optString("city", key);
                c.name = o.optString("name");
                c.year = o.optInt("year");
                c.lastCheckedAt = o.optString("lastCheckedAt");
                c.pensionMin = o.optDouble("pensionMin", 0);
                c.pensionMax = o.optDouble("pensionMax", 0);
                c.pensionRate = o.optDouble("pensionRate", 0);
                c.medicalMin = o.optDouble("medicalMin", 0);
                c.medicalMax = o.optDouble("medicalMax", 0);
                c.medicalRate = o.optDouble("medicalRate", 0);
                c.minWage = o.optDouble("minWage", 0);
                c.pensionSourceTitle = o.optString("pensionSourceTitle", "");
                c.pensionSourceUrl = o.optString("pensionSourceUrl", "");
                c.pensionSourceConfidence = o.optString("pensionSourceConfidence", "");
                c.medicalSourceTitle = o.optString("medicalSourceTitle", "");
                c.medicalSourceUrl = o.optString("medicalSourceUrl", "");
                c.medicalSourceConfidence = o.optString("medicalSourceConfidence", "");
                c.hourlyWage = o.optDouble("hourlyWage", 0);
                c.retirementBase = o.optDouble("retirementBase", 0);
                c.retirementBaseYear = o.optInt("retirementBaseYear", 0);
                JSONArray qs = o.optJSONArray("quickSources");
                if (qs != null) {
                    for (int i = 0; i < qs.length(); i++) {
                        JSONObject so = qs.getJSONObject(i);
                        CitySource cs = new CitySource();
                        cs.key = so.optString("key"); cs.label = so.optString("label");
                        cs.title = so.optString("title"); cs.url = so.optString("url");
                        cs.date = so.optString("date"); cs.confidence = so.optString("confidence");
                        cs.issuedBy = so.optString("issuedBy");
                        c.quickSources.add(cs);
                    }
                }
                d.cityCalc.put(key, c);
            }
        }
        return d;
    }

    private static Guide parseGuide(JSONObject o) throws Exception {
        Guide g = new Guide();
        g.id = o.optString("id");
        g.quickLabel = o.optString("quickLabel");
        g.badge = o.optString("badge");
        g.crumb = o.optString("crumb");
        g.kicker = o.optString("kicker");
        g.titleLead = o.optString("titleLead");
        g.titleEm = o.optString("titleEm");
        g.titleTail = o.optString("titleTail");
        g.lede = o.optString("lede");
        g.mapTitle = o.optString("mapTitle");
        g.mapFoot = o.optString("mapFoot");
        g.lessonsKicker = o.optString("lessonsKicker");
        g.lessonsTitleEm = o.optString("lessonsTitleEm");
        g.lessonsLede = o.optString("lessonsLede");
        g.stepsTitleLead = o.optString("stepsTitleLead");
        g.stepsTitleEm = o.optString("stepsTitleEm");
        g.stepsLede = o.optString("stepsLede");
        g.checklistTitle = o.optString("checklistTitle");
        g.aiPrompt = o.optString("aiPrompt");
        JSONArray ls = o.optJSONArray("lessons");
        if (ls != null) {
            for (int i = 0; i < ls.length(); i++) {
                JSONObject lo = ls.getJSONObject(i);
                Lesson l = new Lesson();
                l.id = lo.optString("id");
                l.index = lo.optString("index");
                l.tag = lo.optString("tag");
                l.title = lo.optString("title");
                l.plain = lo.optString("plain");
                l.remember = lo.optString("remember");
                l.details = strList(lo.optJSONArray("details"));
                l.itemId = lo.optString("itemId");
                l.service = lo.optString("service");
                g.lessons.add(l);
            }
        }
        JSONArray st = o.optJSONArray("stages");
        if (st != null) {
            for (int i = 0; i < st.length(); i++) {
                JSONObject so = st.getJSONObject(i);
                Stage s = new Stage();
                s.id = so.optString("id");
                s.index = so.optString("index");
                s.shortLabel = so.optString("short");
                s.kicker = so.optString("kicker");
                s.title = so.optString("title");
                s.lede = so.optString("lede");
                s.tip = so.optString("tip");
                s.itemIds = strList(so.optJSONArray("itemIds"));
                JSONObject tool = so.optJSONObject("tool");
                if (tool != null) {
                    s.toolLabel = tool.optString("label");
                    s.toolTo = tool.optString("to");
                }
                g.stages.add(s);
                for (String id : s.itemIds) if (!g.itemIds.contains(id)) g.itemIds.add(id);
            }
        }
        JSONArray fs = o.optJSONArray("faqs");
        if (fs != null) {
            for (int i = 0; i < fs.length(); i++) {
                JSONObject fo = fs.getJSONObject(i);
                Faq f = new Faq();
                f.q = fo.optString("q");
                f.a = fo.optString("a");
                g.faqs.add(f);
            }
        }
        JSONArray ts = o.optJSONArray("tools");
        if (ts != null) {
            for (int i = 0; i < ts.length(); i++) {
                JSONObject to = ts.getJSONObject(i);
                Tool t = new Tool();
                t.title = to.optString("title");
                t.desc = to.optString("desc");
                t.cta = to.optString("cta");
                t.to = to.optString("to");
                g.tools.add(t);
            }
        }
        return g;
    }

    private static List<String> strList(JSONArray a) {
        List<String> out = new ArrayList<>();
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) out.add(a.optString(i));
        return out;
    }

    public static String guideKey(String roleId) {
        return "new-grad".equals(roleId) ? "graduate" : roleId;
    }

    public RoleCard card(String roleId) {
        for (RoleCard c : cards) if (c.id.equals(roleId)) return c;
        return cards.isEmpty() ? new RoleCard() : cards.get(0);
    }

    public Guide guide(String roleId) {
        Guide g = guides.get(guideKey(roleId));
        return g != null ? g : guides.get("intern");
    }

    public Scenario scenario(String id) {
        for (Scenario s : scenarios) if (s.id.equals(id)) return s;
        return null;
    }

    public CityCalc calc(String cityId) {
        return cityCalc.get(cityId);
    }

    public City city(String cityId) {
        for (City c : cities) if (c.city.equals(cityId)) return c;
        return cities.isEmpty() ? new City() : cities.get(0);
    }
}
