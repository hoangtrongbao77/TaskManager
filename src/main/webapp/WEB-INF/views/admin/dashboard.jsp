<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Quản trị"/>
<c:set var="activeMenu" value="admin"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Tổng quan quản trị</h1>
        <div class="muted">Doanh thu và người dùng của hệ thống.</div>
    </div>
</div>

<div class="grid grid-4" style="margin-bottom:20px">
    <div class="stat"><div class="num">${fn:length(users)}</div><div class="lbl">Người dùng</div></div>
    <div class="stat"><div class="num" style="color:var(--gold)">${premiumCount}</div><div class="lbl">Đang Premium</div></div>
    <div class="stat"><div class="num">${revenueText}</div><div class="lbl">Doanh thu bán gói</div></div>
    <div class="stat">
        <div class="num" style="color:var(--warn)">${pendingCount}</div>
        <div class="lbl"><a href="${ctx}/admin/topups">Yêu cầu nạp chờ duyệt</a></div>
    </div>
</div>

<div class="card">
    <h2>Đơn hàng gần đây</h2>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Mã</th><th>Người mua</th><th>Gói</th><th>Giá</th><th>Thời gian</th></tr></thead>
            <tbody>
            <c:forEach var="o" items="${orders}">
                <tr>
                    <td>#${o.id}</td>
                    <td><c:out value="${o.username}"/></td>
                    <td><c:out value="${o.packageName}"/></td>
                    <td>${o.priceText}</td>
                    <td class="small">${o.createdAtText}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty orders}"><tr><td colspan="5" class="empty">Chưa có đơn hàng.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <h2>Người dùng</h2>
    <div class="table-wrap">
        <table>
            <thead><tr><th>ID</th><th>Tài khoản</th><th>Họ tên</th><th>Email</th><th>Vai trò</th><th>Số dư</th><th>Gói</th></tr></thead>
            <tbody>
            <c:forEach var="u" items="${users}">
                <tr>
                    <td>${u.id}</td>
                    <td><c:out value="${u.username}"/></td>
                    <td><c:out value="${u.fullName}"/></td>
                    <td><c:out value="${u.email}"/></td>
                    <td>${u.role}</td>
                    <td style="white-space:nowrap">${u.balanceText}</td>
                    <td>
                        <c:choose>
                            <c:when test="${u.premium}"><span class="badge badge-premium">Premium</span><div class="small muted">đến ${u.premiumUntilText}</div></c:when>
                            <c:otherwise><span class="badge badge-free">Free</span></c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
