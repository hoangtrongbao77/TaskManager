# TaskManager – Website Quản Lý Công Việc (JSP/Servlet)

Đồ án web quản lý công việc viết bằng **JSP/Servlet (Jakarta EE)**, mô hình **MVC + DAO**, chạy trên
**Tomcat 10+**, cơ sở dữ liệu **MySQL/MariaDB của XAMPP**, mở và chạy bằng **NetBeans**.

## 1. Ý tưởng: Category, Product, Thanh toán

| Yêu cầu đề bài | Trong dự án | Bảng |
|---|---|---|
| **Category** | Danh mục công việc do người dùng tự tạo (Học tập, Công việc, Cá nhân…) | `categories` |
| (thuộc Category) | Công việc (Task): tiêu đề, mô tả, ưu tiên, trạng thái, hạn chót | `tasks` |
| **Product** | Các gói Premium (1 tháng / 6 tháng / 1 năm) do Admin quản lý | `packages` |
| **Thanh toán** | Ví ảo: nạp tiền → Admin duyệt → mua gói, trừ tiền, gia hạn Premium | `topup_requests`, `orders`, `wallet_transactions` |

### Free và Premium

| Tính năng | Free | Premium |
|---|---|---|
| Số danh mục | 3 | Không giới hạn |
| Số công việc | 20 | Không giới hạn |
| Tìm kiếm, lọc, hạn chót | ✓ | ✓ |
| Trang thống kê năng suất | – | ✓ |
| Xuất CSV/Excel | – | ✓ |

Giới hạn nằm trong `util/PlanLimits.java`. Các trang chỉ dành cho Premium được chặn bởi `filter/PremiumFilter.java`.

### Luồng thanh toán

1. Người dùng vào **Ví của tôi** và gửi yêu cầu nạp tiền. Bảng `topup_requests` ghi trạng thái `PENDING`.
2. Admin vào **Duyệt nạp tiền** và bấm Duyệt. Số dư được cộng và ghi vào `wallet_transactions`.
3. Người dùng vào **Nâng cấp Premium**, chọn gói, xem trang xác nhận rồi bấm Thanh toán.
4. `WalletDAO.purchase()` chạy trong **một transaction**:
   `SELECT … FOR UPDATE` → kiểm tra số dư → trừ tiền → cộng dồn `premium_until` → tạo `orders` → ghi lịch sử → `commit`.
   Nếu có lỗi thì `rollback`, nên tiền không bị trừ sai.

## 2. Cài đặt và chạy

**Cần có:** JDK 17+, NetBeans (17 trở lên), Apache Tomcat **10.x** (bản 10.1 trở lên đều được), XAMPP.

1. **Tạo database**
   - Mở XAMPP Control Panel và **Start MySQL**.
   - Vào `http://localhost/phpmyadmin`, chọn tab **Import**, chọn file `database/taskmanager.sql` rồi bấm **Go**.
     File sẽ tự tạo database `taskmanager` kèm dữ liệu mẫu.
2. **Cấu hình kết nối** (nếu MySQL của bạn có mật khẩu)
   - Sửa `USER` / `PASSWORD` trong `src/main/java/com/taskmanager/util/DBContext.java`.
     XAMPP mặc định dùng `root` và mật khẩu rỗng.
3. **Thêm Tomcat vào NetBeans** (bỏ qua nếu đã thêm)
   - Vào **Tools → Servers → Add Server… → Apache Tomcat or TomEE** và chọn thư mục cài Tomcat 10.
4. **Mở project**
   - Vào **File → Open Project…** và chọn thư mục `TaskManager`. NetBeans tự nhận đây là Maven Web Project.
   - Chuột phải project, chọn **Properties → Run**, đặt Server là Tomcat 10 vừa thêm.
5. **Chạy**
   - Chuột phải project và chọn **Run**. Lần đầu Maven sẽ tải thư viện (JSTL, MySQL driver) nên cần có Internet.
   - Trình duyệt mở `http://localhost:8080/TaskManager/`.

### Tài khoản mẫu

