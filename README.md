# Hotel Booking App - Kotlin Android

## วิธี Import เข้า Android Studio
1. แตกไฟล์ ZIP
2. เปิด Android Studio → File → Open → เลือกโฟลเดอร์ HotelBookingApp
3. รอ Gradle sync เสร็จ แล้วกด Run

## บัญชีทดสอบ
| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | admin123 |
| User  | user1    | user123  |

## โครงสร้าง
- model/ → User, Room, Booking
- database/ → DatabaseHelper (SQLite)
- utils/ → SessionManager, DateUtils
- ui/auth/ → Login, Register
- ui/user/ → Main, RoomList, RoomDetail, BookingConfirm, MyBookings
- ui/admin/ → AdminMain (Dashboard), ManageRooms, AddEditRoom, AllBookings
- ui/shared/ → RoomAdapter, BookingAdapter

## ฟีเจอร์
- Login/Register + Session (SharedPreferences)
- แยก Role User/Admin
- SQLite Database ครบ CRUD
- ป้องกัน Double Booking ด้วย SQL overlap query
- Filter ห้องตาม Type/Category
- Admin Dashboard สถิติภาพรวม
- Admin ยืนยัน/ยกเลิกการจอง
- Seed data ห้องตัวอย่าง 8 ห้อง
