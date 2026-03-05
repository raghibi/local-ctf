<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <!-- No active competition -->
        <c:if test="${noCompetition}">
            <div class="page-header">
                <div>
                    <h1>Compétition</h1>
                    <p class="mono">Aucune compétition active pour le moment.</p>
                </div>
            </div>
            <div class="empty-state" style="padding:40px; margin-bottom: 24px;">
                <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none"
                    stroke="var(--bg-accent)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                    style="margin:0 auto 20px;">
                    <circle cx="12" cy="12" r="10" />
                    <line x1="12" y1="8" x2="12" y2="12" />
                    <line x1="12" y1="16" x2="12.01" y2="16" />
                </svg>
                <h3>Pas de compétition active</h3>
                <p>L'administrateur n'a pas encore lancé de compétition ou la compétition est terminée.</p>
            </div>

            <c:if test="${not empty history}">
                <div class="card" style="border-color:rgba(0,212,255,0.2);">
                    <div class="card-header" style="background:rgba(0,212,255,0.05); border-color:rgba(0,212,255,0.1);">
                        <span class="section-title" style="border:none; padding:0; margin:0; color:var(--accent);">
                            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
                                <line x1="16" y1="2" x2="16" y2="6" />
                                <line x1="8" y1="2" x2="8" y2="6" />
                                <line x1="3" y1="10" x2="21" y2="10" />
                            </svg>
                            Historique des Compétitions
                        </span>
                    </div>
                    <div class="card-body">
                        <table class="htb-table">
                            <thead>
                                <tr>
                                    <th>Nom</th>
                                    <th>Statut</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="comp" items="${history}">
                                    <tr>
                                        <td class="fw-bold">${comp.name}</td>
                                        <td>
                                            <span class="badge badge-red">Terminée</span>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/competition?id=${comp.id}"
                                                class="btn btn-primary btn-sm">
                                                Voir les résultats
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:if>
        </c:if>

        <!-- Active competition -->
        <c:if test="${not empty competition}">

            <!-- Page Header + Countdown -->
            <div class="page-header" style="border-color:rgba(0,255,136,0.3); flex-wrap:wrap; gap:16px;">
                <div>
                    <h1>
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                            style="color:var(--success);">
                            <polygon
                                points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
                        </svg>
                        ${competition.name}
                        <c:if test="${!competition.active}">
                            <span class="badge badge-red ml-2"
                                style="font-size: 0.5em; vertical-align: middle;">Terminée</span>
                        </c:if>
                    </h1>
                    <p class="mono">
                        <c:choose>
                            <c:when test="${competition.active}">Compétition en cours — soumettez vos flags avec votre
                                équipe.</c:when>
                            <c:otherwise>Les résultats de cette compétition sont définitifs et archivés.</c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <c:if test="${competition.active}">
                    <div style="text-align:center;">
                        <p class="mono muted text-xs" style="margin-bottom:4px;">TEMPS RESTANT</p>
                        <div id="countdown"
                            style="font-family:var(--font-mono); font-size:1.8rem; font-weight:700; color:var(--accent); letter-spacing:2px;">
                            --:--:--
                        </div>
                    </div>
                </c:if>
            </div>

            <!-- Alerts -->
            <c:if test="${not empty sessionScope.errorMsg}">
                <div class="alert alert-danger">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10" />
                        <line x1="15" y1="9" x2="9" y2="15" />
                        <line x1="9" y1="9" x2="15" y2="15" />
                    </svg>
                    <span>${sessionScope.errorMsg}</span>
                </div>
                <c:remove var="errorMsg" scope="session" />
            </c:if>
            <c:if test="${not empty sessionScope.successMsg}">
                <div class="alert alert-success">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="20 6 9 17 4 12" />
                    </svg>
                    <span>${sessionScope.successMsg}</span>
                </div>
                <c:remove var="successMsg" scope="session" />
            </c:if>

            <!-- Team status bar -->
            <c:choose>
                <c:when test="${empty myTeam}">
                    <div class="alert"
                        style="background:rgba(255,170,0,0.1); border-color:rgba(255,170,0,0.3); color:#ffaa00;">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path
                                d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
                            <line x1="12" y1="9" x2="12" y2="13" />
                            <line x1="12" y1="17" x2="12.01" y2="17" />
                        </svg>
                        <span>Vous n'êtes dans aucune équipe. <a href="${pageContext.request.contextPath}/team"
                                style="color:#ffaa00; text-decoration:underline;">Rejoignez ou créez une équipe</a> pour
                            participer au classement.</span>
                    </div>
                </c:when>
                <c:when test="${not enrolled}">
                    <div class="alert"
                        style="background:rgba(255,170,0,0.1); border-color:rgba(255,170,0,0.3); color:#ffaa00; display:flex; justify-content:space-between; align-items:center;">
                        <div style="display:flex; align-items:center; gap:8px;">
                            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10" />
                                <line x1="12" y1="8" x2="12" y2="12" />
                                <line x1="12" y1="16" x2="12.01" y2="16" />
                            </svg>
                            <span>Votre équipe <strong>${myTeam.name}</strong> n'est pas inscrite à cette compétition.
                                Veuillez contacter l'administrateur.</span>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-success">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <polyline points="20 6 9 17 4 12" />
                        </svg>
                        <span>Votre équipe <strong>${myTeam.name}</strong> participe à cette compétition. Bonne chance
                            !</span>
                    </div>
                </c:otherwise>
            </c:choose>

            <!-- Two-column layout: challenges + ranking -->
            <div class="flex gap-6" style="align-items:flex-start; flex-wrap:wrap; margin-top:24px;">

                <!-- Challenges Grid -->
                <div style="flex:2; min-width:300px;">
                    <h2 class="section-title" style="margin-bottom:20px;">
                        <svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z" />
                            <line x1="4" y1="22" x2="4" y2="15" />
                        </svg>
                        Challenges (${competition.challenges.size()})
                    </h2>

                    <c:if test="${empty competition.challenges}">
                        <div class="empty-state" style="padding:40px;">
                            <p>Aucun challenge assigné à cette compétition.</p>
                        </div>
                    </c:if>

                    <div class="challenge-grid">
                        <c:forEach var="ch" items="${competition.challenges}">
                            <c:set var="isSolved" value="false" />
                            <c:forEach var="sid" items="${solvedIds}">
                                <c:if test="${sid == ch.id}">
                                    <c:set var="isSolved" value="true" />
                                </c:if>
                            </c:forEach>

                            <div class="challenge-card ${isSolved ? 'solved' : ''}">
                                <div class="challenge-card-top">
                                    <span
                                        class="badge difficulty-${ch.difficulty.toString().toLowerCase()}">${ch.category}</span>
                                    <span class="pts-display ${isSolved ? 'solved' : 'unsolved'}">
                                        <c:if test="${isSolved}">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13"
                                                viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"
                                                stroke-linecap="round" stroke-linejoin="round">
                                                <polyline points="20 6 9 17 4 12" />
                                            </svg>
                                        </c:if>
                                        ${ch.points} pts
                                    </span>
                                </div>
                                <div class="challenge-card-body">
                                    <h3>${ch.title}</h3>
                                    <p>${ch.description}</p>
                                    <p class="mono muted text-xs" style="margin-top:8px;">
                                        ${ch.solveCount} résolution(s)
                                    </p>
                                    <div class="mt-auto">
                                        <c:choose>
                                            <c:when test="${isSolved}">
                                                <div class="pwned-banner">
                                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                                                        fill="none" stroke="currentColor" stroke-width="2.5"
                                                        stroke-linecap="round" stroke-linejoin="round">
                                                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                                        <polyline points="22 4 12 14.01 9 11.01" />
                                                    </svg>
                                                    COMPROMIS
                                                </div>
                                            </c:when>
                                            <c:when test="${!competition.active}">
                                                <div class="pwned-banner"
                                                    style="background: rgba(255,255,255,0.05); color: #888;">
                                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                                                        fill="none" stroke="currentColor" stroke-width="2"
                                                        stroke-linecap="round" stroke-linejoin="round" width="16"
                                                        height="16">
                                                        <circle cx="12" cy="12" r="10" />
                                                        <line x1="12" y1="8" x2="12" y2="12" />
                                                        <line x1="12" y1="16" x2="12.01" y2="16" />
                                                    </svg>
                                                    TERMINE
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <form action="${pageContext.request.contextPath}/submit" method="post">
                                                    <input type="hidden" name="challengeId" value="${ch.id}">
                                                    <div class="flag-row">
                                                        <input type="text" name="flag" placeholder="CTF{...}" required
                                                            autocomplete="off" class="form-input no-icon"
                                                            style="flex:1;">
                                                        <button type="submit" class="btn btn-primary"
                                                            style="border-radius:0 var(--radius) var(--radius) 0;">
                                                            <svg xmlns="http://www.w3.org/2000/svg" width="14"
                                                                height="14" viewBox="0 0 24 24" fill="none"
                                                                stroke="currentColor" stroke-width="2.5"
                                                                stroke-linecap="round" stroke-linejoin="round">
                                                                <line x1="22" y1="2" x2="11" y2="13" />
                                                                <polygon points="22 2 15 22 11 13 2 9 22 2" />
                                                            </svg>
                                                        </button>
                                                    </div>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>

                <!-- Team Ranking Sidebar -->
                <div style="flex:1; min-width:260px; max-width:340px;">
                    <div class="card" style="overflow:hidden; position:sticky; top:90px;">
                        <div class="card-header">
                            <span class="section-title" style="border:none; padding:0; margin:0; color:var(--success);">
                                <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24"
                                    fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                    stroke-linejoin="round">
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
                                        <th style="width:40px;">#</th>
                                        <th>Équipe</th>
                                        <th style="text-align:right;">Score</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="t" items="${teamRanking}" varStatus="st">
                                        <c:set var="isMyTeam" value="${not empty myTeam && t.id == myTeam.id}" />
                                        <tr class="${isMyTeam ? 'row-current' : ''}">
                                            <td
                                                class="mono fw-bold ${st.index == 0 ? 'rank-1' : st.index == 1 ? 'rank-2' : st.index == 2 ? 'rank-3' : 'muted'}">
                                                #${st.index + 1}</td>
                                            <td>
                                                <span class="bright fw-600">${t.name}</span>
                                                <c:if test="${isMyTeam}">
                                                    <span class="badge badge-green"
                                                        style="font-size:9px; margin-left:4px;">vous</span>
                                                </c:if>
                                            </td>
                                            <td style="text-align:right;" class="mono accent fw-bold">${t.score}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty teamRanking}">
                                        <tr>
                                            <td colspan="3" style="text-align:center; padding:20px;"
                                                class="muted mono text-xs">Aucune équipe inscrite</td>
                                        </tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

        </c:if>

        <script>
            (function () {
                var endMs = <c:out value="${not empty competition ? competition.millisRemaining : 0}" />;
                if (endMs <= 0) {
                    var el = document.getElementById('countdown');
                    if (el) el.textContent = 'Terminée';
                    return;
                }
                var deadline = Date.now() + endMs;
                function tick() {
                    var rem = deadline - Date.now();
                    var el = document.getElementById('countdown');
                    if (!el) return;
                    if (rem <= 0) { el.textContent = 'Terminée'; el.style.color = 'var(--danger)'; return; }
                    var h = Math.floor(rem / 3600000);
                    var m = Math.floor((rem % 3600000) / 60000);
                    var s = Math.floor((rem % 60000) / 1000);
                    el.textContent = String(h).padStart(2, '0') + ':' + String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
                    if (rem < 300000) el.style.color = 'var(--danger)'; // red when < 5min
                    setTimeout(tick, 1000);
                }
                tick();
            })();
        </script>

        <jsp:include page="footer.jsp" />