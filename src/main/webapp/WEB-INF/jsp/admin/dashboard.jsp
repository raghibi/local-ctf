<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="../header.jsp" />

        <!-- Page Header -->
        <div class="page-header"
            style="border-color:rgba(168,85,247,0.25); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;">
            <div>
                <h1>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                        style="color:var(--purple);">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                    </svg>
                    Centre de Commandement ROOT
                </h1>
                <p class="mono">Accès restreint — Monitoring complet de l'instance locale.</p>
            </div>
            <div style="display:flex; align-items:center; gap:16px;">
                <span class="badge badge-red" style="animation:pulse 2s infinite;">PRIVILÈGE MAXIMUM ACCORDÉ</span>
                <a href="${pageContext.request.contextPath}/admin/competition" class="btn"
                    style="background:var(--purple); color:white; border:none;">
                    🥇 Gérer les Compétitions
                </a>
            </div>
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
                    <path
                        d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
                    <line x1="12" y1="9" x2="12" y2="13" />
                    <line x1="12" y1="17" x2="12.01" y2="17" />
                </svg>
                <span>${sessionScope.errorMsg}</span>
            </div>
            <c:remove var="errorMsg" scope="session" />
        </c:if>

        <!-- Layout: 2 columns -->
        <div class="flex gap-6" style="align-items:flex-start; flex-wrap:wrap;">

            <!-- LEFT: Add Challenge Form -->
            <div style="flex:1; min-width:300px; max-width:380px;">
                <div class="card" style="border-color:rgba(168,85,247,0.25); padding:0; overflow:hidden;">
                    <div class="card-header" style="border-color:rgba(168,85,247,0.15);">
                        <span class="section-title" style="border:none; padding:0; margin:0; color:var(--purple);">
                            <svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <line x1="12" y1="5" x2="12" y2="19" />
                                <line x1="5" y1="12" x2="19" y2="12" />
                            </svg>
                            Déployer une cible
                        </span>
                    </div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/challenge" method="post">
                            <input type="hidden" name="action" value="add">

                            <div class="form-group">
                                <label class="form-label">Titre *</label>
                                <input type="text" name="title" required class="form-input no-icon"
                                    placeholder="Ex: SQL Injection 101">
                            </div>

                            <div class="form-group">
                                <label class="form-label">Catégorie *</label>
                                <select name="category" required class="form-input no-icon">
                                    <option value="WEB">Web Exploitation</option>
                                    <option value="CRYPTO">Cryptographie</option>
                                    <option value="REVERSE">Reverse Engineering</option>
                                    <option value="PWN">Pwn / Binary Exploitation</option>
                                    <option value="OSINT">OSINT</option>
                                    <option value="STEGO">Stéganographie</option>
                                    <option value="MISC">Divers (Misc)</option>
                                    <option value="FORENSICS">Forensics</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label class="form-label">Difficulté</label>
                                <select name="difficulty" class="form-input no-icon">
                                    <option value="EASY">Easy</option>
                                    <option value="MEDIUM" selected>Medium</option>
                                    <option value="HARD">Hard</option>
                                </select>
                            </div>

                            <div class="flex gap-3">
                                <div class="form-group flex-grow">
                                    <label class="form-label">Points (XP) *</label>
                                    <input type="number" name="points" required min="10" step="10" value="100"
                                        class="form-input no-icon">
                                </div>
                                <div class="form-group flex-grow">
                                    <label class="form-label">Points minimum</label>
                                    <input type="number" name="minimumPoints" min="10" step="10" value="25"
                                        class="form-input no-icon">
                                </div>
                            </div>

                            <div class="form-group">
                                <label class="form-label">Description / Énoncé *</label>
                                <textarea name="description" required rows="3" class="form-input no-icon"
                                    style="resize:vertical; height:auto;"
                                    placeholder="Décrivez l'objectif du challenge..."></textarea>
                            </div>

                            <div class="form-group">
                                <label class="form-label">Indice (optionnel)</label>
                                <textarea name="hint" rows="2" class="form-input no-icon"
                                    style="resize:vertical; height:auto;"
                                    placeholder="Indice visible après achat..."></textarea>
                            </div>

                            <div class="form-group">
                                <label class="form-label">Coût de l'indice (XP, optionnel)</label>
                                <input type="number" name="hintReveal" min="10" step="5" value=""
                                    class="form-input no-icon" placeholder="Laisser vide = 10% des points">
                            </div>

                            <div class="form-group">
                                <label class="form-label" style="color:var(--purple);">FLAG * (CTF{...})</label>
                                <input type="text" name="flag" required class="form-input no-icon"
                                    placeholder="CTF{votre_super_flag}"
                                    style="border-color:rgba(168,85,247,0.4); background:rgba(168,85,247,0.06);">
                            </div>

                            <button type="submit" class="btn btn-full"
                                style="background:var(--purple); color:#fff; border-color:var(--purple); font-family:var(--font-mono);">
                                + INJECTER DANS LE SYSTÈME
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- RIGHT: Lists -->
            <div style="flex:2; min-width:320px;">

                <!-- Challenge List -->
                <div class="card mb-6" style="overflow:hidden;">
                    <div class="card-header">
                        <span class="section-title" style="border:none; padding:0; margin:0;">
                            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10" />
                                <circle cx="12" cy="12" r="3" />
                                <line x1="12" y1="2" x2="12" y2="5" />
                                <line x1="12" y1="19" x2="12" y2="22" />
                                <line x1="2" y1="12" x2="5" y2="12" />
                                <line x1="19" y1="12" x2="22" y2="12" />
                            </svg>
                            Cibles Actives (${challenges.size()})
                        </span>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="htb-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Catégorie / Titre</th>
                                    <th>Difficulté</th>
                                    <th>Pts</th>
                                    <th style="color:var(--purple);">Flag (hover)</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="c" items="${challenges}">
                                    <tr>
                                        <td class="mono muted">#${c.id}</td>
                                        <td>
                                            <span class="mono text-xs"
                                                style="color:var(--purple); display:block;">${c.category}</span>
                                            <span class="bright fw-600">${c.title}</span>
                                        </td>
                                        <td>
                                            <span
                                                class="badge difficulty-${c.difficulty.toString().toLowerCase()}">${c.difficulty}</span>
                                        </td>
                                        <td class="mono accent fw-bold">${c.points}</td>
                                        <td>
                                            <span class="mono text-xs muted"
                                                style="filter:blur(4px); transition:filter 0.2s; cursor:crosshair;"
                                                onmouseover="this.style.filter='none'"
                                                onmouseout="this.style.filter='blur(4px)'" title="Survoler pour voir">
                                                <c:choose>
                                                    <c:when test="${not empty c.flags}">
                                                        ${c.flags[0].hash}
                                                    </c:when>
                                                    <c:otherwise><em>–</em></c:otherwise>
                                                </c:choose>
                                            </span>
                                        </td>
                                        <td>
                                            <form action="${pageContext.request.contextPath}/admin/challenge"
                                                method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${c.id}">
                                                <button type="submit"
                                                    onclick="return confirm('Détruire le challenge « ${c.title} » ?');"
                                                    class="btn btn-danger btn-sm">
                                                    <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13"
                                                        viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                        <polyline points="3 6 5 6 21 6" />
                                                        <path d="M19 6l-1 14H6L5 6" />
                                                        <path d="M10 11v6" />
                                                        <path d="M14 11v6" />
                                                        <path d="M9 6V4h6v2" />
                                                    </svg>
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty challenges}">
                                    <tr>
                                        <td colspan="6">
                                            <div class="empty-state" style="padding:32px;">
                                                <p>Aucune cible provisionnée.</p>
                                            </div>
                                        </td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Users List -->
                <div class="card" style="overflow:hidden;">
                    <div class="card-header">
                        <span class="section-title" style="border:none; padding:0; margin:0;">
                            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                <circle cx="9" cy="7" r="4" />
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                            </svg>
                            Opérateurs Enregistrés (${users.size()})
                        </span>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="htb-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Opérateur</th>
                                    <th>Score</th>
                                    <th>Rôle</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="u" items="${users}">
                                    <tr>
                                        <td class="mono muted">#${u.id}</td>
                                        <td class="bright fw-600">${u.username}</td>
                                        <td class="mono accent fw-bold">${u.score}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.role == 'ADMIN'}">
                                                    <span class="badge badge-purple">ROOT</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-default">USER</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>

            </div>
        </div>

        <jsp:include page="../footer.jsp" />