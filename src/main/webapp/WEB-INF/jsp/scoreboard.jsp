<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <!-- Page Header -->
        <div class="page-header">
            <div>
                <h1>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" />
                        <path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" />
                        <path d="M4 22h16" />
                        <path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22" />
                        <path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22" />
                        <path d="M18 2H6v7a6 6 0 0 0 12 0V2z" />
                    </svg>
                    Hall of Fame
                </h1>
                <p class="mono">Classement global des hackers de l'instance.</p>
            </div>
        </div>

        <!-- Individual Scoreboard -->
        <div class="card mb-6" style="overflow:hidden;">
            <div class="card-header">
                <span class="section-title" style="border:none; padding:0; margin:0;">Opérateurs</span>
            </div>
            <div class="overflow-x-auto">
                <table class="htb-table">
                    <thead>
                        <tr>
                            <th style="width:80px; text-align:center;">Rang</th>
                            <th>Opérateur</th>
                            <th style="text-align:right; width:120px;">Réputation</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="u" items="${topUsers}" varStatus="st">
                            <c:set var="isCurrent" value="${u.username == sessionScope.user.username}" />
                            <tr class="${isCurrent ? 'row-current' : ''}">
                                <td style="text-align:center;">
                                    <span
                                        class="mono fw-bold ${st.index == 0 ? 'rank-1' : st.index == 1 ? 'rank-2' : st.index == 2 ? 'rank-3' : 'rank-other'}">
                                        <c:if test="${st.index < 3}">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                                viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                                stroke-linecap="round" stroke-linejoin="round"
                                                style="display:inline; vertical-align:middle; margin-right:2px;">
                                                <circle cx="12" cy="8" r="6" />
                                                <path d="M15.477 12.89L17 22l-5-3-5 3 1.523-9.11" />
                                            </svg>
                                        </c:if>
                                        #${st.index + 1}
                                    </span>
                                </td>
                                <td>
                                    <div class="flex items-center gap-3">
                                        <div class="avatar">
                                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                                                <circle cx="12" cy="7" r="4" />
                                            </svg>
                                        </div>
                                        <div>
                                            <span class="bright fw-bold" style="font-size:0.95rem;">${u.username}</span>
                                            <c:if test="${isCurrent}">
                                                <span class="badge badge-green" style="margin-left:8px;">Vous</span>
                                            </c:if>
                                        </div>
                                    </div>
                                </td>
                                <td style="text-align:right;">
                                    <span class="mono fw-bold ${st.index < 3 ? 'bright' : ''}" style="font-size:1rem;">
                                        ${u.score}
                                    </span>
                                    <span class="mono accent text-xs" style="margin-left:4px;">pts</span>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty topUsers}">
                            <tr>
                                <td colspan="3">
                                    <div class="empty-state">
                                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                            stroke-linejoin="round">
                                            <circle cx="12" cy="12" r="10" />
                                            <line x1="8" y1="12" x2="16" y2="12" />
                                        </svg>
                                        <h3>Le classement est vide.</h3>
                                        <p>Soyez le premier à hacker le système.</p>
                                    </div>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Team Scoreboard -->
        <div class="card" style="overflow:hidden;">
            <div class="card-header">
                <span class="section-title" style="border:none; padding:0; margin:0;">
                    <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                        <circle cx="9" cy="7" r="4" />
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                    </svg>
                    Classement Équipes
                </span>
            </div>
            <div class="overflow-x-auto">
                <table class="htb-table">
                    <thead>
                        <tr>
                            <th style="width:80px; text-align:center;">Rang</th>
                            <th>Équipe</th>
                            <th>Membres</th>
                            <th style="text-align:right; width:120px;">Score</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="t" items="${topTeams}" varStatus="st">
                            <c:set var="isMyTeam" value="${t.id == sessionScope.user.teamId}" />
                            <tr class="${isMyTeam ? 'row-current' : ''}">
                                <td style="text-align:center;">
                                    <span
                                        class="mono fw-bold ${st.index == 0 ? 'rank-1' : st.index == 1 ? 'rank-2' : st.index == 2 ? 'rank-3' : 'rank-other'}">
                                        #${st.index + 1}
                                    </span>
                                </td>
                                <td>
                                    <span class="bright fw-bold">${t.name}</span>
                                    <c:if test="${isMyTeam}">
                                        <span class="badge badge-green" style="margin-left:8px;">Votre équipe</span>
                                    </c:if>
                                </td>
                                <td class="mono muted">${t.members.size()} op.</td>
                                <td style="text-align:right;">
                                    <span class="mono fw-bold ${st.index < 3 ? 'bright' : ''}" style="font-size:1rem;">
                                        ${t.score}
                                    </span>
                                    <span class="mono accent text-xs" style="margin-left:4px;">pts</span>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty topTeams}">
                            <tr>
                                <td colspan="4">
                                    <div class="empty-state">
                                        <p>Aucune équipe n'a encore été formée.</p>
                                    </div>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <jsp:include page="footer.jsp" />