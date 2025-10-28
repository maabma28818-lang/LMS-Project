package com.shelfwise;

import com.shelfwise.dao.BookDAO;
import com.shelfwise.dao.BorrowDAO;
import com.shelfwise.dao.UserDAO;
import com.shelfwise.model.Book;
import com.shelfwise.model.BorrowRecord;
import com.shelfwise.util.HashUtil;
import com.sun.net.httpserver.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.*;

public class Main {
    private static final int PORT = 8080;
    private static final String STATIC_DIR = "static";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // static file handler (serve html/css/js from ./static)
        server.createContext("/", new StaticFileHandler(STATIC_DIR));

        // books API
        server.createContext("/api/books", new BooksHandler());

        // login (admin)
        server.createContext("/api/login", new LoginHandler());

        // borrow record creation
        server.createContext("/api/borrow", new BorrowHandler());

        // borrowers list + update + delete
        server.createContext("/api/borrowers", new BorrowersHandler());

        server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("ShelfWise web server running at http://localhost:" + PORT);
    }

    // ---------------- Static file handler ----------------
    static class StaticFileHandler implements HttpHandler {
        private final String rootDir;
        StaticFileHandler(String rootDir) { this.rootDir = rootDir; }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String uri = exchange.getRequestURI().getPath();
            if (uri.equals("/")) uri = "/index.html";

            // normalize path and prevent path traversal
            Path fp = Paths.get(rootDir + uri).normalize();
            Path root = Paths.get(rootDir).toAbsolutePath().normalize();
            if (!fp.toAbsolutePath().startsWith(root)) {
                sendResponse(exchange, 403, "Forbidden");
                return;
            }
            File file = fp.toFile();
            if (!file.exists() || file.isDirectory()) {
                sendResponse(exchange, 404, "404 - Not Found");
                return;
            }

            String ctype = probeContentType(file.getName());
            exchange.getResponseHeaders().set("Content-Type", ctype + "; charset=UTF-8");
            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }

        private String probeContentType(String name) {
            if (name.endsWith(".html")) return "text/html";
            if (name.endsWith(".css")) return "text/css";
            if (name.endsWith(".js")) return "application/javascript";
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
            return "text/plain";
        }
    }

    // ---------------- Helpers ----------------
    private static Map<String,String> parseForm(String body) throws UnsupportedEncodingException {
        Map<String,String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=",2);
            String k = URLDecoder.decode(kv[0], "UTF-8");
            String v = kv.length>1 ? URLDecoder.decode(kv[1], "UTF-8") : "";
            map.put(k,v);
        }
        return map;
    }

    private static void sendResponse(HttpExchange ex, int code, String text) throws IOException {
        byte[] bytes = text.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type","text/html; charset=UTF-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type","application/json; charset=UTF-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String escape(String s) {
        if (s==null) return "";
        return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","");
    }

    // ---------------- BooksHandler ----------------
    static class BooksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try {
                String method = ex.getRequestMethod();
                BookDAO dao = new BookDAO();

                if ("GET".equalsIgnoreCase(method)) {
                    List<Book> list = dao.getAll();
                    StringBuilder sb = new StringBuilder();
                    sb.append("[");
                    boolean first=true;
                    for (Book b : list) {
                        if (!first) sb.append(",");
                        sb.append("{");
                        sb.append("\"id\":").append(b.getId()).append(",");
                        sb.append("\"title\":\"").append(escape(b.getTitle())).append("\",");
                        sb.append("\"author\":\"").append(escape(b.getAuthor())).append("\",");
                        sb.append("\"genre\":\"").append(escape(b.getGenre())).append("\",");
                        sb.append("\"publicationYear\":").append(b.getPublicationYear()).append(",");
                        sb.append("\"quantity\":").append(b.getQuantity()).append(",");
                        sb.append("\"available\":").append(b.getAvailable());
                        sb.append("}");
                        first=false;
                    }
                    sb.append("]");
                    sendJson(ex,200,sb.toString());
                    return;
                }

                if ("POST".equalsIgnoreCase(method)) {
                    // add new book or update depending on action param
                    String body = new String(ex.getRequestBody().readAllBytes(), "UTF-8");
                    Map<String,String> form = parseForm(body);
                    String action = form.getOrDefault("action","add");

                    if ("add".equalsIgnoreCase(action)) {
                        Book b = new Book();
                        b.setTitle(form.getOrDefault("title",""));
                        b.setAuthor(form.getOrDefault("author",""));
                        b.setGenre(form.getOrDefault("genre",""));
                        b.setPublicationYear(Integer.parseInt(form.getOrDefault("publication_year","0")));
                        int qty = Integer.parseInt(form.getOrDefault("quantity","1"));
                        b.setQuantity(qty); b.setAvailable(qty);
                        boolean ok = dao.add(b);
                        sendJson(ex, ok?200:500, "{\"ok\":"+ok+"}");
                        return;
                    } else if ("update".equalsIgnoreCase(action)) {
                        Book b = new Book();
                        b.setId(Integer.parseInt(form.getOrDefault("id","0")));
                        b.setTitle(form.getOrDefault("title",""));
                        b.setAuthor(form.getOrDefault("author",""));
                        b.setGenre(form.getOrDefault("genre",""));
                        b.setPublicationYear(Integer.parseInt(form.getOrDefault("publication_year","0")));
                        int qty = Integer.parseInt(form.getOrDefault("quantity","1"));
                        b.setQuantity(qty);
                        b.setAvailable(Integer.parseInt(form.getOrDefault("available", String.valueOf(qty))));
                        boolean ok = dao.update(b);
                        sendJson(ex, ok?200:500, "{\"ok\":"+ok+"}");
                        return;
                    } else {
                        sendJson(ex,400,"{\"ok\":false}");
                        return;
                    }
                }

                if ("DELETE".equalsIgnoreCase(method)) {
                    // expects query id=#
                    String q = ex.getRequestURI().getQuery();
                    int id = 0;
                    if (q != null && q.startsWith("id=")) {
                        try { id = Integer.parseInt(q.substring(3)); } catch(Exception ignored){}
                    }
                    boolean ok = false;
                    if (id>0) ok = dao.delete(id);
                    sendJson(ex, ok?200:400, "{\"ok\":"+ok+"}");
                    return;
                }

                sendJson(ex,405,"{\"ok\":false,\"error\":\"method\"}");
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(ex,500,"{\"ok\":false,\"error\":\"server\"}");
            }
        }
    }

    // ---------------- LoginHandler (admin) ----------------
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex,405,"{\"ok\":false}");
                    return;
                }
                String body = new String(ex.getRequestBody().readAllBytes(), "UTF-8");
                Map<String,String> form = parseForm(body);
                String username = form.getOrDefault("username","");
                String password = form.getOrDefault("password","");
                UserDAO udao = new UserDAO();
                boolean valid = udao.validateUser(username, password);
                if (valid) {
                    String role = udao.getUserRole(username);
                    sendJson(ex,200,"{\"ok\":true,\"username\":\""+escape(username)+"\",\"role\":\""+escape(role)+"\"}");
                } else {
                    sendJson(ex,200,"{\"ok\":false}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(ex,500,"{\"ok\":false}");
            }
        }
    }

    // ---------------- BorrowHandler (create) ----------------
    static class BorrowHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex,405,"{\"ok\":false}");
                    return;
                }
                String body = new String(ex.getRequestBody().readAllBytes(), "UTF-8");
                Map<String,String> form = parseForm(body);

                BorrowRecord r = new BorrowRecord();
                r.setBorrowerName(form.getOrDefault("borrower_name",""));
                r.setBookId(Integer.parseInt(form.getOrDefault("book_id","0")));
                r.setBookTitle(form.getOrDefault("book_title",""));
                r.setBorrowDatetime(new java.util.Date());
                r.setCopies(Integer.parseInt(form.getOrDefault("copies","1")));
                r.setNotes(form.getOrDefault("notes",""));

                BorrowDAO bdao = new BorrowDAO();
                boolean ok = bdao.create(r);
                sendJson(ex, ok?200:500, "{\"ok\":"+ok+"}");
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(ex,500,"{\"ok\":false}");
            }
        }
    }

    // ---------------- BorrowersHandler (list / update / delete) ----------------
    static class BorrowersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            try {
                BorrowDAO bdao = new BorrowDAO();
                String method = ex.getRequestMethod();
                if ("GET".equalsIgnoreCase(method)) {
                    List<BorrowRecord> list = bdao.getAll();
                    StringBuilder sb = new StringBuilder();
                    sb.append("[");
                    boolean first=true;
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    for (BorrowRecord r : list) {
                        if (!first) sb.append(",");
                        sb.append("{");
                        sb.append("\"id\":").append(r.getId()).append(",");
                        sb.append("\"borrowerName\":\"").append(escape(r.getBorrowerName())).append("\",");
                        sb.append("\"bookId\":").append(r.getBookId()).append(",");
                        sb.append("\"bookTitle\":\"").append(escape(r.getBookTitle())).append("\",");
                        sb.append("\"borrowDatetime\":\"").append(r.getBorrowDatetime()!=null?sdf.format(r.getBorrowDatetime()):"").append("\",");
                        sb.append("\"copies\":").append(r.getCopies()).append(",");
                        sb.append("\"notes\":\"").append(escape(r.getNotes())).append("\"");
                        sb.append("}");
                        first=false;
                    }
                    sb.append("]");
                    sendJson(ex,200,sb.toString());
                    return;
                } else if ("POST".equalsIgnoreCase(method)) {
                    String body = new String(ex.getRequestBody().readAllBytes(), "UTF-8");
                    Map<String,String> form = parseForm(body);
                    String action = form.getOrDefault("action","");

                    if ("delete".equalsIgnoreCase(action)) {
                        int id = Integer.parseInt(form.getOrDefault("id","0"));
                        boolean ok = bdao.delete(id);
                        sendJson(ex, ok?200:500, "{\"ok\":"+ok+"}");
                        return;
                    } else if ("update".equalsIgnoreCase(action)) {
                        BorrowRecord r = new BorrowRecord();
                        r.setId(Integer.parseInt(form.getOrDefault("id","0")));
                        r.setBorrowerName(form.getOrDefault("borrower_name",""));
                        r.setBookId(Integer.parseInt(form.getOrDefault("book_id","0")));
                        r.setBookTitle(form.getOrDefault("book_title",""));
                        String dt = form.getOrDefault("borrow_datetime","");
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try { r.setBorrowDatetime(sdf.parse(dt)); } catch (Exception ex2) { r.setBorrowDatetime(new java.util.Date()); }
                        r.setCopies(Integer.parseInt(form.getOrDefault("copies","1")));
                        r.setNotes(form.getOrDefault("notes",""));
                        boolean ok = bdao.update(r);
                        sendJson(ex, ok?200:500, "{\"ok\":"+ok+"}");
                        return;
                    } else {
                        sendJson(ex,400,"{\"ok\":false}");
                        return;
                    }
                } else {
                    sendJson(ex,405,"{\"ok\":false}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJson(ex,500,"{\"ok\":false}");
            }
        }
    }
}
