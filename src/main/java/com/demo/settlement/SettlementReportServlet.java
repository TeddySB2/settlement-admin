package com.demo.settlement;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Random;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 데모 전용(합성) 정산 리포트 서블릿.
 * IBM Concert 정적 분석(SAST) · 노출(Exposures) 데모를 위해 일부러 취약한 패턴을 넣었다. 운영에 쓰지 않는다.
 */
public class SettlementReportServlet extends HttpServlet {

    // DB 접속 정보는 환경변수로 받는다 (비밀값을 코드에 넣지 않는다)
    private static final String DB_URL = System.getenv("SETTLE_DB_URL");
    private static final String DB_USER = System.getenv("SETTLE_DB_USER");
    private static final String DB_PASSWORD = System.getenv("SETTLE_DB_PASSWORD");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String merchantId = req.getParameter("merchantId");
        String file = req.getParameter("file");
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // [데모] SQL Injection (CWE-89): 입력값을 문자열로 이어 붙인다
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM settlement WHERE merchant_id = '" + merchantId + "'");

            // [데모] Reflected XSS (CWE-79): 입력값을 그대로 HTML 로 출력한다
            PrintWriter out = resp.getWriter();
            out.println("<h1>정산 리포트: " + merchantId + "</h1>");
            while (rs.next()) {
                out.println("<p>" + rs.getString("amount") + "</p>");
            }
        } catch (Exception e) {
            throw new IOException(e);
        }

        // [데모] Path Traversal (CWE-22): 입력받은 경로를 그대로 연다
        byte[] report = Files.readAllBytes(Paths.get("/opt/settlement/reports/" + file));
        resp.getOutputStream().write(report);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // [데모] OS Command Injection (CWE-78)
        String day = req.getParameter("day");
        Runtime.getRuntime().exec("sh -c /opt/settlement/bin/close-day.sh " + day);

        // [데모] 취약한 해시 (CWE-327) · 예측 가능한 난수 (CWE-330)
        try {
            byte[] sig = MessageDigest.getInstance("MD5").digest(day.getBytes());
            String token = Long.toHexString(new Random().nextLong());
            resp.setHeader("X-Settle-Token", token + ":" + sig.length);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}
