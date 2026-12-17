package ma.bibliotheque.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.bibliotheque.bean.AuthBean;

import java.io.IOException;

public class RoleFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        jakarta.servlet.http.HttpSession session = httpRequest.getSession(false);
        Object utilisateur = session == null
                ? null
                : session.getAttribute(AuthBean.SESSION_USER_KEY);
        String chemin = httpRequest.getRequestURI()
                .substring(httpRequest.getContextPath().length());

        if (!(utilisateur instanceof AuthBean.UtilisateurConnecte)) {
            httpResponse.sendRedirect(httpResponse.encodeRedirectURL(
                    httpRequest.getContextPath() + "/login.xhtml"));
            return;
        }

        AuthBean.UtilisateurConnecte sessionUser =
                (AuthBean.UtilisateurConnecte) utilisateur;
        if (!"ETUDIANT".equals(sessionUser.getRole())
                && !"BIBLIOTHECAIRE".equals(sessionUser.getRole())) {
            session.invalidate();
            httpResponse.sendRedirect(httpResponse.encodeRedirectURL(
                    httpRequest.getContextPath() + "/login.xhtml"));
            return;
        }

        boolean espaceEtudiant = chemin.startsWith("/etudiant/");
        boolean autorise = espaceEtudiant
                ? "ETUDIANT".equals(sessionUser.getRole())
                : "BIBLIOTHECAIRE".equals(sessionUser.getRole());

        if (!autorise) {
            String destination = "ETUDIANT".equals(sessionUser.getRole())
                    ? "/etudiant/dashboard.xhtml"
                    : "/bibliothecaire/dashboard.xhtml";
            httpResponse.sendRedirect(httpResponse.encodeRedirectURL(
                    httpRequest.getContextPath() + destination));
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
