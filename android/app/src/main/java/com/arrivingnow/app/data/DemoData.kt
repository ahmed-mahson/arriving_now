package com.arrivingnow.app.data

/** بيانات تجريبية للعرض التفاعلي. */
object DemoData {

    val orders = listOf(
        DemoOrder(
            id = "1042",
            title = "برجر مزدوج + بطاطس",
            customer = "محمد العتيبي",
            phone = "+967 777 123 456",
            address = "حي النرجس، مبنى 14، الدور 2",
            itemsCount = 3,
            itemsTotal = 72.0,
            deliveryFee = 12.0,
            distanceKm = 2.4,
            status = OrderStatus.New,
            note = "بدون بصل · صوص إضافي",
        ),
        DemoOrder(
            id = "1041",
            title = "شاورما دجاج × 2",
            customer = "سارة الحربي",
            phone = "+967 770 334 119",
            address = "شارع الأمير سلطان، عمارة 7",
            itemsCount = 2,
            itemsTotal = 40.0,
            deliveryFee = 6.0,
            distanceKm = 1.8,
            status = OrderStatus.Preparing,
            note = "توصيل قبل المغرب",
            paymentChannel = PaymentChannel.Wallet,
        ),
        DemoOrder(
            id = "1038",
            title = "بيتزا خضار + عصير",
            customer = "فهد القحطاني",
            phone = "+967 771 440 202",
            address = "حي الروضة، شارع 9",
            itemsCount = 4,
            itemsTotal = 100.0,
            deliveryFee = 12.0,
            distanceKm = 3.1,
            status = OrderStatus.Done,
            courier = "ماجد الحربي",
            settled = true,
        ),
        DemoOrder(
            id = "1037",
            title = "وجبة مشاوي مشكلة",
            customer = "نورة العتيبي",
            phone = "+967 778 880 316",
            address = "حي الملقا، مبنى 22",
            itemsCount = 5,
            itemsTotal = 126.0,
            deliveryFee = 12.0,
            distanceKm = 2.7,
            status = OrderStatus.Done,
            settled = true,
        ),
    )

    val menu = listOf(
        MenuItem("m1", "برجر مزدوج", 42.0, "وجبات رئيسية", "لحم مزدوج، جبن، خضار وصوص خاص", true),
        MenuItem("m2", "شاورما دجاج", 23.0, "وجبات رئيسية", "خبز عربي، دجاج متبل، ثوم", true),
        MenuItem("m3", "بيتزا خضار", 56.0, "بيتزا", "عجينة رقيقة، جبنة موتزاريلا وخضار طازج", true),
        MenuItem("m4", "عصير مانجو", 12.0, "مشروبات", "كوب 300 مل، بدون سكر مضاف", false),
    )

    val offers = listOf(
        Offer("o1", "خصم 20% على الطلبات فوق 100 ر.ي", "ساري حتى نهاية الشهر", true),
        Offer("o2", "توصيل مجاني للطلبات فوق 80 ر.ي", "كل الأيام من 11 صباحًا حتى 11 مساءً", true),
        Offer("o3", "عرض نهاية الأسبوع", "انتهى في 12 من الشهر", false),
    )

    val opportunities = listOf(
        DeliveryOpportunity("1043", "مطعم النخيل", "حي الصناعة", 18.0, 2.1, 12, "سلطات ومشروبات"),
        DeliveryOpportunity("1044", "مركز المدينة", "حي النرجس", 26.0, 3.4, 20, "طلب سوبر ماركت"),
        DeliveryOpportunity("1045", "مطعم البيت الشامي", "حي الروضة", 15.0, 1.6, 9, "كباب مشوي"),
    )

    val documents = listOf(
        CourierDocument("d1", "الهوية الوطنية", "تم التحقق منها", true),
        CourierDocument("d2", "رخصة القيادة", "تم التحقق منها", true),
        CourierDocument("d3", "صورة المركبة", "تم التحقق منها", true),
        CourierDocument("d4", "شهادة الخبرة", "بانتظار المراجعة", false),
    )

    val notifications = listOf(
        AppNotification("n1", "طلب جديد #1042", "لديك طلب جديد بانتظار تأكيدك من مطعم البيت الشامي.", "الآن", NotificationKind.NewOrder),
        AppNotification("n2", "المندوب في الطريق", "عبدالله السالم استلم الطلب #1041 وهو في طريقه إليك.", "قبل 6 د", NotificationKind.OnTheWay),
        AppNotification("n3", "تم التسليم", "تم تسليم الطلب #1038 بنجاح.", "قبل 18 د", NotificationKind.Delivered, read = true),
        AppNotification("n4", "تحديث التطبيق", "أضفنا عروضًا جديدة لتتابعها من شاشة العروض.", "أمس", NotificationKind.Info, read = true),
    )

    val wallets = listOf(
        Wallet("wallet-admin", "محفظة المنصة", WalletRole.Admin, balance = 950.0),
        Wallet("wallet-merchant", "مطعم البيت الشامي", WalletRole.Merchant, balance = 1250.0),
        Wallet("wallet-driver", "عبدالله السالم", WalletRole.Driver, balance = 340.0, creditLimit = 10_000.0),
        Wallet("wallet-customer", "محمد العتيبي", WalletRole.Customer, balance = 500.0),
    )

    val paymentMethods = listOf(
        PaymentMethod("pm-1", "merchant", "ون كاش (OneCash)", "777 123 456", "خالد العتيبي", true),
        PaymentMethod("pm-2", "courier", "جوالي (Jawali)", "770 998 221", "عبدالله السالم", true),
    )

    val ledger = listOf(
        LedgerEntry("led-1", "wallet-admin", "1042", 13.2, "عمولة المنصة للطلب #1042", "أمس، 20:14"),
        LedgerEntry("led-2", "wallet-merchant", "1038", 88.0, "صافي مستحقات المتجر للطلب #1038", "أمس، 12:40"),
        LedgerEntry("led-3", "wallet-merchant", "1037", 126.0, "صافي مستحقات المتجر للطلب #1037", "أمس، 12:12"),
        LedgerEntry("led-4", "wallet-driver", null, -800.0, "سحب إلى محفظة ون كاش", "أمس، 18:05"),
        LedgerEntry("led-5", "wallet-driver", "1041", 4.8, "تسوية محفظة المندوب للطلب #1041", "اليوم، 13:02"),
    )
}
