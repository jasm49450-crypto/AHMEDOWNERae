package com.example.ui.i18n

import com.example.data.model.ActivityActionType
import com.example.data.model.AppLanguage
import com.example.data.model.BillType
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod

data class BaytnaStrings(
    val language: AppLanguage,
    val appTitle: String,
    val appTagline: String,
    val signInWithGoogle: String,
    val signingIn: String,
    val signInSubtitle: String,
    val signOut: String,
    val welcomeFamilyTitle: String,
    val welcomeFamilySubtitle: String,
    val createFamilyTitle: String,
    val createFamilyBtn: String,
    val familyNameLabel: String,
    val yourNameLabel: String,
    val joinFamilyTitle: String,
    val joinFamilyBtn: String,
    val inviteCodeLabel: String,
    val navDashboard: String,
    val navExpenses: String,
    val navBudget: String,
    val navShopping: String,
    val navMore: String,
    val navBills: String,
    val navReports: String,
    val navFamily: String,
    val navActivity: String,
    val totalMonthlyExpenses: String,
    val remainingBudget: String,
    val monthlyBudget: String,
    val unpaidBillsTotal: String,
    val shoppingSummary: String,
    val pendingItemsCount: String,
    val quickActions: String,
    val addExpense: String,
    val addBill: String,
    val addShoppingItem: String,
    val editBudget: String,
    val recentTransactions: String,
    val expenseBreakdown: String,
    val monthlySpendingChart: String,
    val familyActivityOverview: String,
    val viewAll: String,
    val searchExpensesHint: String,
    val allCategories: String,
    val title: String,
    val description: String,
    val amountIqd: String,
    val category: String,
    val paymentMethod: String,
    val date: String,
    val recordedBy: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val edit: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMessage: String,
    val noExpensesYet: String,
    val noBudgetSet: String,
    val budgetAlertExceeded: String,
    val budgetAlertNear: String,
    val totalMonthlyLimitLabel: String,
    val categoryLimitsTitle: String,
    val spentLabel: String,
    val remainingLabel: String,
    val overByLabel: String,
    val shoppingListsTitle: String,
    val createList: String,
    val listTitleLabel: String,
    val itemNameLabel: String,
    val quantityLabel: String,
    val estimatedPriceLabel: String,
    val addedByLabel: String,
    val purchasedByLabel: String,
    val activeItemsTab: String,
    val historyItemsTab: String,
    val billsTitle: String,
    val unpaidTab: String,
    val paidHistoryTab: String,
    val dueDateLabel: String,
    val markAsPaid: String,
    val overdueBadge: String,
    val upcomingBadge: String,
    val paidBadge: String,
    val inAppRemindersTitle: String,
    val recurringMonthlyLabel: String,
    val billTypeLabel: String,
    val notesLabel: String,
    val reportsTitle: String,
    val exportCsv: String,
    val printReport: String,
    val dailyPeriod: String,
    val weeklyPeriod: String,
    val monthlyPeriod: String,
    val budgetVsActual: String,
    val shoppingSpendSummary: String,
    val familySettingsTitle: String,
    val inviteCodeShareLabel: String,
    val copyCode: String,
    val rotateCode: String,
    val membersTitle: String,
    val ownerRole: String,
    val memberRole: String,
    val permExpenses: String,
    val permBudgets: String,
    val permShopping: String,
    val permBills: String,
    val permReports: String,
    val removeMember: String,
    val activityLogTitle: String,
    val auditImmutableNotice: String,
    val languageLabel: String,
    val themeLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val retry: String,
    val noPermissionHint: String,
    val csvExportedSuccess: String,
    val csvExportFailed: String,
    val copiedSuccess: String,
    val invalidAmountError: String,
    val requiredFieldError: String,
    val inviteNotFoundError: String,
    val activeMemberLabel: String,
    val addMemberBtn: String,
    val memberNameLabel: String,
    val renameFamilyBtn: String,
    val localStorageNotice: String
) {
    fun categoryLabel(category: ExpenseCategory): String = when (language) {
        AppLanguage.AR -> when (category) {
            ExpenseCategory.FOOD -> "طعام ومطاعم"
            ExpenseCategory.GROCERIES -> "مسواك ومواد غذائية"
            ExpenseCategory.ELECTRICITY -> "كهرباء ومولدة"
            ExpenseCategory.WATER -> "ماء"
            ExpenseCategory.INTERNET -> "إنترنت واتصالات"
            ExpenseCategory.TRANSPORT -> "نقل وبنزين"
            ExpenseCategory.EDUCATION -> "تعليم ومدارس"
            ExpenseCategory.HEALTH -> "صحة وعلاج"
            ExpenseCategory.MAINTENANCE -> "صيانة ومنزل"
            ExpenseCategory.OTHER -> "مصاريف أخرى"
        }
        AppLanguage.EN -> when (category) {
            ExpenseCategory.FOOD -> "Food & Dining"
            ExpenseCategory.GROCERIES -> "Groceries"
            ExpenseCategory.ELECTRICITY -> "Electricity & Generator"
            ExpenseCategory.WATER -> "Water"
            ExpenseCategory.INTERNET -> "Internet & Telecom"
            ExpenseCategory.TRANSPORT -> "Transport & Fuel"
            ExpenseCategory.EDUCATION -> "Education"
            ExpenseCategory.HEALTH -> "Health & Medical"
            ExpenseCategory.MAINTENANCE -> "Home Maintenance"
            ExpenseCategory.OTHER -> "Other"
        }
    }

    fun paymentMethodLabel(method: PaymentMethod): String = when (language) {
        AppLanguage.AR -> when (method) {
            PaymentMethod.CASH -> "نقدي (كاش)"
            PaymentMethod.CARD -> "بطاقة مصرفية"
            PaymentMethod.ZAIN_CASH -> "زين كاش"
            PaymentMethod.QI_CARD -> "كي كارد"
            PaymentMethod.BANK_TRANSFER -> "حوالة مصرفية"
        }
        AppLanguage.EN -> when (method) {
            PaymentMethod.CASH -> "Cash"
            PaymentMethod.CARD -> "Bank Card"
            PaymentMethod.ZAIN_CASH -> "ZainCash"
            PaymentMethod.QI_CARD -> "QiCard"
            PaymentMethod.BANK_TRANSFER -> "Bank Transfer"
        }
    }

    fun billTypeLabel(type: BillType): String = when (language) {
        AppLanguage.AR -> when (type) {
            BillType.ELECTRICITY -> "كهرباء / أمبير"
            BillType.WATER -> "ماء"
            BillType.INTERNET -> "إنترنت"
            BillType.RENT -> "إيجار المنزل"
            BillType.SUBSCRIPTION -> "اشتراك شهري"
            BillType.CUSTOM -> "فاتورة مخصصة"
        }
        AppLanguage.EN -> when (type) {
            BillType.ELECTRICITY -> "Electricity / Generator"
            BillType.WATER -> "Water"
            BillType.INTERNET -> "Internet"
            BillType.RENT -> "Home Rent"
            BillType.SUBSCRIPTION -> "Subscription"
            BillType.CUSTOM -> "Custom Bill"
        }
    }

    fun actionLabel(action: ActivityActionType): String = when (language) {
        AppLanguage.AR -> when (action) {
            ActivityActionType.EXPENSE_ADDED -> "أضاف مصروفاً"
            ActivityActionType.EXPENSE_UPDATED -> "عدّل مصروفاً"
            ActivityActionType.EXPENSE_DELETED -> "حذف مصروفاً"
            ActivityActionType.BUDGET_UPDATED -> "حدّث الميزانية"
            ActivityActionType.SHOPPING_LIST_CREATED -> "أنشأ قائمة تسوق"
            ActivityActionType.SHOPPING_ITEM_ADDED -> "أضاف غرضاً للتسوق"
            ActivityActionType.SHOPPING_ITEM_COMPLETED -> "اشترى غرضاً"
            ActivityActionType.SHOPPING_ITEM_DELETED -> "حذف غرضاً من القائمة"
            ActivityActionType.BILL_ADDED -> "أضاف فاتورة"
            ActivityActionType.BILL_PAID -> "سدد فاتورة"
            ActivityActionType.BILL_DELETED -> "حذف فاتورة"
            ActivityActionType.MEMBER_JOINED -> "انضم للعائلة"
            ActivityActionType.MEMBER_UPDATED -> "حدّث الصلاحيات"
            ActivityActionType.MEMBER_REMOVED -> "أزال عضواً"
        }
        AppLanguage.EN -> when (action) {
            ActivityActionType.EXPENSE_ADDED -> "Added expense"
            ActivityActionType.EXPENSE_UPDATED -> "Updated expense"
            ActivityActionType.EXPENSE_DELETED -> "Deleted expense"
            ActivityActionType.BUDGET_UPDATED -> "Updated budget"
            ActivityActionType.SHOPPING_LIST_CREATED -> "Created shopping list"
            ActivityActionType.SHOPPING_ITEM_ADDED -> "Added shopping item"
            ActivityActionType.SHOPPING_ITEM_COMPLETED -> "Purchased item"
            ActivityActionType.SHOPPING_ITEM_DELETED -> "Deleted shopping item"
            ActivityActionType.BILL_ADDED -> "Added bill"
            ActivityActionType.BILL_PAID -> "Paid bill"
            ActivityActionType.BILL_DELETED -> "Deleted bill"
            ActivityActionType.MEMBER_JOINED -> "Joined family"
            ActivityActionType.MEMBER_UPDATED -> "Updated permissions"
            ActivityActionType.MEMBER_REMOVED -> "Removed member"
        }
    }
}

