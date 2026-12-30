package com.cardora.flashcards.data.db;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.cardora.flashcards.data.db.CardoraContract.AchievementEntry;
import com.cardora.flashcards.data.db.CardoraContract.CategoryEntry;
import com.cardora.flashcards.data.db.CardoraContract.FlashcardEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizQuestionEntry;

/**
 * Local offline dataset containing 6 cultural categories, 42 detailed cultural flashcards
 * (covering Indian, Japanese, Chinese, African, European, and American cultures across
 * festivals, food, clothing, art, and heritage), quiz questions, and achievements.
 */
public final class CulturalSeedData {

    private CulturalSeedData() {
    }

    public static void seedAll(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            seedCategories(db);
            seedIndianFlashcards(db);
            seedJapaneseFlashcards(db);
            seedChineseFlashcards(db);
            seedAfricanFlashcards(db);
            seedEuropeanFlashcards(db);
            seedAmericanFlashcards(db);
            seedQuizQuestions(db);
            seedAchievements(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static void seedCategories(SQLiteDatabase db) {
        insertCategory(db, "deck-indian", "Indian Heritage", "Indian",
                "Festivals of light, spices, classical textiles, folk art, and timeless heritage.");
        insertCategory(db, "deck-japanese", "Japanese Traditions", "Japanese",
                "Hospitality, seasonal festivals, washoku cuisine, kimono, and Zen arts.");
        insertCategory(db, "deck-chinese", "Chinese Culture", "Chinese",
                "Lunar celebrations, dim sum, silk attire, calligraphy, and imperial heritage.");
        insertCategory(db, "deck-african", "African Cultures", "African",
                "Harvest festivals, communal dishes, woven kente, mask art, and oral heritage.");
        insertCategory(db, "deck-european", "European Heritage", "European",
                "Carnivals, artisan breads, folk dress, Renaissance art, and historic landmarks.");
        insertCategory(db, "deck-american", "American Cultures", "American",
                "Indigenous & regional festivals, soul food, denim & regalia, murals, and heritage.");
    }

    private static void seedIndianFlashcards(SQLiteDatabase db) {
        String cat = "deck-indian";
        String img = "img_culture_indian";
        insertFlashcard(db, "in-1", cat, "Indian", "Festivals",
                "Diwali (दीपावली)", "dee-pah-vah-lee",
                "The Festival of Lights celebrating the triumph of light over darkness and knowledge over ignorance.",
                "Homes are lit with clay oil lamps (diyas) and decorated with colorful rangoli patterns.", img);
        insertFlashcard(db, "in-2", cat, "Indian", "Festivals",
                "Holi (होली)", "hoh-lee",
                "The vibrant Spring Festival of Colors welcoming harvest and symbolizing renewal and unity.",
                "People gather outdoors to toss natural colored powders (gulal) and share sweet gujiya.", img);
        insertFlashcard(db, "in-3", cat, "Indian", "Food",
                "Masala Chai (मसाला चाय)", "mah-sah-lah chai",
                "Spiced black tea brewed with milk, cardamom, ginger, cinnamon, and cloves.",
                "A daily ritual of warmth and hospitality offered to guests in homes and street stalls.", img);
        insertFlashcard(db, "in-4", cat, "Indian", "Food",
                "Biryani (बिरयानी)", "beer-yah-nee",
                "A fragrant layered rice dish cooked with basmati rice, saffron, herbs, and slow-simmered spices.",
                "Regional styles like Hyderabadi and Lucknowi reflect centuries of royal culinary craft.", img);
        insertFlashcard(db, "in-5", cat, "Indian", "Clothing",
                "Saree (साड़ी)", "sah-ree",
                "An unstitched drape of silk or cotton, typically five to nine yards long, worn with grace across India.",
                "Weaving traditions like Banarasi silk and Kanjeevaram carry regional motifs and family heritage.", img);
        insertFlashcard(db, "in-6", cat, "Indian", "Art",
                "Rangoli (रंगोली)", "run-goh-lee",
                "Intricate geometric and floral floor art created using colored rice flour, sand, or flower petals.",
                "Drawn at thresholds during festivals to welcome prosperity and auspicious energy.", img);
        insertFlashcard(db, "in-7", cat, "Indian", "Heritage",
                "Bharatanatyam (भरतनाट्यम)", "bah-rah-tah-naht-yam",
                "One of India's oldest classical dance forms, uniting expressive storytelling, rhythm, and sculpture-like poses.",
                "Originating in Tamil Nadu temples, it uses hand mudras and facial expressions to convey epic tales.", img);
    }

    private static void seedJapaneseFlashcards(SQLiteDatabase db) {
        String cat = "deck-japanese";
        String img = "img_culture_japanese";
        insertFlashcard(db, "jp-1", cat, "Japanese", "Heritage",
                "Omotenashi (おもてなし)", "oh-moh-teh-nah-shee",
                "Wholehearted hospitality—anticipating a guest's needs without expecting anything in return.",
                "Deeply rooted in Japanese tea ceremony traditions and everyday service culture.", img);
        insertFlashcard(db, "jp-2", cat, "Japanese", "Festivals",
                "Hanami (花見)", "hah-nah-mee",
                "The cherished spring tradition of viewing cherry blossoms (sakura) with family and friends.",
                "Reflects the beauty of impermanence (mono no aware) as blossoms bloom briefly each spring.", img);
        insertFlashcard(db, "jp-3", cat, "Japanese", "Festivals",
                "Tanabata (七夕)", "tah-nah-bah-tah",
                "The Star Festival celebrating the celestial meeting of Orihime and Hikoboshi across the Milky Way.",
                "Participants write wishes on colorful paper strips (tanzaku) and hang them on bamboo branches.", img);
        insertFlashcard(db, "jp-4", cat, "Japanese", "Food",
                "Washoku (和食)", "wah-shoh-koo",
                "Traditional Japanese cuisine emphasizing seasonal ingredients, balanced nutrition, and visual harmony.",
                "Recognized by UNESCO as Intangible Cultural Heritage for its respect for nature.", img);
        insertFlashcard(db, "jp-5", cat, "Japanese", "Clothing",
                "Kimono (着物)", "kee-moh-noh",
                "A traditional T-shaped wrapped robe fastened with a wide sash (obi), worn for ceremonies and festivals.",
                "Patterns and sleeve lengths subtly signal the season, occasion, and wearer's life stage.", img);
        insertFlashcard(db, "jp-6", cat, "Japanese", "Art",
                "Kintsugi (金継ぎ)", "keen-tsoo-gee",
                "The art of repairing broken pottery with lacquer dusted in powdered gold.",
                "Celebrates resilience and imperfection by treating breakage and repair as part of an object's history.", img);
        insertFlashcard(db, "jp-7", cat, "Japanese", "Art",
                "Origami (折り紙)", "oh-ree-gah-mee",
                "The traditional art of folding a single uncut square of paper into intricate sculptural forms.",
                "A thousand folded paper cranes (senbazuru) symbolize peace, hope, and healing.", img);
    }

    private static void seedChineseFlashcards(SQLiteDatabase db) {
        String cat = "deck-chinese";
        String img = "img_culture_chinese";
        insertFlashcard(db, "cn-1", cat, "Chinese", "Festivals",
                "Chunjie / Lunar New Year (春节)", "choon-jyeh",
                "The Spring Festival marking the start of the lunar calendar with family reunions and red lanterns.",
                "Elders gift red envelopes (hongbao) for good fortune, while dragon dances welcome the new year.", img);
        insertFlashcard(db, "cn-2", cat, "Chinese", "Festivals",
                "Zhongqiu Jie / Mid-Autumn Festival (中秋节)", "jong-chyoh jyeh",
                "An autumn harvest celebration centered on family unity and gazing at the full moon.",
                "Families share round mooncakes filled with lotus paste or salted egg yolk under glowing lanterns.", img);
        insertFlashcard(db, "cn-3", cat, "Chinese", "Food",
                "Dim Sum (点心)", "deem sum",
                "Bite-sized steamed dumplings, buns, and pastries served alongside tea during yum cha gatherings.",
                "Translating to 'touch the heart,' it turns weekend brunch into a social family tradition.", img);
        insertFlashcard(db, "cn-4", cat, "Chinese", "Food",
                "Jiaozi (饺子)", "jyaho-dzih",
                "Crescent-shaped dumplings filled with minced meat or vegetables, symbolizing wealth and togetherness.",
                "Shaped like ancient silver ingots, they are folded together by families on New Year's Eve.", img);
        insertFlashcard(db, "cn-5", cat, "Chinese", "Clothing",
                "Hanfu (汉服)", "hahn-foo",
                "Historic flowing silk robes with crossed collars and wide sleeves worn across Chinese dynasties.",
                "Experiencing a modern cultural revival at heritage parks and seasonal festivals.", img);
        insertFlashcard(db, "cn-6", cat, "Chinese", "Art",
                "Shufa / Calligraphy (书法)", "shoo-fah",
                "The expressive art of brush-and-ink writing prized as both visual art and moral discipline.",
                "Uses the 'Four Treasures of the Study': brush, inkstick, xuan paper, and inkstone.", img);
        insertFlashcard(db, "cn-7", cat, "Chinese", "Heritage",
                "Tai Chi (太极)", "tai-jee",
                "A gentle martial art of slow, flowing movements that cultivate balance, breath, and inner calm.",
                "Practiced in morning parks worldwide as a living bridge between philosophy and wellness.", img);
    }

    private static void seedAfricanFlashcards(SQLiteDatabase db) {
        String cat = "deck-african";
        String img = "img_culture_african";
        insertFlashcard(db, "af-1", cat, "African", "Heritage",
                "Ubuntu", "oo-boon-too",
                "I am because we are—a universal bond of sharing and compassion that connects all humanity.",
                "Rooted in Nguni Bantu philosophy from Southern Africa, guiding community justice and care.", img);
        insertFlashcard(db, "af-2", cat, "African", "Festivals",
                "Homowo", "hoh-moh-woh",
                "A joyous harvest festival of the Ga people in Ghana meaning 'hooting at hunger.'",
                "Celebrated with traditional drumming, processions, and sharing kpekple (steamed cornmeal).", img);
        insertFlashcard(db, "af-3", cat, "African", "Food",
                "Jollof Rice", "joh-loff rice",
                "A beloved West African one-pot rice dish simmered in rich tomato, pepper, and onion sauce.",
                "A centerpiece of celebrations across Nigeria, Ghana, and Senegal, inspiring friendly culinary pride.", img);
        insertFlashcard(db, "af-4", cat, "African", "Food",
                "Injera", "in-jeh-rah",
                "A spongy, fermented teff-flour flatbread from Ethiopia and Eritrea used as both plate and utensil.",
                "Shared from a single communal platter (gebeta) to signify friendship and trust.", img);
        insertFlashcard(db, "af-5", cat, "African", "Clothing",
                "Kente Cloth", "ken-teh",
                "Handwoven silk and cotton strips from Ghana featuring vibrant geometric patterns with proverb meanings.",
                "Gold symbolizes royalty and serenity, while green represents renewal and growth.", img);
        insertFlashcard(db, "af-6", cat, "African", "Art",
                "Ndebele House Painting", "n-deh-beh-leh",
                "Bold, symmetrical geometric murals painted on homes by Ndebele women in South Africa.",
                "Originally used to express cultural identity, pride, and milestone announcements.", img);
        insertFlashcard(db, "af-7", cat, "African", "Heritage",
                "Griot", "gree-oh",
                "A West African oral historian, storyteller, poet, and musician preserving genealogies across centuries.",
                "Accompanied by the 21-string kora harp, griots keep living memory alive without written texts.", img);
    }

    private static void seedEuropeanFlashcards(SQLiteDatabase db) {
        String cat = "deck-european";
        String img = "img_culture_european";
        insertFlashcard(db, "eu-1", cat, "European", "Heritage",
                "Hygge", "hoo-gah",
                "A Danish and Norwegian concept of cozy contentment and warm conviviality with loved ones.",
                "Embraced during long Nordic winters with candlelight, wool blankets, and warm pastries.", img);
        insertFlashcard(db, "eu-2", cat, "European", "Festivals",
                "Carnevale di Venezia", "kar-neh-vah-leh",
                "Venice's historic winter festival famous for ornate handcrafted masks and grand canal processions.",
                "Dating back to the 12th century, masks allowed citizens of all classes to mingle as equals.", img);
        insertFlashcard(db, "eu-3", cat, "European", "Festivals",
                "Midsommar", "mid-som-mar",
                "Sweden's joyful summer solstice celebration featuring maypole dancing and wildflower crowns.",
                "Marks the longest day of the year with outdoor feasts of pickled herring and fresh strawberries.", img);
        insertFlashcard(db, "eu-4", cat, "European", "Food",
                "Paella", "pah-eh-yah",
                "A traditional Spanish saffron rice dish cooked in a wide, shallow pan over an open flame.",
                "Originating in Valencia, it brings families together around a single shared pan on Sundays.", img);
        insertFlashcard(db, "eu-5", cat, "European", "Clothing",
                "Tartan Kilt", "tar-tan kilt",
                "A knee-length pleated garment from the Scottish Highlands woven in distinctive crisscrossed clan patterns.",
                "Historically crafted from heavy wool to withstand rugged Highland weather.", img);
        insertFlashcard(db, "eu-6", cat, "European", "Art",
                "Fresco", "fres-koh",
                "A Renaissance mural technique where pigment is painted directly onto freshly laid wet lime plaster.",
                "As the plaster dries, the painting becomes permanently fused into the wall itself.", img);
        insertFlashcard(db, "eu-7", cat, "European", "Heritage",
                "Fado", "fah-doo",
                "A soulful Portuguese musical genre characterized by expressive vocals and the 12-string Portuguese guitar.",
                "Evokes 'saudade'—a poetic longing—and is recognized by UNESCO as Intangible Cultural Heritage.", img);
    }

    private static void seedAmericanFlashcards(SQLiteDatabase db) {
        String cat = "deck-american";
        String img = "img_culture_american";
        insertFlashcard(db, "am-1", cat, "American", "Festivals",
                "Powwow", "pow-wow",
                "An intertribal Native American gathering celebrating heritage through dance, drumming, and song.",
                "Dancers wear hand-crafted regalia passed down through families, honoring community and ancestors.", img);
        insertFlashcard(db, "am-2", cat, "American", "Festivals",
                "Día de los Muertos", "dee-ah deh lohs mwehr-tohs",
                "A joyful Mexican-American and Mexican holiday honoring departed loved ones with marigold altars.",
                "Families build ofrendas with candles, photos, and pan de muerto to welcome spirits home.", img);
        insertFlashcard(db, "am-3", cat, "American", "Food",
                "Gumbo", "gum-boh",
                "A rich Louisiana stew blending West African okra, French roux, and Native American filé powder.",
                "A delicious symbol of Creole and Cajun cultural fusion along the Gulf Coast.", img);
        insertFlashcard(db, "am-4", cat, "American", "Food",
                "Three Sisters (Corn, Beans, Squash)", "three sis-ters",
                "The Indigenous North American companion-planting trio that nourishes both soil and communities.",
                "Corn provides stalks for beans to climb, beans enrich soil nitrogen, and squash shades the ground.", img);
        insertFlashcard(db, "am-5", cat, "American", "Clothing",
                "Blue Jeans (Denim)", "bloo jeenz",
                "Riveted cotton twill trousers born in 19th-century California workwear and adopted globally.",
                "Evolved from gold-rush miner attire into an enduring symbol of everyday American style.", img);
        insertFlashcard(db, "am-6", cat, "American", "Art",
                "Gee's Bend Quilts", "geez bend kwilts",
                "Improvisational, bold geometric quilts crafted by African American women in Alabama.",
                "Turned repurposed work clothes and fabric scraps into acclaimed works of modern folk art.", img);
        insertFlashcard(db, "am-7", cat, "American", "Heritage",
                "Jazz", "jaz",
                "An American musical art form born in New Orleans from African rhythms, blues, and brass traditions.",
                "Celebrated for spontaneous improvisation and call-and-response dialogue between musicians.", img);
    }

    private static void seedQuizQuestions(SQLiteDatabase db) {
        insertQuizQuestion(db, "q-1", "deck-indian",
                "What does \"Diwali\" celebrate in Indian culture?",
                "The triumph of light over darkness and knowledge over ignorance",
                "The arrival of winter solstice snow",
                "A traditional boat race in Kerala", 0);
        insertQuizQuestion(db, "q-2", "deck-indian",
                "What is \"Rangoli\"?",
                "A classical stringed instrument",
                "Intricate floor art made with colored flour, sand, or petals",
                "A spiced lentil soup", 1);
        insertQuizQuestion(db, "q-3", "deck-japanese",
                "What does \"Omotenashi\" represent in Japan?",
                "Wholehearted hospitality without expecting anything in return",
                "A seasonal autumn harvest dance",
                "A style of woodblock printing", 0);
        insertQuizQuestion(db, "q-4", "deck-japanese",
                "What is the Japanese art of \"Kintsugi\"?",
                "Folding square paper into cranes",
                "Repairing broken pottery with gold-dusted lacquer",
                "Arranging seasonal wildflowers", 1);
        insertQuizQuestion(db, "q-5", "deck-chinese",
                "What are \"Hongbao\" gifted during Chinese New Year?",
                "Bamboo flutes",
                "Jade tea cups",
                "Red envelopes symbolizing good fortune", 2);
        insertQuizQuestion(db, "q-6", "deck-chinese",
                "Which four items are the 'Four Treasures of the Study' in Chinese calligraphy?",
                "Brush, inkstick, xuan paper, and inkstone",
                "Silk, loom, shuttle, and dye",
                "Gong, drum, flute, and cymbals", 0);
        insertQuizQuestion(db, "q-7", "deck-african",
                "What is the core meaning of \"Ubuntu\"?",
                "I am because we are—shared humanity and compassion",
                "Solitary meditation in the desert",
                "A royal palace architectural style", 0);
        insertQuizQuestion(db, "q-8", "deck-african",
                "Who is a \"Griot\" in West African heritage?",
                "A stone sculptor",
                "An oral historian, poet, and musician preserving genealogies",
                "A traditional spice merchant", 1);
        insertQuizQuestion(db, "q-9", "deck-european",
                "What does the Danish concept \"Hygge\" describe?",
                "Competitive alpine skiing",
                "Cozy contentment and warm conviviality",
                "A medieval knights' tournament", 1);
        insertQuizQuestion(db, "q-10", "deck-european",
                "How is a Renaissance \"Fresco\" created?",
                "By carving marble with chisels",
                "By weaving dyed wool on a loom",
                "By painting pigment onto freshly laid wet lime plaster", 2);
        insertQuizQuestion(db, "q-11", "deck-american",
                "What are the Indigenous \"Three Sisters\" crops?",
                "Wheat, barley, and oats",
                "Corn, beans, and squash",
                "Apples, cherries, and pears", 1);
        insertQuizQuestion(db, "q-12", "deck-american",
                "Where did \"Jazz\" originate as an American musical art form?",
                "New Orleans",
                "Seattle",
                "Boston", 0);
    }

    private static void seedAchievements(SQLiteDatabase db) {
        insertAchievement(db, "ach-first-flip", "First Cultural Spark",
                "Review your first cultural flashcard.", 1);
        insertAchievement(db, "ach-quiz-starter", "Curious Mind",
                "Answer 3 cultural quiz questions correctly.", 3);
        insertAchievement(db, "ach-collector", "Heritage Collector",
                "Bookmark 2 cultural flashcards for quick review.", 2);
        insertAchievement(db, "ach-globe-trotter", "Global Explorer",
                "Review 20 cultural flashcards across world traditions.", 20);
    }

    private static void insertCategory(
            SQLiteDatabase db, String id, String title, String region, String description) {
        ContentValues cv = new ContentValues();
        cv.put(CategoryEntry.COL_ID, id);
        cv.put(CategoryEntry.COL_TITLE, title);
        cv.put(CategoryEntry.COL_REGION, region);
        cv.put(CategoryEntry.COL_DESCRIPTION, description);
        db.insert(CategoryEntry.TABLE_NAME, null, cv);
    }

    private static void insertFlashcard(
            SQLiteDatabase db, String id, String categoryId, String region,
            String categoryName, String term, String pronunciation,
            String meaning, String culturalNote, String imageResName) {
        ContentValues cv = new ContentValues();
        cv.put(FlashcardEntry.COL_ID, id);
        cv.put(FlashcardEntry.COL_CATEGORY_ID, categoryId);
        cv.put(FlashcardEntry.COL_REGION, region);
        cv.put(FlashcardEntry.COL_CATEGORY_NAME, categoryName);
        cv.put(FlashcardEntry.COL_TERM, term);
        cv.put(FlashcardEntry.COL_PRONUNCIATION, pronunciation);
        cv.put(FlashcardEntry.COL_MEANING, meaning);
        cv.put(FlashcardEntry.COL_CULTURAL_NOTE, culturalNote);
        cv.put(FlashcardEntry.COL_IMAGE_RES_NAME, imageResName);
        db.insert(FlashcardEntry.TABLE_NAME, null, cv);
    }

    private static void insertQuizQuestion(
            SQLiteDatabase db, String id, String categoryId, String questionText,
            String optionA, String optionB, String optionC, int correctIndex) {
        ContentValues cv = new ContentValues();
        cv.put(QuizQuestionEntry.COL_ID, id);
        cv.put(QuizQuestionEntry.COL_CATEGORY_ID, categoryId);
        cv.put(QuizQuestionEntry.COL_QUESTION_TEXT, questionText);
        cv.put(QuizQuestionEntry.COL_OPTION_A, optionA);
        cv.put(QuizQuestionEntry.COL_OPTION_B, optionB);
        cv.put(QuizQuestionEntry.COL_OPTION_C, optionC);
        cv.put(QuizQuestionEntry.COL_CORRECT_INDEX, correctIndex);
        db.insert(QuizQuestionEntry.TABLE_NAME, null, cv);
    }

    private static void insertAchievement(
            SQLiteDatabase db, String id, String title, String description, int targetCount) {
        ContentValues cv = new ContentValues();
        cv.put(AchievementEntry.COL_ID, id);
        cv.put(AchievementEntry.COL_TITLE, title);
        cv.put(AchievementEntry.COL_DESCRIPTION, description);
        cv.put(AchievementEntry.COL_TARGET_COUNT, targetCount);
        cv.put(AchievementEntry.COL_CURRENT_COUNT, 0);
        cv.put(AchievementEntry.COL_UNLOCKED, 0);
        cv.put(AchievementEntry.COL_UNLOCKED_AT, 0L);
        db.insert(AchievementEntry.TABLE_NAME, null, cv);
    }
}
