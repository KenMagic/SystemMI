$(document).ready(function () {
    $("#userForm input, #userForm textarea").on("input", function () {
        console.log("🔹 Input event triggered:", $(this).attr("name"));
        validateField($(this));
    });

    function validateField(field) {
        let name = field.attr("name");
        let value = field.val().trim();
        let errorDiv = field.siblings(".error-message");

        let errorMessage = "";

        console.log("👉 Đang kiểm tra trường:", name, "| Giá trị nhập:", value);

        if (name === "phone") {
            if (!/^\d{9,13}$/.test(value)) {

                errorMessage = "Phone number must be 9-13 digits.";
            }
        } else if (name === "address" || name === "note") {
            if (value.length > 500) {
                errorMessage = "Must not exceed 500 characters.";
            }
        }

        if (errorMessage) {
            console.log("❌ Lỗi:", errorMessage);
            if (errorDiv.length === 0) {
                console.log("🆕 Tạo mới error-message cho", name);
                field.after('<div class="error-message text-danger small"></div>');
                errorDiv = field.siblings(".error-message");
            }
            errorDiv.text(errorMessage);
        } else {
            console.log("✅ Không có lỗi, xóa thông báo nếu có");
            errorDiv.remove();
        }
    }

    $("#userForm").submit(function (event) {
        let isValid = true;
        console.log("🚀 Form submit, kiểm tra toàn bộ input...");
        $("#userForm input, #userForm textarea").each(function () {
            validateField($(this));
            if ($(this).siblings(".error-message").length > 0) {
                console.log("⚠️ Tìm thấy lỗi tại:", $(this).attr("name"));
                isValid = false;
            }
        });

        if (!isValid) {
            console.log("⛔ Form bị chặn vì có lỗi.");
            event.preventDefault();
        } else {
            console.log("✅ Form hợp lệ, tiếp tục submit.");
        }
    });
});