val BaytnaStringsAr = BaytnaStrings(
    language = AppLanguage.AR,
    appTitle = "بيتنا | BAYTNA",
    appTagline = "الإدارة المالية الذكية وميزانية الأسرة العراقية",
    signInWithGoogle = "تسجيل الدخول بحساب Google",
    signingIn = "جاري تسجيل الدخول...",
    signInSubtitle = "نظم مصاريف البيت، الميزانية الشهرية، المسواك، والفواتير مع عائلتك بمزامنة فورية وآمنة.",
    signOut = "تسجيل الخروج",
    welcomeFamilyTitle = "مرحباً بك في بيتنا",
    welcomeFamilySubtitle = "أنشئ مساحة عائلية جديدة أو انضم لعائلتك عبر رمز الدعوة للبدء بمزامنة البيانات.",
    createFamilyTitle = "إنشاء عائلة جديدة",
    createFamilyBtn = "إنشاء العائلة",
    familyNameLabel = "اسم العائلة (مثال: عائلة أحمد)",
    yourNameLabel = "اسمك الظاهر للعائلة",
    joinFamilyTitle = "الانضمام برمز دعوة",
    joinFamilyBtn = "انضمام للعائلة",
    inviteCodeLabel = "رمز الدعوة (مثال: BAYT-4829)",
    navDashboard = "الرئيسية",
    navExpenses = "المصاريف",
    navBudget = "الميزانية",
    navShopping = "المسواك",
    navMore = "المزيد",
    navBills = "الفواتير",
    navReports = "التقارير",
    navFamily = "العائلة",
    navActivity = "السجل",
    totalMonthlyExpenses = "مصاريف هذا الشهر",
    remainingBudget = "المتبقي من الميزانية",
    monthlyBudget = "الميزانية الشهرية",
    unpaidBillsTotal = "فواتير غير مدفوعة",
    shoppingSummary = "قائمة المسواك",
    pendingItemsCount = "أغراض متبقية للشراء",
    quickActions = "إجراءات سريعة",
    addExpense = "إضافة مصروف",
    addBill = "إضافة فاتورة",
    addShoppingItem = "إضافة للمسواك",
    editBudget = "ضبط الميزانية",
    recentTransactions = "أحدث المعاملات",
    expenseBreakdown = "توزيع المصاريف حسب الفئة",
    monthlySpendingChart = "الإنفاق الشهري (آخر 6 أشهر)",
    familyActivityOverview = "نشاط العائلة الأخير",
    viewAll = "عرض الكل",
    searchExpensesHint = "ابحث بالعنوان أو الشخص...",
    allCategories = "الكل",
    title = "العنوان",
    description = "التفاصيل / الملاحظات",
    amountIqd = "المبلغ (د.ع)",
    category = "الفئة",
    paymentMethod = "طريقة الدفع",
    date = "التاريخ",
    recordedBy = "سُجل بواسطة",
    save = "حفظ",
    cancel = "إلغاء",
    delete = "حذف",
    edit = "تعديل",
    confirmDeleteTitle = "تأكيد الحذف",
    confirmDeleteMessage = "هل أنت متأكد من حذف هذا السجل نهائياً؟ لا يمكن التراجع عن هذا الإجراء.",
    noExpensesYet = "لا توجد مصاريف مسجلة في هذا الشهر بعد",
    noBudgetSet = "لم يتم تحديد ميزانية لهذا الشهر",
    budgetAlertExceeded = "تنبيه: تجاوزت الميزانية المحددة!",
    budgetAlertNear = "تحذير: اقتربت من الحد الأقصى للميزانية",
    totalMonthlyLimitLabel = "السقف الكلي للميزانية (د.ع)",
    categoryLimitsTitle = "حدود الفئات الشهرية",
    spentLabel = "المصروف",
    remainingLabel = "المتبقي",
    overByLabel = "تجاوز بمقدار",
    shoppingListsTitle = "قوائم التسوق والمسواك",
    createList = "قائمة جديدة",
    listTitleLabel = "اسم القائمة (مثال: مسواك الأسبوع)",
    itemNameLabel = "اسم الغرض",
    quantityLabel = "الكمية (مثال: 2 كغم)",
    estimatedPriceLabel = "السعر التقديري (د.ع)",
    addedByLabel = "أضافه",
    purchasedByLabel = "اشتراه",
    activeItemsTab = "مطلوب للشراء",
    historyItemsTab = "سجل المشتريات",
    billsTitle = "الفواتير والالتزامات",
    unpaidTab = "غير مدفوعة",
    paidHistoryTab = "سجل الدفعات",
    dueDateLabel = "تاريخ الاستحقاق",
    markAsPaid = "تسجيل كمدفوعة",
    overdueBadge = "متأخرة",
    upcomingBadge = "تستحق قريباً",
    paidBadge = "مدفوعة",
    inAppRemindersTitle = "تنبيهات الفواتير داخل التطبيق",
    recurringMonthlyLabel = "فاتورة شهرية متكررة",
    billTypeLabel = "نوع الفاتورة",
    notesLabel = "ملاحظات",
    reportsTitle = "التقارير والتحليلات المالية",
    exportCsv = "تصدير CSV",
    printReport = "طباعة / PDF",
    dailyPeriod = "يومي",
    weeklyPeriod = "أسبوعي",
    monthlyPeriod = "شهري",
    budgetVsActual = "الميزانية مقابل الإنفاق الفعلي",
    shoppingSpendSummary = "ملخص مصاريف التسوق",
    familySettingsTitle = "إدارة العائلة والإعدادات",
    inviteCodeShareLabel = "رمز دعوة العائلة",
    copyCode = "نسخ الرمز",
    rotateCode = "تغيير الرمز",
    membersTitle = "أفراد العائلة والصلاحيات",
    ownerRole = "مدير العائلة",
    memberRole = "عضو",
    permExpenses = "إدارة المصاريف",
    permBudgets = "إدارة الميزانيات",
    permShopping = "إدارة التسوق",
    permBills = "إدارة الفواتير",
    permReports = "تصدير التقارير",
    removeMember = "إزالة من العائلة",
    activityLogTitle = "سجل النشاطات والتدقيق",
    auditImmutableNotice = "سجل التدقيق محمي ولا يمكن تعديله أو حذفه لضمان الشفافية العائلية.",
    languageLabel = "لغة التطبيق",
    themeLabel = "المظهر",
    themeSystem = "تلقائي",
    themeLight = "فاتح",
    themeDark = "داكن",
    retry = "إعادة المحاولة",
    noPermissionHint = "لا تملك صلاحية تعديل هذا القسم — تواصل مع مدير العائلة",
    csvExportedSuccess = "تم تجهيز ملف التقرير CSV للمشاركة",
    csvExportFailed = "تعذر تصدير ملف التقرير",
    copiedSuccess = "تم نسخ رمز الدعوة",
    invalidAmountError = "يرجى إدخال مبلغ صحيح أكبر من صفر",
    requiredFieldError = "يرجى ملء الحقول المطلوبة",
    inviteNotFoundError = "رمز الدعوة غير صحيح أو غير مفعل",
    activeMemberLabel = "الفرد النشط حالياً",
    addMemberBtn = "إضافة فرد",
    memberNameLabel = "اسم فرد العائلة",
    renameFamilyBtn = "تعديل الاسم",
    localStorageNotice = "تعمل البيانات محلياً على جهازك وتُحفظ تلقائياً بدون الحاجة لتسجيل الدخول."
)

