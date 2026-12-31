#!/usr/bin/env bash
# Cách dùng: ./flash-sale.sh [tồn_kho=1] [số_người_mua=100] [port...]
STOCK=${1:-1}
BUYERS=${2:-100}
shift 2 2>/dev/null
PORTS=("${@:-8081}")
API=http://localhost:${PORTS[0]}/api/v1/products

ID=$(curl -s -X POST $API -H 'Content-Type: application/json' \
  -d "{\"name\":\"Flash Sale\",\"price\":1000,\"stock\":$STOCK}" | sed 's/.*"id":\([0-9]*\).*/\1/')

URLS=()
for i in $(seq $BUYERS); do
  URLS+=("http://localhost:${PORTS[$((i % ${#PORTS[@]}))]}/api/v1/products/$ID/buy")
done

# Gửi đồng thời, in số lượng theo từng mã HTTP (201 = mua được, 409 = hết hàng)
curl -s --parallel --parallel-immediate --parallel-max $BUYERS -X POST \
  -w '\n%{http_code}\n' "${URLS[@]}" | grep -E '^[0-9]{3}$' | sort | uniq -c

echo "Số đơn trong DB: $(curl -s $API/$ID/orders/count)"
echo "Tồn kho còn lại: $(curl -s $API/$ID | sed 's/.*"stock":\([0-9-]*\).*/\1/')"
