package com.example.ui

import androidx.compose.ui.unit.LayoutDirection

enum class EMDRLanguage(val code: String, val displayName: String, val direction: LayoutDirection) {
    ENGLISH("en", "English", LayoutDirection.Ltr),
    RUSSIAN("ru", "Русский", LayoutDirection.Ltr),
    HEBREW("he", "עברית", LayoutDirection.Rtl)
}

enum class EMDRGoal {
    TRAUMA_PTSD,
    ANXIETY_RELIEF,
    STRESS_DESENSITIZATION,
    PANIC_PHOBIA,
    SLEEP_PREP,
    SELF_ESTEEM,
    VISION_REPAIR,
    CBT_COACH
}

data class GoalContent(
    val title: String,
    val description: String,
    val setupInstructions: String,
    val cognitiveInterweaves: List<String>, // NLP reframing affirmations
    val postSessionPrompt: String
)

object EMDRLocalization {

    fun getGoals(lang: EMDRLanguage): Map<EMDRGoal, GoalContent> {
        return when (lang) {
            EMDRLanguage.ENGLISH -> mapOf(
                EMDRGoal.TRAUMA_PTSD to GoalContent(
                    title = "Trauma & PTSD Reprocessing",
                    description = "Focus on a difficult past memory. We will desensitize its emotional charge using safe bilateral sweeps.",
                    setupInstructions = "Bring to mind the target memory, the negative belief ('I am unsafe'), and notice where you feel it in your body. Let's begin the bilateral sweeps and just watch it pass.",
                    cognitiveInterweaves = listOf(
                        "That was then, this is now. You are safe here.",
                        "It is over. You survived it, and you are here today.",
                        "Let the memory dissolve like clouds in the sky.",
                        "Your body can let go of the old defense now.",
                        "I am learning to feel secure in my own skin."
                    ),
                    postSessionPrompt = "As you think about that memory now, does it feel further away? Rate your level of comfort."
                ),
                EMDRGoal.ANXIETY_RELIEF to GoalContent(
                    title = "General Anxiety Relief",
                    description = "Release tension, excessive future-worry, and soothe an overactive nervous system.",
                    setupInstructions = "Focus on the physical sensation of anxiety in your chest or stomach. Do not fight it. Let the bilateral sweeps balance your brain hemispheres.",
                    cognitiveInterweaves = listOf(
                        "With every sweep, my nervous system calms down.",
                        "I release the need to control the future.",
                        "I am inhaling peace, and exhaling all old tension.",
                        "These anxious thoughts are just energy passing through.",
                        "I am grounded, supported, and completely safe."
                    ),
                    postSessionPrompt = "Take a deep breath. Notice the softness in your chest. How is your anxiety level now?"
                ),
                EMDRGoal.STRESS_DESENSITIZATION to GoalContent(
                    title = "Stress Desensitization",
                    description = "Dissolve daily workplace fatigue, high pressures, and recharge emotional energy.",
                    setupInstructions = "Bring to mind the primary stressor or overwhelm. Feel its weight, then watch the moving orb to release it step-by-step.",
                    cognitiveInterweaves = listOf(
                        "I am doing enough. I am allowed to rest.",
                        "This stress does not define my inner peace.",
                        "I step away from the noise and enter my quiet center.",
                        "I am choosing calm over chaos right now.",
                        "My mind is becoming clear, quiet, and spacious."
                    ),
                    postSessionPrompt = "Acknowledge yourself for taking this time. Notice if your shoulders feel lighter."
                ),
                EMDRGoal.PANIC_PHOBIA to GoalContent(
                    title = "Panic & Phobia Control",
                    description = "Break the loop of acute panic, fear of physical symptoms, or targeted fears.",
                    setupInstructions = "If you feel panic rising, focus completely on the visual orb and the binaural clicks. They will ground your amygdala in the present moment.",
                    cognitiveInterweaves = listOf(
                        "My heart is safe. This feeling will pass soon.",
                        "I am firmly grounded right here, right now.",
                        "I can ride this wave of panic safely.",
                        "My body knows how to heal and relax.",
                        "I am in control of my breath, and I am safe."
                    ),
                    postSessionPrompt = "Excellent. You successfully stayed present. How stable and safe do you feel?"
                ),
                EMDRGoal.SLEEP_PREP to GoalContent(
                    title = "Sleep & Deep Relaxation",
                    description = "Slow down racing thoughts to prepare your mind for peaceful, restorative sleep.",
                    setupInstructions = "Lie down, choose a slower sweep speed, and let your eyes follow the gentle motion. Let the ASMR soundscapes envelop your mind.",
                    cognitiveInterweaves = listOf(
                        "It is safe to let go of the day now.",
                        "My mind is slowing down, preparing for rest.",
                        "There is nothing more to solve tonight.",
                        "Deep, peaceful sleep is washing over me.",
                        "I surrender to the quiet of the night."
                    ),
                    postSessionPrompt = "Your eyes are getting heavy. Ready to drift into a deep, peaceful sleep?"
                ),
                EMDRGoal.SELF_ESTEEM to GoalContent(
                    title = "Self-Esteem & Positive Reframing",
                    description = "Rewrite negative self-talk ('I am not enough') with supportive, loving neural pathways.",
                    setupInstructions = "Identify a self-limiting belief you carry. We will replace it with the positive core belief: 'I am worthy and capable.'",
                    cognitiveInterweaves = listOf(
                        "I am fully worthy of love, respect, and peace.",
                        "I forgive myself for past mistakes; I am growing.",
                        "I trust my inner strength and resilience.",
                        "I accept myself exactly as I am in this moment.",
                        "My value is inherent, not defined by others."
                    ),
                    postSessionPrompt = "Feel the warmth of these positive statements. How aligned with self-love do you feel?"
                ),
                EMDRGoal.VISION_REPAIR to GoalContent(
                    title = "Eyes Repair & Stress Correction",
                    description = "Relieve blurry vision and eye strain caused by acute stress, screen fatigue, and somatic tension.",
                    setupInstructions = "Soften your gaze. Do not stare intensely at the orb. Let your peripheral vision track the movement while relaxing the muscles around your eyes and jaw.",
                    cognitiveInterweaves = listOf(
                        "I am releasing the tension behind my eyes.",
                        "My vision is softening and clearing.",
                        "It is safe to see the world clearly.",
                        "I let go of the stress that clouds my sight.",
                        "My eyes are resting, recovering, and healing."
                    ),
                    postSessionPrompt = "Blink gently. Look around the room. Do your eyes feel less strained and more relaxed?"
                ),
                EMDRGoal.CBT_COACH to GoalContent(
                    title = "CBT Coach / Therapy",
                    description = "Cognitive Behavioral Therapy framework to challenge cognitive distortions and reframe negative thoughts.",
                    setupInstructions = "Identify a situation causing distress and your automatic negative thought. We will use bilateral stimulation to anchor healthier, balanced perspectives.",
                    cognitiveInterweaves = listOf(
                        "Is this thought a fact, or just a feeling?",
                        "What is the evidence that contradicts this negative thought?",
                        "I can choose how I respond to this situation.",
                        "This feeling is temporary and will pass.",
                        "I am focusing on what I can control right now."
                    ),
                    postSessionPrompt = "Review the original situation. Does your new balanced thought feel more true and helpful?"
                )
            )
            EMDRLanguage.RUSSIAN -> mapOf(
                EMDRGoal.TRAUMA_PTSD to GoalContent(
                    title = "Переработка травм и ПТСР",
                    description = "Сфокусируйтесь на тяжелом воспоминании из прошлого. Мы снизим его эмоциональный заряд с помощью безопасной билатеральной стимуляции.",
                    setupInstructions = "Вызовите в воображении целевое воспоминание, негативную установку («Я в опасности») и заметьте, где вы чувствуете это в теле. Давайте начнем билатеральные движения глаз.",
                    cognitiveInterweaves = listOf(
                        "Это было тогда, а сейчас вы в безопасности здесь.",
                        "Всё позади. Вы справились и сейчас находитесь здесь.",
                        "Позвольте этому воспоминанию растаять, как облака в небе.",
                        "Ваше тело может отпустить старую защиту.",
                        "Я учусь чувствовать себя уверенно в собственном теле."
                    ),
                    postSessionPrompt = "Думая об этом воспоминании сейчас, кажется ли оно более далеким? Оцените ваш уровень комфорта."
                ),
                EMDRGoal.ANXIETY_RELIEF to GoalContent(
                    title = "Снятие общей тревожности",
                    description = "Снимите напряжение, отпустите избыточное беспокойство о будущем и успокойте перевозбужденную нервную систему.",
                    setupInstructions = "Сосредоточьтесь на физическом ощущении тревоги в груди или животе. Не боритесь с ним. Позвольте билатеральным движениям сбалансировать полушария мозга.",
                    cognitiveInterweaves = listOf(
                        "С каждым движением моя нервная система успокаивается.",
                        "Я отпускаю необходимость контролировать будущее.",
                        "Я вдыхаю покой и выдыхаю всё старое напряжение.",
                        "Эти тревожные мысли — просто проходящая энергия.",
                        "Я заземлен, меня поддерживают, и я в полной безопасности."
                    ),
                    postSessionPrompt = "Сделайте глубокий вдох. Почувствуйте мягкость в груди. Как сейчас ваш уровень тревоги?"
                ),
                EMDRGoal.STRESS_DESENSITIZATION to GoalContent(
                    title = "Снижение уровня стресса",
                    description = "Растворите повседневную усталость от работы, высокое давление и восстановите запасы эмоциональной энергии.",
                    setupInstructions = "Представьте главный источник стресса или перегрузки. Ощутите его вес, а затем следите за движущейся сферой, чтобы шаг за шагом отпускать его.",
                    cognitiveInterweaves = listOf(
                        "Я делаю достаточно. Мне разрешено отдыхать.",
                        "Этот стресс не определяет мой внутренний покой.",
                        "Я ухожу от шума и вхожу в свой спокойный центр.",
                        "Прямо сейчас я выбираю спокойствие вместо хаоса.",
                        "Мой разум становится ясным, тихим и свободным."
                    ),
                    postSessionPrompt = "Поблагодарите себя за то, что уделили это время. Заметьте, стали ли ваши плечи легче."
                ),
                EMDRGoal.PANIC_PHOBIA to GoalContent(
                    title = "Контроль паники и фобий",
                    description = "Разорвите петлю острой паники, страха перед физическими симптомами или конкретных фобий.",
                    setupInstructions = "Если вы чувствуете прилив паники, полностью сосредоточьтесь на зрительной сфере и бинауральных щелчках. Они вернут вашу амигдалу в настоящий момент.",
                    cognitiveInterweaves = listOf(
                        "Мое сердце в безопасности. Это чувство скоро пройдет.",
                        "Я твердо заземлен здесь и сейчас.",
                        "Я могу безопасно пережить эту волну паники.",
                        "Мое тело знает, как исцеляться и расслабляться.",
                        "Я контролирую свое дыхание, и я в безопасности."
                    ),
                    postSessionPrompt = "Отлично. Вы успешно справились. Насколько стабильно и безопасно вы себя чувствуете?"
                ),
                EMDRGoal.SLEEP_PREP to GoalContent(
                    title = "Подготовка ко сну и расслабление",
                    description = "Замедлите навязчивые мысли, чтобы подготовить разум к глубокому, восстанавливающему силы сну.",
                    setupInstructions = "Ложитесь поудобнее, выберите медленную скорость движения сферы и позвольте глазам следовать за ее мягким движением. Пусть звуки ASMR окутают ваш разум.",
                    cognitiveInterweaves = listOf(
                        "Теперь можно безопасно отпустить прошедший день.",
                        "Мой разум замедляется, готовясь к отдыху.",
                        "Сегодня больше не нужно ничего решать.",
                        "Глубокий, спокойный сон окутывает меня.",
                        "Я доверяюсь тишине ночи."
                    ),
                    postSessionPrompt = "Ваши веки тяжелеют. Готовы погрузиться в глубокий и спокойный сон?"
                ),
                EMDRGoal.SELF_ESTEEM to GoalContent(
                    title = "Самооценка и позитивный настрой",
                    description = "Перепишите негативный внутренний диалог («Я недостаточно хорош») на поддерживающие и любящие нейронные пути.",
                    setupInstructions = "Определите самоограничивающее убеждение, которое вы носите в себе. Мы заменим его на позитивное: «Я ценен и способен на многое».",
                    cognitiveInterweaves = listOf(
                        "Я полностью достоин любви, уважения и покоя.",
                        "Я прощаю себе прошлые ошибки; я расту и развиваюсь.",
                        "Я верю в свою внутреннюю силу и стойкость.",
                        "Я принимаю себя именно таким, какой я есть сейчас.",
                        "Моя ценность врождённая и не зависит от мнения других."
                    ),
                    postSessionPrompt = "Почувствуйте тепло этих утверждений. Насколько вы наполнены любовью к себе?"
                ),
                EMDRGoal.VISION_REPAIR to GoalContent(
                    title = "Восстановление зрения и снятие стресса",
                    description = "Снятие нечеткости зрения и напряжения глаз, вызванных острым стрессом, усталостью от экрана и соматическим напряжением.",
                    setupInstructions = "Смягчите взгляд. Не смотрите пристально на сферу. Позвольте периферийному зрению отслеживать движение, расслабляя мышцы вокруг глаз и челюсти.",
                    cognitiveInterweaves = listOf(
                        "Я отпускаю напряжение за глазами.",
                        "Мое зрение становится мягче и яснее.",
                        "Видеть мир ясно — безопасно.",
                        "Я отпускаю стресс, который затуманивает мой взгляд.",
                        "Мои глаза отдыхают, восстанавливаются и исцеляются."
                    ),
                    postSessionPrompt = "Мягко моргните. Осмотрите комнату. Чувствуют ли ваши глаза себя менее напряженными и более расслабленными?"
                ),
                EMDRGoal.CBT_COACH to GoalContent(
                    title = "CBT Тренинг / Терапия",
                    description = "Когнитивно-поведенческая терапия для изменения когнитивных искажений и негативных мыслей.",
                    setupInstructions = "Определите ситуацию, вызывающую стресс, и вашу автоматическую негативную мысль. Мы будем использовать билатеральную стимуляцию для закрепления более здоровых, сбалансированных перспектив.",
                    cognitiveInterweaves = listOf(
                        "Является ли эта мысль фактом или только чувством?",
                        "Какие есть доказательства, опровергающие эту негативную мысль?",
                        "Я могу выбирать, как мне реагировать на эту ситуацию.",
                        "Это чувство временное, и оно пройдет.",
                        "Я сосредотачиваюсь на том, что могу контролировать прямо сейчас."
                    ),
                    postSessionPrompt = "Вернитесь к первоначальной ситуации. Кажется ли ваша новая сбалансированная мысль более правдивой и полезной?"
                )
            )
            EMDRLanguage.HEBREW -> mapOf(
                EMDRGoal.TRAUMA_PTSD to GoalContent(
                    title = "עיבוד טראומה ו-PTSD",
                    description = "התמקד בזיכרון קשה מהעבר. נפחית את המטען הרגשי שלו באמצעות גירוי דו-צדדי (בילטרלי) בטוח.",
                    setupInstructions = "העלה בעיני רוחך את זיכרון היעד, האמונה השלילית ('אני לא בטוח/ה'), ושים לב היכן אתה מרגיש זאת בגוף. נתחיל בתנועות העיניים ונאפשר לזה לחלוף.",
                    cognitiveInterweaves = listOf(
                        "זה היה אז, וזה עכשיו. כעת את/ה בטוח/ה כאן.",
                        "זה נגמר. שרדת את זה, ואת/ה כאן היום.",
                        "אפשר לזיכרון להתפוגג כמו ענן בשמים.",
                        "הגוף שלך יכול להרפות מההגנות הישנות.",
                        "אני לומד/ת להרגיש בטוח/ה בתוך הגוף שלי."
                    ),
                    postSessionPrompt = "כשאת/ה חושב/ת על הזיכרון הזה עכשיו, האם הוא מרגיש רחוק יותר? דרג/י את רמת הנוחות."
                ),
                EMDRGoal.ANXIETY_RELIEF to GoalContent(
                    title = "הפחתת חרדה כללית",
                    description = "שחרר/י מתח, דאגות יתר מהעתיד, והרגע/י מערכת עצבים פעילה מדי.",
                    setupInstructions = "התמקד/י בתחושה הפיזית של החרדה בחזה או בבטן. אל תילחם/י בה. תנועות הגירוי הדו-צדדיות יאזנו את חצי המוח.",
                    cognitiveInterweaves = listOf(
                        "עם כל תנועה, מערכת העצבים שלי נרגעת.",
                        "אני משחרר/ת את הצורך לשלוט בעתיד.",
                        "אני שואף/ת שלווה, ונושף/ת החוצה את כל המתח הישן.",
                        "המחשבות החרדות האלה הן רק אנרגיה חולפת.",
                        "אני מקורקע/ת, נתמך/ת ובטוח/ה לחלוטין."
                    ),
                    postSessionPrompt = "קח/י נשימה עמוקה. שים/י לב לרכות בחזה. מהי רמת החרדה שלך כעת?"
                ),
                EMDRGoal.STRESS_DESENSITIZATION to GoalContent(
                    title = "הפחתת לחץ ורגישות",
                    description = "המס/י את עייפות היומיום, לחצי העבודה, והטען/י מחדש את האנרגיה הרגשית.",
                    setupInstructions = "הבא/י לתודעה את גורם הלחץ העיקרי. הרגש/י את משקלו, ואז עקוב/י אחרי הכדור הנע כדי להרפות ממנו שלב אחר שלב.",
                    cognitiveInterweaves = listOf(
                        "אני עושה מספיק. מותר לי לנוח ולהרפות.",
                        "הלחץ הזה אינו מגדיר את השלווה הפנימית שלי.",
                        "אני מתרחק/ת מהרעש ונכנס/ת למרכז השקט שלי.",
                        "אני בוחר/ת בשקט על פני כאוס ממש ברגע זה.",
                        "התודעה שלי הופכת לצלולה, שקטה ורחבה."
                    ),
                    postSessionPrompt = "הוקר/י תודה לעצמך על פינוי הזמן הזה. שים/י לב אם הכתפיים מרגישות קלות יותר."
                ),
                EMDRGoal.PANIC_PHOBIA to GoalContent(
                    title = "שליטה בפאניקה ופוביות",
                    description = "שבור/י את מעגל הפאניקה החריפה, הפחד מתסמינים גופניים או פחדים ממוקדים.",
                    setupInstructions = "אם את/ה מרגיש/ה פאניקה עולה, התמקד/י לחלוטין בכדור הוויזואלי ובצלילים הבילטרליים. הם יקרקעו את המוח שלך ברגע ההווה.",
                    cognitiveInterweaves = listOf(
                        "הלב שלי בטוח. התחושה הזו תעבור בקרוב.",
                        "אני מקורקע/ת היטב כאן ועכשיו.",
                        "אני יכול/ה לעבור את גל הפאניקה הזה בבטחה.",
                        "הגוף שלי יודע איך להחלים ולהירגע.",
                        "אני בשליטה על הנשימה שלי, ואני בטוח/ה."
                    ),
                    postSessionPrompt = "מצוין. הצלחת להישאר נוכח/ת. כמה יציב/ה ובטוח/ה את/ה מרגיש/ה כעת?"
                ),
                EMDRGoal.SLEEP_PREP to GoalContent(
                    title = "הכנה לשינה עמוקה והרפיה",
                    description = "האט/י מחשבות מרוצות כדי להכין את התודעה לשינה שלווה ומרעננת.",
                    setupInstructions = "שכב/י בנוח, בחר/י מהירות תנועה איטית יותר, ואפשר/י לעיניים לעקוב אחר התנועה הרכה. תן לצלילי ה-ASMR לעטוף את דעתך.",
                    cognitiveInterweaves = listOf(
                        "זה בטוח לשחרר את היום כעת.",
                        "התודעה שלי מאיטה, מתכוננת למנוחה.",
                        "אין עוד שום דבר לפתור הלילה.",
                        "שינה עמוקה ושלווה עוטפת אותי כעת.",
                        "אני מתמסר/ת לשקט של הלילה."
                    ),
                    postSessionPrompt = "העיניים שלך הופכות כבדות. מוכן/ה לגלוש לתוך שינה עמוקה ושלווה?"
                ),
                EMDRGoal.SELF_ESTEEM to GoalContent(
                    title = "חיזוק הביטחון והערכה עצמית",
                    description = "כתוב/י מחדש דיבור עצמי שלילי ('אני לא מספיק טוב/ה') בעזרת נתיבים עצביים תומכים ומלאי אהבה.",
                    setupInstructions = "זהה/י אמונה מגבילה שאת/ה נושא/ת. נחליף אותה באמונה חיובית חדשה: 'אני ראוי/ה ובעל/ת יכולת.'",
                    cognitiveInterweaves = listOf(
                        "אני ראוי/ה לחלוטין לאהבה, כבוד ושלווה.",
                        "אני סולח/ת לעצמי על טעויות העבר; אני צומח/ת.",
                        "אני סומך/ת על הכוח הפנימי והחוסן שלי.",
                        "אני מקבל/ת את עצמי בדיוק כפי שאני ברגע זה.",
                        "הערך שלי הוא פנימי ואינו מוגדר על ידי אחרים."
                    ),
                    postSessionPrompt = "הרגש/י את החמימות של המשפטים החיוביים האלה. כמה את/ה מחובר/ת לאהבה עצמית כעת?"
                ),
                EMDRGoal.VISION_REPAIR to GoalContent(
                    title = "תיקון ראייה והפגת מתחים",
                    description = "שחרר/י טשטוש ראייה ומאמץ בעיניים הנגרמים מלחץ חד, עייפות מסכים ומתח סומטי.",
                    setupInstructions = "רכך/י את המבט. אל תבהה/י בכדור בחוזקה. תן/י לראייה ההיקפית לעקוב אחר התנועה תוך שחרור השרירים סביב העיניים והלסת.",
                    cognitiveInterweaves = listOf(
                        "אני משחרר/ת את המתח מאחורי העיניים.",
                        "הראייה שלי מתרככת ומתבהרת.",
                        "זה בטוח לראות את העולם בבירור.",
                        "אני מרפה מהלחץ שמעיב על הראייה שלי.",
                        "העיניים שלי נחות, מחלימות ומתרפאות."
                    ),
                    postSessionPrompt = "מצמץ/י בעדינות. הסתכל/י סביב החדר. האם העיניים מרגישות פחות מאומצות ויותר משוחררות?"
                ),
                EMDRGoal.CBT_COACH to GoalContent(
                    title = "אימון / טיפול CBT",
                    description = "מסגרת טיפול קוגניטיבי-התנהגותי (CBT) לאתגור עיוותי חשיבה ומסגור מחדש של מחשבות שליליות.",
                    setupInstructions = "זהה/י מצב הגורם למצוקה ואת המחשבה האוטומטית השלילית שלך. נשתמש בגירוי דו-צדדי כדי לעגן נקודות מבט בריאות ומאוזנות יותר.",
                    cognitiveInterweaves = listOf(
                        "האם המחשבה הזו היא עובדה, או רק הרגשה?",
                        "מהי ההוכחה שסותרת את המחשבה השלילית הזו?",
                        "אני יכול/ה לבחור כיצד להגיב למצב הזה.",
                        "ההרגשה הזו זמנית ותחלוף.",
                        "אני מתמקד/ת במה שאני יכול/ה לשלוט בו כרגע."
                    ),
                    postSessionPrompt = "סקור/י את המצב המקורי. האם המחשבה המאוזנת החדשה שלך מרגישה נכונה ומועילה יותר?"
                )
            )
        }
    }

