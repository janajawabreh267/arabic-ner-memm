import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import org.json.JSONException;
import org.json.JSONObject;

public class FeatureFactory {

   
    // LEXICONS
    
    // Titles / speech verbs that strongly preced a person name
    private static final Set<String> TITLE_WORDS = new HashSet<>(Arrays.asList(
        "الرئيس","الملك","الأمير","الأميرة","الملكة","الوزير","الوزيرة",
        "السفير","الدكتور","الدكتورة","الشيخ","الشيخة","الإمام",
        "الأستاذ","الأستاذة","البروفيسور","المهندس","الجنرال","العقيد",
        "العميد","اللواء","الفريق","السيد","السيدة","الحاج","الحاجة",
        "جلالة","الفنان","الفنانة","المخرج","الكاتب","الشاعر","السلطان",
        "الأمين","المستشار","النائب","والدكتور","والشيخ","والسيد",
        // name particles
        "بن","ابن","أبو","أبي","آل","أسرة",
        // speech verbs
        "وقال","قال","قالت","وأضاف","أضاف","أكد","أكدت","أعلن","صرح",
        "أوضح","ذكر","أشار","كشف","أفاد","وأكد","وأشار","وكشف",
        "وأفاد","وأعلن","وأوضح"
    ));

    // Words that continue a name chain (appear between name tokens)
    private static final Set<String> NAME_CONNECTORS = new HashSet<>(Arrays.asList(
        "بن","ابن","أبو","أبي","آل","عبد","الله","الدين",
        "الرحمن","الرحيم","الحق","الحميد","الكريم","العزيز"
    ));

    // 343 words with ≥70% person rate in training data (min 3 occurrences)
    private static final Set<String> HIGH_PERSON_LEXICON = new HashSet<>(Arrays.asList(
        "آقبيق","آل","أبو","أبوالنجا","أبي","أتيجالي","أحمد","أحمدي",
        "أسامة","أشرف","أغاسي","ألبرتو","ألكسندر","ألونسو","أليكس","أنان",
        "أندريه","أولمرت","أوليفر","أوهارا","أينشتاين","أيوب","إبراهيم","إدوارد",
        "إسماعيل","إيتو","إيكيدير","إيمرسون","إيهود","ابراهيمي","ابو","احمد",
        "اردوغان","اسامة","الاسد","البابا","البارزاني","البشير","الحريري","الحسن",
        "الحسني","الحسين","الحكيم","الخطابي","الخطيب","الخور","الدويك","الرحمن",
        "الرضا","السعدي","السعيد","السقاف","السنيورة","الشماخ","الطبسي","الظواهري",
        "العاطي","العزيز","العطية","العقاد","الغيط","الفتاح","الفردان","الفردوسي",
        "الفيصل","القباني","القرضاوي","المالكي","المر","الناصر","الوهاب","اليكس",
        "انان","اولمرت","ايبرمان","ايبش","ايل","ايهود","ب.","باتشان",
        "باريرا","باستن","بالاك","بجماليون","بركات","برلسكوني","بري","بشار",
        "بطرس","بلازي","بلال","بلير","بن","بنحسي","بهاء","بو",
        "بوتين","بوش","بولتون","بيتر","بيرت","بيرنز","بيل","تانغ",
        "تشارلز","تشاو","توفيق","توم","توماس","توني","تيري","تيفيز",
        "تيم","ثاني","جاك","جان","جعفر","جلال","جمال","جنبلاط",
        "جوتشولك","جورج","جوزيه","جون","جونغ","جيرارد","جيمس","حالوتس",
        "حجازي","حسن","حسني","حسين","حمد","حمدان","حمزة","خاتمي",
        "خافيير","خالد","خليفة","خليل","خوان","دام","دان","دو",
        "ديمورا","دينغ","راشد","رافاران","رايس","رزق","رشيد","رضا",
        "رود","رونالدو","رونالدينيو","روني","ريتشارد","ريد","زايد","زكريا",
        "زكي","زيان","زيد","زيدان","زين","سالم","سبيكتر","سعد",
        "سعود","سعيد","سكارليت","سلطان","سمير","سنو","سولانا","سونغ",
        "سيباستيان","سيد","سيرغي","سيلفا","شاركوه","شافيز","شالوم","شمس",
        "شو","شوماخر","شومسكي","شون","شيخ","شيراك","شيرين","صالح",
        "صبري","صدام","صلاح","صلاد","طارق","طالباني","طلعت","طه",
        "طومسون","عائشة","عادل","عباس","عبد","عبدالحميد","عبدالرحمن","عبدالسلام",
        "عبدالغني","عبدالفتاح","عبدالله","عبدالواحد","عبدالوهاب","عبده","عثمان","عزام",
        "عمرو","عنان","عيسى","عيسي","غادان","غالي","غانم","غيلرمان",
        "فؤاد","فابيو","فارس","فاطمة","فايز","فايزة","فتحي","فرانك",
        "فرناندو","فرويد","فلاديمير","فهمي","فيرجسون","فيرغوسن","فيلار","فينغر",
        "قاسم","قباني","قو","كارلوس","كافو","كالديرون","كانافارو","كريستوفر",
        "كلارك","كلاوس","كلينتون","كوبل","كورت","كوفي","كوندوليزا","كيلي",
        "كيم","كين","كينيون","لأبي","لادن","لارسن","لاريجاني","لافروف",
        "لحود","لمحفوظ","لوب","لوسي","لويس","ليوناردو","ماتيراتزي","مارك",
        "ماركو","ماريا","مازن","ماكورماك","مايكل","مبارك","محفوظ","محمد",
        "محمود","مدحت","مسعود","مشرف","مصطفى","مظهر","معاوية","مكتوم",
        "منصور","موسى","موسي","مون","مير","ميركل","ميساء","ميسي",
        "ميلِفا","مينغ","ناجي","ناصر","نبيه","نتشيرفان","نجاد","نجيب",
        "نزار","نصر","نصرالله","نعوم","نهيان","نوري","نيستلروي","نيكولا",
        "نيكولاس","هاني","هريرة","هشام","هنري","هوانغ","هيرمان","هيلاري",
        "وأحمد","وابو","واحمد","وانغ","وايت","واين","وبلير","وسعيد",
        "وعبد","وعبير","وعمرو","وقاص","ولويس","وليد","ومحمد","ويلكس",
        "ويوسف","يان","يحيى","يعقوب","يلتسين","يوان","يوسف"
    ));

