<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Nâng cấp Premium"/>
<c:set var="activeMenu" value="premium"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Nâng cấp Premium</h1>
        <div class="muted">
            <c:choose>
                <c:when test="${me.premium}">Bạn đang là thành viên <strong>Premium</strong> đến <strong>${me.premiumUntilText}</strong>. Mua thêm sẽ được cộng dồn thời hạn.</c:when>
                <c:otherwise>Bạn đang dùng gói <strong>Free</strong>. Thanh toán bằng số dư ví.</c:otherwise>
            </c:choose>
        </div>
    </div>
    <a class="btn" href="${ctx}/wallet">Nạp tiền vào ví</a>
</div>

<div class="plans" style="margin-bottom:20px">
    <c:forEach var="p" items="${packages}" varStatus="st">
        <div class="plan ${st.last ? 'featured' : ''}">
            <c:if test="${st.last}"><div><span class="badge badge-premium">Tiết kiệm nhất</span></div></c:if>
            <h2 style="margin:6px 0 0"><c:out value="${p.name}"/></h2>
            <div class="price">${p.priceText}</div>
            <div class="small muted">${p.durationDays} ngày · khoảng ${p.monthlyPriceText}/tháng</div>
            <ul>
                <li>Không giới hạn danh mục</li>
                <li>Không giới hạn công việc</li>
                <li>Trang thống kê năng suất</li>
                <li>Xuất danh sách ra CSV/Excel</li>
            </ul>
            <div class="small muted" style="margin-bottom:12px"><c:out value="${p.description}"/></div>
            <a class="btn ${st.last ? 'btn-gold' : 'btn-primary'}" href="${ctx}/checkout?packageId=${p.id}">
                ${me.premium ? 'Gia hạn' : 'Mua ngay'}
            </a>
        </div>
    </c:forEach>
    <c:if test="${empty packages}">
        <div class="card empty">Hiện chưa có gói nào được mở bán.</div>
    </c:if>
</div>

<div class="grid grid-2">
    <div class="card">
        <h2>So sánh Free và Premium</h2>
        <table class="compare">
            <thead><tr><th>Tính năng</th><th>Free</th><th>Premium</th></tr></thead>
            <tbody>
            <tr><td>Số danh mục</td><td>${maxCategories}</td><td>Không giới hạn</td></tr>
            <tr><td>Số công việc</td><td>${maxTasks}</td><td>Không giới hạn</td></tr>
            <tr><td>Tìm kiếm, lọc, hạn chót</td><td>✓</td><td>✓</td></tr>
            <tr><td>Thống kê năng suất</td><td>—</td><td>✓</td></tr>
            <tr><td>Xuất CSV / Excel</td><td>—</td><td>✓</td></tr>
            </tbody>
        </table>
    </div>

    <div class="card">
        <h2>Lịch sử mua gói</h2>
        <c:choose>
            <c:when test="${empty orders}"><div class="empty">Bạn chưa mua gói nào.</div></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Mã</th><th>Gói</th><th>Giá</th><th>Hiệu lực</th></tr></thead>
                        <tbody>
                        <c:forEach var="o" items="${orders}">
                            <tr>
                                <td>#${o.id}</td>
                                <td><c:out value="${o.packageName}"/><div class="small muted">${o.createdAtText}</div></td>
                                <td>${o.priceText}</td>
                                <td class="small">${o.premiumFromText}<br>→ ${o.premiumUntilText}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
