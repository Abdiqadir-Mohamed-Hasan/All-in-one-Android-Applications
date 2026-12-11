package com.example.all_in_onecontroller.features.barodalkaga.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Authentic quiz questions derived directly from assets/somalia_data.json across 5 topics:
 * Gobollada, Marxaladaha (Taariikhda), Halgamaayaasha, Madaxweynayaashii, and Dhaqanka.
 */
public final class BaroQuizBank {

    public static final String TOPIC_GOBOLLADA = "gobollada";
    public static final String TOPIC_MARXALADAHA = "marxaladaha";
    public static final String TOPIC_HALGAMAAYAASHA = "halgamaayaasha";
    public static final String TOPIC_MADAXWEYNAYAASHA = "madaxweynayaasha";
    public static final String TOPIC_DHAQANKA = "dhaqanka";

    private BaroQuizBank() {}

    public static class QuizQuestion {
        public final String question;
        public final String[] options;
        public final int correctIndex;
        public final String explanation;

        public QuizQuestion(String question, String[] options, int correctIndex, String explanation) {
            this.question = question;
            this.options = options;
            this.correctIndex = correctIndex;
            this.explanation = explanation;
        }
    }

    public static String getTopicTitle(String topic) {
        if (TOPIC_GOBOLLADA.equals(topic)) return "Imtixaanka Gobollada";
        if (TOPIC_MARXALADAHA.equals(topic)) return "Imtixaanka Marxaladaha Taariikhda";
        if (TOPIC_HALGAMAAYAASHA.equals(topic)) return "Imtixaanka Halgamaayaasha";
        if (TOPIC_MADAXWEYNAYAASHA.equals(topic)) return "Imtixaanka Madaxweynayaashii";
        if (TOPIC_DHAQANKA.equals(topic)) return "Imtixaanka Dhaqanka";
        return "Imtixaanka Baro Dalkaga";
    }

