package com.example.all_in_onecontroller.features.barodalkaga.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.CultureCategory;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.HistoryStage;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliHero;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPhrase;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPresident;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.StorySection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Offline JSON repository reading assets/somalia_data.json and attaching verified real Wikimedia Commons
 * photograph URLs (no AI-generated placeholder images). Items without a verified real photograph use null
 * so the UI renders clean Material 3 typographic/flag cards.
 */
public final class SomaliaJsonRepository {

    private static final String UPLOAD_WIKI = "https://upload.wikimedia.org/wikipedia/commons/";

    private static SomaliaJsonRepository instance;

    private final List<HistoryStage> historyStages = new ArrayList<>();
    private final List<SomaliHero> heroes = new ArrayList<>();
    private final List<SomaliPresident> presidents = new ArrayList<>();
    private final List<CultureCategory> cultureCategories = new ArrayList<>();
    private final List<JsonRegion> regions = new ArrayList<>();

    private SomaliaJsonRepository(Context context) {
        loadFromAssets(context.getApplicationContext());
    }

    public static synchronized SomaliaJsonRepository getInstance(Context context) {
        if (instance == null) {
            instance = new SomaliaJsonRepository(context);
        }
        return instance;
    }

    private void loadFromAssets(Context context) {
        try (InputStream is = context.getAssets().open("somalia_data.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JSONObject root = new JSONObject(sb.toString());
            JSONObject sections = root.getJSONObject("sections");

            // 1. Taariikhda Soomaaliya (8 structured stages)
            JSONArray stagesArr = sections.getJSONObject("taariikhda_soomaaliya").getJSONArray("stages");
            for (int i = 0; i < stagesArr.length(); i++) {
                JSONObject o = stagesArr.getJSONObject(i);
                int num = o.optInt("stage_number", i + 1);
                List<String> highlights = new ArrayList<>();
                JSONArray hlArr = o.optJSONArray("highlights");
                if (hlArr != null) {
                    for (int h = 0; h < hlArr.length(); h++) {
                        highlights.add(hlArr.optString(h));
                    }
                }
                List<StorySection> storySections = new ArrayList<>();
                JSONArray secArr = o.optJSONArray("sections");
                if (secArr != null) {
                    for (int s = 0; s < secArr.length(); s++) {
                        JSONObject so = secArr.getJSONObject(s);
                        storySections.add(new StorySection(so.optString("heading"), so.optString("body")));
                    }
                }
                historyStages.add(new HistoryStage(
                        num,
                        o.optString("period"),
                        o.optString("title"),
                        o.optString("content"),
                        resolveHistoryStagePhoto(num),
                        highlights,
                        storySections
                ));
            }

            // 2. Halgamaayaasha Gobannimo-doonka (5 heroes with full structured biographies)
            JSONArray heroesArr = sections.getJSONObject("halgamaayaasha_gobannimo_doonka").getJSONArray("heroes");
            for (int i = 0; i < heroesArr.length(); i++) {
                JSONObject o = heroesArr.getJSONObject(i);
                String name = o.optString("name");
                heroes.add(new SomaliHero(
                        i + 1,
                        name,
                        o.optString("era"),
                        o.optString("biography"),
                        resolveHeroPhoto(name),
                        parseStringList(o.optJSONArray("highlights")),
                        parseSections(o.optJSONArray("sections"))
                ));
            }

            // 3. Madaxweynayaashii Soomaaliya (10 chronological entries, full birth-to-death/present biographies)
            JSONArray presArr = sections.getJSONObject("madaxweynayaashii_soomaaliya").getJSONArray("presidents");
            for (int i = 0; i < presArr.length(); i++) {
                JSONObject o = presArr.getJSONObject(i);
                int order = o.optInt("order", i + 1);
                presidents.add(new SomaliPresident(
                        order,
                        o.optString("name"),
                        o.optString("term"),
                        o.optString("biography"),
                        resolvePresidentPhoto(order),
                        parseStringList(o.optJSONArray("highlights")),
                        parseSections(o.optJSONArray("sections"))
                ));
            }

            // 4. Dhaqanka Soomaaliyeed (8 detailed structured categories)
            JSONArray cultArr = sections.getJSONObject("dhaqanka_soomaaliyeed").getJSONArray("categories");
            for (int i = 0; i < cultArr.length(); i++) {
                JSONObject o = cultArr.getJSONObject(i);
                int num = o.optInt("category_number", i + 1);
                cultureCategories.add(new CultureCategory(
                        num,
                        o.optString("category"),
                        o.optString("content"),
                        null,
                        parseStringList(o.optJSONArray("highlights")),
                        parseSections(o.optJSONArray("sections"))
                ));
            }

            // 5. Gobollada Soomaaliya (18 regions, 93 districts)
            JSONArray regArr = sections.getJSONObject("gobollada_soomaaliya").getJSONArray("regions");
            for (int i = 0; i < regArr.length(); i++) {
                JSONObject o = regArr.getJSONObject(i);
                String name = o.optString("region");
                String capital = o.optString("capital");
                JSONArray distArr = o.optJSONArray("districts");
                List<String> districts = new ArrayList<>();
                if (distArr != null) {
                    for (int j = 0; j < distArr.length(); j++) {
                        districts.add(distArr.optString(j));
                    }
                }
                regions.add(new JsonRegion(
                        name,
                        capital,
                        o.optString("description"),
                        o.optString("location"),
                        o.optInt("district_count", districts.size()),
                        districts,
                        o.optString("strengths"),
                        resolveZone(name),
                        resolveRegionRealPhotoUrl(name),
                        resolveRegionFlagDrawable(name)
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Nullable
    private String resolvePresidentPhoto(int order) {
        switch (order) {
            case 1: return UPLOAD_WIKI + "5/5f/Aden_Abdulle_Osman_Daar.jpg";
            case 2: return UPLOAD_WIKI + "f/f5/Abdirashid_Ali_Shermarke.jpg";
            case 3: return UPLOAD_WIKI + "5/59/Official_portrait_of_Major_General_Siad_Barre.jpg";
            case 4: return UPLOAD_WIKI + "d/d7/%D0%90%D0%BB%D0%B8_%D0%9C%D0%B0%D1%85%D0%B4%D0%B8_%D0%9C%D0%BE%D1%85%D0%B0%D0%BC%D0%B5%D0%B4_08_%282020%29.png";
            case 5: return UPLOAD_WIKI + "2/2c/Abdiqasimsalad.jpg";
            case 6: return UPLOAD_WIKI + "4/4e/Abdullahi_Yusuf_Ahmed.jpg";
            case 7: return UPLOAD_WIKI + "b/b9/Sharif_Sheikh_Ahmed.jpg";
            case 8: return UPLOAD_WIKI + "c/c2/Hassan_Sheikh_Mohamud--StateDept_Portrait--_%28cropped%29.jpg";
            case 9: return UPLOAD_WIKI + "e/e3/Mohamed_Abdullahi_Mohamed_Farmajo.jpg";
            case 10: return UPLOAD_WIKI + "2/2f/Hassan_Sheikh_Mohamud_with_Ilham_Aliyev_-_2025.jpg";
            default: return null;
        }
    }

    @Nullable
    private String resolveHistoryStagePhoto(int stageNumber) {
        switch (stageNumber) {
            case 1: return UPLOAD_WIKI + "f/f1/Laas_Geel.jpg";
            case 2: return UPLOAD_WIKI + "5/5d/Zeila_Mosque.jpg";
            case 3: return UPLOAD_WIKI + "9/93/Greater_Somalia.jpg";
            case 4: return UPLOAD_WIKI + "7/76/Mogadishu_city_centre_-_1960s.jpg";
            case 5: return UPLOAD_WIKI + "b/b6/President_Aden_Adde_alongside_Prime_minister_Sharmarke.jpg";
            case 6: return UPLOAD_WIKI + "5/5f/Aden_Abdulle_Osman_Daar.jpg";
            case 7: return UPLOAD_WIKI + "e/e8/Mohamed_Siad_Barre_1970_portrait.jpg";
            case 8: return UPLOAD_WIKI + "5/53/Liido_Beach_Muqdisho_2020.jpg";
            default: return null;
        }
    }

    @Nullable
    private String resolveHeroPhoto(String heroName) {
        String n = normalize(heroName);
        if (n.contains("axmedgurey")) {
            return UPLOAD_WIKI + "8/89/Imaam_Ahmed_Gurey.jpg";
        }
        if (n.contains("sayid") || n.contains("cabdullexasan")) {
            return UPLOAD_WIKI + "0/07/Newly_renovated_Sayid_Mohamed_Abdulle_monument_in_Mogadishu.jpg";
        }
        if (n.contains("barsane")) {
            return UPLOAD_WIKI + "7/76/Mogadishu_city_centre_-_1960s.jpg";
        }
        if (n.contains("xaawo") || n.contains("taako")) {
            return UPLOAD_WIKI + "6/68/Somali_Culture.jpg";
        }
        if (n.contains("syl") || n.contains("saqaawuddiin")) {
            return UPLOAD_WIKI + "6/6e/2017_05_15_Somalia_Youth_Day-7.jpg";
        }
        return null;
    }

    private List<String> parseStringList(@Nullable JSONArray arr) {
        List<String> list = new ArrayList<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.optString(i));
            }
        }
        return list;
    }

    private List<StorySection> parseSections(@Nullable JSONArray arr) {
        List<StorySection> list = new ArrayList<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    list.add(new StorySection(o.optString("heading"), o.optString("body")));
                }
            }
        }
        return list;
    }

