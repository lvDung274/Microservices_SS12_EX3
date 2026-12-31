# Session12 EX3 - Flash Sale với khóa phân tán Redisson

`POST /api/v1/products/{id}/buy`: giành khóa `lock:product:{id}`, kiểm tra tồn kho, trừ kho, ghi đơn, commit, rồi mở khóa trong `finally`.

| Kết quả | HTTP |
|---|---|
| Mua được | 201 |
| "Sản phẩm đã hết hàng" | 409 |
| Chờ khóa quá 10 giây | 503 |

## Chạy
Cần PostgreSQL (database `demo_ss12_flashsale`) và Redis (6379, password `rikkeiacademy`).
Chạy `./gradlew bootRun` trong `eureka-service`, rồi trong `product-service`.

## Kiểm tra
```bash
./flash-sale.sh 1 100     # 1 sản phẩm, 100 người mua -> 1 x 201, 99 x 409
./flash-sale.sh 10 100    # -> 10 x 201, 90 x 409
```
Chạy 2 instance để thấy khóa có tác dụng giữa các tiến trình:
```bash
cd product-service && ./gradlew bootRun --args='--server.port=8084'
./flash-sale.sh 10 100 8081 8084
```