    public static List<QuizQuestion> getQuestionsForTopic(String topic) {
        List<QuizQuestion> list = new ArrayList<>();

        if (TOPIC_GOBOLLADA.equals(topic)) {
            list.add(new QuizQuestion(
                    "Waa kee gobolka ugu weyn xagga baaxadda dhulka ee Soomaaliya?",
                    new String[]{"Bari", "Sanaag", "Gedo", "Mudug"},
                    0,
                    "Gobolka Bari waa gobolka ugu weyn xagga baaxadda dhulka ee Soomaaliya, caasimaddiisuna waa Boosaaso."
            ));
            list.add(new QuizQuestion(
                    "Waa tee caasimadda Gobolka Awdal?",
                    new String[]{"Saylac", "Boorama", "Berbera", "Gabiley"},
                    1,
                    "Caasimadda Gobolka Awdal waa magaalada Boorama oo caan ku ah Jaamacadda Camuud."
            ));
            list.add(new QuizQuestion(
                    "Gobolkeebaa loogu yeeraa 'Dambiisha Cuntada ee Soomaaliya'?",
                    new String[]{"Baay", "Hiiraan", "Shabeellaha Hoose", "Jubbada Dhexe"},
                    2,
                    "Shabeellaha Hoose (caasimadda Marka) waa gobolka ugu wax-soo-saarka badan xagga beeraha Soomaaliya."
            ));
            list.add(new QuizQuestion(
                    "Immisa degmo ayuu ka kooban yahay Gobolka Banaadir?",
                    new String[]{"12 Degmo", "16 Degmo", "20 Degmo", "8 Degmo"},
                    2,
                    "Gobolka Banaadir (Muqdisho) wuxuu ka kooban yahay 20 degmo."
            ));
            list.add(new QuizQuestion(
                    "Gobolkeebaa ay ku taallaa buurta ugu dheer Soomaaliya ee Surad/Shimbiris?",
                    new String[]{"Sanaag", "Togdheer", "Sool", "Awdal"},
                    0,
                    "Buurta Surad/Shimbiris iyo kaymaha Daallo waxay ku yaallaan Gobolka Sanaag (caasimadda Ceerigaabo)."
            ));
            list.add(new QuizQuestion(
                    "Waa tee caasimadda Gobolka Gedo?",
                    new String[]{"Baardheere", "Luuq", "Garbahaarey", "Doolow"},
                    2,
                    "Caasimadda Gobolka Gedo waa Garbahaarey, waxaana gobolka dhex mara Webiga Jubba."
            ));
            list.add(new QuizQuestion(
                    "Degmadeebaa caan ku ah qorista dhagaxa cad ee burjikooyinka?",
                    new String[]{"Ceelbuur", "Cadaado", "Hobyo", "Jowhar"},
                    0,
                    "Degmada Ceelbuur ee Gobolka Galguduud waxay caan ku tahay farshaxanka qorista burjikooyinka dhagaxa cad."
            ));
        } else if (TOPIC_MARXALADAHA.equals(topic)) {
            list.add(new QuizQuestion(
                    "Magaceebaa lagu yaqaanay dhulka Soomaalida xilligii hore ee Masar?",
                    new String[]{"Dhulkii Udugga (Land of Punt)", "Saldanadda Ajuuraan", "Dhulkii Webiyada", "Geeska Dahabka"},
                    0,
                    "Xilligii hore dhulka Soomaalida waxaa lagu yaqaanay Dhulkii Udugga (Land of Punt), waxaana Boqorad Hatshepsut u soo diri jirtay maraakiib ganacsi."
            ));
            list.add(new QuizQuestion(
                    "Sannadkeebaa uu sahamiyihii Ibnu Batuuta booqday magaalada Muqdisho?",
                    new String[]{"1200-kii", "1331-kii", "1529-kii", "1650-kii"},
                    1,
                    "Ibnu Batuuta wuxuu Muqdisho booqday sannadkii 1331-kii wuxuuna ku tilmaamay magaalo weyn oo hodan ah."
            ));
            list.add(new QuizQuestion(
                    "Taariikhdeebaa la aasaasay ururkii Somali Youth Club (SYC/SYL)?",
                    new String[]{"1-dii July 1960", "26-kii June 1960", "15-kii May 1943", "11-kii Janaayo 1948"},
                    2,
                    "15-kii May 1943 ayaa 13 dhallinyaro Soomaaliyeed ah Muqdisho ku aasaaseen SYC oo noqday SYL."
            ));
            list.add(new QuizQuestion(
                    "Sannadkeebaa si rasmi ah loo qoray farta Soomaaliga?",
                    new String[]{"1960-kii", "1969-kii", "1972-kii", "1977-kii"},
                    2,
                    "Farta Soomaaliga waxaa si rasmi ah loo qoray sannadkii 1972-kii, waxaana xigay ololihii waxbarashada reer miyiga."
            ));
            list.add(new QuizQuestion(
                    "Goormee ayay gobollada waqooyi iyo koonfur ku midoobeen Jamhuuriyadda Soomaaliya?",
                    new String[]{"26-kii June 1960", "1-dii July 1960", "15-kii May 1943", "21-kii Oktoobar 1969"},
                    1,
                    "Waqooyigu wuxuu xoroobay 26-kii June 1960, koonfurtuna 1-dii July 1960 oo ay labada gobol ku midoobeen."
            ));
            list.add(new QuizQuestion(
                    "Bisheebaa iyo sannadkeebaa la ansixiyay Dastuurka Ku-meel-gaarka ah ee Federaalka?",
                    new String[]{"May 1991", "Sannadkii 2000", "Agoosto 2012", "Janaayo 2009"},
                    2,
                    "Bishii Agoosto 2012 ayaa la ansixiyay Dastuurka Ku-meel-gaarka ah iyadoo loo guuray Jamhuuriyadda Federaalka Soomaaliya."
            ));
        } else if (TOPIC_HALGAMAAYAASHA.equals(topic)) {
            list.add(new QuizQuestion(
                    "Yaa ahaa hoggaamiyihii iyo aasaasihii halgankii Daraawiishta (1899–1920)?",
                    new String[]{"Imaam Axmed Gurey", "Sayid Maxamed Cabdulle Xasan", "Sheekh Xasan Barsane", "Cabdullaahi Ciise"},
                    1,
                    "Sayid Maxamed Cabdulle Xasan ayaa muddo ka badan 20 sano hoggaaminayay halgankii Daraawiishta."
            ));
            list.add(new QuizQuestion(
                    "Dagaalkeebaa uu ku shahiiday Imaam Axmed Gurey sannadkii 1543-kii?",
                    new String[]{"Dagaalkii Wayna Daga", "Dagaalkii Taleex", "Dibadbaxii Hanoolaato", "Dagaalkii Banaadir"},
                    0,
                    "Imaam Axmed Ibraahim Al-Qaazi (Gurey) wuxuu ku shahiiday dagaalkii Wayna Daga sannadkii 1543-kii."
            ));
            list.add(new QuizQuestion(
                    "Yaa noqday astaanta geesinimada haweenka Soomaaliyeed ee ku shahiidday dibadbaxii Hanoolaato (1948)?",
                    new String[]{"Xaawo Cismaan (Xaawo Taako)", "Boqorad Hatshepsut", "Fadumo Qaasim", "Halima Khaliif"},
                    0,
                    "Xaawo Taako waxay 11-kii Janaayo 1948 ku shahiidday dibadbaxii Hanoolaato ee looga soo horjeeday gumeysiga."
            ));
            list.add(new QuizQuestion(
                    "Sheekh Xasan Barsane wuxuu hoggaaminayay kacdoonkii koonfurta Soomaaliya ee ka dhanka ahaa gumeysigee?",
                    new String[]{"Ingiriiska", "Talyaaniga", "Faransiiska", "Bortuqiiska"},
                    1,
                    "Sheekh Xasan Barsane wuxuu abaabulay ciidan la dagaallamay gumeysigii Talyaaniga sannadihii 1920-meeyadii."
            ));
            list.add(new QuizQuestion(
                    "Yaa ahaa maskaxdii ka dambaysay aasaaska ururkii 13-kii dhallinyaro ee SYL?",
                    new String[]{"Cabdulqaadir Sheekh Saqaawuddiin", "Aadan Cabdulle Cismaan", "Maxamed Siyaad Barre", "Shariif Sheekh Axmed"},
                    0,
                    "Cabdulqaadir Sheekh Saqaawuddiin iyo 12 dhallinyaro ah ayaa 15-kii May 1943 Muqdisho ku aasaasay SYC/SYL."
            ));
        } else if (TOPIC_MADAXWEYNAYAASHA.equals(topic)) {
            list.add(new QuizQuestion(
                    "Yaa noqday Madaxweynihii ugu horreeyay ee Afrikaan ah ee si nabad ah xilka u wareejiya (1967)?",
                    new String[]{"Cabdirashiid Cali Sharmaarke", "Aadan Cabdulle Cismaan (Aadan Cadde)", "Cali Mahdi Maxamed", "Cabdiqaasim Salaad Xasan"},
                    1,
                    "Aadan Cadde (1960–1967) wuxuu 1967-kii si nabad iyo dimuqraadiyad ah xilka ugu wareejiyay Cabdirashiid Cali Sharmaarke."
            ));
            list.add(new QuizQuestion(
                    "Yaa ahaa Madaxweynihii labaad ee Soomaaliya (1967–1969)?",
                    new String[]{"Cabdirashiid Cali Sharmaarke", "Maxamed Siyaad Barre", "Cabdullaahi Yuusuf Axmed", "Aadan Cadde"},
                    0,
                    "Cabdirashiid Cali Sharmaarke wuxuu soo noqday Ra'iisul Wasaarihii ugu horreeyay ka hor inta aan loo dooran Madaxweynaha labaad 1967-kii."
            ));
            list.add(new QuizQuestion(
                    "Shirkee ayaa lagu doortay Madaxweyne Cabdiqaasim Salaad Xasan sannadkii 2000?",
                    new String[]{"Shirkii Mbagathi", "Shirkii Carta (Jabuuti)", "Shirkii Muqdisho", "Shirkii London"},
                    1,
                    "Cabdiqaasim Salaad Xasan waxaa lagu doortay shirkii dib-u-heshiisiinta ee Carta, Jabuuti sannadkii 2000."
            ));
            list.add(new QuizQuestion(
                    "Yaa ahaa Madaxweynihii ugu horreeyay ee Soomaaliya ee mar labaad dib loo doorto (2012–2017 & 2022–Maanta)?",
                    new String[]{"Shariif Sheekh Axmed", "Maxamed Cabdullaahi Farmaajo", "Xasan Sheekh Maxamuud", "Cabdullaahi Yuusuf Axmed"},
                    2,
                    "Xasan Sheekh Maxamuud wuxuu noqday madaxweynihii ugu horreeyay ee Jamhuuriyadda Federaalka iyo kii ugu horreeyay ee mar labaad dib loo doorto."
            ));
            list.add(new QuizQuestion(
                    "Muddo intee le'eg ayuu Maxamed Siyaad Barre xukumayay Soomaaliya?",
                    new String[]{"9 sano", "12 sano", "21 sano", "15 sano"},
                    2,
                    "Maxamed Siyaad Barre wuxuu dalka xukumayay muddo 21 sano ah (21 Oktoobar 1969 – 26 Janaayo 1991)."
            ));
            list.add(new QuizQuestion(
                    "Yaa hoggaamiyay xilligii ugu dambeeyay ee dowladaha ku-meel-gaarka ah (2009–2012)?",
                    new String[]{"Shariif Sheekh Axmed", "Cali Mahdi Maxamed", "Maxamed Cabdullaahi Farmaajo", "Cabdiqaasim Salaad Xasan"},
                    0,
                    "Shariif Sheekh Axmed (2009–2012) wuxuu dalka gaarsiiyay ansixinta Dastuurka Federaalka iyo doorashadii 2012-kii."
            ));
        } else {
            // TOPIC_DHAQANKA
            list.add(new QuizQuestion(
                    "Magaceebaa dunidu ku taqaannaa Soomaaliya xagga suugaanta?",
                    new String[]{"Ummaddii Gabayga (Nation of Poets)", "Dhulkii Buuraha", "Ummaddii Badaha", "Dhulkii Webiyada"},
                    0,
                    "Soomaaliya waxay dunida caan ku tahay magaca 'Ummaddii Gabayga' (Nation of Poets), Gabayguna waa boqorka maansada."
            ));
            list.add(new QuizQuestion(
                    "Waa maxay magaca nidaamka garsoorka dhaqanka ee odayaasha Soomaaliyeed?",
                    new String[]{"Xeer", "Yarad", "Buraanbur", "Guntiino"},
                    0,
                    "Xeer-dhaqameedku waa nidaam garsoor oo aan qornayn oo odayaasha dhaqanku (Guurti) ku xalliyaan khilaafaadka."
            ));
            list.add(new QuizQuestion(
                    "Waa kee dharka ugu faca weyn ee haweenka Soomaaliyeed garabka ka xirtaan?",
                    new String[]{"Macawiis", "Guntiino", "Cimaamad", "Khamiis"},
                    1,
                    "Guntiino waa maro dheer oo garabka laga xiro oo ah dharka dhaqanka ugu faca weyn ee haweenka Soomaaliyeed."
            ));
            list.add(new QuizQuestion(
                    "Noocee oo maanso ah ayaa si gaar ah haweenka Soomaaliyeed u tiriyaan xilliyada aroosyada?",
                    new String[]{"Geeraar", "Buraanbur", "Shirib", "Saar"},
                    1,
                    "Buraanburku waa nooc maanso ah oo haweenka Soomaaliyeed tiriyaan xilliyada aroosyada iyo dhiirrigelinta."
            ));
            list.add(new QuizQuestion(
                    "Waa maxay cabitaanka dhaqanka ugu caansan ee lagu kariyo hayl, qorfe, iyo dhegayare?",
                    new String[]{"Shaah Cadays", "Caano Geel", "Qaxwo madow", "Biyo liin"},
                    0,
                    "Shaaha cadayska ah ee lagu kariyo hayl, qorfe, iyo dhegayare waa cabitaanka ugu caansan ee bulshadu ku sheekaysato."
            ));
            list.add(new QuizQuestion(
                    "Waa maxay tiirka dhaqanka Soomaaliyeed ee lagu soo dhaweeyo martida iyo socotada?",
                    new String[]{"Martisoor", "Dhaanto", "Xeer", "Koor"},
                    0,
                    "Martisoorku waa mid ka mid ah tiirarka ugu sharafta badan ee dhaqanka Soomaaliyeed."
            ));
        }

        Collections.shuffle(list);
        return list;
    }
}