    @Nullable
    private String resolveRegionRealPhotoUrl(String regionName) {
        String n = normalize(regionName);
        if (n.contains("awdal")) return UPLOAD_WIKI + "b/bf/Saylac_Somaliland.jpg";
        if (n.contains("woqooyi")) return UPLOAD_WIKI + "5/58/City_of_hargeisa_%28view%29.jpg";
        if (n.contains("sanaag")) return UPLOAD_WIKI + "9/9b/Daallo_Mountain_-_Erigavo,_Sanaag_Region,_Somaliland_04.jpg";
        if (n.contains("bari")) return UPLOAD_WIKI + "e/e2/Bosaso.jpg";
        if (n.contains("nugaal")) return UPLOAD_WIKI + "d/db/Garowe.jpg";
        if (n.contains("banaadir")) return UPLOAD_WIKI + "1/15/Mogadishu_Somalia.jpg";
        if (n.contains("shabeellahahoose")) return UPLOAD_WIKI + "d/df/Merca,_Somalia.jpg";
        return null;
    }

    public List<HistoryStage> getHistoryStages() {
        return Collections.unmodifiableList(historyStages);
    }

    public List<SomaliHero> getHeroes() {
        return Collections.unmodifiableList(heroes);
    }

    public List<SomaliPresident> getPresidents() {
        return Collections.unmodifiableList(presidents);
    }

