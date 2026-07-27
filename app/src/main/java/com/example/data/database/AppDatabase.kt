package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ChatDao
import com.example.data.dao.ListingDao
import com.example.data.dao.UserProfileDao
import com.example.data.model.ChatMessageEntity
import com.example.data.model.ListingEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ListingEntity::class, ChatMessageEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun listingDao(): ListingDao
    abstract fun chatDao(): ChatDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "elin_market_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (database.listingDao().getCount() == 0) {
                            populateInitialData(database)
                        }
                    }
                }
            }

            private suspend fun populateInitialData(db: AppDatabase) {
                // Initial listings matching the screenshot
                val initialListings = listOf(
                    ListingEntity(
                        id = 1,
                        title = "2-комн. квартира, 14 этаж, 89 м², сино",
                        category = "Недвижимость",
                        price = 1019000.0,
                        currency = "с.",
                        location = "Душанбе, р. Сино",
                        floorInfo = "14/18 этаж • 89 м²",
                        imageUrl = "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=800&q=80",
                        description = "Продается отличная 2-комнатная квартира с новым евроремонтом. Панорамный вид на город, техническая документация на руках, закрытый охраняемый двор, детская площадка.",
                        phone = "+992 90 888 11 22",
                        sellerName = "Лоик Раджабов",
                        viewsCount = 542,
                        createdAt = "Сегодня, 11:30",
                        isFavorite = true,
                        isFeatured = true,
                        sectionTag = "loik_choice",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 2,
                        title = "3-комн. квартира, 17 этаж, 141 м², Шохмансур",
                        category = "Недвижимость",
                        price = 1067000.0,
                        currency = "с.",
                        location = "Душанбе, р. Шохмансур",
                        floorInfo = "17/20 этаж • 141 м²",
                        imageUrl = "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=800&q=80",
                        description = "Просторная трехкомнатная новостройка в престижном районе. Выполнен дизайнерский ремонт, автономное отопление, встроенная кухня и бытовая техника.",
                        phone = "+992 93 777 44 55",
                        sellerName = "Лоик Раджабов",
                        viewsCount = 389,
                        createdAt = "Вчера, 18:45",
                        isFavorite = false,
                        isFeatured = true,
                        sectionTag = "loik_choice",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 3,
                        title = "BYD Song Plus EV Flagship 2023, 605км",
                        category = "Транспорт",
                        price = 325000.0,
                        currency = "с.",
                        location = "Душанбе, р. Фирдавси",
                        floorInfo = "Запас хода 605 км • Электро",
                        imageUrl = "https://images.unsplash.com/photo-1563720223185-11003d516935?auto=format&fit=crop&w=800&q=80",
                        description = "Новый электромобиль BYD Song Plus EV. В наличии, полный комплект, зарядное устройство в подарок. Кожаный салон, панорамная крыша, адаптивный круиз-контроль.",
                        phone = "+992 98 555 33 22",
                        sellerName = "Автосалон GreenDrive",
                        viewsCount = 1204,
                        createdAt = "Сегодня, 09:15",
                        isFavorite = true,
                        isFeatured = true,
                        sectionTag = "ev_cars",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 4,
                        title = "Li Auto L7 Ultra 2024, Новый без пробега",
                        category = "Транспорт",
                        price = 450000.0,
                        currency = "с.",
                        location = "Душанбе, Центр",
                        floorInfo = "Гибрид/EV • 1315 км запас",
                        imageUrl = "https://images.unsplash.com/photo-1617814076367-b759c7d7e738?auto=format&fit=crop&w=800&q=80",
                        description = "Флагманский кроссовер Li L7 Ultra. Пневмоподвеска, пневмосиденья с массажем, проекционный дисплей HUD, премиум аудиосистема 21 динамик.",
                        phone = "+992 91 999 88 00",
                        sellerName = "Фарход Каримов",
                        viewsCount = 890,
                        createdAt = "Сегодня, 13:00",
                        isFavorite = false,
                        isFeatured = true,
                        sectionTag = "ev_cars",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 5,
                        title = "Спальный гарнитур Б/У из Турции в отличном состоянии",
                        category = "Мебель Б/У",
                        price = 4200.0,
                        currency = "с.",
                        location = "Душанбе, Исмоили Сомони",
                        floorInfo = "Кровать, Шкаф, 2 Тумбы",
                        imageUrl = "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80",
                        description = "Продаётся качественный спальный гарнитур турецкого производства. Шкаф 6-дверный, кровать 180х200 с ортопедическим матрасом.",
                        phone = "+992 92 123 77 88",
                        sellerName = "Зарина",
                        viewsCount = 210,
                        createdAt = "Вчера, 16:10",
                        isFavorite = false,
                        isFeatured = false,
                        sectionTag = "general",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 6,
                        title = "iPhone 15 Pro Max 256GB Natural Titanium",
                        category = "Телефоны и гаджеты",
                        price = 11800.0,
                        currency = "с.",
                        location = "Душанбе, Торговый Центр Садбарг",
                        floorInfo = "АКБ 100% • Полный комплект",
                        imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?auto=format&fit=crop&w=800&q=80",
                        description = "Оригинальный iPhone 15 Pro Max. Без царапин и потертостей, с момента покупки в чехле и бронепленке. Гарантия 6 месяцев.",
                        phone = "+992 90 444 33 11",
                        sellerName = "iStore Dushanbe",
                        viewsCount = 670,
                        createdAt = "Сегодня, 10:40",
                        isFavorite = true,
                        isFeatured = false,
                        sectionTag = "general",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 7,
                        title = "Вакансия: Менеджер по продажам в IT компанию",
                        category = "Вакансии",
                        price = 6000.0,
                        currency = "с.",
                        location = "Душанбе, Офис в центре",
                        floorInfo = "Полный рабочий день • Бонусы",
                        imageUrl = "https://images.unsplash.com/photo-1497215728101-856f4ea42174?auto=format&fit=crop&w=800&q=80",
                        description = "Ищем амбициозного менеджера по продажам. Опыт работы от 1 года, грамотная речь на таджикском и русском языках. Высокий % от сделок.",
                        phone = "+992 93 111 22 33",
                        sellerName = "SoftTech Dushanbe",
                        viewsCount = 450,
                        createdAt = "3 часа назад",
                        isFavorite = false,
                        isFeatured = false,
                        sectionTag = "general",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=150&q=80"
                    ),
                    ListingEntity(
                        id = 8,
                        title = "Аренда 2-комн. квартиры, ул. Пушкина",
                        category = "Недвижимость",
                        price = 4500.0,
                        currency = "с./мес",
                        location = "Душанбе, Исмоили Сомони",
                        floorInfo = "5/9 этаж • С мебелью",
                        imageUrl = "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=800&q=80",
                        description = "Сдаётся уютная квартира семейной паре на длительный срок. Есть кондиционер, стиральная машина, Wi-Fi интернет.",
                        phone = "+992 90 222 55 66",
                        sellerName = "Джамшед",
                        viewsCount = 310,
                        createdAt = "Вчера, 20:00",
                        isFavorite = false,
                        isFeatured = false,
                        sectionTag = "general",
                        sellerAvatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=150&q=80"
                    )
                )

                db.listingDao().insertAll(initialListings)

                // Initial User Profile
                val userProfile = UserProfileEntity(
                    id = 1,
                    name = "Лоик Раджабов",
                    phone = "+992 90 888 11 22",
                    city = "Душанбе",
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=250&q=80",
                    balanceCoins = 1500,
                    rating = 4.9f,
                    reviewsCount = 38
                )
                db.userProfileDao().insertOrUpdateProfile(userProfile)

                // Initial Chat Messages
                val initialChats = listOf(
                    ChatMessageEntity(
                        id = 1,
                        listingId = 1,
                        sellerName = "Лоик Раджабов",
                        sellerAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        listingTitle = "2-комн. квартира, 14 этаж, 89 м², сино",
                        messageText = "Здравствуйте! Квартира еще продается?",
                        timestamp = "14:10",
                        isFromUser = true
                    ),
                    ChatMessageEntity(
                        id = 2,
                        listingId = 1,
                        sellerName = "Лоик Раджабов",
                        sellerAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                        listingTitle = "2-комн. квартира, 14 этаж, 89 м², сино",
                        messageText = "Салом! Да, квартира свободная. Документы все готовы.",
                        timestamp = "14:15",
                        isFromUser = false
                    ),
                    ChatMessageEntity(
                        id = 3,
                        listingId = 3,
                        sellerName = "Автосалон GreenDrive",
                        sellerAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=150&q=80",
                        listingTitle = "BYD Song Plus EV Flagship 2023",
                        messageText = "Можно ли приехать на тест-драйв сегодня?",
                        timestamp = "Вчера",
                        isFromUser = true
                    )
                )
                db.chatDao().insertAll(initialChats)
            }
        }
    }
}
