<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng ký - TaskManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <div class="logo">Task<span>Manager</span></div>
        <p class="muted" style="margin-top:0">Tạo tài khoản miễn phí</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="field">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" value="<c:out value='${username}'/>"
                       pattern="[A-Za-z0-9_]{4,30}" title="4-30 ký tự: chữ, số, dấu _" required>
            </div>
            <div class="field">
                <label for="fullName">Họ tên</label>
                <input type="text" id="fullName" name="fullName" value="<c:out value='${fullName}'/>" maxlength="100" required>
            </div>
            <div class="field">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="<c:out value='${email}'/>" maxlength="100" required>
            </div>
            <div class="field">
                <label for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" required>
            </div>
            <div class="field">
                <label for="confirm">Nhập lại mật khẩu</label>
                <input type="password" id="confirm" name="confirm" required>
            </div>
            <button type="submit" class="btn btn-primary">Đăng ký</button>
        </form>

        <p class="small" style="text-align:center">Đã có tài khoản?
            <a href="${pageContext.request.contextPath}/login">Đăng nhập</a></p>
    </div>
</div>
</body>
</html>