    public List<CultureCategory> getCultureCategories() {
        return Collections.unmodifiableList(cultureCategories);
    }

    public List<JsonRegion> getRegions() {
        return Collections.unmodifiableList(regions);
    }

    public JsonRegion findRegionByName(String query) {
        if (query == null || query.trim().isEmpty()) return null;
        String norm = normalize(query);
        for (JsonRegion r : regions) {
            String rNorm = normalize(r.region);
            String cNorm = normalize(r.capital);
            if (rNorm.equals(norm) || rNorm.contains(norm) || norm.contains(rNorm) || cNorm.equals(norm)) {
                return r;
            }
            if ((norm.contains("lowerjuba") || norm.contains("jubbadahoose")) && rNorm.contains("jubbadahoose")) return r;
            if ((norm.contains("middlejuba") || norm.contains("jubbadadhexe")) && rNorm.contains("jubbadadhexe")) return r;
            if ((norm.contains("lowershabelle") || norm.contains("shabeellahahoose")) && rNorm.contains("shabeellahahoose")) return r;
            if ((norm.contains("middleshabelle") || norm.contains("shabeellahadhexe")) && rNorm.contains("shabeellahadhexe")) return r;
            if ((norm.contains("waqooyigalbeed") || norm.contains("woqooyigalbeed") || norm.contains("maroodijeex")) && rNorm.contains("woqooyigalbeed")) return r;
            if ((norm.equals("bay") || norm.equals("baay")) && rNorm.equals("baay")) return r;
            if ((norm.contains("hiran") || norm.contains("hiiraan")) && rNorm.contains("hiiraan")) return r;
            if ((norm.contains("galgaduud") || norm.contains("galguduud")) && rNorm.contains("galguduud")) return r;
            if ((norm.contains("banadir") || norm.contains("banaadir") || norm.contains("mogadishu")) && rNorm.contains("banaadir")) return r;
        }
        return null;
    }

    private String normalize(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }

    private String resolveZone(String regionName) {
        String n = normalize(regionName);
        if (n.contains("awdal") || n.contains("woqooyi") || n.contains("togdheer")
                || n.contains("sool") || n.contains("sanaag") || n.contains("bari") || n.contains("nugaal")) {
            return "Waqooyi";
        }
        if (n.contains("mudug") || n.contains("galguduud") || n.contains("hiiraan") || n.contains("shabeellahadhexe")) {
            return "Bartamaha";
        }
        return "Koonfur";
    }

