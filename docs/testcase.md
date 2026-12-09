# TÀI LIỆU TEST CASE (`docs/testcase.md`)

Tài liệu thiết kế test case cho ứng dụng **Mini Shop (Servlet - JSP)** dựa trên [BUSINESS_RULES.md](../BUSINESS_RULES.md) và cấu trúc chuẩn từ [testcase.md](../testcase.md).

## Tổng quan & Kỹ thuật thiết kế Test Case

Các kỹ thuật thiết kế kiểm thử được áp dụng xuyên suốt tài liệu:
1. **Equivalence Partitioning (EP - Phân vùng tương đương):** Chia miền đầu vào thành các phân vùng hợp lệ và không hợp lệ để chọn đại diện kiểm thử (ví dụ: mức giảm giá theo số lượng `1–4`, `5–9`, `>= 10`; các mã giảm giá `""`, `SALE10`, `VIP50K`).
2. **Boundary Value Analysis (BVA - Phân tích giá trị biên):** Kiểm thử tại các giá trị biên và sát biên (ví dụ: `quantity = 0, 1, 4, 5, 9, 10`; `username` dài `3, 4, 20, 21` ký tự; `price = 0, 1, 1_000_000_000, 1_000_000_001`; `subtotal = 499_999, 500_000`; trần giảm giá `100_000`).
3. **Negative Testing (Kiểm thử phủ định):** Kiểm thử các tình huống đầu vào sai định dạng, rỗng/null, trùng lặp dữ liệu, tài khoản bị khóa, truy cập trái phép khi chưa đăng nhập, hoặc mã giảm giá không tồn tại.

### Thống kê & Báo cáo kết quả chạy Test
| Nhóm kiểm thử | Phạm vi | Số lượng TC | Kết quả chạy thực tế | Báo cáo đã xuất |
| :--- | :--- | :---: | :--- | :--- |
| **1. JUnit 5** | Unit Test tầng `Service` (`DiscountService`, `AuthService`, `ProductService`) | **16** (34 executions) | **33 Pass / 1 Fail** (`DiscountService` lỗi kiểm tra `subtotal` thay vì `afterBulk`) | [target/surefire-reports/](../target/surefire-reports/) |
| **2. TestNG** | Servlet / Integration & Group Test (`LoginServlet`, `RegisterServlet`, `ProductServlet`) | **11** | **10 Pass / 1 Fail** (`ProductServlet.doPost` thiếu kiểm tra đăng nhập) | [emailable-report.html](../target/surefire-reports/emailable-report.html), [index.html](../target/surefire-reports/index.html), [testng-report.html](../target/extent-reports/testng-report.html) |
| **3. Selenium** | E2E UI Automation Test (`LoginPage`, `RegisterPage`, `ProductsPage`) | **10** | **9 Pass / 1 Fail** (Edit sản phẩm lỗi do `products.jsp` dùng `name="productId"` thay vì `id`) | [selenium-report.html](../target/extent-reports/selenium-report.html) (kèm screenshots trong `target/extent-reports/screenshots/`) |

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)
*Phạm vi: `DiscountService`, `AuthService`, `ProductService` (chạy qua `mvn test -Pjunit`).*

