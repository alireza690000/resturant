package com.example.data.model

object SeedData {
    val officialCategories: List<String> = listOf(
        "همه",
        "غذای ایرانی",
        "فست فود",
        "پیتزا",
        "برگر",
        "کباب",
        "غذاهای سنتی",
        "غذای دریایی",
        "سالاد",
        "نوشیدنی",
        "دسر"
    )

    val cities: List<String> = listOf("تهران", "اصفهان", "شیراز", "مشهد")

    fun sampleRestaurants(ownerId: String): List<Pair<String, Restaurant>> {
        val prefix = ownerId.take(8)
        return listOf(
            "rest_${prefix}_nayeb" to Restaurant(
                ownerId = ownerId,
                name = "چلوکبابی نایب ساعی",
                category = "کباب",
                city = "تهران",
                district = "ولیعصر - پارک ساعی",
                address = "خیابان ولیعصر، روبروی پارک ساعی، پلاک ۲۱۰۸",
                description = "اصیل‌ترین کباب‌های گوسفندی و جوجه‌کباب زعفرانی با برنج هاشمی درجه یک شمال",
                workingHours = "۱۱:۰۰ تا ۲۳:۳۰",
                rating = 4.8,
                reviewCount = 1284L,
                deliveryFeeToman = 45000L,
                minOrderToman = 250000L,
                estimatedMinutes = 32L,
                discountPercent = 15L,
                commissionPercent = 12L,
                acceptingOrders = true,
                approvalStatus = "APPROVED",
                imageKey = "kebab"
            ),
            "rest_${prefix}_aria" to Restaurant(
                ownerId = ownerId,
                name = "خانه برگر و پیتزا آریا",
                category = "پیتزا",
                city = "تهران",
                district = "سعادت‌آباد",
                address = "سعادت‌آباد، بلوار دریا، نبش خیابان مطهری",
                description = "پیتزای تنوری ایتالیایی با خمیر تخمیر ۲۴ ساعته و برگر ذغالی دست‌ساز",
                workingHours = "۱۲:۰۰ تا ۰۱:۰۰",
                rating = 4.7,
                reviewCount = 890L,
                deliveryFeeToman = 35000L,
                minOrderToman = 220000L,
                estimatedMinutes = 28L,
                discountPercent = 20L,
                commissionPercent = 14L,
                acceptingOrders = true,
                approvalStatus = "APPROVED",
                imageKey = "pizza"
            ),
            "rest_${prefix}_tehroon" to Restaurant(
                ownerId = ownerId,
                name = "مطبخ سنتی طهرون قدیم",
                category = "غذاهای سنتی",
                city = "تهران",
                district = "یوسف‌آباد",
                address = "یوسف‌آباد، خیابان اسدآبادی، نبش شانزدهم",
                description = "خورشت‌های جاافتاده در دیگ مسی با ته‌دیگ زعفرانی و دوغ محلی نعنادار",
                workingHours = "۱۱:۳۰ تا ۲۲:۳۰",
                rating = 4.9,
                reviewCount = 740L,
                deliveryFeeToman = 30000L,
                minOrderToman = 200000L,
                estimatedMinutes = 35L,
                discountPercent = 10L,
                commissionPercent = 12L,
                acceptingOrders = true,
                approvalStatus = "APPROVED",
                imageKey = "stew"
            ),
            "rest_${prefix}_bandar" to Restaurant(
                ownerId = ownerId,
                name = "عمارت دریایی بندر",
                category = "غذای دریایی",
                city = "تهران",
                district = "شهرک غرب",
                address = "شهرک غرب، بلوار دادمان، پلاک ۵۴",
                description = "ماهی شیر جنوب، میگو سوخاری و قلیه‌ماهی اصل با ادویه تازه آبادان",
                workingHours = "۱۲:۰۰ تا ۲۳:۰۰",
                rating = 4.6,
                reviewCount = 415L,
                deliveryFeeToman = 50000L,
                minOrderToman = 320000L,
                estimatedMinutes = 40L,
                discountPercent = 0L,
                commissionPercent = 15L,
                acceptingOrders = true,
                approvalStatus = "APPROVED",
                imageKey = "hero"
            ),
            "rest_${prefix}_saffron" to Restaurant(
                ownerId = ownerId,
                name = "شیرینی و دسر زعفرانیه",
                category = "دسر",
                city = "تهران",
                district = "تجریش",
                address = "میدان تجریش، ابتدای خیابان سعدآباد",
                description = "شله‌زرد مجلسی، باقلوا قزوینی، بستنی سنتی زعفرانی و نوشیدنی‌های خنک",
                workingHours = "۱۰:۰۰ تا ۲۳:۰۰",
                rating = 4.8,
                reviewCount = 530L,
                deliveryFeeToman = 25000L,
                minOrderToman = 120000L,
                estimatedMinutes = 25L,
                discountPercent = 10L,
                commissionPercent = 10L,
                acceptingOrders = true,
                approvalStatus = "APPROVED",
                imageKey = "stew"
            )
        )
    }