    private int resolveRegionFlagDrawable(String regionName) {
        String n = normalize(regionName);
        if (n.contains("awdal") || n.contains("woqooyi") || n.contains("togdheer") || n.contains("sanaag") || n.contains("sool")) {
            return R.drawable.flag_somaliland;
        }
        if (n.contains("bari") || n.contains("nugaal")) {
            return R.drawable.flag_puntland;
        }
        if (n.contains("mudug") || n.contains("galguduud")) {
            return R.drawable.flag_galmudug;
        }
        if (n.contains("hiiraan") || n.contains("shabeellahadhexe")) {
            return R.drawable.flag_hirshabelle;
        }
        if (n.contains("banaadir")) {
            return R.drawable.flag_banaadir;
        }
        if (n.contains("shabeellahahoose") || n.contains("baay") || n.contains("bakool")) {
            return R.drawable.flag_southwest;
        }
        if (n.contains("gedo") || n.contains("jubbada")) {
            return R.drawable.flag_jubaland;
        }
        return R.drawable.ic_somalia_flag;
    }

    public static List<SomaliPhrase> getEssentialPhrases() {
        List<SomaliPhrase> list = new ArrayList<>();
        list.add(new SomaliPhrase("Greetings", "Welcome", "Soo dhawoow", "Soo dha-wow", "Warmest Somali hospitality greeting"));
        list.add(new SomaliPhrase("Greetings", "Peace / Hello", "Nabad", "Na-bad", "Traditional greeting wishing peace"));
        list.add(new SomaliPhrase("Greetings", "How are you?", "Sidee tahay?", "Si-dee ta-hay", "Everyday friendly greeting"));
        list.add(new SomaliPhrase("Greetings", "I am well", "Waan fiicanahay", "Waan fee-ca-na-hay", "Standard reply to Sidee tahay?"));
        list.add(new SomaliPhrase("Greetings", "Thank you very much", "Mahadsanid aad u badan", "Ma-had-sa-nid aad u ba-dan", "Expressing deep gratitude"));
        list.add(new SomaliPhrase("Greetings", "Good morning", "Subax wanaagsan", "Su-bax wa-naag-san", "Used until midday"));
        list.add(new SomaliPhrase("Travel", "Where is the hotel?", "Xaggee buu ku yaal huteelku?", "Xag-gee buu ku yaal hu-teel-ku", "Asking for accommodation directions"));
        list.add(new SomaliPhrase("Travel", "Take me to the beach", "I gee xeebta", "I gee xee-bta", "Useful in Mogadishu, Berbera, or Kismayo"));
        list.add(new SomaliPhrase("Travel", "Airport", "Garoonka diyaaradaha", "Ga-roon-ka di-yaa-ra-da-ha", "Travel & transit essential"));
        list.add(new SomaliPhrase("Travel", "Goodbye / Go in peace", "Nabad gelyo", "Na-bad gel-yo", "Warm farewell"));
        list.add(new SomaliPhrase("Dining", "I would like water", "Biyo baan rabaa", "Bi-yo baan ra-baa", "Ordering drinking water"));
        list.add(new SomaliPhrase("Dining", "Spiced Somali Tea", "Shaah Cadays", "Shaah Ca-days", "Cardamom, cinnamon & milk tea"));
        list.add(new SomaliPhrase("Dining", "The food is delicious", "Cuntadu aad bay u macaan tahay", "Cun-ta-du aad bay u ma-caan ta-hay", "Complimenting your host"));
        list.add(new SomaliPhrase("Market", "How much is this?", "Immisa weeye kan?", "Im-mi-sa wee-ye kan", "Shopping at Bakaaraha or local suuq"));
        list.add(new SomaliPhrase("Market", "Can you lower the price?", "Qiimaha ma ii dhimi kartaa?", "Qii-ma-ha ma ii dhi-mi kar-taa", "Polite bargaining phrase"));
        list.add(new SomaliPhrase("Emergency", "Help me please!", "Fadlan i caawi!", "Fad-lan i caa-wi", "Urgent assistance"));
        list.add(new SomaliPhrase("Emergency", "Where is the hospital?", "Xaggee buu ku yaal isbitaalku?", "Xag-gee buu ku yaal is-bi-taal-ku", "Medical directions"));
        return list;
    }
}
