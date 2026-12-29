package com.sentinel.config;

import com.sentinel.adapter.in.http.HttpServer;

/** Starts Sentinel on the port in the PORT environment variable, or 4567 if it is not set. */
public class Main {

    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "4567"));
        new HttpServer(port).start();
    }
}
