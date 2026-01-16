package model;

public class users {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String role;
    private String email;
    private String phone;

    // 1. CONSTRUCTOR RỖNG (Bắt buộc để sửa lỗi dòng 137)
    public users() {
    }

    // 2. CONSTRUCTOR ĐẦY ĐỦ (Để dùng cho lúc tạo mới)
    public users(int userId, String username, String password, String fullName, String role, String email, String phone) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
    }

    // 3. GETTER (Để lấy dữ liệu ra)
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    // 4. SETTER (Bắt buộc để sửa lỗi dòng 138-144)
    // Lưu ý: Tên hàm viết hoa chữ cái đầu của từ tiếp theo (CamelCase)
    public void setUserId(int userId) { this.userId = userId; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setRole(String role) { this.role = role; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() { return fullName; }
}