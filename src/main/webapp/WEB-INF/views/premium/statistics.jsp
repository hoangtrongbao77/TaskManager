<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Thống kê"/>
<c:set var="activeMenu" value="statistics"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Thống kê năng suất <span class="badge badge-premium">Premium</span></h1>
        <div class="muted">Tổng hợp từ toàn bộ công việc của bạn.</div>
    </div>
    <a class="btn" href="${ctx}/export">Xuất CSV</a>
</div>

<div class="grid grid-4" style="margin-bottom:20px">
    <div class="stat"><div class="num">${completionRate}%</div><div class="lbl">Tỉ lệ hoàn thành</div></div>
    <div class="stat"><div class="num">${counts.TODO}</div><div class="lbl">Cần làm</div></div>
    <div class="stat"><div class="num">${counts.IN_PROGRESS}</div><div class="lbl">Đang làm</div></div>
    <div class="stat"><div class="num" style="color:var(--bad)">${counts.OVERDUE}</div><div class="lbl">Quá hạn</div></div>
</div>

<div class="grid grid-2">
    <div class="card">
        <h2>Hoàn thành 7 ngày qua</h2>
        <div class="bars">
            <c:forEach var="e" items="${week}">
                <div class="bar" title="${e.value} việc">
                    <span>${e.value}</span>
                    <div style="height:${e.value * 100 / weekMax}%"></div>
                    <span>${e.key}</span>
                </div>
            </c:forEach>
        </div>
    </div>

    <div class="card">
        <h2>Theo độ ưu tiên</h2>
        <c:set var="totalTasks" value="${counts.TOTAL == 0 ? 1 : counts.TOTAL}"/>
        <c:forEach var="e" items="${byPriority}">
            <div class="hbar">
                <span class="badge badge-${e.key}">${e.key == 'HIGH' ? 'Cao' : (e.key == 'MEDIUM' ? 'Trung bình' : 'Thấp')}</span>
                <div class="progress"><div style="width:${e.value * 100 / totalTasks}%"></div></div>
                <span class="small">${e.value}</span>
            </div>
        </c:forEach>

        <h2 style="margin-top:24px">Theo danh mục</h2>
        <c:forEach var="cat" items="${categories}">
            <div class="hbar">
                <span><span class="dot" style="background:${cat.color}"></span><c:out value="${cat.name}"/></span>
                <div class="progress"><div style="width:${cat.donePercent}%;background:${cat.color}"></div></div>
                <span class="small">${cat.donePercent}%</span>
            </div>
        </c:forEach>
        <c:if test="${empty categories}"><div class="muted">Chưa có danh mục.</div></c:if>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
