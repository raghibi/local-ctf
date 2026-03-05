<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <!-- Page Header -->
        <div class="page-header">
            <div>
                <h1>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect x="3" y="3" width="7" height="7" />
                        <rect x="14" y="3" width="7" height="7" />
                        <rect x="14" y="14" width="7" height="7" />
                        <rect x="3" y="14" width="7" height="7" />
                    </svg>
                    Tableau de Bord
                </h1>
                <p class="mono">
                    Terminal session active:
                    <span class="accent">@
                        <c:out value="${sessionScope.user.username}" />
                    </span>
                </p>
            </div>
            <span class="status-pill">
                <span class="dot"></span>
                Système Opérationnel
            </span>
        </div>

        <!-- Active Competition Banner -->
        <c:if test="${not empty activeComp}">
            <div class="alert alert-success"
                style="margin-bottom:28px; display:flex; justify-content:space-between; align-items:center;">
                <div style="display:flex; align-items:center; gap:8px;">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polygon
                            points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
                    </svg>
                    <span>
                        <strong>Compétition en cours :</strong> ${activeComp.name}
                    </span>
                </div>
                <a href="${pageContext.request.contextPath}/competition" class="btn btn-primary btn-sm">Accéder</a>
            </div>
        </c:if>

        <!-- Stats Row -->
        <div class="grid grid-3" style="margin-bottom:28px;">

            <!-- Score -->
            <div class="stat-card accent-green">
                <div>
                    <p class="stat-label">Score Total</p>
                    <p class="stat-value accent">
                        <c:out value="${score}" />
                    </p>
                    <p class="stat-sub accent mono">Points XP cumulés</p>
                </div>
                <div class="stat-icon green">
                    <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2" />
                    </svg>
                </div>
            </div>

            <!-- Solved -->
            <div class="stat-card accent-blue">
                <div>
                    <p class="stat-label">Défis Hackés</p>
                    <p class="stat-value" style="color:var(--info);">
                        <c:out value="${solvedCount}" />
                    </p>
                    <p class="stat-sub mono" style="color:var(--info);">Vulnérabilités exploitées</p>
                </div>
                <div class="stat-icon blue">
                    <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10" />
                        <circle cx="12" cy="12" r="3" />
                        <line x1="12" y1="2" x2="12" y2="5" />
                        <line x1="12" y1="19" x2="12" y2="22" />
                        <line x1="2" y1="12" x2="5" y2="12" />
                        <line x1="19" y1="12" x2="22" y2="12" />
                    </svg>
                </div>
            </div>

            <!-- Profile -->
            <div class="stat-card accent-purple">
                <div class="flex items-center gap-3" style="margin-bottom:16px;">
                    <div class="avatar lg">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                            <circle cx="12" cy="7" r="4" />
                        </svg>
                    </div>
                    <div>
                        <p class="bright fw-bold" style="font-size:1rem;">
                            <c:out value="${sessionScope.user.username}" />
                        </p>
                        <div class="flex gap-2 mt-1">
                            <span class="badge ${sessionScope.user.role == 'ADMIN' ? 'badge-purple' : 'badge-default'}">
                                <c:out value="${sessionScope.user.role}" />
                            </span>
                            <span class="mono muted text-xs">ID #${sessionScope.user.id}</span>
                        </div>
                    </div>
                </div>
                <a href="${pageContext.request.contextPath}/challenges" class="btn btn-outline btn-sm btn-full">
                    <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="4 17 10 11 4 5" />
                        <line x1="12" y1="19" x2="20" y2="19" />
                    </svg>
                    Lancer un défi
                </a>
            </div>

        </div>

        <!-- Activity Log -->
        <div class="card">
            <div class="card-header">
                <span class="section-title" style="border:none; padding:0; margin:0;">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="22 12 18 12 15 21 9 3 6 12 2 12" />
                    </svg>
                    Journal d'activité système
                </span>
            </div>
            <div class="card-body" style="max-height:340px; overflow-y:auto;">
                <c:choose>
                    <c:when test="${empty history}">
                        <div class="empty-state">
                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10" />
                                <line x1="12" y1="8" x2="12" y2="12" />
                                <line x1="12" y1="16" x2="12.01" y2="16" />
                            </svg>
                            <h3>Journal immaculé</h3>
                            <p>Aucune tentative enregistrée.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="h" items="${history}">
                            <div class="activity-row">
                                <div class="flex items-center gap-3">
                                    <div class="activity-icon ${h.correct ? 'ok' : 'err'}">
                                        <c:choose>
                                            <c:when test="${h.correct}">
                                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                    stroke-linejoin="round">
                                                    <polyline points="20 6 9 17 4 12" />
                                                </svg>
                                            </c:when>
                                            <c:otherwise>
                                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                                    stroke-linejoin="round">
                                                    <line x1="18" y1="6" x2="6" y2="18" />
                                                    <line x1="6" y1="6" x2="18" y2="18" />
                                                </svg>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div>
                                        <p class="bright fw-600 text-sm">
                                            <c:out value="${h.challengeTitle}" />
                                        </p>
                                        <p class="activity-meta mt-1">
                                            ${h.correct ? 'Flag accepté' : 'Tentative incorrecte'}
                                        </p>
                                    </div>
                                </div>
                                <span class="mono muted text-xs">
                                    <c:out value="${h.submittedAt}" />
                                </span>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <jsp:include page="footer.jsp" />