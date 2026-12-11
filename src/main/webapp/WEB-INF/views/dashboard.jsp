<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Tổng quan"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>Xin chào, <c:out value="${me.fullName}"/></h1>
        <div class="muted">Đây là tình hình công việc của bạn hôm nay.</div>
    </div>
    <a class="btn btn-primary" href="${ctx}/tasks?action=new">+ Thêm công việc</a>
</div>

<div class="grid grid-4" style="margin-bottom:20px">
    <div class="stat"><div class="num">${counts.TOTAL}</div><div class="lbl">Tổng công việc</div></div>
    <div class="stat"><div class="num">${counts.IN_PROGRESS}</div><div class="lbl">Đang làm</div></div>
    <div class="stat"><div class="num" style="color:var(--ok)">${counts.DONE}</div><div class="lbl">Hoàn thành</div></div>
    <div class="stat"><div class="num" style="color:var(--bad)">${counts.OVERDUE}</div><div class="lbl">Quá hạn</div></div>
</div>

<c:if test="${not me.premium}">
    <div class="card" style="background:var(--gold-soft);border-color:#f2dfae">
        <div class="row" style="align-items:center;justify-content:space-between">
            <div style="flex:1;min-width:240px">
                <h3>Bạn đang dùng gói Free</h3>
                <div class="small muted" style="margin-bottom:8px">
                    Công việc: ${counts.TOTAL}/${maxTasks} &nbsp;·&nbsp; Danh mục: ${fn:length(categories)}/${maxCategories}
                </div>
                <div class="progress warn"><div style="width:${counts.TOTAL >= maxTasks ? 100 : counts.TOTAL * 100 / maxTasks}%"></div></div>
            </div>
            <a class="btn btn-gold" href="${ctx}/premium">Nâng cấp Premium</a>
        </div>
    </div>
</c:if>

<div class="grid grid-2">
    <div class="card">
        <h2>Sắp đến hạn (7 ngày)</h2>
        <c:choose>
            <c:when test="${empty upcoming}">
                <div class="empty">Không có công việc nào sắp đến hạn.</div>
            </c:when>
            <c:otherwise>
                <table>
                    <c:forEach var="t" items="${upcoming}">
                        <tr>
                            <td>
                                <div class="task-title"><c:out value="${t.title}"/></div>
                                <c:if test="${not empty t.categoryName}">
                                    <span class="small muted"><span class="dot" style="background:${t.categoryColor}"></span><c:out value="${t.categoryName}"/></span>
                                </c:if>
                            </td>
                            <td class="${t.overdue ? 'overdue' : ''}" style="white-space:nowrap">
                                ${t.dueDateText}<c:if test="${t.overdue}"> (quá hạn)</c:if>
                            </td>
                            <td><span class="badge badge-${t.priority}">${t.priorityLabel}</span></td>
                        </tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <h2>Tiến độ theo danh mục</h2>
        <c:choose>
            <c:when test="${empty categories}">
                <div class="empty">Chưa có danh mục. <a href="${ctx}/categories">Tạo danh mục</a></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="cat" items="${categories}">
                    <div style="margin-bottom:14px">
                        <div class="row" style="justify-content:space-between;margin-bottom:4px">
                            <a href="${ctx}/tasks?category=${cat.id}"><span class="dot" style="background:${cat.color}"></span><c:out value="${cat.name}"/></a>
                            <span class="small muted">${cat.doneCount}/${cat.taskCount}</span>
                        </div>
                        <div class="progress"><div style="width:${cat.donePercent}%;background:${cat.color}"></div></div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
