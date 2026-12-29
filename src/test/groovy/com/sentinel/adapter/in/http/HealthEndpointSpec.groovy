package com.sentinel.adapter.in.http

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

import spock.lang.AutoCleanup
import spock.lang.Shared
import spock.lang.Specification

class HealthEndpointSpec extends Specification {

    @Shared
    @AutoCleanup("stop")
    def server = new HttpServer(0)

    def setupSpec() {
        server.start()
    }

    def "GET /health reports that the service is up"() {
        given:
        def request = HttpRequest.newBuilder(URI.create("http://localhost:${server.port()}/health")).build()

        when:
        def response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())

        then:
        response.statusCode() == 200
        response.headers().firstValue("Content-Type").get().startsWith("application/json")
        response.body() == '{"status":"UP"}'
    }
}