    fun sampleMenuItems(ownerId: String): List<Pair<String, MenuItem>> {
        val prefix = ownerId.take(8)
        val rNayeb = "rest_${prefix}_nayeb"
        val rAria = "rest_${prefix}_aria"
        val rTehroon = "rest_${prefix}_tehroon"
        val rBandar = "rest_${prefix}_bandar"
        val rSaffron = "rest_${prefix}_saffron"

        return listOf(
            "item_${prefix}_koobideh" to MenuItem(
                restaurantId = rNayeb,
                ownerId = ownerId,
                name = "چلوکباب کوبیده نگینی ممتاز",
                description = "دو سیخ کوبیده گوسفندی دست‌ساز با زعفران قائنات، گوجه کبابی و کره محلی",
                ingredients = "گوشت راسته و قلوه‌گاه گوسفندی، پیاز رنده‌شده، برنج هاشمی، سماق",
                category = "کباب",
                priceToman = 480000L,
                promoPriceToman = 415000L,
                stockCount = 45L,
                available = true,
                bestSeller = true,
                imageKey = "kebab",
                optionSpecs = listOf(
                    "نوع برنج|برنج ایرانی ساده:0,برنج زعفرانی با ته‌دیگ:35000,نان سنگک تازه (بدون برنج):-40000|SINGLE",
                    "مقدار گوشت|استاندارد (۲۴۰ گرم):0,دوبل ویژه (۳۶۰ گرم):145000|SINGLE",
                    "نوشیدنی همراه|بدون نوشیدنی:0,دوغ محلی نعنادار:35000,نوشابه شیشه‌ای:28000|SINGLE",
                    "مخلفات|سبزی خوردن و پیاز:25000,ماست موسیر دست‌ساز:45000,زیتون پرورده شمالی:55000|MULTI",
                    "نوع بسته‌بندی|ظرف استاندارد آلومینیومی:0,پکیج ویژه آلومینیومی عایق حرارت:15000|SINGLE"
                )
            ),
            "item_${prefix}_joojeh" to MenuItem(
                restaurantId = rNayeb,
                ownerId = ownerId,
                name = "چلو جوجه‌کباب زعفرانی با استخوان",
                description = "جوجه‌کباب طعم‌دارشده در زعفران، آب‌لیموی تازه و ماست چکیده",
                ingredients = "فیله و ران مرغ تازه، زعفران دم‌کرده، کره حیوانی، برنج ایرانی",
                category = "غذای ایرانی",
                priceToman = 440000L,
                promoPriceToman = 0L,
                stockCount = 32L,
                available = true,
                bestSeller = true,
                imageKey = "kebab",
                optionSpecs = listOf(
                    "نوع برنج|برنج ایرانی هاشمی:0,زرشک‌پلو با کره:40000|SINGLE",
                    "نوشیدنی همراه|بدون نوشیدنی:0,دوغ آبعلی گازدار:32000|SINGLE"
                )
            ),
            "item_${prefix}_pepperoni" to MenuItem(
                restaurantId = rAria,
                ownerId = ownerId,
                name = "پیتزا پپرونی و قارچ تنوری",
                description = "خمیر ناپولیتن دست‌ساز با پپرونی دودی ۹۰٪، موزارلای تازه و سس گوجه سن مارزانو",
                ingredients = "آرد ایتالیایی، پپرونی، پنیر موزارلا، قارچ تازه، ریحان",
                category = "پیتزا",
                priceToman = 395000L,
                promoPriceToman = 335000L,
                stockCount = 28L,
                available = true,
                bestSeller = true,
                imageKey = "pizza",
                optionSpecs = listOf(
                    "اندازه پیتزا|تک‌نفره (۲۸ سانت):0,دونفره خانواده (۳۶ سانت):120000|SINGLE",
                    "مخلفات|سس سیر مخصوص:18000,پنیر اضافه موزارلا:45000,فلفل هالوپینو:20000|MULTI"
                )
            ),
            "item_${prefix}_burger" to MenuItem(
                restaurantId = rAria,
                ownerId = ownerId,
                name = "چیزبرگر ذغالی دودی با پیاز کاراملی",
                description = "۱۸۰ گرم گوشت گوساله گریل‌شده با پنیر چدار، نان بریوش و سس ترافل",
                ingredients = "گوشت راسته گوساله، پنیر چدار، نان بریوش، پیاز کاراملی، خیارشور",
                category = "برگر",
                priceToman = 360000L,
                promoPriceToman = 0L,
                stockCount = 22L,
                available = true,
                bestSeller = false,
                imageKey = "pizza",
                optionSpecs = listOf(
                    "مقدار گوشت|تک برگر (۱۸۰ گرم):0,دوبل برگر (۳۶۰ گرم):155000|SINGLE",
                    "مخلفات|سیب‌زمینی سرخ‌کرده:75000,سالاد کلم:45000|MULTI"
                )
            ),
            "item_${prefix}_ghormeh" to MenuItem(
                restaurantId = rTehroon,
                ownerId = ownerId,
                name = "چلو خورشت قورمه‌سبزی دیگی",
                description = "قورمه‌سبزی با سبزی معطر سرخ‌شده آرام‌پز، لیمو عمانی جهرم و گوشت گوسفندی",
                ingredients = "سبزی قورمه، لوبیا قرمز، گوشت سردست گوسفندی، لیمو عمانی، برنج طارم",
                category = "غذاهای سنتی",
                priceToman = 410000L,
                promoPriceToman = 370000L,
                stockCount = 35L,
                available = true,
                bestSeller = true,
                imageKey = "stew",
                optionSpecs = listOf(
                    "نوع برنج|برنج طارم با ته‌دیگ:0,ته‌چین زعفرانی قالبی:55000|SINGLE",
                    "مخلفات|سالاد شیرازی:45000,سیر ترشی خانگی:35000|MULTI"
                )
            ),
            "item_${prefix}_ghalieh" to MenuItem(
                restaurantId = rBandar,
                ownerId = ownerId,
                name = "قلیه‌ماهی شیر جنوب با پلو",
                description = "ماهی شیر صید روز بوشهر با گشنیز، شنبلیله و تمرهندی اصیل",
                ingredients = "ماهی شیر، سبزی معطر جنوب، تمرهندی، سیر، برنج ایرانی",
                category = "غذای دریایی",
                priceToman = 560000L,
                promoPriceToman = 0L,
                stockCount = 16L,
                available = true,
                bestSeller = false,
                imageKey = "hero",
                optionSpecs = listOf(
                    "سطح تندی|ملایم:0,تند جنوبی:0|SINGLE"
                )
            ),
            "item_${prefix}_sholehzard" to MenuItem(
                restaurantId = rSaffron,
                ownerId = ownerId,
                name = "شله‌زرد زعفرانی با خلال پسته و بادام",
                description = "شله‌زرد سنتی پخته‌شده با گلاب کاشان، زعفران سرگل و دارچین",
                ingredients = "برنج نیم‌دانه، زعفران، گلاب، خلال پسته و بادام، هل",
                category = "دسر",
                priceToman = 145000L,
                promoPriceToman = 125000L,
                stockCount = 40L,
                available = true,
                bestSeller = true,
                imageKey = "stew",
                optionSpecs = listOf(
                    "نوشیدنی همراه|چای زعفرانی دمی:35000,موهیتو نعنا لیمو:65000|SINGLE"
                )
            ),
            "item_${prefix}_caesar" to MenuItem(
                restaurantId = rAria,
                ownerId = ownerId,
                name = "سالاد سزار با مرغ گریل‌شده",
                description = "کاهو رسمی تازه، فیله مرغ گریل، پنیر پارمسان، نان کروتان و سس سزار خانگی",
                ingredients = "کاهو، فیله مرغ، پنیر پارمسان، سس سزار",
                category = "سالاد",
                priceToman = 265000L,
                promoPriceToman = 0L,
                stockCount = 18L,
                available = true,
                bestSeller = false,
                imageKey = "hero",
                optionSpecs = emptyList()
            ),
            "item_${prefix}_doogh" to MenuItem(
                restaurantId = rTehroon,
                ownerId = ownerId,
                name = "پارچ دوغ محلی نعنادار با گل‌محمدی",
                description = "دوغ سنتی یک لیتری خنک با نعنای کوهی و گل‌محمدی کاشان",
                ingredients = "ماست چکیده محلی، نعنای کوهی، گل‌محمدی",
                category = "نوشیدنی",
                priceToman = 85000L,
                promoPriceToman = 0L,
                stockCount = 50L,
                available = true,
                bestSeller = false,
                imageKey = "stew",
                optionSpecs = emptyList()
            )
        )
    }

    fun sampleCoupons(ownerId: String): List<Pair<String, Coupon>> {
        val prefix = ownerId.take(8)
        return listOf(
            "coupon_${prefix}_sofreh20" to Coupon(
                code = "SOFREH20",
                title = "۲۰٪ تخفیف اولین سفارش سفره",
                discountPercent = 20L,
                maxDiscountToman = 120000L,
                minOrderToman = 200000L,
                active = true,
                ownerId = ownerId,
                expiryJalali = "۱۴۰۵/۱۲/۲۹"
            ),
            "coupon_${prefix}_nan50" to Coupon(
                code = "NAN15",
                title = "۱۵٪ تخفیف ویژه مشتریان وفادار",
                discountPercent = 15L,
                maxDiscountToman = 90000L,
                minOrderToman = 150000L,
                active = true,
                ownerId = ownerId,
                expiryJalali = "۱۴۰۵/۱۰/۳۰"
            )
        )
    }
}