| Vai trò | Tài khoản | Mật khẩu | Ghi chú |
|---|---|---|---|
| Người dùng | `demo` | `123456` | Gói Free, ví có sẵn 100.000 đ, đủ mua gói 1 tháng |
| Quản trị | `admin` | `admin123` | Duyệt nạp tiền, quản lý gói, xem doanh thu |

**Kịch bản demo nhanh:**
1. Đăng nhập `demo` và thử tạo danh mục thứ 4. Hệ thống báo vượt giới hạn Free.
2. Bấm menu Thống kê. Vì chưa có Premium, bạn bị chuyển về trang bảng giá.
3. Mua *Premium 1 tháng*. Số dư giảm 49.000 đ, và các chức năng Thống kê, Xuất CSV được mở.
4. Gửi yêu cầu nạp 500.000 đ, đăng xuất, rồi đăng nhập `admin` để duyệt. Đăng nhập lại `demo` để thấy số dư đã tăng.

## 3. Cấu trúc thư mục

```
TaskManager/
├── pom.xml                         Thư viện: Servlet 5 (provided), JSTL 2.0, MySQL Connector/J
├── database/taskmanager.sql        Script tạo CSDL + dữ liệu mẫu
└── src/main/
    ├── java/com/taskmanager/
    │   ├── model/       User, Category, Task, PremiumPackage, Order, TopUpRequest, WalletTransaction, Fmt
    │   ├── dao/         UserDAO, CategoryDAO, TaskDAO, PackageDAO, WalletDAO (thanh toán)
    │   ├── controller/  Login, Register, Logout, Dashboard, Category, Task, Premium,
    │   │                Checkout, Wallet, Statistics, Export, Profile
    │   ├── controller/admin/  AdminDashboard, AdminTopUp, AdminPackage
    │   ├── filter/      Encoding → Csrf → Auth → Admin / Premium
    │   └── util/        DBContext, PasswordUtil, PlanLimits, WebUtil
    └── webapp/
        ├── assets/css/style.css
        ├── META-INF/context.xml    context path /TaskManager
        └── WEB-INF/
            ├── web.xml             khai báo filter, trang lỗi
            └── views/              JSP (đặt trong WEB-INF nên không truy cập trực tiếp được)
```

### Danh sách URL

| URL | Chức năng |
|---|---|
| `/login`, `/register`, `/logout` | Xác thực |
| `/dashboard` | Tổng quan, việc sắp đến hạn, tiến độ theo danh mục |
| `/categories` | CRUD danh mục |
| `/tasks` | CRUD công việc, tìm kiếm, lọc, đổi trạng thái nhanh |
| `/premium`, `/checkout` | Bảng giá gói và thanh toán |
| `/wallet` | Số dư, nạp tiền, lịch sử giao dịch |
| `/statistics`, `/export` | Chỉ dành cho Premium |
| `/profile` | Sửa thông tin, đổi mật khẩu |
| `/admin`, `/admin/topups`, `/admin/packages` | Chỉ dành cho Admin |

## 4. Bảo mật đã áp dụng
- Mật khẩu băm **SHA-256 kèm salt** riêng cho từng tài khoản.
- Toàn bộ truy vấn dùng **PreparedStatement**, chống SQL Injection.
- Dữ liệu người dùng hiển thị qua `<c:out>`, chống XSS.
- Token **CSRF** cho mọi form POST.
- Đổi session sau khi đăng nhập, chống session fixation.
- Mọi truy vấn Category/Task lọc theo `user_id`, nên người dùng không xem hoặc sửa được dữ liệu của người khác.

## 5. Lỗi thường gặp
- **`Communications link failure`**: MySQL trong XAMPP chưa được Start.
- **`Unknown database 'taskmanager'`**: bạn chưa import file SQL.
- **`ClassNotFoundException: javax.servlet…`**: bạn đang dùng Tomcat 9. Dự án này cần Tomcat 10+ (gói `jakarta.*`).
- **Lỗi font tiếng Việt**: hãy import file SQL ở dạng UTF-8 (phpMyAdmin mặc định đã là UTF-8).
