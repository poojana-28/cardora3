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
        // Indian Culture (7)
        insertQuizQuestion(db, "q-1", "deck-indian",
                "What does \"Diwali\" celebrate in Indian culture?",
                "The triumph of light over darkness and knowledge over ignorance",
                "The arrival of winter solstice snow",
                "A traditional boat race in Kerala",
                "A harvest moon lantern parade", 0,
                "Diwali is the Festival of Lights, when clay diyas and rangoli welcome wisdom and prosperity.", "Easy");
        insertQuizQuestion(db, "q-2", "deck-indian",
                "What is \"Rangoli\"?",
                "A classical stringed instrument",
                "Intricate floor art made with colored flour, sand, or petals",
                "A spiced lentil soup",
                "A ceremonial silk turban", 1,
                "Rangoli is drawn at home thresholds during festivals to welcome good fortune.", "Easy");
        insertQuizQuestion(db, "q-3", "deck-indian",
                "Which spices are signature ingredients in traditional \"Masala Chai\"?",
                "Saffron, nutmeg, and oregano",
                "Cardamom, ginger, cinnamon, and cloves",
                "Turmeric, cumin, and coriander",
                "Star anise, basil, and fennel", 1,
                "Masala Chai simmers black tea with milk and warming spices like cardamom and ginger.", "Easy");
        insertQuizQuestion(db, "q-4", "deck-indian",
                "Which two cities are especially famous for regional styles of \"Biryani\"?",
                "Jaipur and Udaipur",
                "Hyderabad and Lucknow",
                "Shimla and Darjeeling",
                "Kochi and Madurai", 1,
                "Hyderabadi and Lucknowi biryanis reflect centuries of royal Mughlai and regional culinary craft.", "Medium");
        insertQuizQuestion(db, "q-5", "deck-indian",
                "How long is a traditional unstitched \"Saree\" typically?",
                "One to two yards",
                "Three to four yards",
                "Five to nine yards",
                "Twelve to fifteen yards", 2,
                "A traditional saree is five to nine yards of silk or cotton draped without stitching.", "Medium");
        insertQuizQuestion(db, "q-6", "deck-indian",
                "What is \"Gulal\" associated with during Holi?",
                "Sweet fried pastries",
                "Natural colored powders tossed in celebration",
                "Clay oil lamps",
                "Bamboo flutes", 1,
                "During Holi, revelers toss vibrant gulal powders to celebrate spring and unity.", "Medium");
        insertQuizQuestion(db, "q-7", "deck-indian",
                "From which Indian state's temple traditions did \"Bharatanatyam\" originate?",
                "Punjab",
                "Gujarat",
                "Tamil Nadu",
                "Assam", 2,
                "Bharatanatyam originated in Tamil Nadu temples, uniting mudras, rhythm, and storytelling.", "Hard");

        // Japanese Culture (7)
        insertQuizQuestion(db, "q-8", "deck-japanese",
                "What does \"Omotenashi\" represent in Japan?",
                "Wholehearted hospitality without expecting anything in return",
                "A seasonal autumn harvest dance",
                "A style of woodblock printing",
                "A ceremonial martial arts bow", 0,
                "Omotenashi is rooted in the tea ceremony and anticipates a guest's needs selflessly.", "Easy");
        insertQuizQuestion(db, "q-9", "deck-japanese",
                "What is \"Hanami\"?",
                "Folding paper cranes",
                "Viewing spring cherry blossoms with family and friends",
                "Writing wishes on bamboo strips",
                "Cooking seasonal noodle soup", 1,
                "Hanami celebrates the fleeting beauty of sakura blossoms each spring.", "Easy");
        insertQuizQuestion(db, "q-10", "deck-japanese",
                "What is the Japanese art of \"Kintsugi\"?",
                "Arranging seasonal wildflowers",
                "Repairing broken pottery with gold-dusted lacquer",
                "Carving wooden temple masks",
                "Dyeing indigo cotton cloth", 1,
                "Kintsugi treats breakage and repair as an honored part of an object's history.", "Medium");
        insertQuizQuestion(db, "q-11", "deck-japanese",
                "What are \"Tanzaku\" used for during the Tanabata festival?",
                "Wrapping ceremonial gifts",
                "Writing wishes to hang on bamboo branches",
                "Serving matcha tea",
                "Fastening a kimono sash", 1,
                "During Tanabata, people write wishes on colorful paper strips called tanzaku.", "Medium");
        insertQuizQuestion(db, "q-12", "deck-japanese",
                "What is the wide sash used to fasten a \"Kimono\" called?",
                "Obi",
                "Tabi",
                "Geta",
                "Haori", 0,
                "An obi is the decorative wide sash wrapped around a kimono.", "Medium");
        insertQuizQuestion(db, "q-13", "deck-japanese",
                "What do a thousand folded paper cranes (\"Senbazuru\") symbolize in Origami?",
                "Wealth and harvest",
                "Peace, hope, and healing",
                "Speed and victory",
                "Winter endurance", 1,
                "Folding 1,000 paper cranes is a cherished Japanese symbol of peace and healing.", "Easy");
        insertQuizQuestion(db, "q-14", "deck-japanese",
                "Why was \"Washoku\" recognized by UNESCO as Intangible Cultural Heritage?",
                "For its exclusive use of royal banquet dishes",
                "For its emphasis on seasonal ingredients, balance, and respect for nature",
                "For its 500-year-old spice trade routes",
                "For its street-food night markets", 1,
                "Washoku embodies harmony with nature through seasonal, balanced Japanese cuisine.", "Hard");

        // Chinese Culture (7)
        insertQuizQuestion(db, "q-15", "deck-chinese",
                "What are \"Hongbao\" gifted during Chinese New Year?",
                "Bamboo flutes",
                "Jade tea cups",
                "Red envelopes symbolizing good fortune",
                "Lotus-paste mooncakes", 2,
                "Elders gift red envelopes (hongbao) to share blessings and good fortune.", "Easy");
        insertQuizQuestion(db, "q-16", "deck-chinese",
                "Which pastry is traditionally shared during the Mid-Autumn Festival (\"Zhongqiu Jie\")?",
                "Jiaozi",
                "Mooncakes",
                "Spring rolls",
                "Steamed buns", 1,
                "Round mooncakes symbolize family unity under the full autumn moon.", "Easy");
        insertQuizQuestion(db, "q-17", "deck-chinese",
                "What does the Cantonese phrase \"Dim Sum\" literally translate to?",
                "Morning feast",
                "Touch the heart",
                "Golden dragon",
                "Shared table", 1,
                "Dim sum means 'touch the heart,' enjoyed over tea during yum cha gatherings.", "Medium");
        insertQuizQuestion(db, "q-18", "deck-chinese",
                "What do crescent-shaped \"Jiaozi\" dumplings resemble, symbolizing wealth?",
                "Lotus petals",
                "Ancient silver ingots",
                "Paper lanterns",
                "Bamboo leaves", 1,
                "Jiaozi are shaped like ancient Chinese silver ingots to wish for prosperity.", "Medium");
        insertQuizQuestion(db, "q-19", "deck-chinese",
                "What is \"Hanfu\"?",
                "A traditional bronze bell",
                "Historic flowing silk robes worn across Chinese dynasties",
                "A style of landscape painting",
                "A lunar calendar instrument", 1,
                "Hanfu refers to traditional cross-collared, wide-sleeved Chinese historical attire.", "Medium");
        insertQuizQuestion(db, "q-20", "deck-chinese",
                "Which four items are the 'Four Treasures of the Study' in Chinese calligraphy?",
                "Brush, inkstick, xuan paper, and inkstone",
                "Silk, loom, shuttle, and dye",
                "Gong, drum, flute, and cymbals",
                "Tea pot, cup, tray, and whisk", 0,
                "Calligraphers rely on brush, inkstick, xuan paper, and inkstone as the Four Treasures.", "Hard");
        insertQuizQuestion(db, "q-21", "deck-chinese",
                "What does the practice of \"Tai Chi\" cultivate?",
                "Rapid sprinting speed",
                "Balance, breath, and inner calm through slow flowing movements",
                "Competitive sword fencing",
                "Percussion rhythm", 1,
                "Tai Chi unites gentle martial movement with mindfulness and breath.", "Easy");

        // African Culture (7)
        insertQuizQuestion(db, "q-22", "deck-african",
                "What is the core meaning of \"Ubuntu\"?",
                "I am because we are—shared humanity and compassion",
                "Solitary meditation in the desert",
                "A royal palace architectural style",
                "A coastal fishing ritual", 0,
                "Ubuntu is a Southern African philosophy emphasizing community and mutual care.", "Easy");
        insertQuizQuestion(db, "q-23", "deck-african",
                "Who is a \"Griot\" in West African heritage?",
                "A stone sculptor",
                "An oral historian, poet, and musician preserving genealogies",
                "A traditional spice merchant",
                "A desert caravan navigator", 1,
                "Griots preserve oral history and genealogies, often accompanied by the kora harp.", "Medium");
        insertQuizQuestion(db, "q-24", "deck-african",
                "What does the Ga harvest festival \"Homowo\" in Ghana mean?",
                "Welcoming the rains",
                "Hooting at hunger",
                "Song of the river",
                "Dancing under the stars", 1,
                "Homowo celebrates an abundant harvest by 'hooting at hunger' with kpekple and drumming.", "Hard");
        insertQuizQuestion(db, "q-25", "deck-african",
                "Which West African dish is a centerpiece of celebrations across Nigeria, Ghana, and Senegal?",
                "Injera",
                "Jollof Rice",
                "Tagine",
                "Bobotie", 1,
                "Jollof Rice is simmered in rich tomato, pepper, and onion sauce for festive gatherings.", "Easy");
        insertQuizQuestion(db, "q-26", "deck-african",
                "Which grain is used to make Ethiopia's spongy flatbread \"Injera\"?",
                "Barley",
                "Teff",
                "Rye",
                "Oats", 1,
                "Injera is fermented from nutrient-rich teff flour and serves as both plate and utensil.", "Medium");
        insertQuizQuestion(db, "q-27", "deck-african",
                "In Ghanaian \"Kente Cloth\", what do gold threads traditionally symbolize?",
                "Winter frost",
                "Royalty and serenity",
                "Ocean voyages",
                "Harvest rain", 1,
                "Gold in Kente cloth represents royalty, spiritual richness, and serenity.", "Hard");
        insertQuizQuestion(db, "q-28", "deck-african",
                "Who traditionally creates the geometric \"Ndebele House Painting\" murals in South Africa?",
                "Village blacksmiths",
                "Ndebele women",
                "Traveling merchants",
                "Royal drummers", 1,
                "Ndebele women paint bold, symmetrical murals to express identity and life milestones.", "Medium");

        // European Culture (7)
        insertQuizQuestion(db, "q-29", "deck-european",
                "What does the Danish concept \"Hygge\" describe?",
                "Competitive alpine skiing",
                "Cozy contentment and warm conviviality",
                "A medieval knights' tournament",
                "An opera singing technique", 1,
                "Hygge captures cozy comfort and warm togetherness, especially during long winters.", "Easy");
        insertQuizQuestion(db, "q-30", "deck-european",
                "How is a Renaissance \"Fresco\" created?",
                "By carving marble with chisels",
                "By weaving dyed wool on a loom",
                "By painting pigment onto freshly laid wet lime plaster",
                "By firing glazed tiles in a kiln", 2,
                "As wet lime plaster dries, fresco pigments fuse permanently into the wall.", "Hard");
        insertQuizQuestion(db, "q-31", "deck-european",
                "What is \"Carnevale di Venezia\" most famous for?",
                "Ice sculptures",
                "Ornate handcrafted masks and canal processions",
                "Highland bagpipe contests",
                "Olive harvest banquets", 1,
                "Venice's Carnevale has featured elaborate masks since the 12th century.", "Easy");
        insertQuizQuestion(db, "q-32", "deck-european",
                "What seasonal event does Sweden's \"Midsommar\" celebrate?",
                "The winter solstice",
                "The summer solstice and longest day of the year",
                "The spring equinox",
                "The autumn grape harvest", 1,
                "Midsommar celebrates the longest day with maypole dancing and wildflower crowns.", "Easy");
        insertQuizQuestion(db, "q-33", "deck-european",
                "In which Spanish region did \"Paella\" originate?",
                "Galicia",
                "Valencia",
                "Catalonia",
                "Asturias", 1,
                "Paella originated in Valencia as a saffron rice dish cooked in a wide shallow pan.", "Medium");
        insertQuizQuestion(db, "q-34", "deck-european",
                "What material was historically used to weave Scottish \"Tartan Kilts\" for Highland weather?",
                "Linen",
                "Heavy wool",
                "Raw silk",
                "Canvas", 1,
                "Heavy wool tartans kept Highlanders warm and dry in rugged Scottish weather.", "Medium");
        insertQuizQuestion(db, "q-35", "deck-european",
                "Which emotional quality is central to Portuguese \"Fado\" music?",
                "Saudade (poetic longing)",
                "Comic satire",
                "Military triumph",
                "Pastoral silence", 0,
                "Fado evokes saudade—deep poetic longing—accompanied by the 12-string Portuguese guitar.", "Hard");

        // American Culture (7)
        insertQuizQuestion(db, "q-36", "deck-american",
                "What are the Indigenous \"Three Sisters\" crops?",
                "Wheat, barley, and oats",
                "Corn, beans, and squash",
                "Apples, cherries, and pears",
                "Potatoes, carrots, and onions", 1,
                "Corn, beans, and squash grow symbiotically in Indigenous companion planting.", "Easy");
        insertQuizQuestion(db, "q-37", "deck-american",
                "Where did \"Jazz\" originate as an American musical art form?",
                "New Orleans",
                "Seattle",
                "Boston",
                "Denver", 0,
                "Jazz emerged in New Orleans, blending African rhythms, blues, and brass traditions.", "Easy");
        insertQuizQuestion(db, "q-38", "deck-american",
                "What is a Native American \"Powwow\"?",
                "A winter sled race",
                "An intertribal gathering celebrating heritage through dance, drumming, and song",
                "A coastal pottery market",
                "A maple syrup harvest", 1,
                "Powwows bring tribes together to honor ancestors through regalia, drumming, and dance.", "Easy");
        insertQuizQuestion(db, "q-39", "deck-american",
                "What are the marigold-decorated home altars built for \"Día de los Muertos\" called?",
                "Piñatas",
                "Ofrendas",
                "Posadas",
                "Cascarones", 1,
                "Ofrendas display candles, marigolds, and photos to welcome departed loved ones.", "Medium");
        insertQuizQuestion(db, "q-40", "deck-american",
                "Which three culinary traditions blend together in Louisiana \"Gumbo\"?",
                "Nordic, Celtic, and Slavic",
                "West African, French, and Native American",
                "Japanese, Persian, and Greek",
                "German, Dutch, and Swiss", 1,
                "Gumbo unites West African okra, French roux, and Native American filé powder.", "Hard");
        insertQuizQuestion(db, "q-41", "deck-american",
                "For whom were riveted \"Blue Jeans (Denim)\" originally created in 19th-century California?",
                "Opera performers",
                "Gold-rush miners and laborers",
                "Sailing captains",
                "University scholars", 1,
                "Riveted denim trousers began as durable workwear for California miners.", "Medium");
        insertQuizQuestion(db, "q-42", "deck-american",
                "Where did the acclaimed geometric \"Gee's Bend Quilts\" originate?",
                "Vermont",
                "Alabama",
                "Oregon",
                "Montana", 1,
                "African American women in Gee's Bend, Alabama turned repurposed fabric into bold folk art.", "Hard");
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
            String optionA, String optionB, String optionC, String optionD,
            int correctIndex, String explanation, String difficulty) {
        ContentValues cv = new ContentValues();
        cv.put(QuizQuestionEntry.COL_ID, id);
        cv.put(QuizQuestionEntry.COL_CATEGORY_ID, categoryId);
        cv.put(QuizQuestionEntry.COL_QUESTION_TEXT, questionText);
        cv.put(QuizQuestionEntry.COL_OPTION_A, optionA);
        cv.put(QuizQuestionEntry.COL_OPTION_B, optionB);
        cv.put(QuizQuestionEntry.COL_OPTION_C, optionC);
        cv.put(QuizQuestionEntry.COL_OPTION_D, optionD);
        cv.put(QuizQuestionEntry.COL_CORRECT_INDEX, correctIndex);
        cv.put(QuizQuestionEntry.COL_EXPLANATION, explanation);
        cv.put(QuizQuestionEntry.COL_DIFFICULTY, difficulty);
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
