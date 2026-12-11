<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Duyệt nạp tiền"/>
<c:set var="activeMenu" value="admin-topups"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Duyệt yêu cầu nạp tiền</h1>
        <div class="muted">Kiểm tra giao dịch chuyển khoản trước khi duyệt. Duyệt xong số dư người dùng được cộng ngay.</div>
    </div>
</div>

<div class="card">
    <div class="table-wrap">
        <table>
            <thead><tr><th>Mã</th><th>Người dùng</th><th>Số tiền</th><th>Ghi chú</th><th>Gửi lúc</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${topups}">
                <tr>
                    <td>#${r.id}</td>
                    <td><c:out value="${r.username}"/></td>
                    <td style="white-space:nowrap"><strong>${r.amountText}</strong></td>
                    <td class="small"><c:out value="${r.note}"/></td>
                    <td class="small">${r.createdAtText}</td>
                    <td>
                        <span class="badge badge-${r.status}">${r.statusLabel}</span>
                        <c:if test="${not empty r.processedAt}"><div class="small muted">${r.processedAtText}</div></c:if>
                    </td>
                    <td class="actions">
                        <c:if test="${r.status == 'PENDING'}">
                            <form class="inline" method="post" action="${ctx}/admin/topups"
                                  onsubmit="return confirm('Duyệt nạp ${r.amountText} cho ${r.username}?')">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${r.id}">
                                <input type="hidden" name="action" value="approve">
                                <button class="btn btn-sm btn-primary" type="submit">Duyệt</button>
                            </form>
                            <form class="inline" method="post" action="${ctx}/admin/topups">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${r.id}">
                                <input type="hidden" name="action" value="reject">
                                <button class="btn btn-sm btn-danger" type="submit">Từ chối</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty topups}"><tr><td colspan="7" class="empty">Chưa có yêu cầu nào.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
