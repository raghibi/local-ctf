<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
            <jsp:include page="../header.jsp" />

            <!-- Page Header -->
            <div class="page-header" style="border-color:rgba(168,85,247,0.25);">
                <div>
                    <h1 style="color:var(--purple);">
                        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="2" y="3" width="20" height="14" rx="2" ry="2" />
                            <line x1="8" y1="21" x2="16" y2="21" />
                            <line x1="12" y1="17" x2="12" y2="21" />
                        </svg>
                        Gestion des Compétitions
                    </h1>
                    <p class="mono">Créez, activez et gérez les compétitions CTF.</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin" class="btn btn-ghost btn-sm">← Admin</a>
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

            <!-- Layout -->
            <div class="flex gap-6" style="align-items:flex-start; flex-wrap:wrap;">

                <!-- LEFT: Create form -->
                <div style="flex:1; min-width:280px; max-width:370px;">
                    <div class="card" style="border-color:rgba(168,85,247,0.25); overflow:hidden;">
                        <div class="card-header" style="border-color:rgba(168,85,247,0.15);">
                            <span class="section-title" style="border:none; padding:0; margin:0; color:var(--purple);">
                                + Nouvelle Compétition
                            </span>
                        </div>
                        <div class="card-body">
                            <form action="${pageContext.request.contextPath}/admin/competition" method="post">
                                <input type="hidden" name="action" value="create">
                                <div class="form-group">
                                    <label class="form-label">Nom *</label>
                                    <input type="text" name="name" required class="form-input no-icon"
                                        placeholder="CTF Nationale 2026">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Début</label>
                                    <input type="datetime-local" name="startTime" class="form-input no-icon">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Fin</label>
                                    <input type="datetime-local" name="endTime" class="form-input no-icon">
                                </div>
                                <button type="submit" class="btn btn-full"
                                    style="background:var(--purple); color:#fff; border-color:var(--purple); font-family:var(--font-mono);">
                                    CRÉER LA COMPÉTITION
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- RIGHT: Competition list -->
                <div style="flex:2; min-width:320px;">
                    <c:forEach var="comp" items="${competitions}">
                        <div class="card mb-6"
                            style="overflow:hidden; border-color:${comp.active ? 'rgba(0,255,136,0.3)' : 'rgba(255,255,255,0.07)'};">
                            <div class="card-header"
                                style="background:${comp.active ? 'rgba(0,255,136,0.05)' : 'transparent'};">
                                <div>
                                    <span class="bright fw-bold">${comp.name}</span>
                                    <span class="mono muted text-xs" style="margin-left:8px;">#${comp.id}</span>
                                </div>
                                <div class="flex gap-2" style="align-items:center;">
                                    <c:choose>
                                        <c:when test="${comp.active}">
                                            <span class="badge badge-green"
                                                style="animation:pulse 2s infinite;">ACTIVE</span>
                                            <form action="${pageContext.request.contextPath}/admin/competition"
                                                method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="deactivate">
                                                <input type="hidden" name="id" value="${comp.id}">
                                                <button type="submit" class="btn btn-ghost btn-sm">Désactiver</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-default">INACTIVE</span>
                                            <form action="${pageContext.request.contextPath}/admin/competition"
                                                method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="activate">
                                                <input type="hidden" name="id" value="${comp.id}">
                                                <button type="submit" class="btn btn-primary btn-sm">Activer</button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                    <form action="${pageContext.request.contextPath}/admin/competition" method="post"
                                        style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${comp.id}">
                                        <button type="submit" onclick="return confirm('Supprimer « ${comp.name} » ?')"
                                            class="btn btn-danger btn-sm">✕</button>
                                    </form>
                                </div>
                            </div>
                            <div class="card-body">
                                <p class="mono muted text-xs" style="margin-bottom:12px;">
                                    <c:if test="${not empty comp.startTime}">Début:
                                        <fmt:formatDate value="${comp.startTime}" pattern="dd/MM/yyyy HH:mm" />
                                    </c:if>
                                    <c:if test="${not empty comp.endTime}"> — Fin:
                                        <fmt:formatDate value="${comp.endTime}" pattern="dd/MM/yyyy HH:mm" />
                                    </c:if>
                                </p>

                                <!-- Assign Challenge -->
                                <div class="flex gap-3" style="margin-bottom:16px; flex-wrap:wrap;">
                                    <form action="${pageContext.request.contextPath}/admin/competition" method="post"
                                        class="flex gap-2" style="flex:1; min-width:200px;">
                                        <input type="hidden" name="action" value="assignChallenge">
                                        <input type="hidden" name="compId" value="${comp.id}">
                                        <select name="challengeId" class="form-input no-icon"
                                            style="flex:1; padding:6px 10px; font-size:0.8rem;">
                                            <option value="">— Assigner un challenge —</option>
                                            <c:forEach var="ch" items="${allChallenges}">
                                                <c:if test="${ch.competitionId == null}">
                                                    <option value="${ch.id}">[${ch.category}] ${ch.title}</option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                        <button type="submit" class="btn btn-primary btn-sm">+</button>
                                    </form>
                                </div>

                                <!-- Challenges in this competition -->
                                <c:if test="${not empty comp.challenges}">
                                    <p class="mono text-xs" style="color:var(--accent); margin-bottom:8px;">Challenges
                                        (${comp.challenges.size()})</p>
                                    <div style="display:flex; flex-wrap:wrap; gap:6px; margin-bottom:12px;">
                                        <c:forEach var="ch" items="${comp.challenges}">
                                            <div
                                                style="display:flex; align-items:center; gap:4px; background:rgba(0,212,255,0.08); border:1px solid rgba(0,212,255,0.2); border-radius:6px; padding:4px 8px; font-size:0.78rem;">
                                                <span class="mono accent">${ch.title}</span>
                                                <span class="muted">(${ch.points}pts)</span>
                                                <form action="${pageContext.request.contextPath}/admin/competition"
                                                    method="post" style="display:inline; margin:0;">
                                                    <input type="hidden" name="action" value="unassignChallenge">
                                                    <input type="hidden" name="challengeId" value="${ch.id}">
                                                    <button type="submit"
                                                        style="background:none; border:none; color:var(--danger); cursor:pointer; padding:0 2px; font-size:0.85rem;"
                                                        title="Retirer">✕</button>
                                                </form>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:if>

                                <!-- Enroll team -->
                                <form action="${pageContext.request.contextPath}/admin/competition" method="post"
                                    class="flex gap-2" style="margin-bottom:10px;">
                                    <input type="hidden" name="action" value="enrollTeam">
                                    <input type="hidden" name="compId" value="${comp.id}">
                                    <select name="teamId" class="form-input no-icon"
                                        style="flex:1; padding:6px 10px; font-size:0.8rem;">
                                        <option value="">— Inscrire une équipe —</option>
                                        <c:forEach var="t" items="${allTeams}">
                                            <option value="${t.id}">${t.name}</option>
                                        </c:forEach>
                                    </select>
                                    <button type="submit" class="btn btn-primary btn-sm">+</button>
                                </form>

                                <!-- Enrolled teams -->
                                <c:if test="${not empty comp.participatingTeams}">
                                    <p class="mono text-xs" style="color:var(--purple); margin-bottom:6px;">Équipes
                                        inscrites (${comp.participatingTeams.size()})</p>
                                    <div style="display:flex; flex-wrap:wrap; gap:6px;">
                                        <c:forEach var="t" items="${comp.participatingTeams}">
                                            <div
                                                style="display:flex; align-items:center; gap:4px; background:rgba(168,85,247,0.08); border:1px solid rgba(168,85,247,0.2); border-radius:6px; padding:4px 8px; font-size:0.78rem;">
                                                <span style="color:var(--purple);">${t.name}</span>
                                                <form action="${pageContext.request.contextPath}/admin/competition"
                                                    method="post" style="display:inline; margin:0;">
                                                    <input type="hidden" name="action" value="unenrollTeam">
                                                    <input type="hidden" name="compId" value="${comp.id}">
                                                    <input type="hidden" name="teamId" value="${t.id}">
                                                    <button type="submit"
                                                        style="background:none; border:none; color:var(--danger); cursor:pointer; padding:0 2px; font-size:0.85rem;">✕</button>
                                                </form>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>

                    <c:if test="${empty competitions}">
                        <div class="empty-state" style="padding:48px;">
                            <h3>Aucune compétition</h3>
                            <p>Créez votre première compétition avec le formulaire.</p>
                        </div>
                    </c:if>
                </div>
            </div>

            <jsp:include page="../footer.jsp" />