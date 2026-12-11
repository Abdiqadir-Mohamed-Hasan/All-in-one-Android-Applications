package com.example.all_in_onecontroller.features.tourguide.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Local SQLite database storing authentic Somali destinations, favorites, travel tips,
 * and cultural heritage articles for full offline availability.
 */
public class TourGuideDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "somalia_travel_guide.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_DESTINATIONS = "destinations";
    public static final String TABLE_FAVORITES = "favorites";
    public static final String TABLE_TRAVEL_TIPS = "travel_tips";
    public static final String TABLE_CULTURE = "cultural_topics";

    private static final String WIKI = "https://upload.wikimedia.org/wikipedia/commons/";

    public TourGuideDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_DESTINATIONS + " ("
                + "id INTEGER PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "city TEXT NOT NULL, "
                + "region TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "historical_background TEXT NOT NULL, "
                + "cultural_info TEXT NOT NULL, "
                + "best_time_to_visit TEXT NOT NULL, "
                + "travel_recommendations TEXT NOT NULL, "
                + "latitude REAL NOT NULL, "
                + "longitude REAL NOT NULL, "
                + "cover_image_url TEXT NOT NULL, "
                + "gallery_urls TEXT, "
                + "image_attribution TEXT NOT NULL, "
                + "is_featured INTEGER DEFAULT 0, "
                + "is_popular INTEGER DEFAULT 0, "
                + "is_recent INTEGER DEFAULT 0"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " ("
                + "destination_id INTEGER PRIMARY KEY, "
                + "saved_at INTEGER NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_TRAVEL_TIPS + " ("
                + "id INTEGER PRIMARY KEY, "
                + "category TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "content TEXT NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_CULTURE + " ("
                + "id INTEGER PRIMARY KEY, "
                + "title TEXT NOT NULL, "
                + "subtitle TEXT NOT NULL, "
                + "content TEXT NOT NULL, "
                + "image_url TEXT, "
                + "attribution TEXT"
                + ")");

        seedDestinations(db);
        seedTravelTips(db);
        seedCulturalTopics(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DESTINATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRAVEL_TIPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CULTURE);
        onCreate(db);
    }

    private void seedDestinations(SQLiteDatabase db) {
        insertDest(db, 1, "Liido Beach", "Beaches", "Mogadishu", "Banaadir",
                "Liido Beach is Mogadishu's iconic Indian Ocean shoreline, celebrated for its broad white sands, warm turquoise waters, and lively seaside promenade lined with seafood restaurants and cafés.",
                "Named after the Lido of Venice during the mid-20th century, Liido Beach has long been Mogadishu's favorite public waterfront. In recent years it has experienced a vibrant revival of coastal dining, boating, and family recreation.",
                "On Thursday and Friday afternoons, local families, youth football players, and fishermen gather along the beach. Enjoy grilled Indian Ocean fish, spiced Somali tea (Shaah Cadays), and sunset views.",
                "July to September (Xagaa season) offers refreshing ocean breezes, while December to March (Jiilaal) brings calm, sunny waters.",
                "Visit in the late afternoon for cooler temperatures and golden sunset light. Dress respectfully when walking in nearby neighborhoods and use trusted local transport.",
                2.0439, 45.3578,
                WIKI + "5/53/Liido_Beach_Muqdisho_2020.jpg",
                WIKI + "0/0e/Lido_beach_from_the_sea_in_Mogadishu.jpg|" + WIKI + "e/e0/Mogadishu_banner_beach.jpg",
                "Wikimedia Commons — Liido Beach, Mogadishu",
                true, true, false);

        insertDest(db, 2, "Jazeera Beach", "Beaches", "Mogadishu", "Banaadir",
                "Located just southwest of Mogadishu, Jazeera Beach (Xeebta Jasiira) is a tranquil stretch of golden sand bordered by coral reefs, a small offshore islet, and traditional salt-pan flats.",
                "Historically a quiet fishing settlement and coastal salt-harvesting area south of the capital, Jazeera retains a slower, more natural pace than urban beaches.",
                "Local fishing boats launch from the cove at dawn, bringing in fresh lobster, tuna, and kingfish. Visitors often walk out toward the small rocky island at low tide.",
                "December to March and July to September provide pleasant coastal conditions with minimal rain.",
                "Arrange round-trip transportation in advance with a local driver, bring sun protection, and check tide timings before walking toward the rocky islet.",
                1.9500, 45.2167,
                WIKI + "7/7f/Jazeera_beach_view.jpg",
                WIKI + "1/12/Mogadishu_beach_view_B.jpg",
                "Wikimedia Commons — Jazeera Beach (Xeebta Jasiira)",
                false, true, true);

        insertDest(db, 3, "Mogadishu Lighthouse & Old Harbor", "Cities & Landmarks", "Mogadishu", "Banaadir",
                "Overlooking the historic fishing harbor and the old Hamar Weyne quarter, the Mogadishu Lighthouse is one of the capital's most recognizable maritime landmarks.",
                "Built during the early 20th century to guide vessels approaching the Banadir coast, the lighthouse stands near centuries-old coral-stone mosques such as Arba'a Rukun (1268 CE) and Fakr ad-Din (1269 CE).",
                "The adjacent old harbor remains a bustling morning fish market where wooden skiffs unload the day's catch beneath views of traditional whitewashed Banadir architecture.",
                "Morning hours (7:00 AM – 10:00 AM) during dry seasons offer the clearest photography light and lively harbor activity.",
                "Explore with a knowledgeable local guide who can also introduce you to the nearby historic mosques and artisan lanes of Hamar Weyne.",
                2.0333, 45.3447,
                WIKI + "a/a7/View_of_Mogadishu_fishing_harbour_from_the_Aruba_Hotel_2012-08-06.jpg",
                WIKI + "d/d7/Mogadishu1936.jpg",
                "Wikimedia Commons — Mogadishu Old Harbor & Lighthouse",
                false, true, false);

        insertDest(db, 4, "Laas Geel Cave Paintings", "Historical Places", "Near Hargeisa", "Somaliland",
                "Laas Geel is one of the finest and best-preserved Neolithic rock art complexes in the Horn of Africa, featuring vivid red, white, and ochre murals sheltered inside granite alcoves.",
                "Dating back roughly 5,000 to 11,000 years (circa 9,000–3,000 BCE), the paintings depict ceremonial long-horned cattle, pastoral herders, dogs, and wild antelopes. Note: Located in Somaliland, a self-declared republic internationally recognized as an autonomous region of Somalia.",
                "The site reflects the deep antiquity of Somali pastoralism and reverence for livestock, themes that remain central to Somali poetry and rural life today.",
                "October to March offers comfortable highland temperatures for walking between the granite shelters.",
                "Obtain the required site visitor permit in Hargeisa before departing (approx. 50 km northeast). Wear sturdy shoes for rocky slopes and never touch the painted rock surfaces.",
                9.7758, 44.4444,
                WIKI + "f/f1/Laas_Geel.jpg",
                WIKI + "5/58/City_of_hargeisa_%28view%29.jpg",
                "Wikimedia Commons — Laas Geel Rock Art Complex",
                true, true, false);

        insertDest(db, 5, "Berbera Beach & Historic Port", "Beaches", "Berbera", "Somaliland",
                "Set along the Gulf of Aden, Berbera combines warm turquoise waters, coral reefs, and centuries-old Ottoman and British-era coastal architecture.",
                "Known in the 1st-century Greek Periplus as Malao, Berbera has been a vital Red Sea maritime gateway for over two millennia, linking the Horn of Africa with Arabia, Persia, and India.",
                "Its historic Shaab and Darole quarters preserve carved wooden doors, coral-stone merchant houses, and traditional coastal seafood cuisine.",
                "November to March is ideal; summer months (June–August) are very hot along the Gulf of Aden coast.",
                "Bring lightweight breathable clothing, plenty of water, and visit the beachfront at sunrise or sunset for the best temperatures.",
                10.4396, 45.0143,
                WIKI + "f/f1/Berbera,_Somaliland.jpg",
                WIKI + "a/ad/Berbera_building.jpg",
                "Wikimedia Commons — Berbera Coast & Heritage",
                true, true, false);

        insertDest(db, 6, "Zeila Historical Sites (Saylac)", "Historical Places", "Saylac", "Somaliland",
                "Saylac (Zeila) is an ancient port town on the northwestern coast renowned for the ruins of Masjid al-Qiblatayn and its legacy as the medieval capital of the Adal Sultanate.",
                "Mentioned in classical antiquity as Avalites, Zeila flourished as a center of Islamic scholarship and trade from the 7th to 16th centuries. Its iconic Masjid al-Qiblatayn features two prayer niches (mihrabs), one facing Jerusalem and one facing Mecca.",
                "Saylac is the namesake of the traditional Saylici folk dance and holds deep significance in Somali maritime and Islamic heritage.",
                "November to February offers cool coastal winds and clear skies for exploring the ruins and nearby Sa'ad ad-Din islands.",
                "Travel requires a 4x4 vehicle along the coastal route from Borama or Hargeisa. Carry ample drinking water and plan accommodation in advance.",
                11.3539, 43.4731,
                WIKI + "5/5d/Zeila_Mosque.jpg",
                WIKI + "b/bf/Saylac_Somaliland.jpg",
                "Wikimedia Commons — Masjid al-Qiblatayn & Saylac",
                true, false, true);

        insertDest(db, 7, "Daallo Mountain & Escarpment", "Mountains & Nature", "Erigavo", "Sanaag",
                "Perched atop the dramatic Cal Madow escarpment near Somalia's highest peak (Shimbiris, 2,450 m), Daallo is a misty highland forest of ancient African junipers and wild frankincense trees.",
                "For millennia, the surrounding Sanaag mountains have been one of the world's premier sources of Boswellia (frankincense) and myrrh resins, traded since the ancient Land of Punt.",
                "Cool mountain air, dramatic sheer cliffs plunging toward the Gulf of Aden, and endemic birds make Daallo unlike anywhere else in the Horn of Africa.",
                "May to September and November to January bring lush greenery and crisp highland mist.",
                "Pack warm layers—nighttime temperatures drop sharply at 2,000+ meters. Use an experienced local 4x4 driver for the steep escarpment roads.",
                10.7833, 47.3000,
                WIKI + "9/9b/Daallo_Mountain_-_Erigavo,_Sanaag_Region,_Somaliland_04.jpg",
                "",
                "Wikimedia Commons — Daallo Mountain, Sanaag",
                true, true, true);

        insertDest(db, 8, "Lag Badana – Bushbush National Park", "National Parks", "Kismayo", "Jubaland",
                "Located in Somalia's lush southernmost coastal belt near Kismayo and the Bajuni Islands, Lag Badana–Bushbush is Somalia's first national park, spanning coastal dunes, coral reefs, and acacia woodlands.",
                "Designated as a protected wildlife reserve in the late 20th century, the area sits along the rich biodiversity corridor where the Indian Ocean meets southern Somalia's coastal forests.",
                "Nearby Kismayo and the Bajuni archipelago are celebrated for traditional dhow sailing, vibrant Swahili-Somali coastal crafts, and abundant marine life.",
                "December to March and July to September are drier months with easier coastal access.",
                "Always consult local authorities and experienced regional guides in Kismayo before planning travel outside urban areas, as park infrastructure is minimal.",
                -1.3500, 41.5833,
                WIKI + "7/79/Aerial_views_of_Kismayo_06_%288071381265%29.jpg",
                WIKI + "d/d4/Kismayo.jpg",
                "Wikimedia Commons — Kismayo & Southern Coastal Belt",
                false, false, true);

        insertDest(db, 9, "Iskushuban Waterfall & Oasis", "Mountains & Nature", "Iskushuban", "Puntland",
                "Tucked inside the arid Bari canyonlands of northeastern Somalia, Iskushuban is a striking natural oasis fed by perennial mountain springs and cascading rock waterfalls.",
                "Iskushuban has been a historic inland settlement and pastoral watering oasis for centuries, sitting near ancient frankincense-harvesting plateaus and historic stone ruins in Bari.",
                "Palm groves, warm natural pools, and shaded date gardens create a refreshing green sanctuary in the heart of Puntland's rocky canyons.",
                "November to March offers pleasant daytime weather for exploring the canyon and oasis pools.",
                "Accessible by 4x4 from Bosaso or Qardho. Respect local water-use customs and bring sun protection and sturdy walking sandals.",
                10.2833, 50.2333,
                WIKI + "9/9a/Somalia,_Puntland,_Bari,_Iskushuban_%2807%29.jpg",
                WIKI + "5/53/Somalia,_Puntland,_Bari,_Iskushuban_%2812%29.jpg",
                "Wikimedia Commons — Iskushuban Oasis, Bari, Puntland",
                true, false, true);

        insertDest(db, 10, "Gondershe Historical Ruins", "Historical Places", "Gondershe", "Lower Shabelle",
                "Set on a dramatic coral-rock promontory jutting into the Indian Ocean south of Mogadishu, Gondershe preserves centuries-old coral-stone houses, tombs, and a historic coastal mosque.",
                "Built on an elevated headland between Mogadishu and Merca, Gondershe served as a medieval Banadir coastal trading and fishing settlement during the Ajuran Sultanate era.",
                "The weathered coral-rag walls overlooking crashing Indian Ocean waves offer a window into traditional southern Somali maritime architecture.",
                "December to March and July to September provide clear coastal visibility and gentle sea breezes.",
                "Visit only with trusted local guidance from Mogadishu or Merca, and check current local travel conditions before departing.",
                1.8689, 45.0161,
                WIKI + "1/17/Gondereshe2008.jpg",
                WIKI + "d/df/Merca,_Somalia.jpg",
                "Wikimedia Commons — Gondershe Coastal Ruins",
                false, false, true);

        insertDest(db, 11, "Taleh Dervish Fortress", "Historical Places", "Taleh", "Sool",
                "Taleh (Taleex) is the monumental stone fortress complex that served as the early 20th-century headquarters of the Somali Dervish movement led by Sayid Mohamed Abdulle Hassan.",
                "Constructed between 1910 and 1915, the complex includes the massive Silsilat citadel, Dar Ilaalo watchtower, and Taleh fortresses—built from limestone and mortar to withstand colonial sieges until 1920.",
                "Taleh holds immense national pride as a symbol of Somali anti-colonial resilience and traditional poetry.",
                "November to March offers cooler, dry plateau conditions for exploring the stone forts.",
                "Best reached via Garowe or Las Anod with an experienced local guide and 4x4 transport.",
                9.1469, 48.4231,
                WIKI + "2/2e/Taleh_Castle.jpg",
                "",
                "Wikimedia Commons — Taleh Dervish Fortress",
                false, true, false);

        insertDest(db, 12, "Bosaso Coastal Port", "Cities & Landmarks", "Bosaso", "Puntland",
                "Bosaso is Puntland's bustling commercial port city on the Gulf of Aden, framed by dramatic desert mountains behind and turquoise maritime waters in front.",
                "Known in antiquity as Mosylon, a major cinnamon and frankincense port, Bosaso has grown into one of Somalia's busiest maritime hubs connecting the Horn of Africa with the Arabian Peninsula.",
                "Visitors can explore the lively fish market, waterfront promenades, and coastal boatyards building traditional wooden fishing vessels.",
                "November to March offers warm, pleasant weather; May to September is extremely hot.",
                "Ideal base for excursions to Iskushuban Oasis and the frankincense highlands of Bari.",
                11.2842, 49.1816,
                WIKI + "e/e2/Bosaso.jpg",
                "",
                "Wikimedia Commons — Bosaso, Puntland",
                false, true, false);
    }

    private void insertDest(SQLiteDatabase db, int id, String name, String category, String city, String region,
                            String description, String history, String culture, String bestTime,
                            String recommendations, double lat, double lng, String coverUrl,
                            String galleryUrls, String attribution, boolean featured, boolean popular, boolean recent) {
        ContentValues cv = new ContentValues();
        cv.put("id", id);
        cv.put("name", name);
        cv.put("category", category);
        cv.put("city", city);
        cv.put("region", region);
        cv.put("description", description);
        cv.put("historical_background", history);
        cv.put("cultural_info", culture);
        cv.put("best_time_to_visit", bestTime);
        cv.put("travel_recommendations", recommendations);
        cv.put("latitude", lat);
        cv.put("longitude", lng);
        cv.put("cover_image_url", coverUrl);
        cv.put("gallery_urls", galleryUrls);
        cv.put("image_attribution", attribution);
        cv.put("is_featured", featured ? 1 : 0);
        cv.put("is_popular", popular ? 1 : 0);
        cv.put("is_recent", recent ? 1 : 0);
        db.insert(TABLE_DESTINATIONS, null, cv);
    }

    private void seedTravelTips(SQLiteDatabase db) {
        insertTip(db, 1, "Transportation", "Getting Around Cities & Regions",
                "Major cities (Mogadishu, Hargeisa, Garowe, Bosaso, Kismayo) are linked by frequent regional flights. Within cities, bajaj (three-wheeled auto-rickshaws) and local taxis arranged through your hotel are the primary transport options. For overland trips to sites like Laas Geel, Saylac, or Daallo, hire a reliable 4x4 with a local driver.");
        insertTip(db, 2, "Local Customs", "Hospitality (Martisoor) & Etiquette",
                "Somali hospitality is warm and generous. Greet people with 'As-salamu alaykum' or 'Nabad', use your right hand for eating and shaking hands, and always ask permission before photographing individuals, markets, or government buildings.");
        insertTip(db, 3, "Language", "Af-Soomaali, Arabic & English",
                "Somali (Af-Soomaali) is spoken nationwide alongside Arabic. English is widely understood in hotels, universities, and business hubs. Learning a few Somali greetings like 'Soo dhawoow' (Welcome) and 'Mahadsanid' (Thank you) is deeply appreciated.");
        insertTip(db, 4, "Weather", "Somalia's Four Traditional Seasons",
                "Jiilaal (Dec–Mar) is dry and sunny; Gu (Apr–Jun) brings the main rains and green landscapes; Xagaa (Jul–Sep) brings cool Indian Ocean breezes in the south and hot winds along the Gulf of Aden; Deyr (Oct–Nov) brings shorter rains.");
        insertTip(db, 5, "Clothing", "Modest & Breathable Attire",
                "Light, loose-fitting cotton or linen clothing is ideal for Somalia's warm climate. Modest dress covering shoulders and knees is expected in public spaces, and women should carry a light scarf (garbasaar) when visiting mosques or historic quarters.");
        insertTip(db, 6, "Travel Preparation", "Currency, Mobile Money & Connectivity",
                "US Dollars (clean, post-2013 bills) and local mobile money (EVC Plus, ZAAD, Sahal) are used almost everywhere—even for tea and taxis. Local 4G SIM cards from Hormuud, Telesom, Golis, or Somtel are inexpensive and fast.");
        insertTip(db, 7, "Safety Precautions", "Responsible & Informed Travel",
                "Security conditions vary significantly by region and can change quickly. Always check current official travel advisories from your government, coordinate logistics through reputable local hosts or hotels, and avoid unescorted travel to unfamiliar rural zones.");
        insertTip(db, 8, "Emergency Information", "Important Contacts & Preparedness",
                "Keep copies of your passport, visa, hotel contact, and embassy emergency numbers offline on your phone. Identify the nearest reputable hospital in your destination city upon arrival and carry comprehensive travel medical insurance.");
    }

    private void insertTip(SQLiteDatabase db, int id, String category, String title, String content) {
        ContentValues cv = new ContentValues();
        cv.put("id", id);
        cv.put("category", category);
        cv.put("title", title);
        cv.put("content", content);
        db.insert(TABLE_TRAVEL_TIPS, null, cv);
    }

    private void seedCulturalTopics(SQLiteDatabase db) {
        insertCulture(db, 1, "Somali Culture & Poetry", "The Nation of Poets (Ummaddii Gabayga)",
                "Oral literature is the heartbeat of Somali civilization. For centuries, history, law, diplomacy, and philosophy have been preserved through classical Gabay poetry, Geeraar, Buraanbur, and proverbs (Maahmaahyo). Hospitality (Martisoor) and elders' customary mediation (Xeer) remain foundational social values.",
                WIKI + "6/68/Somali_Culture.jpg", "Wikimedia Commons — Somali Cultural Heritage");
        insertCulture(db, 2, "Traditional Cuisine", "Spiced Rice, Canjeero, Xalwo & Shaah Cadays",
                "Somali cuisine blends East African pastoral traditions with Indian Ocean spice-trade influences. Iconic dishes include Bariis Iskukaris (fragrant spiced rice with tender meat), Canjeero (fermented flatbread eaten at breakfast), Muufo baked in clay ovens, sweet Xalwo confection, and Shaah Cadays (cardamom and cinnamon milk tea).",
                WIKI + "5/53/Liido_Beach_Muqdisho_2020.jpg", "Wikimedia Commons — Coastal Dining in Mogadishu");
        insertCulture(db, 3, "Traditional Clothing", "Macawiis, Guntiino, Dirac & Garbasaar",
                "Traditional Somali attire balances elegance, modesty, and comfort in warm climates. Men wear the patterned Macawiis sarong with a crisp shirt or Khamiis and draped shaal shawl; women wear the historic Guntiino or vibrant sheer Dirac paired with a matching Garbasaar shawl.",
                WIKI + "6/6e/2017_05_15_Somalia_Youth_Day-7.jpg", "Wikimedia Commons — Somali Cultural Celebrations");
        insertCulture(db, 4, "Somali Language", "Af-Soomaali & Its Cushitic Roots",
                "Af-Soomaali is an Afroasiatic Cushitic language spoken by millions across the Horn of Africa. Standardized in the Latin script on October 21, 1972, it features rich phonetic precision—including distinctive consonants like 'c' (ayn) and 'x' (ha)—and an extraordinarily expressive poetic vocabulary.",
                WIKI + "f/f1/Laas_Geel.jpg", "Wikimedia Commons — Ancient Horn of Africa Heritage");
        insertCulture(db, 5, "Historical Heritage", "From the Land of Punt to Medieval Sultanates",
                "Somalia's documented heritage spans from 5,000-year-old Laas Geel cave art and the ancient Land of Punt to the medieval Sultanates of Mogadishu, Adal, and Ajuran, which minted their own currencies, built stone aqueducts, and traded across the Indian Ocean and Red Sea.",
                WIKI + "5/5d/Zeila_Mosque.jpg", "Wikimedia Commons — Historic Masjid al-Qiblatayn, Saylac");
        insertCulture(db, 6, "Traditional Architecture", "Coral-Stone Mosques & Nomadic Aqal",
                "Somali architecture spans two remarkable worlds: coastal coral-stone towns (Hamar Weyne, Merca, Baraawe, Saylac, Gondershe) with carved wooden doors and multi-story stone houses, and the portable nomadic Aqal—a woven dome engineered to be assembled and transported by pastoral families.",
                WIKI + "a/ad/Berbera_building.jpg", "Wikimedia Commons — Historic Coral-Stone Architecture, Berbera");
        insertCulture(db, 7, "Cultural Celebrations", "Eid, Dhaanto, Saylici & Independence Days",
                "Communities celebrate Eid al-Fitr, Eid al-Adha, weddings, and national milestones (June 26 & July 1) with vibrant traditional dances—including Dhaanto, Saylici, Batar, and Shirib—accompanied by drums, clapping, poetry recitals, and festive shared meals.",
                WIKI + "d/df/Merca,_Somalia.jpg", "Wikimedia Commons — Historic Coastal Community, Merca");
    }

    private void insertCulture(SQLiteDatabase db, int id, String title, String subtitle, String content,
                               String imageUrl, String attribution) {
        ContentValues cv = new ContentValues();
        cv.put("id", id);
        cv.put("title", title);
        cv.put("subtitle", subtitle);
        cv.put("content", content);
        cv.put("image_url", imageUrl);
        cv.put("attribution", attribution);
        db.insert(TABLE_CULTURE, null, cv);
    }
}
