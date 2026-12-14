<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quên mật khẩu - TaskManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="auth-body" style="min-height: 100vh; display: flex; align-items: center; justify-content: center; margin: 0;">
    <div class="auth-card" style="width: 100%; max-width: 400px;">
        <h1>Task<span style="color:#4F46E5;">Manager</span></h1>
        <p class="muted">Nhập đúng tên đăng nhập và email đã đăng ký để đặt lại mật khẩu</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/forgot-password">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <label>Tên đăng nhập</label>
            <input type="text" name="username" value="${username}" required placeholder="Nhập tên đăng nhập">

            <label>Email đã đăng ký</label>
            <input type="email" name="email" value="${email}" required placeholder="Nhập email của tài khoản">

            <label>Mật khẩu mới</label>
            <input type="password" name="newPassword" required minlength="6" placeholder="Tối thiểu 6 ký tự">

            <label>Xác nhận mật khẩu mới</label>
            <input type="password" name="confirmPassword" required minlength="6" placeholder="Nhập lại mật khẩu mới">

            <button type="submit" class="btn btn-primary" style="width:100%; margin-top:12px;">
                Đặt lại mật khẩu
            </button>
        </form>

        <p style="text-align:center; margin-top:14px; font-size:14px;">
            Nhớ lại mật khẩu? <a href="${pageContext.request.contextPath}/login">Quay lại đăng nhập</a>
        </p>
    </div>
</body>
</html>