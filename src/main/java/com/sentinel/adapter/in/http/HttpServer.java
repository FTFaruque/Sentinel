package com.sentinel.adapter.in.http;

import spark.Service;

/** Sentinel's HTTP API. Pass port 0 to let the operating system pick a free port. */
public class HttpServer {

    private final Service http = Service.ignite();

    public HttpServer(int port) {
        http.port(port);
        http.get("/health", (request, response) -> {
            response.type("application/json");
            return "{\"status\":\"UP\"}";
        });
    }

    /** Starts the server and returns once it is accepting requests. */
    public void start() {
        http.init();
        http.awaitInitialization();
    }

    /** The port in use. Only valid after {@link #start()}. */
    public int port() {
        return http.port();
    }

    public void stop() {
        http.stop();
        http.awaitStop();
    }
}