val BaytnaStringsEn = BaytnaStrings(
    language = AppLanguage.EN,
    appTitle = "BAYTNA | بيتنا",
    appTagline = "Smart Family Finance & Household Management",
    signInWithGoogle = "Sign in with Google",
    signingIn = "Signing in...",
    signInSubtitle = "Collaboratively manage household expenses, monthly budgets, shopping lists, and bills in real time.",
    signOut = "Sign Out",
    welcomeFamilyTitle = "Welcome to BAYTNA",
    welcomeFamilySubtitle = "Create a new household or join an existing family using an invite code.",
    createFamilyTitle = "Create New Family",
    createFamilyBtn = "Create Family",
    familyNameLabel = "Family Name (e.g. Ahmad Household)",
    yourNameLabel = "Your Display Name",
    joinFamilyTitle = "Join via Invite Code",
    joinFamilyBtn = "Join Family",
    inviteCodeLabel = "Invite Code (e.g. BAYT-4829)",
    navDashboard = "Home",
    navExpenses = "Expenses",
    navBudget = "Budget",
    navShopping = "Shopping",
    navMore = "More",
    navBills = "Bills",
    navReports = "Reports",
    navFamily = "Family",
    navActivity = "Activity",
    totalMonthlyExpenses = "Monthly Expenses",
    remainingBudget = "Remaining Budget",
    monthlyBudget = "Monthly Budget",
    unpaidBillsTotal = "Unpaid Bills",
    shoppingSummary = "Shopping Lists",
    pendingItemsCount = "items remaining",
    quickActions = "Quick Actions",
    addExpense = "Add Expense",
    addBill = "Add Bill",
    addShoppingItem = "Add Item",
    editBudget = "Edit Budget",
    recentTransactions = "Recent Transactions",
    expenseBreakdown = "Spending by Category",
    monthlySpendingChart = "Monthly Spending (6 Months)",
    familyActivityOverview = "Recent Family Activity",
    viewAll = "View All",
    searchExpensesHint = "Search title or member...",
    allCategories = "All",
    title = "Title",
    description = "Description / Notes",
    amountIqd = "Amount (IQD)",
    category = "Category",
    paymentMethod = "Payment Method",
    date = "Date",
    recordedBy = "Recorded by",
    save = "Save",
    cancel = "Cancel",
    delete = "Delete",
    edit = "Edit",
    confirmDeleteTitle = "Confirm Deletion",
    confirmDeleteMessage = "Are you sure you want to permanently delete this record? This action cannot be undone.",
    noExpensesYet = "No expenses recorded for this month yet",
    noBudgetSet = "No monthly budget configured yet",
    budgetAlertExceeded = "Alert: Budget limit exceeded!",
    budgetAlertNear = "Warning: Approaching budget limit",
    totalMonthlyLimitLabel = "Total Monthly Limit (IQD)",
    categoryLimitsTitle = "Category Limits",
    spentLabel = "Spent",
    remainingLabel = "Remaining",
    overByLabel = "Over by",
    shoppingListsTitle = "Shared Shopping Lists",
    createList = "New List",
    listTitleLabel = "List Title (e.g. Weekly Groceries)",
    itemNameLabel = "Item Name",
    quantityLabel = "Quantity (e.g. 2 kg)",
    estimatedPriceLabel = "Est. Price (IQD)",
    addedByLabel = "Added by",
    purchasedByLabel = "Purchased by",
    activeItemsTab = "To Buy",
    historyItemsTab = "Purchased History",
    billsTitle = "Bills & Payment Schedule",
    unpaidTab = "Unpaid",
    paidHistoryTab = "Payment History",
    dueDateLabel = "Due Date",
    markAsPaid = "Mark Paid",
    overdueBadge = "Overdue",
    upcomingBadge = "Due Soon",
    paidBadge = "Paid",
    inAppRemindersTitle = "In-App Bill Reminders",
    recurringMonthlyLabel = "Recurring monthly bill",
    billTypeLabel = "Bill Type",
    notesLabel = "Notes",
    reportsTitle = "Financial Reports & Analytics",
    exportCsv = "Export CSV",
    printReport = "Print / PDF",
    dailyPeriod = "Daily",
    weeklyPeriod = "Weekly",
    monthlyPeriod = "Monthly",
    budgetVsActual = "Budget vs Actual Spending",
    shoppingSpendSummary = "Shopping Spend Analysis",
    familySettingsTitle = "Family & Settings",
    inviteCodeShareLabel = "Family Invite Code",
    copyCode = "Copy Code",
    rotateCode = "Rotate Code",
    membersTitle = "Family Members & Permissions",
    ownerRole = "Owner",
    memberRole = "Member",
    permExpenses = "Manage Expenses",
    permBudgets = "Manage Budgets",
    permShopping = "Manage Shopping",
    permBills = "Manage Bills",
    permReports = "Export Reports",
    removeMember = "Remove Member",
    activityLogTitle = "Family Audit Log",
    auditImmutableNotice = "Audit logs are protected and cannot be edited or deleted by members.",
    languageLabel = "App Language",
    themeLabel = "Appearance",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    retry = "Retry",
    noPermissionHint = "You do not have permission to edit this section",
    csvExportedSuccess = "CSV report prepared for sharing",
    csvExportFailed = "Failed to export CSV report",
    copiedSuccess = "Invite code copied",
    invalidAmountError = "Please enter a valid amount greater than 0",
    requiredFieldError = "Please fill in required fields",
    inviteNotFoundError = "Invite code not found or inactive",
    activeMemberLabel = "Active Member",
    addMemberBtn = "Add Member",
    memberNameLabel = "Member Name",
    renameFamilyBtn = "Rename",
    localStorageNotice = "All household data is saved locally on your device with no sign-in required."
)

fun stringsFor(language: AppLanguage): BaytnaStrings =
    if (language == AppLanguage.AR) BaytnaStringsAr else BaytnaStringsEn
