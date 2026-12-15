# MarzShop

Plugin cửa hàng GUI, mua/bán vật phẩm và bảng xếp hạng **TOP 10** người chơi giàu nhất dành cho máy chủ **Paper 26.2**, sử dụng **Vault** làm cầu nối Economy và **EssentialsX** làm nhà cung cấp tiền tệ.

> MarzShop là plugin mã nguồn mở/miễn phí — **không yêu cầu license key, kích hoạt bản quyền hay máy chủ xác thực**.

---

## 1. Yêu cầu môi trường & Dependency

* **Server platform:** Paper `26.2`
* **Java:** JDK `21+`
* **Bắt buộc:** **Vault** (đã cài đặt và khởi động trước MarzShop)
* **Nhà cung cấp tiền tệ (Economy provider):** **EssentialsX** (đảm bảo hệ thống tiền tệ của EssentialsX hoạt động bình thường)

---

## 2. Cách cài đặt MarzShop

1. Tải hoặc build file `MarzShop-1.0.0.jar` từ Maven (`mvn clean test package`) hoặc GitHub Actions Artifact.
2. Đảm bảo đã có `Vault.jar` và `EssentialsX.jar` trong thư mục `plugins/` của server Paper.
3. Đặt `MarzShop-1.0.0.jar` vào thư mục `plugins/`.
4. Khởi động lại server Paper (`restart` hoặc bật server mới).
5. Kiểm tra console: MarzShop sẽ tự tạo thư mục `plugins/MarzShop/` cùng các file cấu hình mẫu (`config.yml`, `shops.yml`, `messages.yml`, `gui.yml`, `leaderboard.yml`).

---

## 3. Lệnh và phân quyền

| Lệnh / Quyền | Mô tả | Mặc định |
| :--- | :--- | :--- |
| `/shop` (alias: `/cuahang`, `/mshop`) | Mở giao diện cửa hàng chính | `marzshop.use` (`true`) |
| `/shop help` | Xem danh sách lệnh hướng dẫn | `marzshop.use` (`true`) |
| `/shop reload` | Tải lại toàn bộ cấu hình và danh mục shop | `marzshop.reload` (`op`) |
| `marzshop.admin` | Quyền quản trị plugin | `op` |

---

## 4. Cấu hình danh mục, giá và giao diện

### Tạo danh mục & vật phẩm trong `shops.yml`
```yaml
categories:
  resources:
    title: "&b&lTài Nguyên"
    icon: DIAMOND
    slot: 12
    description:
      - "&7Khoáng sản và vật phẩm chế tạo."
    items:
      iron_ingot:
        material: IRON_INGOT
        slot: 10
        buy-price: 30.0
        sell-price: 12.0
        name: "&fPhôi Sắt"
        lore:
          - "&7Dùng để rèn công cụ và giáp."