| Mã TC | Tên Test Case | Class / Method đích | Kỹ thuật | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Tính giá không giảm ở biên trên phân vùng 1–4 | `DiscountService.calculateFinalPrice` | EP, BVA | `unitPrice=100000, quantity=4, couponCode=""` | Trả về `400000.0` (0% bulk discount) | **Pass** |
| TC_JU_02 | Tính giá giảm 5% tại biên dưới phân vùng 5–9 | `DiscountService.calculateFinalPrice` | EP, BVA | `unitPrice=100000, quantity=5, couponCode=""` | Trả về `475000.0` (5% bulk discount) | **Pass** |
| TC_JU_03 | Tính giá giảm 5% tại biên trên phân vùng 5–9 | `DiscountService.calculateFinalPrice` | BVA | `unitPrice=100000, quantity=9, couponCode=""` | Trả về `855000.0` (5% bulk discount) | **Pass** |
| TC_JU_04 | Tính giá giảm 10% tại biên dưới phân vùng >= 10 | `DiscountService.calculateFinalPrice` | EP, BVA | `unitPrice=100000, quantity=10, couponCode=""` | Trả về `900000.0` (10% bulk discount) | **Pass** |
| TC_JU_05 | Áp mã `SALE10` khi `subtotal=500.000` nhưng `afterBulk=475.000` (`< 500.000`) | `DiscountService.calculateFinalPrice` | EP, BVA | `unitPrice=100000, quantity=5, couponCode="SALE10"` | Theo `BR-DISC-03`, `afterBulk < 500000` nên không giảm thêm, trả về `475000.0` | **Fail** *(Actual: `427500.0` — Bug: code so sánh `subtotal` thay vì `afterBulk`)* |
| TC_JU_06 | Áp mã `SALE10` chạm trần giảm tối đa 100.000đ | `DiscountService.calculateFinalPrice` | BVA | `unitPrice=200000, quantity=10, couponCode="SALE10"` | `afterBulk=1800000`, giảm tối đa `100000`, trả về `1700000.0` | **Pass** |
| TC_JU_07 | Áp mã `VIP50K` khi tổng tiền ngay dưới ngưỡng 500.000 | `DiscountService.calculateFinalPrice` | BVA | `unitPrice=499999, quantity=1, couponCode="VIP50K"` | Không được giảm coupon, trả về `499999.0` | **Pass** |
| TC_JU_08 | Đầu vào `unitPrice <= 0` hoặc `couponCode` không hợp lệ | `DiscountService.calculateFinalPrice` | Negative, BVA | `unitPrice=0, quantity=1, couponCode=""` và `unitPrice=100000, quantity=1, couponCode="INVALID"` | Ném `IllegalArgumentException` với thông báo lỗi tương ứng | **Pass** |
| TC_JU_09 | Đăng nhập thành công với tài khoản đang hoạt động | `AuthService.login` | EP | `username="admin", password="Admin@123"` | Trả về đối tượng `User` có `role="ADMIN"`, `active=true` | **Pass** |
| TC_JU_10 | Đăng nhập thất bại với tài khoản bị khóa (`active == false`) | `AuthService.login` | Negative | `username="lockeduser", password="Lock@123"` | Ném `IllegalStateException("Tai khoan da bi khoa")` | **Pass** |
| TC_JU_11 | Đăng nhập thất bại khi sai mật khẩu (phân biệt hoa/thường) | `AuthService.login` | Negative | `username="admin", password="admin@123"` | Ném `IllegalArgumentException("Mat khau khong chinh xac")` | **Pass** |
| TC_JU_12 | Đăng ký thất bại khi `username` vi phạm biên độ dài (< 4 ký tự) hoặc mật khẩu thiếu chữ hoa/số | `AuthService.register` | BVA, Negative | `username="abc", email="a@fpt.edu.vn", password="Password1", confirmPassword="Password1"` | Ném `IllegalArgumentException("Username phai tu 4-20 ky tu (chi gom chu, so, dau _)")` | **Pass** |
| TC_JU_13 | Đăng ký thành công với độ dài `username` tại biên dưới (4 ký tự) | `AuthService.register` | EP, BVA | `username="u_01", email="u01@fpt.edu.vn", password="Pass12", confirmPassword="Pass12"` | Tạo `User` mới với `role="USER"`, `active=true` | **Pass** |
| TC_JU_14 | Tạo sản phẩm mới thành công tại biên giá và số lượng hợp lệ (`quantity=0`) | `ProductService.create` | EP, BVA | `code="sp005", name="USB", price=1, quantity=0, category="Phu kien"` | Trả về `Product` với `code="SP005"` (tự chuẩn hóa viết hoa) | **Pass** |
| TC_JU_15 | Tạo sản phẩm thất bại khi `price` vượt biên tối đa (`> 1.000.000.000`) hoặc `quantity > 10000` | `ProductService.create` | BVA, Negative | `code="SP006", name="Laptop", price=1000000001, quantity=1, category="Laptop"` | Ném `IllegalArgumentException("Gia san pham phai lon hon 0 va <= 1 ty")` | **Pass** |
| TC_JU_16 | Tìm kiếm sản phẩm theo từ khóa không phân biệt hoa/thường và xóa sản phẩm không tồn tại | `ProductService.search` / `delete` | EP, Negative | `search("keychron")` và `delete(9999)` | `search` trả về sản phẩm `SP001`; `delete(9999)` trả về `false` | **Pass** |

