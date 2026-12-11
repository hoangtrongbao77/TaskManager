<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Thanh toán"/>
<c:set var="activeMenu" value="premium"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Xác nhận thanh toán</h1>
        <div class="muted"><a href="${ctx}/premium">&larr; Chọn gói khác</a></div>
    </div>
</div>

<div class="card" style="max-width:560px">
    <h2><c:out value="${pkg.name}"/></h2>
    <table>
        <tr><td>Thời hạn</td><td style="text-align:right">${pkg.durationDays} ngày</td></tr>
        <tr><td>Giá gói</td><td style="text-align:right"><strong>${pkg.priceText}</strong></td></tr>
        <tr><td>Số dư ví hiện tại</td><td style="text-align:right">${balanceText}</td></tr>
        <c:if test="${enough}">
            <tr><td>Số dư sau thanh toán</td><td style="text-align:right">${afterText}</td></tr>
        </c:if>
        <tr><td>Premium có hiệu lực đến</td><td style="text-align:right"><strong>${newUntilText}</strong></td></tr>
    </table>

    <div style="margin-top:18px">
        <c:choose>
            <c:when test="${enough}">
                <form method="post" action="${ctx}/checkout">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="packageId" value="${pkg.id}">
                    <button class="btn btn-gold" type="submit">Thanh toán ${pkg.priceText}</button>
                    <a class="btn" href="${ctx}/premium">Hủy</a>
                </form>
            </c:when>
            <c:otherwise>
                <div class="alert alert-error">Số dư không đủ, bạn cần nạp thêm ít nhất <strong>${missingText}</strong>.</div>
                <a class="btn btn-primary" href="${ctx}/wallet">Nạp tiền vào ví</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
