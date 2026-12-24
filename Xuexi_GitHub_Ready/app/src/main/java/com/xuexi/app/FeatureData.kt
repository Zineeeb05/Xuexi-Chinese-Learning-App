package com.xuexi.app

data class GrammarLesson(
    val level: Int,
    val title: String,
    val pattern: String,
    val chinese: String,
    val pinyin: String,
    val english: String
)

data class DialogueItem(
    val topic: String,
    val chinese: String,
    val pinyin: String,
    val english: String
)

data class StudyDay(
    val day: Int,
    val title: String,
    val task: String
)

object FeatureData {
    val grammarLessons = listOf(
        GrammarLesson(1, "Basic greeting", "Subject + 好", "你好！", "Nǐ hǎo!", "Hello!"),
        GrammarLesson(1, "To be", "A 是 B", "我是学生。", "Wǒ shì xuésheng.", "I am a student."),
        GrammarLesson(1, "Very", "Subject + 很 + adjective", "我很忙。", "Wǒ hěn máng.", "I am very busy."),
        GrammarLesson(1, "Question with 吗", "Statement + 吗？", "你是老师吗？", "Nǐ shì lǎoshī ma?", "Are you a teacher?"),
        GrammarLesson(2, "Want to do", "Subject + 要 + Verb", "我要学习中文。", "Wǒ yào xuéxí Zhōngwén.", "I want to study Chinese."),
        GrammarLesson(2, "Because / so", "因为...所以...", "因为下雨，所以我不去。", "Yīnwèi xià yǔ, suǒyǐ wǒ bú qù.", "Because it is raining, so I will not go."),
        GrammarLesson(2, "Comparison", "A 比 B + adjective", "今天比昨天热。", "Jīntiān bǐ zuótiān rè.", "Today is hotter than yesterday."),
        GrammarLesson(3, "If", "如果...就...", "如果你有时间，我们就一起学习。", "Rúguǒ nǐ yǒu shíjiān, wǒmen jiù yìqǐ xuéxí.", "If you have time, we will study together."),
        GrammarLesson(3, "Although", "虽然...但是...", "虽然中文难，但是很有意思。", "Suīrán Zhōngwén nán, dànshì hěn yǒu yìsi.", "Although Chinese is difficult, it is interesting."),
        GrammarLesson(4, "In order to", "为了 + purpose", "为了通过考试，我每天复习。", "Wèile tōngguò kǎoshì, wǒ měitiān fùxí.", "In order to pass the exam, I review every day."),
        GrammarLesson(4, "Becoming more", "越来越 + adjective", "我的中文越来越好。", "Wǒ de Zhōngwén yuè lái yuè hǎo.", "My Chinese is becoming better and better."),
        GrammarLesson(4, "Not only but also", "不但...而且...", "他不但会说中文，而且会写汉字。", "Tā búdàn huì shuō Zhōngwén, érqiě huì xiě Hànzì.", "He can not only speak Chinese, but also write characters.")
    )

    val dialogues = listOf(
        DialogueItem(
            "Greetings",
            "A: 你好！你叫什么名字？\nB: 我叫 David。很高兴认识你。",
            "A: Nǐ hǎo! Nǐ jiào shénme míngzi?\nB: Wǒ jiào David. Hěn gāoxìng rènshi nǐ.",
            "A: Hello! What is your name?\nB: My name is David. Nice to meet you."
        ),
        DialogueItem(
            "Restaurant",
            "A: 你想吃什么？\nB: 我想吃米饭和鸡蛋。",
            "A: Nǐ xiǎng chī shénme?\nB: Wǒ xiǎng chī mǐfàn hé jīdàn.",
            "A: What do you want to eat?\nB: I want to eat rice and eggs."
        ),
        DialogueItem(
            "Shopping",
            "A: 这个多少钱？\nB: 三十块。",
            "A: Zhège duōshao qián?\nB: Sānshí kuài.",
            "A: How much is this?\nB: Thirty yuan."
        ),
        DialogueItem(
            "School",
            "A: 你在哪儿学习中文？\nB: 我在学校学习中文。",
            "A: Nǐ zài nǎr xuéxí Zhōngwén?\nB: Wǒ zài xuéxiào xuéxí Zhōngwén.",
            "A: Where do you study Chinese?\nB: I study Chinese at school."
        ),
        DialogueItem(
            "Travel",
            "A: 你明天去哪儿？\nB: 我明天坐飞机去北京。",
            "A: Nǐ míngtiān qù nǎr?\nB: Wǒ míngtiān zuò fēijī qù Běijīng.",
            "A: Where are you going tomorrow?\nB: Tomorrow I will take a plane to Beijing."
        ),
        DialogueItem(
            "HSK Exam",
            "A: 你准备考几级？\nB: 我准备考 HSK 四级。",
            "A: Nǐ zhǔnbèi kǎo jǐ jí?\nB: Wǒ zhǔnbèi kǎo HSK sì jí.",
            "A: Which level are you preparing for?\nB: I am preparing for HSK 4."
        )
    )

    val writingChars = listOf(
        "我", "你", "他", "她", "们", "好", "学", "习", "中", "文", "爱", "吃", "喝", "去", "来", "看", "听", "说", "写", "读",
        "家", "校", "水", "茶", "饭", "钱", "车", "天", "月", "年", "电", "话", "书", "医", "生", "朋", "友", "老", "师", "谢"
    )

    val studyPlan: List<StudyDay> = (1..30).map { day ->
        val title = when {
            day == 1 -> "Start and choose goal"
            day % 7 == 0 -> "Weekly test day"
            day % 5 == 0 -> "Dialogue practice"
            day % 3 == 0 -> "Grammar practice"
            else -> "Vocabulary study"
        }
        val task = when {
            day == 1 -> "Create your profile, choose target HSK level, and learn 10 easy words."
            day % 7 == 0 -> "Take a level test, review mistakes, and update your appointment plan."
            day % 5 == 0 -> "Read 2 dialogues, repeat pinyin aloud, and save useful sentences."
            day % 3 == 0 -> "Study 2 grammar cards and write 5 example sentences."
            else -> "Learn 10 new words, mark difficult words as favorites, then use flashcards."
        }
        StudyDay(day, title, task)
    }
}
