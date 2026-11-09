package com.example.ui.locale

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ARABIC }

object AppStrings {
    fun appName(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يومي" else "Yawmi"
    fun appSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تنظيم الوقت" else "Day Planner"
    fun appTagline(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "نظّم يومك، رتّب أولوياتك، وحقق أهدافك"
    else
        "Organize your day, prioritize goals, and stay productive"

    fun welcome(lang: AppLanguage, name: String) = if (lang == AppLanguage.ARABIC) {
        if (name.isNotBlank()) "مرحباً، $name" else "خطط ليوم موفق ومثمر"
    } else {
        if (name.isNotBlank()) "Welcome, $name" else "Plan a productive and rewarding day"
    }

    fun today(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اليوم" else "Today"

    // Progress
    fun todayProgress(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إنجاز اليوم" else "Today's Progress"
    fun noTasksScheduled(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لا توجد مهام مسجلة اليوم" else "No tasks scheduled for today"
    fun allTasksDone(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "رائع! أنهيت جميع مهام اليوم 🎉" else "Awesome! All tasks completed today 🎉"
    fun tasksCountProgress(lang: AppLanguage, done: Int, total: Int) = if (lang == AppLanguage.ARABIC)
        "أنجزت $done من $total مهمة"
    else
        "Completed $done of $total tasks"

    fun tasksBadge(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC) "$count مهام" else "$count tasks"
    fun habitsBadge(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC) "$count عادات" else "$count habits"
    fun cupsBadge(lang: AppLanguage, count: Long) = if (lang == AppLanguage.ARABIC) "$count أكواب" else "$count cups"

    // Top Priorities
    fun topPrioritiesTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "أهم أولويات اليوم (Top 3)" else "Top 3 Daily Priorities"
    fun topPrioritiesPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "حدد أولوياتك الثلاث الكبرى لليوم للتركيز عليها..."
    else
        "Set your top 3 daily focus priorities..."
    fun editPriorities(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعديل الأولويات" else "Edit Priorities"
    fun priorityPrompt(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "حدد أولوياتك الأساسية التي إن أنجزتها يكون يومك ناجحاً:"
    else
        "Define the essential priorities that make today a success:"
    fun priorityFirst(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الأولوية الأولى 1️⃣" else "Priority 1 1️⃣"
    fun prioritySecond(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الأولوية الثانية 2️⃣" else "Priority 2 2️⃣"
    fun priorityThird(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الأولوية الثالثة 3️⃣" else "Priority 3 3️⃣"

    // Habits
    fun habitsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "العادات والروتين اليومي" else "Habits & Daily Routines"
    fun addHabit(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة عادة" else "Add Habit"
    fun habitsEmpty(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "لم تضف عادات بعد. ابدأ بإضافة عادة يومية كشرب الماء أو القراءة الرياضية!"
    else
        "No habits added yet. Start by adding a daily habit like hydration or 20-min reading!"
    fun addHabitTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة عادة يومية جديدة" else "Add New Daily Habit"
    fun habitNameLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اسم العادة (مثال: شرب 2 لتر ماء)" else "Habit name (e.g. Drink 2L Water)"

    // Water
    fun waterTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "شرب الماء" else "Hydration Tracker"
    fun waterSubtitle(lang: AppLanguage, glasses: Long) = if (lang == AppLanguage.ARABIC)
        "$glasses من 8 أكواب موصى بها"
    else
        "$glasses of 8 recommended cups"

    // Reflection & Mood
    fun reflectionTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مراجعة وانطباع اليوم" else "Daily Review & Reflection"
    fun reflectionPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "اضغط لتدوين ملاحظاتك أو تقييم شعورك اليوم"
    else
        "Tap to write reflections or rate how your day felt"
    fun reflectionDialogTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مراجعة وانطباع اليوم" else "Daily Review & Mood"
    fun reflectionPrompt(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "كيف كان شعورك وإنجازك اليوم؟" else "How was your mood and accomplishment today?"
    fun reflectionInputLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "ما الذي تعلمته أو تود تذكره من اليوم؟"
    else
        "What did you learn or want to remember about today?"

    fun moodLabel(lang: AppLanguage, moodKey: String?) = when (moodKey) {
        "great" -> if (lang == AppLanguage.ARABIC) "😄 ممتاز" else "😄 Great"
        "good" -> if (lang == AppLanguage.ARABIC) "🙂 جيد" else "🙂 Good"
        "neutral" -> if (lang == AppLanguage.ARABIC) "😐 عادي" else "😐 Neutral"
        "tired" -> if (lang == AppLanguage.ARABIC) "🥱 مرهق" else "🥱 Tired"
        else -> if (lang == AppLanguage.ARABIC) "تدوين" else "Review"
    }

    // Tasks schedule
    fun tasksHeader(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC)
        "جدول ومهام اليوم ($count)"
    else
        "Today's Schedule & Tasks ($count)"
    fun allFilter(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الكل" else "All"
    fun noTasksForPeriod(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لا توجد مهام لهذه الفترة" else "No tasks scheduled for this period"
    fun noTasksForPeriodHint(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "اضغط على زر (مهمة جديدة) لإضافة مهامك اليومية وتنظيم وقتك"
    else
        "Tap (New Task) to add tasks and organize your schedule"
    fun newTaskButton(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مهمة جديدة" else "New Task"

    // Add / Edit Task
    fun addTaskTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة مهمة جديدة" else "Add New Task"
    fun editTaskTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعديل المهمة" else "Edit Task"
    fun taskTitleLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عنوان المهمة *" else "Task Title *"
    fun timeBlockLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "فترة اليوم" else "Time of Day"
    fun startTimeLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "وقت البدء (مثال: 08:30)" else "Start Time (e.g. 08:30)"
    fun durationLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "المدة بالدقائق" else "Duration (min)"
    fun durationMin(lang: AppLanguage, dur: Long) = if (lang == AppLanguage.ARABIC) "$dur دقيقة" else "$dur min"
    fun priorityLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مستوى الأهمية" else "Priority"
    fun categoryLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "التصنيف" else "Category"
    fun taskNotesLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تفاصيل أو ملاحظات إضافية (اختياري)" else "Details or notes (optional)"
    fun saveTask(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حفظ المهمة" else "Save Task"
    fun updateTask(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تحديث المهمة" else "Update Task"

    // Presets
    fun presetSuggestions(lang: AppLanguage): List<String> = if (lang == AppLanguage.ARABIC) {
        listOf("صلاة الفجر والورد", "مراجعة المهام", "جلسة عمل عميق", "ممارسة رياضة 30 دقيقة", "قراءة 20 صفحة", "التسوق المنزلي")
    } else {
        listOf("Morning Routine", "Review Daily Tasks", "Deep Work Session", "30-min Workout", "Read 20 pages", "Grocery Shopping")
    }

    fun habitCategories(lang: AppLanguage): List<String> = if (lang == AppLanguage.ARABIC) {
        listOf("صحة ورياضة", "تطوير الذات", "عبادة وروحانيات", "دراسة وعمل", "عام")
    } else {
        listOf("Health & Fitness", "Self Improvement", "Spiritual", "Work & Study", "General")
    }

    // Common actions
    fun add(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة" else "Add"
    fun save(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حفظ" else "Save"
    fun cancel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إلغاء" else "Cancel"
    fun delete(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حذف" else "Delete"
    fun edit(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعديل" else "Edit"
    fun completed(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مكتمل" else "Completed"
    fun uncompleted(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "غير مكتمل" else "Not completed"

    // Sign out & Auth
    fun signOut(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تسجيل الخروج" else "Sign Out"
    fun signOutConfirmTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تسجيل الخروج" else "Sign Out"
    fun signOutConfirmMessage(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "هل تود حقاً تسجيل الخروج من تطبيق يومي؟ يمكنك تسجيل الدخول مجدداً في أي وقت للوصول لبياناتك."
    else
        "Are you sure you want to sign out from Yawmi? You can sign in anytime to access your synced data."

    fun signInWithGoogle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تسجيل الدخول باستخدام Google"
    else
        "Sign in with Google"

    fun signingIn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "جارٍ تسجيل الدخول..."
    else
        "Signing in..."

    // Features in Auth
    fun feat1Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "توزيع المهام بذكاء" else "Smart Task Scheduling"
    fun feat1Subtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تنظيم حسب فترات اليوم: الصباح، بعد الظهر، المساء، الليل"
    else
        "Organize by time blocks: Morning, Afternoon, Evening, Night"

    fun feat2Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الروتين والعادات اليومية" else "Daily Habits & Routines"
    fun feat2Subtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تتبع عاداتك اليومية وسجل أيام الاستمرار المتتالية"
    else
        "Track daily habits and build consistent completion streaks"

    fun feat3Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "أولويات اليوم وملاحظاتك" else "Top Priorities & Reflections"
    fun feat3Subtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "حدد أهم 3 أولويات واكتب مذكراتك وتقييم يومك"
    else
        "Define your top 3 daily focus goals and log reflections"

    fun feat4Title(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مزامنة سحابية آمنة" else "Secure Cloud Sync"
    fun feat4Subtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "بياناتك محفوظة على حسابك ويمكن الوصول لها دائماً"
    else
        "Your data is securely stored and accessible anytime"

    // Offline Mode Strings
    fun continueOffline(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "الاستمرار في الوضع غير المتصل (بدون إنترنت)"
    else
        "Continue in Offline Mode (No Internet)"

    fun offlineBadge(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "الوضع غير متصل"
    else
        "Offline Mode"

    fun offlineBanner(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "أنت تعمل في الوضع غير المتصل، تحفظ بياناتك محلياً على جهازك."
    else
        "You are working in Offline Mode. Data is stored on your device."

    fun offlineUser(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "مستخدم محلي"
    else
        "Local User"

    fun exitOfflineMode(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تسجيل الخروج من الوضع غير المتصل"
    else
        "Exit Offline Mode"

    fun syncWithGooglePrompt(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تسجيل الدخول للمزامنة السحابية"
    else
        "Sign in for Cloud Sync"

    // Alarm Strings
    fun alarmsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "المنبهات والتذكيرات" else "Alarms & Reminders"
    fun alarmSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "منبه مخصص لجهاز Samsung A01 Core" else "Customized for Samsung A01 Core"
    fun addAlarm(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "منبه جديد" else "New Alarm"
    fun alarmLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عنوان المنبه" else "Alarm Label"
    fun alarmTime(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الوقت" else "Time"
    fun alarmSound(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "النغمة المخصصة" else "Custom Ringtone"
    fun pickSound(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختيار نغمة" else "Pick Sound"
    fun alarmVibrate(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الاهتزاز" else "Vibrate"
    fun samsungOptimizationBadge(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "وضع تحسين Samsung A01 Core (إيقاظ الشاشة وقفل البطارية)"
    else
        "Samsung A01 Core Optimized (Screen Wake & Low RAM Guard)"
    fun exactAlarmWarning(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "تنبيه: لضمان عمل المنبه بدقة أثناء قفل الشاشة على أجهزة سامسونج، يرجى تفعيل إذن المنبه الدقيق."
    else
        "Note: To ensure exact alarm ringing while screen is off on Samsung, please enable exact alarm permission."
    fun grantPermission(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تفعيل الإذن" else "Grant Permission"
    fun testAlarmNow(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختبار الرنين الآن" else "Test Alarm Ringing"
    fun noAlarmsYet(lang: AppLanguage) = if (lang == AppLanguage.ARABIC)
        "لا توجد منبهات مضافة بعد. اضغط على (+ منبه جديد) لضبط منبه ليومك!"
    else
        "No alarms set yet. Tap (+ New Alarm) to schedule a wakeup or reminder!"
}