---

## 2. Phần TestNG — Servlet / Integration & Group Test (Tầng `Servlet`)
*Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet` (chạy qua `mvn test -Ptestng` hoặc `mvn test -Ptestng -Dgroups=smoke`).*

| Mã TC | Tên Test Case | Class / Method đích | Group | Kỹ thuật | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | GET `/login?registered=true` hiển thị thông báo đăng ký thành công | `LoginServlet.doGet` | `smoke`, `regression` | EP | Query param `registered=true` | Set attribute `success`, forward tới `/WEB-INF/views/login.jsp` | **Pass** |
| TC_TN_02 | POST `/login` hợp lệ lưu session `currentUser` và redirect `/products` | `LoginServlet.doPost` | `smoke`, `regression` | EP | `username="admin", password="Admin@123"` | `session.setAttribute("currentUser", user)` và `sendRedirect("/products")` | **Pass** |
| TC_TN_03 | POST `/login` tài khoản khóa hiển thị lỗi và forward lại trang login | `LoginServlet.doPost` | `regression` | Negative | `username="lockeduser", password="Lock@123"` | Set attribute `error`, forward tới `/WEB-INF/views/login.jsp` | **Pass** |
| TC_TN_04 | GET `/register` forward tới `register.jsp` | `RegisterServlet.doGet` | `regression` | EP | Request GET `/register` | Forward tới `/WEB-INF/views/register.jsp` | **Pass** |
| TC_TN_05 | POST `/register` hợp lệ redirect về `/login?registered=true` | `RegisterServlet.doPost` | `smoke`, `regression` | EP | `username="sv_moi", email="svmoi@fpt.edu.vn", password="Sv@12345", confirmPassword="Sv@12345"` | `sendRedirect("/login?registered=true")` | **Pass** |
| TC_TN_06 | POST `/register` thất bại khi `confirmPassword` không khớp | `RegisterServlet.doPost` | `regression` | Negative | `username="sv_moi2", email="sv2@fpt.edu.vn", password="Sv@12345", confirmPassword="Sv@99999"` | Set attribute `error`, giữ `username`/`email`, forward tới `/WEB-INF/views/register.jsp` | **Pass** |
| TC_TN_07 | GET `/products` khi chưa đăng nhập (session null) bị chuyển hướng về `/login` | `ProductServlet.doGet` | `smoke`, `regression` | Negative | Request không có `HttpSession` / `currentUser` | `sendRedirect("/login")` | **Pass** |
| TC_TN_08 | GET `/products?keyword=...` khi đã đăng nhập trả về danh sách lọc đúng | `ProductServlet.doGet` | `smoke`, `regression` | EP | Session có `currentUser`, `keyword="Phu kien"` | Set `products` (2 sản phẩm thuộc `Phu kien`), forward `/WEB-INF/views/products.jsp` | **Pass** |
| TC_TN_09 | POST `/products` thêm mới sản phẩm hợp lệ | `ProductServlet.doPost` | `regression` | EP | `id="", code="SP010", name="Loa Bluetooth", price="850000", quantity="10", category="Am thanh"` | Set `success="Them san pham thanh cong!"`, forward `/WEB-INF/views/products.jsp` | **Pass** |
| TC_TN_10 | POST `/products` với `price` không phải số báo lỗi hợp lệ | `ProductServlet.doPost` | `regression` | BVA, Negative | `price="abc", quantity="5"` | Set `error="Gia hoac so luong phai la so hop le"`, forward `/WEB-INF/views/products.jsp` | **Pass** |
| TC_TN_11 | POST `/products` khi chưa đăng nhập phải redirect về `/login` (`BR-PROD-01`) | `ProductServlet.doPost` | `regression` | Negative | `request.getSession(false) == null` | `sendRedirect("/login")` | **Fail** *(Bug: `ProductServlet.doPost` thiếu `isAuthenticated(req)`, ném `NullPointerException`)* |

---

## 3. Phần Selenium — E2E UI Automation Test (Các trang `JSP`)
*Phạm vi: Đăng ký (`/register`), Đăng nhập (`/login`), CRUD Sản phẩm (`/products`) trên `http://localhost:6060` (chạy qua `mvn test -Pselenium`).*

