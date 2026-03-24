package com.hotel.booking.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.hotel.booking.model.Booking
import com.hotel.booking.model.Room
import com.hotel.booking.model.User

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "hotel_booking.db"
        const val DATABASE_VERSION = 1

        // Users Table
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"
        const val COL_FULL_NAME = "full_name"
        const val COL_EMAIL = "email"
        const val COL_PHONE = "phone"
        const val COL_ROLE = "role"

        // Rooms Table
        const val TABLE_ROOMS = "rooms"
        const val COL_ROOM_ID = "id"
        const val COL_ROOM_NUMBER = "room_number"
        const val COL_ROOM_TYPE = "type"
        const val COL_ROOM_CATEGORY = "category"
        const val COL_ROOM_PRICE = "price_per_night"
        const val COL_ROOM_CAPACITY = "capacity"
        const val COL_ROOM_DESC = "description"
        const val COL_ROOM_AMENITIES = "amenities"

        // Bookings Table
        const val TABLE_BOOKINGS = "bookings"
        const val COL_BOOKING_ID = "id"
        const val COL_BOOKING_USER_ID = "user_id"
        const val COL_BOOKING_ROOM_ID = "room_id"
        const val COL_CHECK_IN = "check_in_date"
        const val COL_CHECK_OUT = "check_out_date"
        const val COL_TOTAL_NIGHTS = "total_nights"
        const val COL_TOTAL_PRICE = "total_price"
        const val COL_GUEST_NAME = "guest_name"
        const val COL_GUEST_PHONE = "guest_phone"
        const val COL_GUEST_ID_CARD = "guest_id_card"
        const val COL_SPECIAL_REQUEST = "special_request"
        const val COL_BOOKING_STATUS = "status"
        const val COL_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT UNIQUE NOT NULL,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                $COL_ROLE TEXT NOT NULL DEFAULT 'user'
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ROOMS (
                $COL_ROOM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ROOM_NUMBER TEXT UNIQUE NOT NULL,
                $COL_ROOM_TYPE TEXT NOT NULL,
                $COL_ROOM_CATEGORY TEXT NOT NULL,
                $COL_ROOM_PRICE REAL NOT NULL,
                $COL_ROOM_CAPACITY INTEGER NOT NULL,
                $COL_ROOM_DESC TEXT,
                $COL_ROOM_AMENITIES TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_BOOKINGS (
                $COL_BOOKING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_BOOKING_USER_ID INTEGER NOT NULL,
                $COL_BOOKING_ROOM_ID INTEGER NOT NULL,
                $COL_CHECK_IN TEXT NOT NULL,
                $COL_CHECK_OUT TEXT NOT NULL,
                $COL_TOTAL_NIGHTS INTEGER NOT NULL,
                $COL_TOTAL_PRICE REAL NOT NULL,
                $COL_GUEST_NAME TEXT NOT NULL,
                $COL_GUEST_PHONE TEXT NOT NULL,
                $COL_GUEST_ID_CARD TEXT NOT NULL,
                $COL_SPECIAL_REQUEST TEXT,
                $COL_BOOKING_STATUS TEXT NOT NULL DEFAULT 'pending',
                $COL_CREATED_AT TEXT NOT NULL,
                FOREIGN KEY ($COL_BOOKING_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID),
                FOREIGN KEY ($COL_BOOKING_ROOM_ID) REFERENCES $TABLE_ROOMS($COL_ROOM_ID)
            )
        """)

        seedData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ROOMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedData(db: SQLiteDatabase) {
        // Admin user
        db.execSQL("""
            INSERT INTO $TABLE_USERS ($COL_USERNAME, $COL_PASSWORD, $COL_FULL_NAME, $COL_EMAIL, $COL_PHONE, $COL_ROLE)
            VALUES ('admin', 'admin123', 'Administrator', 'admin@hotel.com', '0800000000', 'admin')
        """)

        // Sample user
        db.execSQL("""
            INSERT INTO $TABLE_USERS ($COL_USERNAME, $COL_PASSWORD, $COL_FULL_NAME, $COL_EMAIL, $COL_PHONE, $COL_ROLE)
            VALUES ('user1', 'user123', 'สมชาย ใจดี', 'user1@email.com', '0812345678', 'user')
        """)

        // Sample rooms
        val rooms = listOf(
            arrayOf("101", "Single", "Standard", "800.0", "1", "ห้องเดี่ยวธรรมดา วิวสวน ชั้น 1", "เครื่องปรับอากาศ, Wi-Fi, ทีวี"),
            arrayOf("102", "Single", "Superior", "1200.0", "1", "ห้องเดี่ยวชั้นดี วิวสระน้ำ", "เครื่องปรับอากาศ, Wi-Fi, ทีวี, ตู้เย็น"),
            arrayOf("201", "Double", "Standard", "1400.0", "2", "ห้องคู่ธรรมดา เตียงคู่ใหญ่", "เครื่องปรับอากาศ, Wi-Fi, ทีวี"),
            arrayOf("202", "Double", "Deluxe", "2200.0", "2", "ห้องคู่ดีลักซ์ วิวทะเล ชั้น 5", "เครื่องปรับอากาศ, Wi-Fi, ทีวี, ตู้เย็น, อ่างอาบน้ำ"),
            arrayOf("203", "Twin", "Standard", "1400.0", "2", "ห้องทวินเตียงแฝด ธรรมดา", "เครื่องปรับอากาศ, Wi-Fi, ทีวี"),
            arrayOf("301", "Twin", "Superior", "1800.0", "2", "ห้องทวินชั้นดี วิวเมือง", "เครื่องปรับอากาศ, Wi-Fi, ทีวี, ตู้เย็น"),
            arrayOf("401", "Suite", "Deluxe", "3500.0", "3", "ห้องสวีทดีลักซ์ ห้องนั่งเล่นแยก วิวทะเล", "เครื่องปรับอากาศ, Wi-Fi, ทีวี 55 นิ้ว, ตู้เย็น, อ่างจากุซซี่, บริการห้องพัก 24 ชม."),
            arrayOf("501", "Suite", "Premium", "6500.0", "4", "เพนท์เฮาส์พรีเมียม ชั้น 10 วิว 360 องศา", "เครื่องปรับอากาศ, Wi-Fi ความเร็วสูง, ทีวี 65 นิ้ว, มินิบาร์, อ่างจากุซซี่, ระเบียงส่วนตัว, บริการห้องพัก 24 ชม., ฟรีอาหารเช้า 2 ท่าน")
        )

        for (r in rooms) {
            db.execSQL("""
                INSERT INTO $TABLE_ROOMS ($COL_ROOM_NUMBER, $COL_ROOM_TYPE, $COL_ROOM_CATEGORY, $COL_ROOM_PRICE, $COL_ROOM_CAPACITY, $COL_ROOM_DESC, $COL_ROOM_AMENITIES)
                VALUES ('${r[0]}', '${r[1]}', '${r[2]}', ${r[3]}, ${r[4]}, '${r[5]}', '${r[6]}')
            """)
        }
    }

    // ==================== USER OPERATIONS ====================

    fun insertUser(user: User): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USERNAME, user.username)
            put(COL_PASSWORD, user.password)
            put(COL_FULL_NAME, user.fullName)
            put(COL_EMAIL, user.email)
            put(COL_PHONE, user.phone)
            put(COL_ROLE, user.role)
        }
        return db.insert(TABLE_USERS, null, cv)
    }

    fun getUserByUsername(username: String): User? {
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, null, "$COL_USERNAME=?", arrayOf(username), null, null, null)
        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
                role = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE))
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun isUsernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_USER_ID), "$COL_USERNAME=?", arrayOf(username), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // ==================== ROOM OPERATIONS ====================

    fun getAllRooms(): List<Room> {
        val rooms = mutableListOf<Room>()
        val db = readableDatabase
        val cursor = db.query(TABLE_ROOMS, null, null, null, null, null, "$COL_ROOM_NUMBER ASC")
        while (cursor.moveToNext()) {
            rooms.add(cursorToRoom(cursor))
        }
        cursor.close()
        return rooms
    }

    fun getRoomById(id: Int): Room? {
        val db = readableDatabase
        val cursor = db.query(TABLE_ROOMS, null, "$COL_ROOM_ID=?", arrayOf(id.toString()), null, null, null)
        return if (cursor.moveToFirst()) {
            val room = cursorToRoom(cursor)
            cursor.close()
            room
        } else {
            cursor.close()
            null
        }
    }

    fun getAvailableRooms(checkIn: String, checkOut: String): List<Room> {
        val db = readableDatabase
        // Room is unavailable if there's an active booking that overlaps the requested dates
        val query = """
            SELECT * FROM $TABLE_ROOMS 
            WHERE $COL_ROOM_ID NOT IN (
                SELECT $COL_BOOKING_ROOM_ID FROM $TABLE_BOOKINGS
                WHERE $COL_BOOKING_STATUS NOT IN ('cancelled')
                AND NOT ($COL_CHECK_OUT <= '$checkIn' OR $COL_CHECK_IN >= '$checkOut')
            )
            ORDER BY $COL_ROOM_NUMBER ASC
        """
        val rooms = mutableListOf<Room>()
        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            rooms.add(cursorToRoom(cursor))
        }
        cursor.close()
        return rooms
    }

    fun insertRoom(room: Room): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_ROOM_NUMBER, room.roomNumber)
            put(COL_ROOM_TYPE, room.type)
            put(COL_ROOM_CATEGORY, room.category)
            put(COL_ROOM_PRICE, room.pricePerNight)
            put(COL_ROOM_CAPACITY, room.capacity)
            put(COL_ROOM_DESC, room.description)
            put(COL_ROOM_AMENITIES, room.amenities)
        }
        return db.insert(TABLE_ROOMS, null, cv)
    }

    fun updateRoom(room: Room): Int {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_ROOM_NUMBER, room.roomNumber)
            put(COL_ROOM_TYPE, room.type)
            put(COL_ROOM_CATEGORY, room.category)
            put(COL_ROOM_PRICE, room.pricePerNight)
            put(COL_ROOM_CAPACITY, room.capacity)
            put(COL_ROOM_DESC, room.description)
            put(COL_ROOM_AMENITIES, room.amenities)
        }
        return db.update(TABLE_ROOMS, cv, "$COL_ROOM_ID=?", arrayOf(room.id.toString()))
    }

    fun deleteRoom(roomId: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_ROOMS, "$COL_ROOM_ID=?", arrayOf(roomId.toString()))
    }

    // ==================== BOOKING OPERATIONS ====================

    fun insertBooking(booking: Booking): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_BOOKING_USER_ID, booking.userId)
            put(COL_BOOKING_ROOM_ID, booking.roomId)
            put(COL_CHECK_IN, booking.checkInDate)
            put(COL_CHECK_OUT, booking.checkOutDate)
            put(COL_TOTAL_NIGHTS, booking.totalNights)
            put(COL_TOTAL_PRICE, booking.totalPrice)
            put(COL_GUEST_NAME, booking.guestName)
            put(COL_GUEST_PHONE, booking.guestPhone)
            put(COL_GUEST_ID_CARD, booking.guestIdCard)
            put(COL_SPECIAL_REQUEST, booking.specialRequest)
            put(COL_BOOKING_STATUS, booking.status)
            put(COL_CREATED_AT, booking.createdAt)
        }
        return db.insert(TABLE_BOOKINGS, null, cv)
    }

    fun updateBookingStatus(bookingId: Int, status: String): Int {
        val db = writableDatabase
        val cv = ContentValues().apply { put(COL_BOOKING_STATUS, status) }
        return db.update(TABLE_BOOKINGS, cv, "$COL_BOOKING_ID=?", arrayOf(bookingId.toString()))
    }

    fun getBookingsByUserId(userId: Int): List<Booking> {
        val db = readableDatabase
        val query = """
            SELECT b.*, r.$COL_ROOM_NUMBER, r.$COL_ROOM_TYPE, r.$COL_ROOM_CATEGORY, r.$COL_ROOM_PRICE
            FROM $TABLE_BOOKINGS b
            JOIN $TABLE_ROOMS r ON b.$COL_BOOKING_ROOM_ID = r.$COL_ROOM_ID
            WHERE b.$COL_BOOKING_USER_ID = $userId
            ORDER BY b.$COL_CREATED_AT DESC
        """
        val bookings = mutableListOf<Booking>()
        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            bookings.add(cursorToBooking(cursor))
        }
        cursor.close()
        return bookings
    }

    fun getAllBookings(): List<Booking> {
        val db = readableDatabase
        val query = """
            SELECT b.*, r.$COL_ROOM_NUMBER, r.$COL_ROOM_TYPE, r.$COL_ROOM_CATEGORY, r.$COL_ROOM_PRICE,
                   u.$COL_FULL_NAME as user_name
            FROM $TABLE_BOOKINGS b
            JOIN $TABLE_ROOMS r ON b.$COL_BOOKING_ROOM_ID = r.$COL_ROOM_ID
            JOIN $TABLE_USERS u ON b.$COL_BOOKING_USER_ID = u.$COL_USER_ID
            ORDER BY b.$COL_CREATED_AT DESC
        """
        val bookings = mutableListOf<Booking>()
        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            bookings.add(cursorToBooking(cursor))
        }
        cursor.close()
        return bookings
    }

    fun getDashboardStats(): Map<String, Any> {
        val db = readableDatabase
        val stats = mutableMapOf<String, Any>()

        var cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_ROOMS", null)
        if (cursor.moveToFirst()) stats["totalRooms"] = cursor.getInt(0)
        cursor.close()

        cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BOOKINGS", null)
        if (cursor.moveToFirst()) stats["totalBookings"] = cursor.getInt(0)
        cursor.close()

        cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BOOKINGS WHERE $COL_BOOKING_STATUS='confirmed'", null)
        if (cursor.moveToFirst()) stats["confirmedBookings"] = cursor.getInt(0)
        cursor.close()

        cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BOOKINGS WHERE $COL_BOOKING_STATUS='pending'", null)
        if (cursor.moveToFirst()) stats["pendingBookings"] = cursor.getInt(0)
        cursor.close()

        cursor = db.rawQuery("SELECT COALESCE(SUM($COL_TOTAL_PRICE),0) FROM $TABLE_BOOKINGS WHERE $COL_BOOKING_STATUS='confirmed'", null)
        if (cursor.moveToFirst()) stats["totalRevenue"] = cursor.getDouble(0)
        cursor.close()

        cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS WHERE $COL_ROLE='user'", null)
        if (cursor.moveToFirst()) stats["totalUsers"] = cursor.getInt(0)
        cursor.close()

        return stats
    }

    private fun cursorToRoom(cursor: android.database.Cursor) = Room(
        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_ID)),
        roomNumber = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_NUMBER)),
        type = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_TYPE)),
        category = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_CATEGORY)),
        pricePerNight = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_ROOM_PRICE)),
        capacity = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_CAPACITY)),
        description = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_DESC)) ?: "",
        amenities = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM_AMENITIES)) ?: ""
    )

    private fun cursorToBooking(cursor: android.database.Cursor): Booking {
        val roomNumberIdx = cursor.getColumnIndex(COL_ROOM_NUMBER)
        val roomTypeIdx = cursor.getColumnIndex(COL_ROOM_TYPE)
        val roomCategoryIdx = cursor.getColumnIndex(COL_ROOM_CATEGORY)
        val roomPriceIdx = cursor.getColumnIndex(COL_ROOM_PRICE)
        val userNameIdx = cursor.getColumnIndex("user_name")
        return Booking(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_ID)),
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_USER_ID)),
            roomId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BOOKING_ROOM_ID)),
            checkInDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_CHECK_IN)),
            checkOutDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_CHECK_OUT)),
            totalNights = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL_NIGHTS)),
            totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL_PRICE)),
            guestName = cursor.getString(cursor.getColumnIndexOrThrow(COL_GUEST_NAME)),
            guestPhone = cursor.getString(cursor.getColumnIndexOrThrow(COL_GUEST_PHONE)),
            guestIdCard = cursor.getString(cursor.getColumnIndexOrThrow(COL_GUEST_ID_CARD)),
            specialRequest = cursor.getString(cursor.getColumnIndexOrThrow(COL_SPECIAL_REQUEST)) ?: "",
            status = cursor.getString(cursor.getColumnIndexOrThrow(COL_BOOKING_STATUS)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
            roomNumber = if (roomNumberIdx >= 0) cursor.getString(roomNumberIdx) else "",
            roomType = if (roomTypeIdx >= 0) cursor.getString(roomTypeIdx) else "",
            roomCategory = if (roomCategoryIdx >= 0) cursor.getString(roomCategoryIdx) else "",
            roomPrice = if (roomPriceIdx >= 0) cursor.getDouble(roomPriceIdx) else 0.0,
            userName = if (userNameIdx >= 0) cursor.getString(userNameIdx) else ""
        )
    }
}