    // High-frequency stop words (appear ≥100 times <1% person rate)
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "في","أن","عام","إن","من","أنه","هذا","غير","مليون","ما",
        "كان","هو","عدد","عن","الذي","إلى","منذ","على","خلال","بعد",
        "قد","حول","لكن","لم","كل","بين","ضد","مع","نحو","وفي",
        "وأن","وقد","وكان","وهو","وما","التي","الذين","ذلك","هذه","تلك",
        "أو","لا","وإن","وإلى","ومن","فإن","كما","بأن","عما","حيث"
    ));

    public FeatureFactory() { }

    
    // FEATURE COMPUTATION
   

    private List<String> computeFeatures(List<String> words,
                                          String previousLabel, int position) {

        List<String> features = new ArrayList<>();
        String cur = words.get(position);

        //1. BASELINE (required for model convergence)
        features.add("word=" + cur);
        features.add("prevLabel=" + previousLabel);
        features.add("word=" + cur + ",prevLabel=" + previousLabel);  

        //  2.TRANSITION FEATURE 
        // 48% of PERSON tokens follow another PERSON this is the single
        // most powerful feature for recall on multi-word Arabic names
        boolean prevIsPerson = "PERSON".equals(previousLabel);
        features.add("prevIsPerson=" + prevIsPerson);
        if (prevIsPerson) {
            features.add("prevIsPerson+cur=" + cur);
        }

        //  3. CONTEXT WINDOW 
        String prev1 = (position > 0)              ? words.get(position - 1) : "<S>";
        String prev2 = (position > 1)              ? words.get(position - 2) : "<S>";
        String next1 = (position < words.size()-1) ? words.get(position + 1) : "</S>";

        features.add("prev1=" + prev1);
        features.add("next1=" + next1);
        features.add("prev1+cur=" + prev1 + "+" + cur);

        //4. TITLE / SPEECH VERB CONTEXT
        boolean prev1IsTitle = TITLE_WORDS.contains(prev1);
        boolean prev2IsTitle = TITLE_WORDS.contains(prev2);
        features.add("prev1IsTitle=" + prev1IsTitle);
        if (prev1IsTitle) {
            features.add("afterTitle=" + prev1);         // which title
        }
        if (prev2IsTitle) {
            features.add("prev2IsTitle=true");
        }

        //5. SPEECH VERB FEATURES 
        // "these verbs almost always come before a person
        boolean followsSpeechVerb =
            prev1.equals("وقال") || prev1.equals("قال")   || prev1.equals("قالت") ||
            prev1.equals("وأضاف")|| prev1.equals("أضاف")  || prev1.equals("أكد")  ||
            prev1.equals("أكدت") || prev1.equals("أعلن")  || prev1.equals("صرح")  ||
            prev1.equals("أوضح") || prev1.equals("وأكد")  || prev1.equals("أشار") ||
            prev1.equals("وأشار")|| prev1.equals("ذكر")   || prev1.equals("أفاد");
        features.add("followsSpeechVerb=" + followsSpeechVerb);

        // 6. NAME CONNECTOR 
        // Current word is بن / آل / عبد → strongly inside a name chain
        boolean isCurConnector = NAME_CONNECTORS.contains(cur);
        boolean isNext1Connector = NAME_CONNECTORS.contains(next1);
        features.add("isCurConnector=" + isCurConnector);
        features.add("isNext1Connector=" + isNext1Connector);

        // 7. LEXICON MEMBERSHIP
        boolean inHighPerson = HIGH_PERSON_LEXICON.contains(cur);
        features.add("inHighPersonLex=" + inHighPerson);
        if (inHighPerson) {
            // Pair with transition for extra signal
            features.add("inHighPersonLex+prevIsPerson=" + prevIsPerson);
        }

        // 8. STOP WORD
        //Stop words almost never appear as PERSON
        boolean isStop = STOP_WORDS.contains(cur);
        features.add("isStopWord=" + isStop);

        //9. GENERAL "POSSIBLE NAME" SIGNAL
        // Broad feature to boost recall: non-stop non-punctuation length ≥ 3
        boolean isPunct = cur.matches("[\\p{Punct}،؟؛\"'()\\[\\]{}.,:!?\\-]+");
        boolean isDigit = cur.matches("[0-9٠-٩]+");
        boolean possibleName = !isStop && !isPunct && !isDigit && cur.length() >= 3;
        features.add("possibleName=" + possibleName);

        // 10. MORPHOLOGICAL
        int len = cur.length();

        // Definite article ال  PERSON tokens carry this only 12.6% vs 23.3% for O
        boolean startsWithAl = cur.startsWith("ال");
        features.add("startsWithAl=" + startsWithAl);

        // عبد prefix  almost always a person name
        boolean startsWithAbd = cur.startsWith("عبد");
        features.add("startsWithAbd=" + startsWithAbd);

        // Word length bucket (less sparse than exact length)
        if (len <= 2)       features.add("lenBucket=veryShort");
        else if (len <= 5)  features.add("lenBucket=short");
        else if (len <= 9)  features.add("lenBucket=medium");
        else                features.add("lenBucket=long");

        // Character n-grams  catch morphological patterns
        if (len >= 2) features.add("pfx2=" + cur.substring(0, 2));
        if (len >= 3) features.add("pfx3=" + cur.substring(0, 3));
        if (len >= 2) features.add("sfx2=" + cur.substring(len - 2));
        if (len >= 3) features.add("sfx3=" + cur.substring(len - 3));

        // Feminine ending ة / ى — often a name
        String sfx1 = cur.substring(len - 1);
        features.add("femEnd=" + (sfx1.equals("ة") || sfx1.equals("ى")));

        // ── 11. COMBINATION FEATURES ──────────────────────────────────────────
        features.add("prevIsPerson=" + prevIsPerson + "+inLex=" + inHighPerson);
        features.add("prevIsPerson=" + prevIsPerson + "+possibleName=" + possibleName);
        features.add("prevIsTitle=" + prev1IsTitle + "+possibleName=" + possibleName);
        if (prevIsPerson && possibleName) {
            features.add("prevPerson+possibleName=true");
        }

        return features;
    }


    /** Do not modify this method **/
    public List<Datum> readData(String filename) throws IOException {
        List<Datum> data = new ArrayList<Datum>();
        BufferedReader in = new BufferedReader(new FileReader(filename));
        for (String line = in.readLine(); line != null; line = in.readLine()) {
            if (line.trim().length() == 0) continue;
            String[] bits = line.split("\\s+");
            String word = bits[0];
            String label = bits[1];
            Datum datum = new Datum(word, label);
            data.add(datum);
        }
        return data;
    }

    /** Do not modify this method **/
    public List<Datum> readTestData(String ch_aux) throws IOException {
        List<Datum> data = new ArrayList<Datum>();
        for (String line : ch_aux.split("\n")) {
            if (line.trim().length() == 0) continue;
            String[] bits = line.split("\\s+");
            String word = bits[0];
            String label = bits[1];
            Datum datum = new Datum(word, label);
            data.add(datum);
        }
        return data;
    }

    /** Do not modify this method **/
    public List<Datum> setFeaturesTrain(List<Datum> data) {
        List<Datum> newData = new ArrayList<Datum>();
        List<String> words = new ArrayList<String>();
        for (Datum datum : data) words.add(datum.word);

        String previousLabel = "O";
        for (int i = 0; i < data.size(); i++) {
            Datum datum = data.get(i);
            Datum newDatum = new Datum(datum.word, datum.label);
            newDatum.features = computeFeatures(words, previousLabel, i);
            newDatum.previousLabel = previousLabel;
            newData.add(newDatum);
            previousLabel = datum.label;
        }
        return newData;
    }

    /** Do not modify this method **/
    public List<Datum> setFeaturesTest(List<Datum> data) {
        List<Datum> newData = new ArrayList<Datum>();
        List<String> words = new ArrayList<String>();
        List<String> labels = new ArrayList<String>();
        Map<String, Integer> labelIndex = new HashMap<String, Integer>();

        for (Datum datum : data) {
            words.add(datum.word);
            if (labelIndex.containsKey(datum.label) == false) {
                labelIndex.put(datum.label, labels.size());
                labels.add(datum.label);
            }
        }

        for (int i = 0; i < data.size(); i++) {
            Datum datum = data.get(i);
            if (i == 0) {
                String previousLabel = "O";
                datum.features = computeFeatures(words, previousLabel, i);
                Datum newDatum = new Datum(datum.word, datum.label);
                newDatum.features = computeFeatures(words, previousLabel, i);
                newDatum.previousLabel = previousLabel;
                newData.add(newDatum);
            } else {
                for (String previousLabel : labels) {
                    datum.features = computeFeatures(words, previousLabel, i);
                    Datum newDatum = new Datum(datum.word, datum.label);
                    newDatum.features = computeFeatures(words, previousLabel, i);
                    newDatum.previousLabel = previousLabel;
                    newData.add(newDatum);
                }
            }
        }
        return newData;
    }

    /** Do not modify this method **/
    public void writeData(List<Datum> data, String filename) throws IOException {
        FileWriter file = new FileWriter(filename + ".json", false);
        for (int i = 0; i < data.size(); i++) {
            try {
                JSONObject obj = new JSONObject();
                Datum datum = data.get(i);
                obj.put("_label", datum.label);
                obj.put("_word", base64encode(datum.word));
                obj.put("_prevLabel", datum.previousLabel);
                JSONObject featureObj = new JSONObject();
                List<String> features = datum.features;
                for (int j = 0; j < features.size(); j++) {
                    String feature = features.get(j).toString();
                    featureObj.put("_" + feature, feature);
                }
                obj.put("_features", featureObj);
                obj.write(file);
                file.append("\n");
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        file.close();
    }

    /** Do not modify this method **/
    private String base64encode(String str) {
        Base64 base = new Base64();
        byte[] strBytes = str.getBytes();
        byte[] encBytes = base.encode(strBytes);
        String encoded = new String(encBytes);
        return encoded;
    }
}





