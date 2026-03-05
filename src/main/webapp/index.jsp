<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <jsp:include page="WEB-INF/jsp/header.jsp" />

        <!-- Hero Section -->
        <div class="flex items-center justify-between gap-8"
            style="flex-wrap:wrap; margin-top:32px; margin-bottom:40px;">

            <!-- Left: Text -->
            <div style="flex:1; min-width:280px;">

                <span class="badge badge-green" style="margin-bottom:20px; display:inline-flex;">
                    <svg xmlns="http://www.w3.org/2000/svg" width="11" height="11" viewBox="0 0 24 24" fill="none"
                        stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="4 17 10 11 4 5" />
                        <line x1="12" y1="19" x2="20" y2="19" />
                    </svg>
                    Saison 2026 — ACTIVE
                </span>

                <h1 style="font-size:3.2rem; line-height:1.1; margin-bottom:20px;">
                    Hack The<br>
                    <span class="accent">Planet.</span>
                </h1>

                <p style="color:var(--text); font-size:1rem; max-width:480px; line-height:1.7; margin-bottom:32px;">
                    Bienvenue sur l'infrastructure d'entraînement locale. Aiguisez vos compétences,
                    exploitez les vulnérabilités et capturez les flags avant les autres.
                </p>

                <div class="flex gap-3" style="flex-wrap:wrap;">
                    <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-lg">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                            <circle cx="9" cy="7" r="4" />
                            <line x1="19" y1="8" x2="19" y2="14" />
                            <line x1="22" y1="11" x2="16" y2="11" />
                        </svg>
                        S'enrôler
                    </a>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-outline btn-lg">
                        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none"
                            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4" />
                            <polyline points="10 17 15 12 10 7" />
                            <line x1="15" y1="12" x2="3" y2="12" />
                        </svg>
                        Connexion
                    </a>
                </div>
            </div>

            <!-- Right: Status Panel -->
            <div style="flex:1; min-width:260px; max-width:400px;">
                <div class="card card-accent" style="padding:0; overflow:hidden;">

                    <div class="card-header">
                        <span class="section-title" style="border:none; padding:0; margin:0;">
                            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                                stroke-linejoin="round">
                                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12" />
                            </svg>
                            System Status
                        </span>
                        <span class="status-pill">
                            <span class="dot"></span> LIVE
                        </span>
                    </div>

                    <div style="padding:24px; display:grid; grid-template-columns:1fr 1fr; gap:16px;">
                        <div
                            style="background:var(--bg); border:1px solid var(--border); border-radius:var(--radius); padding:20px; text-align:center;">
                            <p class="accent fw-bold" style="font-size:2rem; font-family:var(--font-mono);">100%</p>
                            <p class="muted mono text-xs upper" style="margin-top:4px;">Uptime</p>
                        </div>
                        <div
                            style="background:var(--bg); border:1px solid var(--border); border-radius:var(--radius); padding:20px; text-align:center;">
                            <p class="bright fw-bold" style="font-size:2rem; font-family:var(--font-mono);">14</p>
                            <p class="muted mono text-xs upper" style="margin-top:4px;">Défis actifs</p>
                        </div>
                        <div
                            style="background:var(--bg); border:1px solid var(--border); border-radius:var(--radius); padding:16px; text-align:center; grid-column:span 2;">
                            <p class="mono text-sm" style="color:var(--text); font-style:italic;">
                                "Security is a process, not a product."
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="WEB-INF/jsp/footer.jsp" />