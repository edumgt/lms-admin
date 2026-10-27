package com.kh.api;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpSession;

/**
 * Presents an /api/screens/{screen} request to a legacy controller as a request for /{screen},
 * with a request-scoped session holding the USERID/USERTYPE the legacy code expects (taken from the JWT).
 */
class LegacyScreenRequest extends HttpServletRequestWrapper {

    private final String path;
    private final RequestSession session;

    LegacyScreenRequest(HttpServletRequest request, String path, String userid, String usertype) {
        super(request);
        this.path = path;
        this.session = new RequestSession(request.getServletContext());
        session.setAttribute("USERID", userid);
        session.setAttribute("USERTYPE", usertype);
    }

    @Override
    public String getRequestURI() {
        return getContextPath() + path;
    }

    @Override
    public StringBuffer getRequestURL() {
        return new StringBuffer(getScheme()).append("://").append(getServerName()).append(':')
                .append(getServerPort()).append(getRequestURI());
    }

    @Override
    public String getServletPath() {
        return path;
    }

    @Override
    public String getPathInfo() {
        return null;
    }

    @Override
    public HttpSession getSession() {
        return session;
    }

    @Override
    public HttpSession getSession(boolean create) {
        return session;
    }

    /** Minimal in-memory session that lives only for one API call. */
    private static final class RequestSession implements HttpSession {

        private final Map<String, Object> attributes = new ConcurrentHashMap<>();
        private final ServletContext servletContext;
        private final String id = UUID.randomUUID().toString();
        private final long created = System.currentTimeMillis();

        RequestSession(ServletContext servletContext) {
            this.servletContext = servletContext;
        }

        @Override public long getCreationTime() { return created; }
        @Override public String getId() { return id; }
        @Override public long getLastAccessedTime() { return created; }
        @Override public ServletContext getServletContext() { return servletContext; }
        @Override public void setMaxInactiveInterval(int interval) { }
        @Override public int getMaxInactiveInterval() { return 0; }
        @Override public Object getAttribute(String name) { return attributes.get(name); }
        @Override public Enumeration<String> getAttributeNames() { return Collections.enumeration(attributes.keySet()); }
        @Override public void removeAttribute(String name) { attributes.remove(name); }
        @Override public void invalidate() { attributes.clear(); }
        @Override public boolean isNew() { return true; }

        @Override
        public void setAttribute(String name, Object value) {
            if (value == null) {
                attributes.remove(name);
            } else {
                attributes.put(name, value);
            }
        }
    }
}
