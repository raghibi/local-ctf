<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <!-- Page Header -->
        <div class="page-header" style="border-color:rgba(0,212,255,0.25);">
            <div>
                <h1>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                        style="color:var(--accent);">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                        <circle cx="9" cy="7" r="4" />
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                    </svg>
                    Mon Équipe
                </h1>
                <p class="mono">Créez ou rejoignez une équipe pour participer ensemble aux challenges.</p>
            </div>
            <c:choose>
                <c:when test="${not empty myTeam}">
                    <span class="badge badge-green" style="animation:pulse 2s infinite;">${myTeam.name}</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-default">Sans équipe</span>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Alerts -->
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

        <!-- === MY TEAM PANEL (if in a team) === -->
        <c:if test="${not empty myTeam}">
            <div class="card mb-6" style="border-color:rgba(0,212,255,0.3); overflow:hidden;">
                <div class="card-header" style="background:rgba(0,212,255,0.06); border-color:rgba(0,212,255,0.15);">
                    <span class="section-title" style="border:none; padding:0; margin:0; color:var(--accent);">
                        <svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                            <circle cx="9" cy="7" r="4" />
                            <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                            <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                        </svg>
                        ${myTeam.name}
                    </span>
                    <span class="mono accent fw-bold" style="font-size:1.1rem;">${myTeam.score} XP</span>
                </div>
                <!-- Competition Banner -->
                <c:if test="${not empty activeComp}">
                    <div
                        style="padding:16px 20px; border-bottom:1px solid rgba(0,212,255,0.15); background:rgba(0,0,0,0.2);">
                        <div class="flex items-center gap-3">
                            <c:choose>
                                <c:when test="${isEnrolled}">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                        fill="none" stroke="var(--success)" stroke-width="2" stroke-linecap="round"
                                        stroke-linejoin="round">
                                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                        <polyline points="22 4 12 14.01 9 11.01" />
                                    </svg>
                                    <div>
                                        <p class="bright fw-bold">Active: ${activeComp.name}</p>
                                        <p class="mono muted text-xs">${myTeamSolves.size()} challenge(s) compromis par
                                            l'équipe</p>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/competition"
                                        class="btn btn-primary btn-sm ml-auto">Voir les challenges</a>
                                </c:when>
                                <c:otherwise>
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                        fill="none" stroke="#ffaa00" stroke-width="2" stroke-linecap="round"
                                        stroke-linejoin="round">
                                        <circle cx="12" cy="12" r="10" />
                                        <line x1="12" y1="8" x2="12" y2="12" />
                                        <line x1="12" y1="16" x2="12.01" y2="16" />
                                    </svg>
                                    <div>
                                        <p class="fw-bold" style="color:#ffaa00;">${activeComp.name} (Non inscrit)</p>
                                        <p class="mono muted text-xs">Veuillez contacter l'administrateur pour vous
                                            inscrire.</p>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:if>
                <div class="card-body">
                    <p class="muted mono text-xs" style="margin-bottom:16px;">
                        ${myTeam.members.size()} membre(s)
                    </p>
                    <table class="htb-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Opérateur</th>
                                <th>Score</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${myTeam.members}" varStatus="st">
                                <tr>
                                    <td class="mono muted">${st.index + 1}</td>
                                    <td class="bright fw-600">
                                        ${m.username}
                                        <c:if test="${m.id == sessionScope.user.id}">
                                            <span class="badge badge-green"
                                                style="font-size:10px; margin-left:6px;">vous</span>
                                        </c:if>
                                    </td>
                                    <td class="mono accent fw-bold">${m.score}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>

                    <!-- Leave team -->
                    <form action="${pageContext.request.contextPath}/leave-team" method="post" style="margin-top:20px;">
                        <button type="submit" onclick="return confirm('Quitter l\'équipe « ${myTeam.name} » ?')"
                            class="btn btn-danger btn-sm">
                            <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
                                <polyline points="16 17 21 12 16 7" />
                                <line x1="21" y1="12" x2="9" y2="12" />
                            </svg>
                            Quitter l'équipe
                        </button>
                    </form>
                </div>
            </div>
        </c:if>

        <!-- === NO TEAM: CREATE / JOIN === -->
        <c:if test="${empty myTeam}">
            <div class="flex gap-6" style="align-items:flex-start; flex-wrap:wrap;">

                <!-- Create team -->
                <div style="flex:1; min-width:260px; max-width:360px;">
                    <div class="card" style="border-color:rgba(0,212,255,0.25); overflow:hidden;">
                        <div class="card-header" style="border-color:rgba(0,212,255,0.15);">
                            <span class="section-title" style="border:none; padding:0; margin:0; color:var(--accent);">
                                <svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24"
                                    fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                    stroke-linejoin="round">
                                    <line x1="12" y1="5" x2="12" y2="19" />
                                    <line x1="5" y1="12" x2="19" y2="12" />
                                </svg>
                                Créer une équipe
                            </span>
                        </div>
                        <div class="card-body">
                            <form action="${pageContext.request.contextPath}/team" method="post">
                                <input type="hidden" name="action" value="create">
                                <div class="form-group">
                                    <label class="form-label">Nom de l'équipe *</label>
                                    <input type="text" name="teamName" required class="form-input no-icon"
                                        placeholder="Ex: 0x41414141"
                                        style="border-color:rgba(0,212,255,0.3); background:rgba(0,212,255,0.05);">
                                </div>
                                <button type="submit" class="btn btn-full"
                                    style="background:var(--accent); color:#000; border-color:var(--accent); font-family:var(--font-mono);">
                                    + CRÉER L'ÉQUIPE
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- Join existing team -->
                <div style="flex:2; min-width:280px;">
                    <div class="card" style="overflow:hidden;">
                        <div class="card-header">
                            <span class="section-title" style="border:none; padding:0; margin:0;">
                                Équipes disponibles (${allTeams.size()})
                            </span>
                        </div>
                        <c:choose>
                            <c:when test="${empty allTeams}">
                                <div class="empty-state" style="padding:32px;">
                                    <p>Aucune équipe n'a encore été créée.</p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="overflow-x-auto">
                                    <table class="htb-table">
                                        <thead>
                                            <tr>
                                                <th>Équipe</th>
                                                <th>Membres</th>
                                                <th>Score</th>
                                                <th>Action</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="t" items="${allTeams}">
                                                <tr>
                                                    <td class="bright fw-600">${t.name}</td>
                                                    <td class="mono muted">${t.members.size()}</td>
                                                    <td class="mono accent fw-bold">${t.score}</td>
                                                    <td>
                                                        <form action="${pageContext.request.contextPath}/team"
                                                            method="post" style="display:inline;">
                                                            <input type="hidden" name="action" value="join">
                                                            <input type="hidden" name="teamId" value="${t.id}">
                                                            <button type="submit"
                                                                onclick="return confirm('Rejoindre l\'équipe « ${t.name} » ?')"
                                                                class="btn btn-primary btn-sm">
                                                                Rejoindre
                                                            </button>
                                                        </form>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

            </div>
        </c:if>

        <jsp:include page="footer.jsp" />