| Mã TC | Tên Test Case | Trang / Page Object | Kỹ thuật | Các bước thực hiện | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công trên UI với tài khoản `admin` | `LoginPage` | EP | 1. Mở `/login`<br>2. Nhập `admin`, `Admin@123`<br>3. Bấm `#btn-login` | Chuyển sang `/products`, hiển thị `#welcome-user` chứa `"Xin chao, admin"` | **Pass** |
| TC_SE_02 | Đăng nhập thất bại trên UI với tài khoản bị khóa `lockeduser` | `LoginPage` | Negative | 1. Mở `/login`<br>2. Nhập `lockeduser`, `Lock@123`<br>3. Bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` `"Tai khoan da bi khoa"` | **Pass** |
| TC_SE_03 | Chuyển trang từ Đăng nhập sang Đăng ký và đăng ký tài khoản mới thành công | `LoginPage` -> `RegisterPage` | EP | 1. Tại `/login`, bấm `#link-register`<br>2. Nhập user mới hợp lệ<br>3. Bấm `#btn-register` | Redirect về `/login?registered=true`, hiển thị `#success-msg` | **Pass** |
| TC_SE_04 | Đăng ký thất bại trên UI khi email sai định dạng | `RegisterPage` | Negative | 1. Mở `/register`<br>2. Nhập `user_bad`, `email-sai`, `Pass1234`, `Pass1234`<br>3. Bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` `"Email khong dung dinh dang"` | **Pass** |
| TC_SE_05 | Chặn truy cập trực tiếp `/products` khi chưa đăng nhập | `ProductsPage` | Negative | 1. Mở trình duyệt chưa login<br>2. Truy cập `http://localhost:6060/products` | Tự động chuyển hướng về `/login` | **Pass** |
| TC_SE_06 | Thêm mới và xóa sản phẩm trên UI (số lượng biên `0`) | `ProductsPage` | EP, BVA | 1. Đăng nhập thành công<br>2. Thêm sản phẩm với `quantity="0"`<br>3. Bấm `.btn-delete` ở dòng mới tạo | Thêm thành công, hiển thị trong bảng; sau khi xóa biến mất khỏi `#product-table` | **Pass** |
| TC_SE_07 | Thêm sản phẩm thất bại trên UI khi tên sản phẩm dưới biên (< 3 ký tự) | `ProductsPage` | BVA, Negative | 1. Đăng nhập thành công<br>2. Nhập `name="AB"`<br>3. Bấm `#btn-save` | Hiển thị `#error-msg` `"Ten san pham phai tu 3-100 ky tu"` | **Pass** |
| TC_SE_08 | Tìm kiếm sản phẩm trên UI theo từ khóa | `ProductsPage` | EP | 1. Đăng nhập thành công<br>2. Nhập `"Keychron"` vào `#search-input`<br>3. Bấm `#btn-search` | `#product-table` chỉ hiển thị 1 dòng (`SP001`) | **Pass** |
| TC_SE_09 | Đăng xuất khỏi hệ thống trên UI và chặn truy cập lại `/products` | `ProductsPage` | EP | 1. Bấm `#btn-logout`<br>2. Truy cập lại `/products` | Redirect về `/login`; truy cập lại `/products` bị đẩy về `/login` | **Pass** |
| TC_SE_10 | Cập nhật sản phẩm `SP001` trên UI | `ProductsPage` | EP | 1. Bấm `#btn-edit-1`<br>2. Sửa tên thành `"Ban phim Keychron K2 Updated"`<br>3. Bấm `#btn-save` | Hiển thị `#success-msg` `"Cap nhat san pham thanh cong!"` | **Fail** *(Bug: `products.jsp` gửi `name="productId"` trong khi `ProductServlet.doPost` đọc `id` -> báo lỗi trùng mã `SP001`)* |
