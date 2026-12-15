# Changelog

All notable changes to **MarzShop** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-15

### Added
- Khởi tạo dự án Maven mục tiêu **Paper 26.2** với Java 21+ (`pom.xml`, `plugin.yml`).
- Tích hợp **Vault Economy API** với **EssentialsX** làm nhà cung cấp tiền tệ (`VaultEconomyService`), không tạo ví tiền độc lập hay lưu số dư riêng.
- Hệ thống 5 giao diện Inventory GUI:
  - Giao diện cửa hàng chính (`MainMenu`) hiển thị danh mục, nút mở TOP 10 và nút đóng.
  - Giao diện danh mục (`CategoryMenu`) hiển thị vật phẩm, giá mua/bán, mô tả và hướng dẫn thao tác từ cấu hình.
  - Giao diện mua vật phẩm (`BuyMenu`) với các mốc số lượng mặc định (`1`, `8`, `16`, `32`, `64`), hiển thị tổng tiền và số dư hiện tại.
  - Giao diện bán vật phẩm (`SellMenu`) hỗ trợ bán nhanh theo số lượng hoặc tối đa đang sở hữu, chỉ cho phép vật phẩm có giá bán hợp lệ.
  - Giao diện bảng xếp hạng **TOP 10** (`LeaderboardMenu` & `LeaderboardService`) hỗ trợ người chơi offline, cập nhật định kỳ qua cấu hình và lưu cache danh sách người chơi đã biết.
- Cô lập trạng thái giao dịch theo từng người chơi (`ShopSession` & `GuiManager`), chặn click spam, kéo thả vật phẩm, click ngoài GUI và vô hiệu hóa tương tác từ GUI cũ.
- Cơ chế giao dịch an toàn (`TransactionService` & `InventoryUtil`): kiểm tra số dư và sức chứa inventory trước khi giao dịch, hoàn tiền khi giao thiếu do kho đồ đầy, hoàn trả vật phẩm nếu thao tác cộng tiền gặp lỗi.
- Bộ lệnh `/shop`, `/shop help`, `/shop reload` cùng quyền `marzshop.use`, `marzshop.admin`, `marzshop.reload`.
- Bộ file cấu hình mặc định (`config.yml`, `shops.yml`, `messages.yml`, `gui.yml`, `leaderboard.yml`), unit test (`TransactionMathTest`), `.gitignore`, `README.md` và GitHub Actions workflow (`.github/workflows/build.yml`).
- Vận hành hoàn toàn không sử dụng license key, activation key hay hệ thống xác minh bản quyền.