    // Comprehensive exhaustive UI translation catalog
    private val translations = mapOf(
        EMDRLanguage.ENGLISH to mapOf(
            "app_title" to "Horizon EMDR",
            "app_subtitle" to "Bilateral Stimulation & ASMR Soundscapes",
            "select_goal" to "Select Therapy Goal",
            "create_profile" to "Create Free Therapy Profile",
            "restore_profile" to "Restore Session Profile",
            "name_label" to "Your Name / Alias",
            "generate_token" to "Generate Secure Profile Token",
            "or_restore" to "Or restore an existing Profile Token",
            "token_label" to "Enter Your 10-char Token (EMDR-XXXX-XXXX)",
            "verify_token" to "Verify & Load Session",
            "back_to_create" to "Back to profile creation",
            "recent_profiles" to "Recent profiles on this device:",
            "therapy_settings" to "Bilateral Settings",
            "select_style" to "Select Treatment Style (20 Options)",
            "sweep_speed" to "Sweep Speed (Duration)",
            "speed_desc" to "Slower speeds are recommended for emotional reprocessing, while faster is ideal for desensitization.",
            "asmr_sound" to "ASMR Soundscape (Binaural)",
            "edge_beep" to "Edge-Bilateral Beep",
            "edge_beep_desc" to "Discrete sound tick on reaching the sides",
            "glow_effects" to "Animated Glow Effects",
            "glow_effects_desc" to "Breathe in-sync soft stardust visuals",
            "assess_distress_pre" to "Assess Distress Level (Pre-SUDs)",
            "assess_distress_post" to "Assess Relief Level (Post-SUDs)",
            "suds_pre_desc" to "EMDR begins by identifying Subjective Units of Disturbance (SUDs) on a scale of 0 to 10.",
            "suds_pre_question" to "How much distress do you feel thinking of the targeted memory/trigger right now?",
            "suds_0" to "0 - Complete Peace",
            "suds_10" to "10 - Extreme Terror",
            "next_step" to "Next Step",
            "cancel" to "Cancel",
            "back" to "Back",
            "preparation_guide" to "Preparation Guide",
            "prep_instruction" to "Sit comfortably. Focus your eyes exclusively on the moving bright orb without turning your head. Let any arising thoughts, physical feelings, or emotions flow naturally like clouds passing in the sky. If ASMR sounds are active, let them wash over you.",
            "prep_breath" to "Begin with a slow, calming breath...",
            "begin_sweep" to "Begin Bilateral Sweep",
            "relief_percentage" to "Relief Achieved",
            "distress_reduced" to "Distress level reduced by",
            "save_session" to "Save & Log Session",
            "relief_logs" to "Relief Logs",
            "no_logs" to "No logs recorded yet. Complete a therapy session to view statistics.",
            "pre_suds" to "Pre-SUDs",
            "post_suds" to "Post-SUDs",
            "duration" to "Duration",
            "style" to "Style",
            "clear_history" to "Clear History",
            "how_to_guide" to "How EMDR Works",
            "guide_p1" to "Eye Movement Desensitization and Reprocessing (EMDR) is an internationally recognized, evidence-based therapy designed to help the brain reprocess traumatic memories, anxiety, and distress.",
            "guide_p2" to "By stimulating alternate sides of the brain (bilateral stimulation) using moving visual points and spatial binaural sound, EMDR decreases the emotional charge of difficult events, allowing your nervous system to restore a state of safety.",
            "guide_p3" to "Our interactive platform combines modern Material 3 clinical color styles with procedural ASMR soundscapes (ocean waves, raindrops, healing binaural waves) to maximize therapeutic comfort and immersion.",
            "session" to "Session",
            "configure" to "Configure",
            "complete_session" to "Complete Session",
            "follow_with_eyes" to "Follow with Eyes",
            "log_saved" to "Session saved to your profile history!",
            "token_copied" to "Profile Token Copied!",
            "token_not_found" to "Token not found. Please verify and retry.",
            "silent" to "Silent",
            "sound_healing" to "Healing 432Hz Beat",
            "sound_ocean" to "Immersive Ocean Tides",
            "sound_rain" to "ASMR Cozy Rain"
        ),
        EMDRLanguage.RUSSIAN to mapOf(
            "app_title" to "Horizon EMDR",
            "app_subtitle" to "Билатеральная стимуляция и ASMR",
            "select_goal" to "Выберите терапевтическую цель",
            "create_profile" to "Создать бесплатный профиль",
            "restore_profile" to "Восстановить профиль по токену",
            "name_label" to "Ваше имя / псевдоним",
            "generate_token" to "Создать защищенный токен",
            "or_restore" to "Или введите существующий токен",
            "token_label" to "Введите 10-значный токен (EMDR-XXXX-XXXX)",
            "verify_token" to "Проверить и войти",
            "back_to_create" to "Вернуться к созданию профиля",
            "recent_profiles" to "Последние профили на устройстве:",
            "therapy_settings" to "Настройки стимуляции",
            "select_style" to "Выберите визуальный стиль (20 вариантов)",
            "sweep_speed" to "Скорость движения (длительность)",
            "speed_desc" to "Медленная скорость рекомендуется для проработки эмоций, быстрая — для десенсибилизации.",
            "asmr_sound" to "ASMR Звуковое окружение (Бинауральное)",
            "edge_beep" to "Билатеральный щелчок по краям",
            "edge_beep_desc" to "Деликатный звуковой сигнал при достижении краев экрана",
            "glow_effects" to "Мягкое свечение и эффекты",
            "glow_effects_desc" to "Синхронное дыхание звездной пыли во время сессии",
            "assess_distress_pre" to "Оценка уровня дискомфорта (Pre-SUDs)",
            "assess_distress_post" to "Оценка уровня облегчения (Post-SUDs)",
            "suds_pre_desc" to "Терапия EMDR начинается с определения субъективного уровня дискомфорта (SUDs) по шкале от 0 до 10.",
            "suds_pre_question" to "Насколько сильно вас беспокоит целевое воспоминание/триггер прямо сейчас?",
            "suds_0" to "0 — Полный покой",
            "suds_10" to "10 — Экстремальный ужас",
            "next_step" to "Далее",
            "cancel" to "Отмена",
            "back" to "Назад",
            "preparation_guide" to "Руководство по подготовке",
            "prep_instruction" to "Сядьте поудобнее. Следите глазами за движущейся яркой сферой, не поворачивая головы. Позвольте любым возникающим мыслям, физическим ощущениям или эмоциям течь свободно, подобно облакам на небе. Если включены звуки ASMR, позвольте им мягко окутать вас.",
            "prep_breath" to "Начните с медленного, успокаивающего вдоха...",
            "begin_sweep" to "Начать билатеральные движения",
            "relief_percentage" to "Уровень облегчения",
            "distress_reduced" to "Дискомфорт снизился на",
            "save_session" to "Сохранить сессию в лог",
            "relief_logs" to "История сессий",
            "no_logs" to "История пуста. Проведите сессию, чтобы увидеть результаты.",
            "pre_suds" to "До сессии",
            "post_suds" to "После сессии",
            "duration" to "Время",
            "style" to "Стиль",
            "clear_history" to "Очистить историю",
            "how_to_guide" to "Как работает EMDR",
            "guide_p1" to "Десенсибилизация и переработка движением глаз (EMDR/ДПДГ) — это международно признанный метод психотерапии с доказанной эффективностью, помогающий мозгу перерабатывать травматические воспоминания, тревогу и стресс.",
            "guide_p2" to "Стимулируя правое и левое полушария мозга попеременно с помощью визуальных движений и пространственного бинаурального звука, EMDR снижает эмоциональный накал трудных воспоминаний, возвращая нервной системе чувство безопасности.",
            "guide_p3" to "Наша платформа сочетает профессиональные визуальные стили Material 3 с процедурными звуковыми ландшафтами (шум волн, капли дождя, исцеляющие частоты), обеспечивая максимальный комфорт.",
            "session" to "Сессия",
            "configure" to "Настройка",
            "complete_session" to "Завершить сессию",
            "follow_with_eyes" to "Следите глазами за сферой",
            "log_saved" to "Сессия сохранена в ваш профиль!",
            "token_copied" to "Токен профиля скопирован!",
            "token_not_found" to "Токен не найден. Проверьте правильность ввода.",
            "silent" to "Без звука",
            "sound_healing" to "Целебный тон 432 Гц",
            "sound_ocean" to "Погружение в океан",
            "sound_rain" to "Уютный дождь ASMR"
        ),
        EMDRLanguage.HEBREW to mapOf(
            "app_title" to "Horizon EMDR",
            "app_subtitle" to "גירוי דו-צדדי וצלילי ASMR מרגיעים",
            "select_goal" to "בחר יעד טיפולי",
            "create_profile" to "צור פרופיל טיפולי חינם",
            "restore_profile" to "שחזר פרופיל קיים באמצעות קוד",
            "name_label" to "השם או הכינוי שלך",
            "generate_token" to "הפק קוד פרופיל מאובטח",
            "or_restore" to "או שחזר קוד פרופיל קיים",
            "token_label" to "הכנס קוד בעל 10 תווים (EMDR-XXXX-XXXX)",
            "verify_token" to "אמת וטען פרופיל",
            "back_to_create" to "חזור ליצירת פרופיל חדש",
            "recent_profiles" to "פרופילים שנשמרו על מכשיר זה:",
            "therapy_settings" to "הגדרות גירוי בילטרלי",
            "select_style" to "בחר סגנון ויזואלי טיפולי (20 אפשרויות)",
            "sweep_speed" to "מהירות תנועת הכדור (במילישניות)",
            "speed_desc" to "מהירות איטית מומלצת לעיבוד רגשי ממוקד, בעוד שמהירות מהירה מתאימה להפחתת רגישות.",
            "asmr_sound" to "צלילי ASMR מרחביים (דו-צדדי)",
            "edge_beep" to "צליל נקישה דו-צדדי בקצוות",
            "edge_beep_desc" to "השמעת צליל נקישה עדין בכל פעם שהכדור נוגע בצד",
            "glow_effects" to "אפקטי זוהר ואווירה",
            "glow_effects_desc" to "הצגת אפקטים ויזואליים של נשימת כוכבים בזמן הטיפול",
            "assess_distress_pre" to "הערכת רמת המצוקה (Pre-SUDs)",
            "assess_distress_post" to "הערכת רמת ההקלה (Post-SUDs)",
            "suds_pre_desc" to "טיפול EMDR מתחיל בזיהוי מדד המצוקה הסובייקטיבי (SUDs) על סקאלה של 0 עד 10.",
            "suds_pre_question" to "כמה מצוקה את/ה מרגיש/ה כשאת/ה חושב/ת על הזיכרון/הטריגר ממש כעת?",
            "suds_0" to "0 - שלווה מוחלטת",
            "suds_10" to "10 - חרדה קיצונית / אימה",
            "next_step" to "השלב הבא",
            "cancel" to "ביטול",
            "back" to "חזור",
            "preparation_guide" to "הוראות הכנה לטיפול",
            "prep_instruction" to "שב/י בנוח. התמקד/י בעינייך אך ורק בכדור הבהיר הנע מצד לצד מבלי להזיז את הראש. אפשר/י לכל מחשבה, תחושה גופנית או רגש שעולים לזרום באופן טבעי כמו עננים החולפים בשמים. אם צלילי ה-ASMR פעילים, תן להם לעטוף את דעתך בשלווה.",
            "prep_breath" to "נתחיל בנשימה איטית ומרגיעה...",
            "begin_sweep" to "התחל תנועה דו-צדדית",
            "relief_percentage" to "אחוז ההקלה שהושג",
            "distress_reduced" to "רמת המצוקה פחתה ב-",
            "save_session" to "שמור ותעד את הטיפול",
            "relief_logs" to "יומן טיפולים והקלה",
            "no_logs" to "לא נרשמו טיפולים עדיין. השלם טיפול בילטרלי על מנת לראות נתונים סטטיסטיים.",
            "pre_suds" to "מצוקה לפני",
            "post_suds" to "מצוקה אחרי",
            "duration" to "זמן טיפול",
            "style" to "סגנון ויזואלי",
            "clear_history" to "מחק היסטוריית טיפולים",
            "how_to_guide" to "כיצד פועל טיפול EMDR",
            "guide_p1" to "שיטת EMDR (הקהיה ועיבוד מחדש באמצעות תנועות עיניים) היא שיטה פסיכותרпевטית מוכחת מחקרית ומוכרת בינלאומית, שנועדה לעזור למוח לעבד מחדש זיכרונות טראומטיים, חרדות ומצוקה רגשית.",
            "guide_p2" to "על ידי גירוי חצי המוח לסירוגין (גירוי בילטרלי) באמצעות כדור ויזואלי נע וצלילים מרחביים עדינים, שיטת EMDR מפחיתה את המטען הרгשי של אירועים קשים ומאפשרת למערכת העצבים לשוב למצב של ביטחון ורגיעה.",
            "guide_p3" to "האפליקציה משלבת 20 סגנונות עיצוב Material 3 מתקדמים יחד עם צלילי ASMR טבעיים (גלי ים, גשם, ותדרים מרגיעים) ליצירת חוויה טיפולית אולטימטיבית.",
            "session" to "טיפול",
            "configure" to "הגדרות",
            "complete_session" to "סיום טיפול",
            "follow_with_eyes" to "עקוב בעינייך אחר הכדור",
            "log_saved" to "הטיפול נשמר בהצלחה ביומן האישי שלך!",
            "token_copied" to "קוד הפרופיל הועתק בהצלחה!",
            "token_not_found" to "הקוד שהוזן לא נמצא במערכת. אנא נסה שנית.",
            "silent" to "ללא קול",
            "sound_healing" to "תדר מרפא 432 הרץ",
            "sound_ocean" to "רחשי גלי ים",
            "sound_rain" to "צלילי גשם ASMR"
        )
    )

    fun translate(key: String, lang: EMDRLanguage): String {
        return translations[lang]?.get(key) ?: translations[EMDRLanguage.ENGLISH]?.get(key) ?: key
    }
}
