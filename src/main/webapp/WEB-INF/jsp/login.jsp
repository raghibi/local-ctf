<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="header.jsp" />

        <div class="auth-wrap">
            <div class="auth-card">

                <!-- Icon -->
                <div class="auth-icon-wrap">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                        <polyline points="9 12 11 14 15 10" />
                    </svg>
                </div>

                <h2>Authentification</h2>
                <p class="auth-sub">Insérez vos credentials pour accéder au système.</p>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path
                                d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
                            <line x1="12" y1="9" x2="12" y2="13" />
                            <line x1="12" y1="17" x2="12.01" y2="17" />
                        </svg>
                        <span>
                            <c:out value="${error}" />
                        </span>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="post">

                    <div class="form-group">
                        <label class="form-label">~/$ <span class="accent">username</span></label>
                        <div class="input-wrapper">
                            <span class="input-icon">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                    stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                    stroke-linejoin="round">
                                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                                    <circle cx="12" cy="7" r="4" />
                                </svg>
                            </span>
                            <input type="text" name="username" class="form-input" placeholder="your_handle" required
                                autofocus autocomplete="off">
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label">~/$ <span class="accent">password</span></label>
                        <div class="input-wrapper">
                            <span class="input-icon">
                                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
                                    stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                    stroke-linejoin="round">
                                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                                    <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                                </svg>
                            </span>
                            <input type="password" name="password" class="form-input" placeholder="••••••••" required>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-primary btn-full btn-lg" style="margin-top:8px;">
                        S'authentifier
                    </button>
                </form>

                <hr class="divider">
                <p style="text-align:center; font-family:var(--font-mono); font-size:0.78rem; color:var(--text-muted);">
                    Pas encore enrôlé ?
                    <a href="${pageContext.request.contextPath}/register" style="color:var(--accent);">Créer un
                        profil</a>
                </p>

            </div>
        </div>

        <jsp:include page="footer.jsp" />