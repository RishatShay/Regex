package automata.web;

import automata.compare.EquivalenceChecker;
import automata.convert.DfaMinimizer;
import automata.convert.KleeneRegexBuilder;
import automata.convert.SubsetConstruction;
import automata.convert.ThompsonBuilder;
import automata.io.FsaTextParser;
import automata.io.FsaTextWriter;
import automata.model.FSA;
import automata.regex.RegexParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * A tiny built-in web UI for the toolkit: one static HTML page plus a handful of
 * JSON endpoints, each wrapping one of the existing conversions. No frameworks,
 * no external dependencies - just the JDK's HttpServer.
 */
public class WebServer {

    public static void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", WebServer::serveIndex);
        server.createContext("/api/nfa", exchange -> handle(exchange, WebServer::buildNfa));
        server.createContext("/api/dfa", exchange -> handle(exchange, WebServer::buildDfa));
        server.createContext("/api/minimize", exchange -> handle(exchange, WebServer::buildMinimal));
        server.createContext("/api/regex", exchange -> handle(exchange, WebServer::buildRegex));
        server.createContext("/api/equivalent", exchange -> handle(exchange, WebServer::checkEquivalent));
        server.setExecutor(null);
        server.start();
    }

    private static void serveIndex(HttpExchange exchange) throws IOException {
        byte[] page = WebServer.class.getResourceAsStream("/web/index.html").readAllBytes();
        exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, page.length);
        exchange.getResponseBody().write(page);
        exchange.close();
    }

    private interface Action {
        String run(String requestBody) throws Exception;
    }

    private static void handle(HttpExchange exchange, Action action) throws IOException {
        String body = readBody(exchange);
        String response;
        int status = 200;
        try {
            response = action.run(body);
        } catch (Exception e) {
            response = JsonUtil.object("error", e.getMessage() != null ? e.getMessage() : e.toString());
            status = 400;
        }
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (var reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            StringBuilder body = new StringBuilder();
            int c;
            while ((c = reader.read()) != -1) body.append((char) c);
            return body.toString();
        }
    }

    private static FSA parseFsa(String fsaText) throws Exception {
        return FsaTextParser.parse(new StringReader(fsaText));
    }

    private static String buildNfa(String body) {
        String pattern = JsonUtil.field(body, "pattern");
        FSA nfa = new ThompsonBuilder().build(new RegexParser(pattern).parse());
        return JsonUtil.object("result", FsaTextWriter.write(nfa));
    }

    private static String buildDfa(String body) throws Exception {
        FSA fsa = parseFsa(JsonUtil.field(body, "fsa"));
        FSA dfa = new SubsetConstruction().determinize(fsa);
        return JsonUtil.object("result", FsaTextWriter.write(dfa));
    }

    private static String buildMinimal(String body) throws Exception {
        FSA fsa = parseFsa(JsonUtil.field(body, "fsa"));
        FSA dfa = fsa.isNonDeterministic() ? new SubsetConstruction().determinize(fsa) : fsa;
        FSA minimal = new DfaMinimizer().minimize(dfa);
        return JsonUtil.object("result", FsaTextWriter.write(minimal));
    }

    private static String buildRegex(String body) throws Exception {
        FSA fsa = parseFsa(JsonUtil.field(body, "fsa"));
        if (fsa.isNonDeterministic()) return JsonUtil.object("result", "FSA is non-deterministic.");
        if (fsa.hasUnreachableStates()) return JsonUtil.object("result", "Some states are disjoint.");
        return JsonUtil.object("result", new KleeneRegexBuilder().build(fsa));
    }

    private static String checkEquivalent(String body) throws Exception {
        FSA a = parseFsa(JsonUtil.field(body, "a"));
        FSA b = parseFsa(JsonUtil.field(body, "b"));
        boolean equivalent = new EquivalenceChecker().areEquivalent(a, b);
        return JsonUtil.object("result", equivalent ? "Equivalent." : "Not equivalent.");
    }
}
