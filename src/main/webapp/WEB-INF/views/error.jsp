<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lỗi ${code} - TaskManager</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card" style="text-align:center">
        <div class="logo">Task<span>Manager</span></div>
        <h1 style="font-size:48px;margin:10px 0">${code}</h1>
        <p class="muted">
            <c:choose>
                <c:when test="${code == 403}">Bạn không có quyền truy cập trang này.</c:when>
                <c:when test="${code == 404}">Không tìm thấy trang hoặc dữ liệu bạn yêu cầu.</c:when>
                <c:otherwise>Đã có lỗi xảy ra. Hãy kiểm tra MySQL (XAMPP) đã chạy và đã import database chưa.</c:otherwise>
            </c:choose>
        </p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/dashboard">Về trang chủ</a>
    </div>
</div>
</body>
</html>
