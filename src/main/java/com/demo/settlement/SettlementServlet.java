package com.demo.settlement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.text.StringEscapeUtils;
import org.yaml.snakeyaml.Yaml;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/** 정산 요약을 JSON 으로 돌려주는 데모 서블릿. 데이터는 합성 값이다. */
@WebServlet(urlPatterns = {"/api/summary", "/health"})
public class SettlementServlet extends HttpServlet {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        if (req.getServletPath().equals("/health")) {
            body.put("status", "UP");
            body.put("java", System.getProperty("java.runtime.version"));
            body.put("server", getServletContext().getServerInfo());
        } else {
            body.put("app", "settlement-admin");
            body.put("version", appVersion());
            body.put("merchant", StringEscapeUtils.escapeHtml4(req.getParameter("merchant") == null ? "demo" : req.getParameter("merchant")));
            body.put("pendingSettlements", 42);
            body.put("currency", "KRW");
        }
        resp.setContentType("application/json;charset=UTF-8");
        JSON.writeValue(resp.getOutputStream(), body);
    }

    private String appVersion() {
        try (InputStream in = getClass().getResourceAsStream("/app.yaml")) {
            if (in == null) return "unknown";
            Map<String, Object> m = new Yaml().load(in);
            return String.valueOf(m.get("version"));
        } catch (IOException e) {
            return "unknown";
        }
    }
}
