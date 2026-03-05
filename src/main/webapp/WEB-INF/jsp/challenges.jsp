<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <!-- Page Header -->
        <div class="page-header">
            <div>
                <h1>
                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z" />
                        <line x1="4" y1="22" x2="4" y2="15" />
                    </svg>
                    Opérations Actives
                </h1>
                <p class="mono">Sélectionnez une cible et soumettez le flag (<span class="accent">CTF{...}</span>).</p>
            </div>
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
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                    <polyline points="22 4 12 14.01 9 11.01" />
                </svg>
                <span>${sessionScope.successMsg}</span>
            </div>
            <c:remove var="successMsg" scope="session" />
        </c:if>

        <!-- Challenge Grid -->
        <div class="challenge-grid">
            <c:forEach var="challenge" items="${challenges}">
                <c:set var="isSolved" value="false" />
                <c:forEach var="sid" items="${solvedIds}">
                    <c:if test="${sid == challenge.id}">
                        <c:set var="isSolved" value="true" />
                    </c:if>
                </c:forEach>
                <c:set var="hasHint" value="false" />
                <c:forEach var="hid" items="${hintIds}">
                    <c:if test="${hid == challenge.id}">
                        <c:set var="hasHint" value="true" />
                    </c:if>
                </c:forEach>

                <div class="challenge-card ${isSolved ? 'solved' : ''}">

                    <!-- Card Top -->
                    <div class="challenge-card-top">
                        <span class="badge difficulty-${challenge.difficulty.toString().toLowerCase()}">
                            ${challenge.category}
                        </span>
                        <span class="pts-display ${isSolved ? 'solved' : 'unsolved'}">
                            <c:choose>
                                <c:when test="${isSolved}">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13" viewBox="0 0 24 24"
                                        fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                        stroke-linejoin="round">
                                        <polyline points="20 6 9 17 4 12" />
                                    </svg>
                                </c:when>
                                <c:otherwise>
                                    <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13" viewBox="0 0 24 24"
                                        fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                        stroke-linejoin="round">
                                        <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2" />
                                    </svg>
                                </c:otherwise>
                            </c:choose>
                            ${challenge.points} pts
                        </span>
                    </div>

                    <!-- Card Body -->
                    <div class="challenge-card-body">
                        <h3>${challenge.title}</h3>
                        <p>${challenge.description}</p>

                        <!-- Hint Area -->
                        <c:if test="${not empty challenge.hint}">
                            <c:choose>
                                <c:when test="${hasHint}">
                                    <div class="hint-box">
                                        <div class="hint-title">
                                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                                stroke-linejoin="round">
                                                <line x1="9" y1="18" x2="15" y2="18" />
                                                <line x1="10" y1="22" x2="14" y2="22" />
                                                <path
                                                    d="M15.09 14c.18-.98.65-1.74 1.41-2.5A4.65 4.65 0 0 0 18 8 6 6 0 0 0 6 8c0 1 .23 2.23 1.5 3.5A4.61 4.61 0 0 1 8.91 14" />
                                            </svg>
                                            Indice décrypté
                                        </div>
                                        ${challenge.hint}
                                    </div>
                                </c:when>
                                <c:when test="${!isSolved}">
                                    <form action="${pageContext.request.contextPath}/buy-hint" method="post"
                                        style="margin-bottom:16px;">
                                        <input type="hidden" name="challengeId" value="${challenge.id}">
                                        <button type="submit"
                                            onclick="return confirm('Acheter cet indice pour ${challenge.hintCost} XP ?');"
                                            class="btn btn-ghost btn-sm btn-full">
                                            <svg xmlns="http://www.w3.org/2000/svg" width="13" height="13"
                                                viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                                stroke-linecap="round" stroke-linejoin="round">
                                                <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                                                <path d="M7 11V7a5 5 0 0 1 9.9-1" />
                                                <circle cx="12" cy="16" r="1" />
                                            </svg>
                                            Décrypter l'indice (${challenge.hintCost} XP)
                                        </button>
                                    </form>
                                </c:when>
                            </c:choose>
                        </c:if>

                        <!-- Submit / Solved -->
                        <div class="mt-auto">
                            <c:choose>
                                <c:when test="${isSolved}">
                                    <div class="pwned-banner">
                                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
                                            stroke-linejoin="round">
                                            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                            <polyline points="22 4 12 14.01 9 11.01" />
                                        </svg>
                                        COMPROMIS
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <form action="${pageContext.request.contextPath}/submit" method="post">
                                        <input type="hidden" name="challengeId" value="${challenge.id}">
                                        <div class="flag-row">
                                            <input type="text" name="flag" placeholder="CTF{...}" required
                                                autocomplete="off" class="form-input no-icon" style="flex:1;">
                                            <button type="submit" class="btn btn-primary"
                                                style="border-radius:0 var(--radius) var(--radius) 0;">
                                                <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14"
                                                    viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                                    stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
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

            <c:if test="${empty challenges}">
                <div class="empty-state" style="grid-column:1/-1;">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                        <line x1="4.93" y1="4.93" x2="19.07" y2="19.07" />
                    </svg>
                    <h3>Aucune cible disponible</h3>
                    <p>L'administrateur n'a pas encore déployé d'opérations.</p>
                </div>
            </c:if>
        </div>

        <jsp:include page="footer.jsp" />