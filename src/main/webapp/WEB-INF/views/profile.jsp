<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Hồ sơ"/>
<c:set var="activeMenu" value="profile"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Hồ sơ cá nhân</h1>
        <div class="muted">
            Tài khoản <strong><c:out value="${me.username}"/></strong> ·
            <c:choose>
                <c:when test="${me.premium}"><span class="badge badge-premium">Premium đến ${me.premiumUntilText}</span></c:when>
                <c:otherwise><span class="badge badge-free">Free</span> <a href="${ctx}/premium">Nâng cấp</a></c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<div class="grid grid-2">
    <div class="card">
        <h2>Thông tin</h2>
        <form method="post" action="${ctx}/profile">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="info">
            <div class="field">
                <label for="fullName">Họ tên</label>
                <input type="text" id="fullName" name="fullName" maxlength="100" required value="<c:out value='${me.fullName}'/>">
            </div>
            <div class="field">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" maxlength="100" required value="<c:out value='${me.email}'/>">
            </div>
            <button class="btn btn-primary" type="submit">Lưu</button>
        </form>
    </div>

    <div class="card">
        <h2>Đổi mật khẩu</h2>
        <form method="post" action="${ctx}/profile">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="password">
            <div class="field">
                <label for="oldPassword">Mật khẩu hiện tại</label>
                <input type="password" id="oldPassword" name="oldPassword" required>
            </div>
            <div class="field">
                <label for="newPassword">Mật khẩu mới</label>
                <input type="password" id="newPassword" name="newPassword" required>
            </div>
            <div class="field">
                <label for="confirm">Nhập lại mật khẩu mới</label>
                <input type="password" id="confirm" name="confirm" required>
            </div>
            <button class="btn btn-primary" type="submit">Đổi mật khẩu</button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
</parameter>