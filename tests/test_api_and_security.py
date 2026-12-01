import time
import requests

BASE_URL = "http://localhost:8080/api"


def get_token(username: str, password: str = "123456") -> str:
    res = requests.post(f"{BASE_URL}/auth/login", json={"username": username, "password": password}, timeout=5)
    assert res.status_code == 200, f"Login failed for {username}: {res.text}"
    return res.json()["token"]


def test_rbac_viewer_cannot_send_command():
    viewer_token = get_token("viewer")
    headers = {"Authorization": f"Bearer {viewer_token}"}
    res = requests.post(
        f"{BASE_URL}/devices/fire-node-ctrl-01/commands",
        json={"target": "RELAY_ALARM", "action": "ON"},
        headers=headers,
        timeout=5,
    )
    assert res.status_code == 403, f"Expected 403 Forbidden for VIEWER, got {res.status_code}"
    print("[PASS] SEC-01: Viewer bị chặn điều khiển thiết bị (403 Forbidden).")


def test_operator_send_alarm_and_door_command_with_idempotency():
    op_token = get_token("operator")
    headers = {"Authorization": f"Bearer {op_token}"}
    idem_key = f"test-idem-{int(time.time())}"

    res1 = requests.post(
        f"{BASE_URL}/devices/fire-node-ctrl-01/commands",
        json={"target": "SERVO_DOOR", "action": "OPEN", "idempotencyKey": idem_key},
        headers=headers,
        timeout=5,
    )
    assert res1.status_code == 200, f"Command failed: {res1.text}"
    cmd1 = res1.json()

    # Gửi lại cùng idempotencyKey để kiểm tra NFR-05 (chống lặp lệnh)
    res2 = requests.post(
        f"{BASE_URL}/devices/fire-node-ctrl-01/commands",
        json={"target": "SERVO_DOOR", "action": "OPEN", "idempotencyKey": idem_key},
        headers=headers,
        timeout=5,
    )
    assert res2.status_code == 200
    cmd2 = res2.json()
    assert cmd1["commandId"] == cmd2["commandId"], "Idempotency check failed!"
    print(f"[PASS] TC-05 & NFR-05: Điều khiển cửa Servo thành công & chống lặp commandId={cmd1['commandId']}.")


def test_invalid_token_rejected():
    headers = {"Authorization": "Bearer invalid.jwt.token"}
    res = requests.get(f"{BASE_URL}/devices", headers=headers, timeout=5)
    assert res.status_code in (401, 403), f"Expected 401/403 for invalid token, got {res.status_code}"
    print("[PASS] SEC-02: API từ chối JWT token không hợp lệ.")


if __name__ == "__main__":
    test_invalid_token_rejected()
    test_rbac_viewer_cannot_send_command()
    test_operator_send_alarm_and_door_command_with_idempotency()
    print("Tất cả kiểm thử tự động đều ĐẠT!")
