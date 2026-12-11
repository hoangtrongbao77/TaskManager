<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Ví của tôi"/>
<c:set var="activeMenu" value="wallet"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Ví của tôi</h1>
        <div class="muted">Nạp tiền vào ví để mua gói Premium.</div>
    </div>
</div>

<div class="grid grid-2" style="grid-template-columns: minmax(0,1fr) minmax(0,2fr)">
    <div>
        <div class="stat" style="margin-bottom:20px">
            <div class="lbl">Số dư hiện tại</div>
            <div class="num">${balanceText}</div>
        </div>

        <div class="card">
            <h2>Yêu cầu nạp tiền</h2>
            <p class="small muted" style="margin-top:0">
                Chuyển khoản theo thông tin bên dưới, ghi nội dung <strong>NAP <c:out value="${me.username}"/></strong>,
                rồi gửi yêu cầu. Admin xác nhận xong số dư sẽ được cộng.
            </p>
            <div class="small" style="background:var(--bg);border-radius:8px;padding:10px 12px;margin-bottom:14px">
                Ngân hàng: <strong>Demo Bank</strong><br>
                Số tài khoản: <strong>0123 456 789</strong><br>
                Chủ tài khoản: <strong>TASKMANAGER</strong>
            </div>
            <form method="post" action="${ctx}/wallet">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="field">
                    <label for="amount">Số tiền (VNĐ)</label>
                    <input type="number" id="amount" name="amount" min="10000" max="10000000" step="1000" value="50000" required>
                </div>
                <div class="field">
                    <label for="note">Ghi chú / mã giao dịch</label>
                    <input type="text" id="note" name="note" maxlength="255" placeholder="VD: FT2412xxxx">
                </div>
                <button class="btn btn-primary" type="submit">Gửi yêu cầu nạp</button>
            </form>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Yêu cầu nạp tiền của bạn</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Mã</th><th>Số tiền</th><th>Thời gian</th><th>Trạng thái</th></tr></thead>
                    <tbody>
                    <c:forEach var="r" items="${topups}">
                        <tr>
                            <td>#${r.id}</td>
                            <td>${r.amountText}<div class="small muted"><c:out value="${r.note}"/></div></td>
                            <td class="small">${r.createdAtText}</td>
                            <td><span class="badge badge-${r.status}">${r.statusLabel}</span></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty topups}"><tr><td colspan="4" class="empty">Chưa có yêu cầu nào.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h2>Lịch sử giao dịch</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Thời gian</th><th>Nội dung</th><th>Số tiền</th><th>Số dư sau</th></tr></thead>
                    <tbody>
                    <c:forEach var="w" items="${transactions}">
                        <tr>
                            <td class="small">${w.createdAtText}</td>
                            <td><c:out value="${w.description}"/></td>
                            <td style="color:${w.amount > 0 ? 'var(--ok)' : 'var(--bad)'};white-space:nowrap">${w.amountText}</td>
                            <td style="white-space:nowrap">${w.balanceAfterText}</td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty transactions}"><tr><td colspan="4" class="empty">Chưa có giao dịch.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
