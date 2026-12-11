<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập - TaskManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <div class="logo">Task<span>Manager</span></div>
        <p class="muted" style="margin-top:0">Đăng nhập để quản lý công việc của bạn</p>

        <c:if test="${not empty sessionScope.flash}">
            <div class="alert alert-${sessionScope.flashType}"><c:out value="${sessionScope.flash}"/></div>
            <c:remove var="flash" scope="session"/>
            <c:remove var="flashType" scope="session"/>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="field">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" value="<c:out value='${username}'/>" required autofocus>
            </div>
            <div class="field">
                <label for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" required>
            </div>
            <button type="submit" class="btn btn-primary">Đăng nhập</button>
        </form>

        <p class="small" style="text-align:center">Chưa có tài khoản?
            <a href="${pageContext.request.contextPath}/register">Đăng ký miễn phí</a></p>

        <div class="demo-box">
            <strong>Tài khoản demo</strong><br>
            Người dùng: <code>demo</code> / <code>123456</code><br>
            Quản trị: <code>admin</code> / <code>admin123</code>
        </div>
    </div>
</div>
</body>
</html>
